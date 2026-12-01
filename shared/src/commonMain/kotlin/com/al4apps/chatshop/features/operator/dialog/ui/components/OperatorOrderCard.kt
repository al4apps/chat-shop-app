package com.al4apps.chatshop.features.operator.dialog.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import chatshop.shared.generated.resources.Res
import chatshop.shared.generated.resources.operator_order_new
import chatshop.shared.generated.resources.order_amount
import chatshop.shared.generated.resources.order_number
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import com.al4apps.chatshop.core.design.theme.AppTheme
import com.al4apps.chatshop.core.design.widgets.AppIconButton
import com.al4apps.chatshop.core.design.widgets.AppInlinePrimaryButton
import com.al4apps.chatshop.core.design.widgets.StatusBadge
import com.al4apps.chatshop.core.ui.resolve
import com.al4apps.chatshop.features.operator.dialog.model.OperatorOrderAction
import com.al4apps.chatshop.features.operator.dialog.model.OperatorOrderUi
import com.al4apps.chatshop.features.operator.dialog.ui.labelRes
import com.al4apps.chatshop.core.design.icons.AppIcons
import org.jetbrains.compose.resources.stringResource

/** Карточка заказа в диалоге: статус, сумма, главный шаг и редактирование. */
@Composable
fun OperatorOrderCard(
    order: OperatorOrderUi,
    onAction: (OperatorOrderAction) -> Unit,
    modifier: Modifier = Modifier,
    editable: Boolean = true,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(AppTheme.colors.surface, RoundedCornerShape(16.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = if (order.no > 0) {
                    stringResource(Res.string.order_number, order.no.toString())
                } else {
                    stringResource(Res.string.operator_order_new)
                },
                style = AppTheme.typography.button.copy(fontSize = 15.sp, lineHeight = 20.sp),
                color = AppTheme.colors.textPrimary,
            )
            if (order.no > 0) {
                StatusBadge(text = order.status, tone = order.statusTone)
            }
        }
        if (order.amount != null) {
            Text(
                text = stringResource(Res.string.order_amount, order.amount),
                style = AppTheme.typography.h2,
                color = AppTheme.colors.textPrimary,
            )
        }
        if (order.primary != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AppInlinePrimaryButton(
                    text = stringResource(order.primary.labelRes()),
                    onClick = { onAction(order.primary) },
                    modifier = Modifier.weight(1f),
                )
                if (editable) {
                    AppIconButton(
                        icon = AppIcons.Edit,
                        contentDescription = null,
                        onClick = { onAction(OperatorOrderAction.EDIT) },
                        tint = AppTheme.colors.textPrimary,
                    )
                }
            }
        }
    }
}
