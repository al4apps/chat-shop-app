package com.al4apps.chatshop.features.operator.domain

/**
 * Базовые права операторского UI. Роль приходит с сервера, права вычисляются
 * на клиенте одним маппингом [RolePermissions]; экраны проверяют права, не роль.
 */
enum class Permission {
    QUEUE_VIEW,
    DIALOG_TAKE,
    DIALOG_CONVERSE,
    DIALOG_ORDERS,
    DIALOG_CLOSE,
    DIALOG_HISTORY,
    CLIENT_VIEW,
    ADMIN_OPERATORS,
    ADMIN_USERS,
    ADMIN_MAINTENANCE,
}
