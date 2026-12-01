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
    ORDER_PAID,
    ORDER_PROCESSING,
    ORDER_COMPLETE,
    ORDER_CANCEL,
}

/** Тип серверной команды для подтверждаемого действия заказа; null — действие диалога. */
val OperatorConfirmKind.orderCommandType: String?
    get() = when (this) {
        OperatorConfirmKind.ORDER_PAID -> "ORDER_PAID"
        OperatorConfirmKind.ORDER_PROCESSING -> "ORDER_PROCESSING"
        OperatorConfirmKind.ORDER_COMPLETE -> "ORDER_COMPLETED"
        OperatorConfirmKind.ORDER_CANCEL -> "ORDER_CANCELLED"
        OperatorConfirmKind.RELEASE,
        OperatorConfirmKind.CLOSE,
        OperatorConfirmKind.BLOCK,
        -> null
    }
