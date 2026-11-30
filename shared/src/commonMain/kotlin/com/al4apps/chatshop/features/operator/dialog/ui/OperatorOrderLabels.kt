package com.al4apps.chatshop.features.operator.dialog.ui

import chatshop.shared.generated.resources.Res
import chatshop.shared.generated.resources.operator_order_cancel
import chatshop.shared.generated.resources.operator_order_complete
import chatshop.shared.generated.resources.operator_order_create
import chatshop.shared.generated.resources.operator_order_edit
import chatshop.shared.generated.resources.operator_order_paid
import chatshop.shared.generated.resources.operator_order_processing
import com.al4apps.chatshop.core.design.icons.AppIcons
import com.al4apps.chatshop.features.operator.dialog.model.OperatorOrderAction
import androidx.compose.ui.graphics.vector.ImageVector
import org.jetbrains.compose.resources.StringResource

/** Подпись действия заказа. */
fun OperatorOrderAction.labelRes(): StringResource = when (this) {
    OperatorOrderAction.CREATE -> Res.string.operator_order_create
    OperatorOrderAction.EDIT -> Res.string.operator_order_edit
    OperatorOrderAction.PAID -> Res.string.operator_order_paid
    OperatorOrderAction.PROCESSING -> Res.string.operator_order_processing
    OperatorOrderAction.COMPLETE -> Res.string.operator_order_complete
    OperatorOrderAction.CANCEL -> Res.string.operator_order_cancel
}

/** Иконка действия заказа. */
fun OperatorOrderAction.icon(): ImageVector = when (this) {
    OperatorOrderAction.CREATE -> AppIcons.Plus
    OperatorOrderAction.EDIT -> AppIcons.Edit
    OperatorOrderAction.PAID -> AppIcons.Payment
    OperatorOrderAction.PROCESSING -> AppIcons.Autorenew
    OperatorOrderAction.COMPLETE -> AppIcons.CheckCircle
    OperatorOrderAction.CANCEL -> AppIcons.Cancel
}
