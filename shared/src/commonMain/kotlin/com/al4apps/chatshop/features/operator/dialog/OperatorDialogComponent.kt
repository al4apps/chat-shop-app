package com.al4apps.chatshop.features.operator.dialog

import com.al4apps.chatshop.features.chats.dialog.DialogComponent
import com.al4apps.chatshop.features.operator.dialog.model.OperatorDialogState
import com.al4apps.chatshop.features.operator.dialog.model.OperatorOrderAction
import kotlinx.coroutines.flow.StateFlow

/** Операторский экран диалога: лента/медиа + команды заказа, блокировка и закрытие. */
interface OperatorDialogComponent {

    val dialogId: String

    /** Переиспользуемая лента, ввод, медиа и outbox клиентского компонента. */
    val feed: DialogComponent

    val state: StateFlow<OperatorDialogState>

    fun onBack()

    fun onOrderAction(action: OperatorOrderAction)

    fun onOrderDescriptionChange(value: String)

    fun onOrderAmountChange(value: String)

    fun onOrderConfirm()

    fun onOrderDismiss()

    fun onBlockClick()

    fun onBlockReasonChange(value: String)

    fun onBlockConfirm()

    fun onBlockDismiss()

    fun onUnblockClick()

    fun onRelease()

    fun onCloseDialog()

    fun onLoadOlder()

    fun onRetry()

    fun onConfirmAction()

    fun onDismissConfirmation()
}
