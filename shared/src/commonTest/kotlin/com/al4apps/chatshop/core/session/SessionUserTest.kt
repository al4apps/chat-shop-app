package com.al4apps.chatshop.core.session

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class SessionUserTest {

    @Test
    fun usesDisplayNameWhenPresent() {
        val user = SessionUser(
            userId = "1",
            phone = "+992900000000",
            displayName = "Али",
            role = UserRole.OPERATOR,
        )

        assertEquals("Али", user.displayLabel)
    }

    @Test
    fun fallsBackToPhone() {
        val user = SessionUser(
            userId = "1",
            phone = "+992900000000",
            displayName = "",
            role = UserRole.OPERATOR,
        )

        assertEquals("+992900000000", user.displayLabel)
    }

    @Test
    fun profileIsUpdatedInSession() {
        val manager = SessionManager(InMemoryTokenStorage())
        val operator = SessionUser("1", "+992900000000", "Али", UserRole.OPERATOR)

        manager.onAuthorized(operator)
        assertEquals(operator, manager.currentUser)
        assertEquals(SessionState.Authorized, manager.state.value)

        manager.onProfileUpdated(operator.copy(displayName = "Алишер"))
        assertEquals("Алишер", manager.currentUser?.displayName)

        manager.onLoggedOut()
        assertNull(manager.currentUser)
        assertEquals(SessionState.Unauthorized, manager.state.value)
    }
}
