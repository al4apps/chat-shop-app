package com.al4apps.chatshop.services.sync

import com.al4apps.chatshop.core.network.AppResult
import com.al4apps.chatshop.core.session.SessionManager
import com.al4apps.chatshop.core.session.SessionState
import com.al4apps.chatshop.features.chats.data.toDomainOrNull
import com.al4apps.chatshop.features.chats.domain.DialogsRepository
import com.al4apps.chatshop.features.chats.domain.MessagesRepository
import com.al4apps.chatshop.features.operator.data.DialogListQuery
import com.al4apps.chatshop.features.operator.data.OperatorDialogsStores
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Операторская синхронизация: очередь (5 с), «Мои» (10 с), открытый диалог (3–4 с).
 * Работает только при авторизованной сессии и переднем плане; кэш списков — серверный,
 * сообщения сохраняются в БД.
 */
class OperatorSyncService(
    private val stores: OperatorDialogsStores,
    private val syncApi: SyncApi,
    private val messagesRepository: MessagesRepository,
    private val dialogsRepository: DialogsRepository,
    private val sessionManager: SessionManager,
    private val scope: CoroutineScope,
) {

    private val isForeground = MutableStateFlow(false)
    private val activeDialogId = MutableStateFlow<String?>(null)

    init {
        launchQueueLoop()
        launchAssignedLoop()
        launchMessagesLoop()
    }

    fun onAppForeground() {
        isForeground.value = true
    }

    fun onAppBackground() {
        isForeground.value = false
    }

    fun onDialogOpened(dialogId: String) {
        activeDialogId.value = dialogId
    }

    fun onDialogClosed() {
        activeDialogId.value = null
    }

    /** Однократное обновление очереди; используется также тестами. */
    fun syncQueueOnce() {
        stores.queue.refresh(DialogListQuery.queue())
    }

    /** Однократное обновление активных диалогов. */
    fun syncActiveOnce() {
        stores.mine.refresh(DialogListQuery.active())
    }

    /** Первичная загрузка очереди и «Моих» после логина/возврата в foreground. */
    fun syncListsOnce() {
        stores.queue.refresh(DialogListQuery.queue())
        stores.mine.refresh(DialogListQuery.active())
    }

    /** Открытие операторского диалога: последние 50 сообщений и курсор вперёд. */
    suspend fun syncInitialMessages(dialogId: String) {
        val result = syncApi.getMessagesTail(dialogId)
        if (result !is AppResult.Success) return
        val page = result.value
        val messages = page.items.mapNotNull { it.toDomainOrNull() }
        if (messages.isEmpty()) return

        messagesRepository.upsertFromServer(messages)
        val maxSeq = messages.maxOf { it.seq ?: 0L }
        if (maxSeq > 0) {
            dialogsRepository.advanceLastSyncedSeq(dialogId, maxSeq)
            dialogsRepository.markRead(dialogId, maxSeq)
        }
    }

    /** Подгрузка истории назад от самого раннего загруженного `seq`. */
    suspend fun syncOlderMessages(dialogId: String): Boolean {
        val beforeSeq = messagesRepository.minSeqInDialog(dialogId) ?: return false
        val result = syncApi.getMessagesBefore(dialogId = dialogId, beforeSeq = beforeSeq)
        if (result !is AppResult.Success) return false
        val messages = result.value.items.mapNotNull { it.toDomainOrNull() }
        if (messages.isEmpty()) return false
        messagesRepository.upsertFromServer(messages)
        return true
    }

    /** Догрузка новых сообщений открытого диалога по курсору `afterSeq`. */
    suspend fun syncMessagesOnce(dialogId: String) {
        var afterSeq = dialogsRepository.lastSyncedSeq(dialogId)
        while (true) {
            val result = syncApi.getMessages(dialogId = dialogId, afterSeq = afterSeq)
            if (result !is AppResult.Success) return
            val page = result.value
            val messages = page.items.mapNotNull { it.toDomainOrNull() }
            if (messages.isEmpty()) return

            messagesRepository.upsertFromServer(messages)
            val newCursor = page.nextAfterSeq ?: messages.maxOf { it.seq ?: 0L }
            dialogsRepository.advanceLastSyncedSeq(dialogId, newCursor)
            dialogsRepository.markRead(dialogId, newCursor)
            afterSeq = newCursor

            if (page.items.size < SyncApi.MESSAGES_PAGE_LIMIT) return
        }
    }

    private fun launchQueueLoop() {
        scope.launch {
            combine(sessionManager.state, isForeground) { session, foreground ->
                session is SessionState.Authorized && foreground
            }
                .distinctUntilChanged()
                .collectLatest { active ->
                    if (!active) return@collectLatest
                    while (isActive) {
                        stores.queue.refresh(DialogListQuery.queue())
                        delay(QUEUE_POLL_MS)
                    }
                }
        }
    }

    private fun launchAssignedLoop() {
        scope.launch {
            combine(sessionManager.state, isForeground) { session, foreground ->
                session is SessionState.Authorized && foreground
            }
                .distinctUntilChanged()
                .collectLatest { active ->
                    if (!active) return@collectLatest
                    while (isActive) {
                        stores.mine.refresh(DialogListQuery.active())
                        delay(ASSIGNED_POLL_MS)
                    }
                }
        }
    }

    private fun launchMessagesLoop() {
        scope.launch {
            combine(
                sessionManager.state,
                isForeground,
                activeDialogId,
            ) { session, foreground, dialogId ->
                dialogId.takeIf { session is SessionState.Authorized && foreground }
            }
                .distinctUntilChanged()
                .collectLatest { dialogId ->
                    if (dialogId == null) return@collectLatest
                    while (isActive) {
                        syncMessagesOnce(dialogId)
                        delay(MESSAGES_POLL_MS)
                    }
                }
        }
    }

    companion object {
        const val QUEUE_POLL_MS = 5_000L
        const val ASSIGNED_POLL_MS = 10_000L
        const val MESSAGES_POLL_MS = 3_500L
    }
}
