package com.al4apps.chatshop.core.session

import com.al4apps.chatshop.core.settings.AppPreferences

/**
 * Изолирует локальные данные клиента по id пользователя.
 *
 * При входе под тем же id данные остаются; при другом id чаты очищаются до показа Home.
 * Первый вход без сохранённого id просто запоминает его.
 */
class AccountDataIsolator(
    private val preferences: AppPreferences,
    private val cleaner: UserDataCleaner,
) {

    /** Вызывается после успешного `/me`; очищает данные только при смене пользователя. */
    suspend fun onProfile(userId: String) {
        if (userId.isBlank()) return
        val previous = preferences.lastUserId()
        if (previous != null && previous != userId) {
            cleaner.clearChatData()
        }
        preferences.setLastUserId(userId)
    }
}
