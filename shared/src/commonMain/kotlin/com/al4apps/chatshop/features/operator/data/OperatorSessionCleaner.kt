package com.al4apps.chatshop.features.operator.data

import com.al4apps.chatshop.core.coroutines.AppDispatchers
import com.al4apps.chatshop.db.ChatShopDatabase
import kotlinx.coroutines.withContext

/** Очистка локальных данных при выходе оператора (общее устройство). */
class OperatorSessionCleaner(
    private val db: ChatShopDatabase,
) {
    suspend fun clear() = withContext(AppDispatchers.io) {
        db.transaction {
            db.messagesQueries.deleteAll()
            db.dialogsQueries.deleteAll()
            db.filesQueries.deleteAll()
        }
    }
}
