package com.al4apps.chatshop.features.operator.home

import com.al4apps.chatshop.di.AppGraph
import com.al4apps.chatshop.di.PlatformDeps
import com.al4apps.chatshop.features.operator.data.OperatorDialogsStores
import com.al4apps.chatshop.features.operator.data.OperatorListKind
import com.al4apps.chatshop.features.operator.dialog.OperatorDialogDeps
import com.al4apps.chatshop.services.files.FileDownloadService
import com.al4apps.chatshop.services.outbox.FileStoreOutboxAdapter
import com.al4apps.chatshop.services.outbox.OutboxService
import com.al4apps.chatshop.services.sync.OperatorSyncService
import com.al4apps.chatshop.services.sync.SyncService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel

/**
 * Сессионный граф операторского приложения: живёт, пока открыт Home.
 *
 * Содержит операторские сторы и синхронизацию списков, а также общие сервисы
 * отправки и загрузки файлов. Закрытие Home отменяет их scope.
 */
class OperatorHomeGraph(
    private val app: AppGraph,
    platform: PlatformDeps,
) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    val dialogsStores = OperatorDialogsStores(
        api = app.operatorApi,
        scope = scope,
    )

    val operatorSyncService = OperatorSyncService(
        stores = dialogsStores,
        syncApi = app.syncApi,
        messagesRepository = app.messagesRepository,
        dialogsRepository = app.dialogsRepository,
        sessionManager = app.sessionManager,
        appForeground = app.appForeground,
        scope = scope,
    )

    val syncService = SyncService(
        syncApi = app.syncApi,
        dialogsRepository = app.dialogsRepository,
        messagesRepository = app.messagesRepository,
        sessionManager = app.sessionManager,
        appForeground = app.appForeground,
        scope = scope,
    )

    val outboxService = OutboxService(
        chatsApi = app.chatsApi,
        messagesRepository = app.messagesRepository,
        filesRepository = app.filesRepository,
        fileStore = FileStoreOutboxAdapter(fileStore = platform.fileStore),
        sessionManager = app.sessionManager,
        scope = scope,
    )

    val fileDownloadService = FileDownloadService(
        plainClient = app.plainHttpClient,
        filesRepository = app.filesRepository,
        fileStore = platform.fileStore,
        sessionManager = app.sessionManager,
        scope = scope,
    )

    val dialogDeps: OperatorDialogDeps by lazy {
        OperatorDialogDeps(
            chatsInteractor = app.chatsInteractor,
            messagesInteractor = app.messagesInteractor,
            chatsApi = app.chatsApi,
            operatorApi = app.operatorApi,
            dialogsRepository = app.dialogsRepository,
            operatorSyncService = operatorSyncService,
            syncService = syncService,
            imagePicker = platform.imagePicker,
            audioRecorder = platform.audioRecorder,
            audioPlayer = platform.audioPlayer,
        )
    }

    /** Какой список сейчас виден оператору; влияет на частоту поллинга. */
    fun setActiveList(kind: OperatorListKind?) {
        operatorSyncService.setActiveList(kind)
    }

    private var isClosed = false

    fun close() {
        if (isClosed) return
        isClosed = true
        scope.cancel()
    }
}
