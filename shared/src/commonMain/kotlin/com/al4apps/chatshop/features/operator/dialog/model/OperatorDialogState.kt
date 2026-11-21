package com.al4apps.chatshop.features.operator.dialog.model

import androidx.compose.runtime.Immutable
import com.al4apps.chatshop.core.ui.UiText

@Immutable
data class OperatorDialogState(
    val clientLabel: String?,
    val clientBlocked: Boolean,
    val clientBlockReason: String?,
    val orderNo: Int,
    val orderStatus: UiText?,
    val orderAmount: String?,
    val currentDescription: String?,
    val currentAmount: String?,
    val actions: List<OperatorOrderAction>,
    val isClosed: Boolean,
    val isWorking: Boolean,
    val error: UiText?,
    val isBlockDialogVisible: Boolean,
    val blockReason: String,
    val isOrderDialogVisible: Boolean,
    val orderDescription: String,
    val orderAmountInput: String,
    val isEditOffer: Boolean,
    val confirmation: OperatorDialogConfirmation?,
)

enum class OperatorDialogConfirmation {
    RELEASE,
    CLOSE,
}
