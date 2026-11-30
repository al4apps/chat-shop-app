package com.al4apps.chatshop.features.operator.profile

import com.al4apps.chatshop.features.operator.profile.model.ProfileUiState
import kotlinx.coroutines.flow.StateFlow

/** Профиль: данные сотрудника, конец смены, вход в админку, обновление и выход. */
interface OperatorProfileComponent {

    val uiState: StateFlow<ProfileUiState>

    fun onEndShift()

    fun onEndShiftConfirm()

    fun onEndShiftDismiss()

    fun onAdminClick()

    fun onCheckUpdate()

    fun onLogout()
}
