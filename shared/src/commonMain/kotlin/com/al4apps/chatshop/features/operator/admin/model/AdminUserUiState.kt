package com.al4apps.chatshop.features.operator.admin.model

import androidx.compose.runtime.Immutable
import com.al4apps.chatshop.core.ui.UiText

/** Данные экрана карточки пользователя. */
@Immutable
data class AdminUserUiState(
    val user: UserCardUi? = null,
    val isLoading: Boolean = false,
    val error: UiText? = null,
    val isBlockSheetVisible: Boolean = false,
    val blockReason: String = "",
    val isUnblockConfirmVisible: Boolean = false,
    val isPromoteConfirmVisible: Boolean = false,
    val message: UiText? = null,
)
