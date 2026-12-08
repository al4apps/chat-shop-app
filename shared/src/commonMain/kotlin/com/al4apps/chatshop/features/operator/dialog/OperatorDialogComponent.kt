package com.al4apps.chatshop.features.operator.dialog

import com.al4apps.chatshop.features.chats.dialog.DialogComponent
import com.al4apps.chatshop.features.operator.dialog.model.OperatorDialogState
import com.al4apps.chatshop.features.operator.dialog.model.OperatorOrderAction
import kotlinx.coroutines.flow.StateFlow

/** Операторский экран диалога: лента/медиа, заказ, меню действий и блокировка. */
interface OperatorDialogComponent {

    val dialogId: String

    /** Переиспользуемая лента, ввод, медиа и outbox клиентского компонента. */
    val feed: DialogComponent

    val state: StateFlow<OperatorDialogState>

    fun onBack()

    /** Тап по заголовку: карточка клиента. */
    fun onClientClick()

    /** Открыть единое меню действий. */
    fun onActionsClick()

    fun onOverlayDismiss()

    fun onOrderAction(action: OperatorOrderAction)

    /** Показать или скрыть облачко заказа. */
    fun onOrderVisibilityClick()

    fun onOrderDescriptionChange(value: String)

    fun onOrderAmountChange(value: String)

    fun onOrderConfirm()

    fun onBlockClick()

    fun onBlockReasonChange(value: String)

    fun onBlockConfirm()

    fun onUnblockClick()

    fun onRelease()

    /** Возобновить закрытый диалог. */
    fun onReopenClick()

    fun onCloseDialog()

    fun onConfirmAction()

    fun onLoadOlder()

    fun onRetry()
}
