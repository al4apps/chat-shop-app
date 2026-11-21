package com.al4apps.chatshop.features.operator.dialog.model

/** Действие с заказом, доступное оператору в текущем состоянии. */
enum class OperatorOrderAction {
    CREATE,
    EDIT,
    PAID,
    PROCESSING,
    COMPLETE,
    CANCEL,
}
