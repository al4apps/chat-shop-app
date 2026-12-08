package com.al4apps.chatshop.core.db

import com.al4apps.chatshop.core.coroutines.AppDispatchers
import com.al4apps.chatshop.core.session.UserDataCleaner
import com.al4apps.chatshop.db.ChatShopDatabase
import kotlinx.coroutines.withContext

/** Локальная БД как источник данных переписки: очистка при смене пользователя. */
class LocalChatDataCleaner(
    private val db: ChatShopDatabase,
) : UserDataCleaner {

    override suspend fun clearChatData() = withContext(AppDispatchers.io) {
        db.transaction {
            db.messagesQueries.deleteAll()
            db.filesQueries.deleteAll()
            db.dialogsQueries.deleteAll()
        }
    }
}
