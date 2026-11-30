package com.al4apps.chatshop.features.profile

import com.al4apps.chatshop.features.profile.model.ProfileUiState
import kotlinx.coroutines.flow.StateFlow

/** Профиль клиента: имя, телефон, выход и секции, зависящие от сервера. */
interface ProfileComponent {

    val uiState: StateFlow<ProfileUiState>

    fun onBack()

    fun onNameClick()

    fun onNameDraftChange(value: String)

    fun onNameSave()

    fun onOverlayDismiss()

    fun onLogoutClick()

    fun onLogoutConfirm()

    fun onDeleteClick()

    fun onDeleteConfirm()
}
