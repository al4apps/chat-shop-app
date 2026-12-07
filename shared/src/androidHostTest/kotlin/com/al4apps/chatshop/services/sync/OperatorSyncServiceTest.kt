package com.al4apps.chatshop.services.sync

import com.al4apps.chatshop.core.network.AppResult
import com.al4apps.chatshop.core.session.InMemoryTokenStorage
import com.al4apps.chatshop.core.session.SessionManager
import com.al4apps.chatshop.features.chats.data.dto.DialogDto
import com.al4apps.chatshop.features.chats.data.dto.DialogsPageDto
import com.al4apps.chatshop.features.chats.data.dto.MessageDto
import com.al4apps.chatshop.features.chats.data.dto.MessagesPageDto
import com.al4apps.chatshop.features.chats.domain.DialogsRepository
import com.al4apps.chatshop.features.chats.domain.MessagesRepository
import com.al4apps.chatshop.features.chats.domain.model.Dialog
import com.al4apps.chatshop.features.chats.domain.model.Message
import com.al4apps.chatshop.features.chats.domain.model.SenderRole
import com.al4apps.chatshop.features.operator.data.DialogListQuery
import com.al4apps.chatshop.features.operator.data.OperatorApi
import com.al4apps.chatshop.features.operator.data.DialogScope
import com.al4apps.chatshop.features.operator.data.OperatorDialogsStores
import com.al4apps.chatshop.features.operator.data.OperatorListKind
import com.al4apps.chatshop.features.operator.data.dto.ReleaseAllResponse
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class OperatorSyncServiceTest {

    @Test
    fun messageSyncAdvancesCursorAndUpserts() = runBlocking {
        val messages = RecordingMessagesRepository()
        val dialogs = RecordingDialogsRepository()
        val service = OperatorSyncService(
            stores = OperatorDialogsStores(EmptyOperatorApi(), CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)),
            syncApi = FakeSyncApi(),
            messagesRepository = messages,
            dialogsRepository = dialogs,
            sessionManager = SessionManager(InMemoryTokenStorage()),
            appForeground = MutableStateFlow(true),
            scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined),
        )

        service.syncMessagesOnce("d1")

        assertEquals(1, messages.upserted.size)
        assertEquals("d1" to 5L, dialogs.advanced)
    }

    @Test
    fun initialTailLoadsLastMessagesAndSetsCursor() = runBlocking {
        val messages = RecordingMessagesRepository()
        val dialogs = RecordingDialogsRepository()
        val service = OperatorSyncService(
            stores = OperatorDialogsStores(EmptyOperatorApi(), CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)),
            syncApi = FakeSyncApi(),
            messagesRepository = messages,
            dialogsRepository = dialogs,
            sessionManager = SessionManager(InMemoryTokenStorage()),
            appForeground = MutableStateFlow(true),
            scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined),
        )

        service.syncInitialMessages("d1")

        assertEquals(1, messages.upserted.size)
        assertEquals("d1" to 5L, dialogs.advanced)
    }

    @Test
    fun activeListChangesPollingRate() = runBlocking {
        val api = CountingOperatorApi()
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
        val session = SessionManager(InMemoryTokenStorage()).apply { onAuthorized() }
        val stores = OperatorDialogsStores(api, scope)
        val service = OperatorSyncService(
            stores = stores,
            syncApi = FakeSyncApi(),
            messagesRepository = RecordingMessagesRepository(),
            dialogsRepository = RecordingDialogsRepository(),
            sessionManager = session,
            appForeground = MutableStateFlow(true),
            scope = scope,
            activePollMs = 40L,
            inactivePollMs = 160L,
        )

        service.setActiveList(OperatorListKind.QUEUE)
        delay(400)
        val queueCalls = api.calls(DialogScope.QUEUE)
        val mineCalls = api.calls(DialogScope.ASSIGNED)
        assertTrue(queueCalls >= 5, "queue=$queueCalls")
        assertTrue(mineCalls <= 4, "mine=$mineCalls")

        service.setActiveList(OperatorListKind.MINE)
        delay(400)
        assertTrue(
            api.calls(DialogScope.ASSIGNED) - mineCalls >= 5,
            "mine after switch=${api.calls(DialogScope.ASSIGNED)}",
        )
        scope.cancel()
    }

    @Test
    fun hiddenListIsPolledLessOften() {
        val service = OperatorSyncService(
            stores = OperatorDialogsStores(
                EmptyOperatorApi(),
                CoroutineScope(SupervisorJob() + Dispatchers.Unconfined),
            ),
            syncApi = FakeSyncApi(),
            messagesRepository = RecordingMessagesRepository(),
            dialogsRepository = RecordingDialogsRepository(),
            sessionManager = SessionManager(InMemoryTokenStorage()),
            appForeground = MutableStateFlow(false),
            scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined),
        )

        service.setActiveList(OperatorListKind.QUEUE)
        assertEquals(5_000L, service.pollDelay(OperatorListKind.QUEUE))
        assertEquals(10_000L, service.pollDelay(OperatorListKind.MINE))

        service.setActiveList(null)
        assertEquals(10_000L, service.pollDelay(OperatorListKind.QUEUE))
    }

    private class CountingOperatorApi : OperatorApi {
        private val counts = mutableMapOf<DialogScope, Int>()

        fun calls(scope: DialogScope): Int = counts[scope] ?: 0

        override suspend fun getDialogs(query: DialogListQuery): AppResult<DialogsPageDto> {
            counts[query.scope] = (counts[query.scope] ?: 0) + 1
            return AppResult.Success(DialogsPageDto())
        }

        override suspend fun getDialog(dialogId: String) =
            AppResult.Failure(com.al4apps.chatshop.core.network.AppError.Unknown)

        override suspend fun assign(dialogId: String) =
            AppResult.Failure(com.al4apps.chatshop.core.network.AppError.Unknown)

        override suspend fun release(dialogId: String) =
            AppResult.Failure(com.al4apps.chatshop.core.network.AppError.Unknown)

        override suspend fun releaseAll() =
            AppResult.Failure(com.al4apps.chatshop.core.network.AppError.Unknown)

        override suspend fun blockClient(dialogId: String, reason: String) =
            AppResult.Failure(com.al4apps.chatshop.core.network.AppError.Unknown)

        override suspend fun unblockClient(dialogId: String) =
            AppResult.Failure(com.al4apps.chatshop.core.network.AppError.Unknown)
    }

    private class FakeSyncApi : SyncApi {
        override suspend fun getDialogs(limit: Int) =
            AppResult.Success(DialogsPageDto())

        override suspend fun getMessages(
            dialogId: String,
            afterSeq: Long,
            limit: Int,
        ) = AppResult.Success(
            MessagesPageDto(
                items = listOf(
                    MessageDto(
                        seq = 5,
                        dialogId = dialogId,
                        senderRole = "CLIENT",
                        type = "TEXT",
                        text = "Привет",
                        createdAt = "2026-11-15T10:00:00Z",
                    ),
                ),
                nextAfterSeq = 5,
            ),
        )

        override suspend fun getMessagesTail(dialogId: String, tail: Int) =
            getMessages(dialogId, 0, tail)

        override suspend fun getMessagesBefore(dialogId: String, beforeSeq: Long, limit: Int) =
            getMessages(dialogId, 0, limit)
    }

    private class RecordingMessagesRepository : MessagesRepository {
        val upserted = mutableListOf<Message>()

        override fun observeMessages(dialogId: String): Flow<List<Message>> = flowOf(emptyList())

        override suspend fun upsertFromServer(messages: List<Message>) {
            upserted += messages
        }

        override suspend fun enqueueText(dialogId: String, clientMessageId: String, text: String, senderRole: SenderRole) = Unit

        override suspend fun enqueueImage(
            dialogId: String,
            clientMessageId: String,
            fileId: String,
            mime: String,
            size: Long,
            localPath: String,
            senderRole: SenderRole,
        ) = Unit

        override suspend fun enqueueVoice(
            dialogId: String,
            clientMessageId: String,
            fileId: String,
            mime: String,
            size: Long,
            durationSec: Int,
            localPath: String,
            senderRole: SenderRole,
        ) = Unit

        override fun observePending(): Flow<List<Message>> = flowOf(emptyList())

        override suspend fun markSending(localId: Long) = Unit

        override suspend fun markFailed(localId: Long) = Unit

        override suspend fun retry(localId: Long) = Unit

        override suspend fun resetStuckSending() = Unit

        override suspend fun minSeqInDialog(dialogId: String): Long? = null

        override suspend fun confirmSent(localId: Long, serverMessage: Message) = Unit
    }

    private class RecordingDialogsRepository : DialogsRepository {
        var advanced: Pair<String, Long>? = null

        override fun observeDialogs(): Flow<List<Dialog>> = flowOf(emptyList())

        override fun observeDialog(id: String): Flow<Dialog?> = flowOf(null)

        override suspend fun hasDialogs(): Boolean = false

        override suspend fun upsertFromServer(dialogs: List<Dialog>) = Unit

        override suspend fun lastSyncedSeq(dialogId: String): Long = 0

        override suspend fun advanceLastSyncedSeq(dialogId: String, seq: Long) {
            advanced = dialogId to seq
        }

        override suspend fun markRead(dialogId: String, seq: Long) = Unit
    }

    private class EmptyOperatorApi : OperatorApi {
        override suspend fun getDialogs(query: DialogListQuery) =
            AppResult.Success(DialogsPageDto())

        override suspend fun getDialog(dialogId: String) =
            AppResult.Failure(com.al4apps.chatshop.core.network.AppError.Unknown)

        override suspend fun assign(dialogId: String) =
            AppResult.Failure(com.al4apps.chatshop.core.network.AppError.Unknown)

        override suspend fun release(dialogId: String) =
            AppResult.Failure(com.al4apps.chatshop.core.network.AppError.Unknown)

        override suspend fun releaseAll() =
            AppResult.Failure(com.al4apps.chatshop.core.network.AppError.Unknown)

        override suspend fun blockClient(dialogId: String, reason: String) =
            AppResult.Failure(com.al4apps.chatshop.core.network.AppError.Unknown)

        override suspend fun unblockClient(dialogId: String) =
            AppResult.Failure(com.al4apps.chatshop.core.network.AppError.Unknown)
    }
}
