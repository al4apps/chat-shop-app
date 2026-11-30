package com.al4apps.chatshop.features.operator.clientinfo.model

import androidx.compose.runtime.Immutable
import com.al4apps.chatshop.core.ui.UiText

/** Данные карточки клиента, открытой из операторского диалога. */
@Immutable
data class ClientInfoUiState(
    val name: String?,
    val phone: String,
    val role: String?,
    val isBlocked: Boolean,
    val blockReason: String?,
    val dialogsCount: Long?,
    val registeredAt: String?,
    val isLoading: Boolean,
    val error: UiText?,
)
