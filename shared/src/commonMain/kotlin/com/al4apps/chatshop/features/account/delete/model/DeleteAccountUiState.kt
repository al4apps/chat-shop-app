package com.al4apps.chatshop.features.account.delete.model

import androidx.compose.runtime.Immutable
import com.al4apps.chatshop.core.design.model.ButtonUiState
import com.al4apps.chatshop.core.ui.UiText

/** Данные экрана удаления аккаунта. */
@Immutable
data class DeleteAccountUiState(
    val subtitle: UiText,
    val codeDigits: String,
    val isLoading: Boolean,
    val error: UiText?,
    val resendButton: ButtonUiState,
    val deleteButton: ButtonUiState,
)
