package com.al4apps.chatshop.features.operator.dialog.ui.sheets

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import chatshop.shared.generated.resources.Res
import chatshop.shared.generated.resources.operator_actions_block_hint
import chatshop.shared.generated.resources.operator_actions_close_hint
import chatshop.shared.generated.resources.operator_actions_release_hint
import chatshop.shared.generated.resources.operator_actions_title
import chatshop.shared.generated.resources.operator_block_client
import chatshop.shared.generated.resources.operator_close_dialog
import chatshop.shared.generated.resources.operator_release
import chatshop.shared.generated.resources.operator_unblock_client
import com.al4apps.chatshop.core.design.icons.AppIcons
import com.al4apps.chatshop.core.design.theme.AppTheme
import com.al4apps.chatshop.core.design.widgets.AppSheet
import com.al4apps.chatshop.features.operator.dialog.model.OperatorOrderAction
import com.al4apps.chatshop.features.operator.dialog.ui.icon
import com.al4apps.chatshop.features.operator.dialog.ui.labelRes
import org.jetbrains.compose.resources.stringResource

/**
 * Единое меню действий диалога: заказ, освобождение, закрытие и блокировка.
 */
@Composable
fun OperatorActionsSheet(
    orderActions: List<OperatorOrderAction>,
    canManage: Boolean,
    clientBlocked: Boolean,
    onOrderAction: (OperatorOrderAction) -> Unit,
    onRelease: () -> Unit,
    onClose: () -> Unit,
    onBlock: () -> Unit,
    onUnblock: () -> Unit,
    onDismiss: () -> Unit,
) {
    AppSheet(onDismiss = onDismiss) {
        Text(
            text = stringResource(Res.string.operator_actions_title),
            style = AppTheme.typography.title,
            color = AppTheme.colors.textPrimary,
        )

        orderActions.forEach { action ->
            SheetAction(
                icon = action.icon(),
                title = stringResource(action.labelRes()),
                onClick = { onOrderAction(action) },
            )
        }

        if (orderActions.isNotEmpty() && canManage) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(AppTheme.colors.divider),
            )
        }

        if (canManage) {
            SheetAction(
                icon = AppIcons.Undo,
                title = stringResource(Res.string.operator_release),
                subtitle = stringResource(Res.string.operator_actions_release_hint),
                onClick = onRelease,
            )
            SheetAction(
                icon = AppIcons.CheckCircle,
                title = stringResource(Res.string.operator_close_dialog),
                subtitle = stringResource(Res.string.operator_actions_close_hint),
                onClick = onClose,
            )
        }

        if (clientBlocked) {
            SheetAction(
                icon = AppIcons.Block,
                title = stringResource(Res.string.operator_unblock_client),
                onClick = onUnblock,
            )
        } else {
            SheetAction(
                icon = AppIcons.Block,
                title = stringResource(Res.string.operator_block_client),
                subtitle = stringResource(Res.string.operator_actions_block_hint),
                danger = true,
                onClick = onBlock,
            )
        }
    }
}

@Composable
private fun SheetAction(
    icon: ImageVector,
    title: String,
    onClick: () -> Unit,
    subtitle: String? = null,
    danger: Boolean = false,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        IconBox(icon = icon, danger = danger)
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = AppTheme.typography.button.copy(fontSize = 15.sp, lineHeight = 20.sp),
                color = if (danger) AppTheme.colors.error else AppTheme.colors.textPrimary,
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = AppTheme.typography.caption,
                    color = AppTheme.colors.textSecondary,
                )
            }
        }
    }
}

@Composable
private fun IconBox(icon: ImageVector, danger: Boolean) {
    Box(
        modifier = Modifier
            .size(36.dp)
            .background(
                color = if (danger) AppTheme.colors.dangerSoft else AppTheme.colors.surface,
                shape = RoundedCornerShape(10.dp),
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (danger) AppTheme.colors.error else AppTheme.colors.textSecondary,
            modifier = Modifier.size(20.dp),
        )
    }
}
