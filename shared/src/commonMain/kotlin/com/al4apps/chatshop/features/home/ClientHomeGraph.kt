package com.al4apps.chatshop.features.home

import com.al4apps.chatshop.di.AppGraph
import com.al4apps.chatshop.di.PlatformDeps
import com.al4apps.chatshop.services.files.FileDownloadService
import com.al4apps.chatshop.services.outbox.FileStoreOutboxAdapter
import com.al4apps.chatshop.services.outbox.OutboxService
import com.al4apps.chatshop.services.sync.SyncService
import com.al4apps.chatshop.services.testmode.TestAutoReplyService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel

/**
 * Сессионный граф клиентского приложения: живёт, пока открыт Home.
 *
 * Сервисы создаются в конструкторе (стартуют вместе с Home) и останавливаются
 * при [close] — Home вызывает его в `doOnDestroy`.
 */
class ClientHomeGraph(
    app: AppGraph,
    platform: PlatformDeps,
) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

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

    private val testAutoReplyService: TestAutoReplyService? = app.testStore?.let { store ->
        TestAutoReplyService(store = store, scope = scope)
    }

    private var isClosed = false

    fun close() {
        if (isClosed) return
        isClosed = true
        scope.cancel()
    }
}
