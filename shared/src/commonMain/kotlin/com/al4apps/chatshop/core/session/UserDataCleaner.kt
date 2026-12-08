package com.al4apps.chatshop.core.session

/** Очистка локальных данных переписки при смене аккаунта. */
interface UserDataCleaner {

    /** Удаляет диалоги, сообщения и файлы текущего пользователя из локальной БД. */
    suspend fun clearChatData()
}
