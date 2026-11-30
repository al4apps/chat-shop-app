package com.al4apps.chatshop.features.operator.dialog.model

/** Оверлей поверх экрана диалога. Одновременно может быть открыт только один. */
sealed interface OperatorDialogOverlay {

    data object Menu : OperatorDialogOverlay

    data object OrderEditor : OperatorDialogOverlay

    data object BlockReason : OperatorDialogOverlay

    data class Confirm(val kind: OperatorConfirmKind) : OperatorDialogOverlay
}

/** Виды подтверждаемых действий диалога. */
enum class OperatorConfirmKind {
    RELEASE,
    CLOSE,
    BLOCK,
}
