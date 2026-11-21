package com.al4apps.chatshop.features.operator.root

import com.al4apps.chatshop.core.session.SessionUser
import com.al4apps.chatshop.core.session.UserRole
import kotlin.test.Test
import kotlin.test.assertEquals

class OperatorDestinationTest {

    @Test
    fun noProfileMeansLoading() {
        assertEquals(OperatorDestination.LOADING, destinationFor(null))
    }

    @Test
    fun clientIsDenied() {
        val user = SessionUser("1", "+992900000000", null, UserRole.CLIENT)

        assertEquals(OperatorDestination.DENIED, destinationFor(user))
    }

    @Test
    fun operatorGoesHome() {
        val user = SessionUser("1", "+992900000000", null, UserRole.OPERATOR)

        assertEquals(OperatorDestination.HOME, destinationFor(user))
    }

    @Test
    fun adminGoesHome() {
        val user = SessionUser("1", "+992900000000", "Али", UserRole.ADMIN)

        assertEquals(OperatorDestination.HOME, destinationFor(user))
    }
}
