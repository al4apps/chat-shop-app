package com.al4apps.chatshop.core.session

import com.al4apps.chatshop.core.settings.AppPreferences
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals

class AccountDataIsolatorTest {

    @Test
    fun sameUserKeepsLocalData() = runBlocking {
        val prefs = FakePreferences(userId = "user-1")
        val cleaner = CountingCleaner()
        val isolator = AccountDataIsolator(prefs, cleaner)

        isolator.onProfile("user-1")

        assertEquals(0, cleaner.calls)
        assertEquals("user-1", prefs.lastUserId())
    }

    @Test
    fun anotherUserClearsLocalData() = runBlocking {
        val prefs = FakePreferences(userId = "user-1")
        val cleaner = CountingCleaner()
        val isolator = AccountDataIsolator(prefs, cleaner)

        isolator.onProfile("user-2")

        assertEquals(1, cleaner.calls)
        assertEquals("user-2", prefs.lastUserId())
    }

    @Test
    fun firstLoginOnlyRemembersUser() = runBlocking {
        val prefs = FakePreferences(userId = null)
        val cleaner = CountingCleaner()
        val isolator = AccountDataIsolator(prefs, cleaner)

        isolator.onProfile("user-1")

        assertEquals(0, cleaner.calls)
        assertEquals("user-1", prefs.lastUserId())
    }

    @Test
    fun blankUserIdIsIgnored() = runBlocking {
        val prefs = FakePreferences(userId = "user-1")
        val cleaner = CountingCleaner()
        val isolator = AccountDataIsolator(prefs, cleaner)

        isolator.onProfile("")

        assertEquals(0, cleaner.calls)
        assertEquals("user-1", prefs.lastUserId())
    }

    private class CountingCleaner : UserDataCleaner {
        var calls = 0

        override suspend fun clearChatData() {
            calls++
        }
    }

    private class FakePreferences(
        private var userId: String?,
    ) : AppPreferences {

        override fun isOnboardingShown(): Boolean = true

        override suspend fun setOnboardingShown() = Unit

        override fun lastUserId(): String? = userId

        override suspend fun setLastUserId(userId: String?) {
            this.userId = userId
        }
    }
}
