package com.al4apps.chatshop.core.settings

import eu.anifantakis.lib.ksafe.KSafe
import eu.anifantakis.lib.ksafe.KSafeWriteMode

/** Настройки поверх отдельного KSafe-инстанса `prefs` (без шифрования — Plain). */
class KSafeAppPreferences(
    private val prefs: KSafe,
) : AppPreferences {

    override fun isOnboardingShown(): Boolean = prefs.getDirect(KEY_ONBOARDING_SHOWN, false)

    override suspend fun setOnboardingShown() {
        prefs.put(KEY_ONBOARDING_SHOWN, true, mode = KSafeWriteMode.Plain)
    }

    override fun lastUserId(): String? = prefs.getDirect(KEY_LAST_USER_ID, null)

    override suspend fun setLastUserId(userId: String?) {
        if (userId == null) {
            prefs.delete(KEY_LAST_USER_ID)
        } else {
            prefs.put(KEY_LAST_USER_ID, userId, mode = KSafeWriteMode.Plain)
        }
    }

    private companion object {
        const val KEY_ONBOARDING_SHOWN = "onboarding_shown"
        const val KEY_LAST_USER_ID = "last_user_id"
    }
}
