package com.al4apps.chatshop.features.operator.domain

import com.al4apps.chatshop.core.network.AppError

/** Как операторское приложение должно реагировать на ошибку сервера. */
sealed interface OperatorErrorKind {

    data object AlreadyAssigned : OperatorErrorKind

    data object LimitReached : OperatorErrorKind

    data object DialogClosed : OperatorErrorKind

    data object InvalidCommandState : OperatorErrorKind

    data class PermissionDenied(val permission: Permission?) : OperatorErrorKind

    data object NotFound : OperatorErrorKind

    data object QueryTooShort : OperatorErrorKind

    data object ReasonRequired : OperatorErrorKind

    data object RateLimited : OperatorErrorKind

    data object OwnDialog : OperatorErrorKind

    data object Network : OperatorErrorKind

    data object Unknown : OperatorErrorKind
}

/** Маппинг машинного `code`/`action` в реакцию UI. */
object OperatorError {

    fun classify(error: AppError): OperatorErrorKind = when (error) {
        AppError.Network -> OperatorErrorKind.Network
        AppError.Unauthorized, AppError.Unknown -> OperatorErrorKind.Unknown
        is AppError.Api -> classifyApi(error)
    }

    private fun classifyApi(error: AppError.Api): OperatorErrorKind = when (error.code) {
        "dialog_already_assigned" -> OperatorErrorKind.AlreadyAssigned
        "limit_reached" -> OperatorErrorKind.LimitReached
        "dialog_closed" -> OperatorErrorKind.DialogClosed
        "invalid_command_state" -> OperatorErrorKind.InvalidCommandState
        "not_found" -> OperatorErrorKind.NotFound
        "query_too_short" -> OperatorErrorKind.QueryTooShort
        "reason_required", "reason_too_long" -> OperatorErrorKind.ReasonRequired
        "rate_limited" -> OperatorErrorKind.RateLimited
        "cannot_assign_own_dialog" -> OperatorErrorKind.OwnDialog
        "permission_denied" -> OperatorErrorKind.PermissionDenied(actionToPermission(error.action))
        else -> when (error.status) {
            403 -> OperatorErrorKind.PermissionDenied(actionToPermission(error.action))
            404 -> OperatorErrorKind.NotFound
            429 -> OperatorErrorKind.RateLimited
            else -> OperatorErrorKind.Unknown
        }
    }

    fun actionToPermission(action: String?): Permission? = when (action) {
        "dialog.queue" -> Permission.QUEUE_VIEW
        "dialog.assigned", "dialog.assign", "dialog.release" -> Permission.DIALOG_TAKE
        "dialog.read", "dialog.converse" -> Permission.DIALOG_CONVERSE
        "dialog.command" -> Permission.DIALOG_ORDERS
        "dialog.block_client" -> Permission.CLIENT_VIEW
        "admin.access", "admin.users" -> Permission.ADMIN_USERS
        "admin.maintenance" -> Permission.ADMIN_MAINTENANCE
        else -> null
    }

    /** После 403 профиль мог измениться — UI должен перечитать `/me`. */
    fun requiresProfileRefresh(error: AppError): Boolean = when (error) {
        AppError.Unauthorized -> true
        is AppError.Api -> error.status == 403
        else -> false
    }
}
