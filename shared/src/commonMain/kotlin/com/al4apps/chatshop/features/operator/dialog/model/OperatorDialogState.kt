package com.al4apps.chatshop.features.operator.dialog.model

import androidx.compose.runtime.Immutable
import com.al4apps.chatshop.core.ui.UiText

/** Состояние экрана операторского диалога. */
@Immutable
data class OperatorDialogState(
    val clientId: String?,
    val clientName: String?,
    val clientPhone: String,
    val clientBlocked: Boolean,
    val clientBlockReason: String?,
    val order: OperatorOrderUi?,
    val waitingMinutes: Int?,
    val isClosed: Boolean,
    val hasOlder: Boolean,
    val isWorking: Boolean,
    val error: UiText?,
    val overlay: OperatorDialogOverlay?,
    val blockReason: String,
    val orderDescription: String,
    val orderAmountInput: String,
    val isEditOffer: Boolean,
)
