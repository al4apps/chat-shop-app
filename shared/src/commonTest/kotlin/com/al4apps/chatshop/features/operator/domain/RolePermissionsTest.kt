package com.al4apps.chatshop.features.operator.domain

import com.al4apps.chatshop.core.session.UserRole
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class RolePermissionsTest {

    @Test
    fun clientHasOnlyClientDialogPermissions() {
        val permissions = RolePermissions.of(UserRole.CLIENT)

        assertTrue(Permission.DIALOG_CONVERSE in permissions)
        assertTrue(Permission.DIALOG_ORDERS in permissions)
        assertTrue(Permission.DIALOG_HISTORY in permissions)
        assertFalse(Permission.QUEUE_VIEW in permissions)
        assertFalse(Permission.ADMIN_OPERATORS in permissions)
    }

    @Test
    fun operatorHasQueueAndDialogPermissions() {
        val permissions = RolePermissions.of(UserRole.OPERATOR)

        assertTrue(Permission.QUEUE_VIEW in permissions)
        assertTrue(Permission.DIALOG_TAKE in permissions)
        assertTrue(Permission.DIALOG_CONVERSE in permissions)
        assertTrue(Permission.DIALOG_ORDERS in permissions)
        assertTrue(Permission.DIALOG_CLOSE in permissions)
        assertTrue(Permission.CLIENT_VIEW in permissions)
        assertFalse(Permission.ADMIN_OPERATORS in permissions)
    }

    @Test
    fun adminIncludesOperatorAndAdminPermissions() {
        val permissions = RolePermissions.of(UserRole.ADMIN)

        assertTrue(Permission.QUEUE_VIEW in permissions)
        assertTrue(Permission.DIALOG_TAKE in permissions)
        assertTrue(Permission.ADMIN_OPERATORS in permissions)
        assertTrue(Permission.ADMIN_USERS in permissions)
        assertTrue(Permission.ADMIN_MAINTENANCE in permissions)
    }

    @Test
    fun rolesAreMerged() {
        val permissions = RolePermissions.of(listOf(UserRole.OPERATOR, UserRole.ADMIN))

        assertEquals(RolePermissions.of(UserRole.ADMIN), permissions)
    }
}
