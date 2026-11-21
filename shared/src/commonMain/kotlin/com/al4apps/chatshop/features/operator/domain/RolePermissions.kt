package com.al4apps.chatshop.features.operator.domain

import com.al4apps.chatshop.core.session.UserRole

/** Единственная точка маппинга «роль → права» для операторского приложения. */
object RolePermissions {

    fun of(role: UserRole): Set<Permission> = when (role) {
        UserRole.CLIENT -> setOf(
            Permission.DIALOG_CONVERSE,
            Permission.DIALOG_ORDERS,
            Permission.DIALOG_HISTORY,
        )

        UserRole.OPERATOR -> setOf(
            Permission.QUEUE_VIEW,
            Permission.DIALOG_TAKE,
            Permission.DIALOG_CONVERSE,
            Permission.DIALOG_ORDERS,
            Permission.DIALOG_CLOSE,
            Permission.DIALOG_HISTORY,
            Permission.CLIENT_VIEW,
        )

        UserRole.ADMIN -> setOf(
            Permission.QUEUE_VIEW,
            Permission.DIALOG_TAKE,
            Permission.DIALOG_CONVERSE,
            Permission.DIALOG_ORDERS,
            Permission.DIALOG_CLOSE,
            Permission.DIALOG_HISTORY,
            Permission.CLIENT_VIEW,
            Permission.ADMIN_OPERATORS,
            Permission.ADMIN_USERS,
            Permission.ADMIN_MAINTENANCE,
        )
    }

    fun of(roles: List<UserRole>): Set<Permission> = roles.flatMap(::of).toSet()
}
