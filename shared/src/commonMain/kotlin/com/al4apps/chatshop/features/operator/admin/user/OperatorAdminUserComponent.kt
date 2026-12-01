package com.al4apps.chatshop.features.operator.admin.user

import com.al4apps.chatshop.features.operator.admin.model.AdminUserUiState
import kotlinx.coroutines.flow.StateFlow

/** Карточка пользователя в админ-панели. */
interface OperatorAdminUserComponent {

    val uiState: StateFlow<AdminUserUiState>

    fun onBack()

    fun onBlockClick()

    fun onBlockReasonChange(value: String)

    fun onBlockConfirm()

    fun onUnblockClick()

    fun onUnblockConfirm()

    fun onDismissBlock()

    fun onDismissUnblock()

    fun onRetry()

    /** Открыть подтверждение назначения оператором. */
    fun onPromoteClick()

    /** Подтвердить назначение оператором. */
    fun onPromoteConfirm()

    fun onPromoteDismiss()
}
