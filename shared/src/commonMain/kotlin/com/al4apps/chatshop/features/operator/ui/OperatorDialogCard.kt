package com.al4apps.chatshop.features.operator.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import chatshop.shared.generated.resources.Res
import chatshop.shared.generated.resources.operator_client_blocked
import chatshop.shared.generated.resources.operator_client_blocked_reason
import com.al4apps.chatshop.core.design.icons.AppIcons
import com.al4apps.chatshop.core.design.theme.AppTheme
import com.al4apps.chatshop.core.design.widgets.AppAvatar
import com.al4apps.chatshop.core.ui.resolve
import com.al4apps.chatshop.features.operator.ui.model.OperatorDialogCardUi
import com.al4apps.chatshop.features.operator.ui.model.WaitingLevel
import org.jetbrains.compose.resources.stringResource

/**
 * Карточка диалога для очереди и «Моих».
 *
 * Показывает контакты клиента, ожидание, проекцию заказа и блокировку.
 * Действие справа передаётся слотом: у очереди это «Взять», у «Моих» — отметка непрочитанного.
 */
@Composable
fun OperatorDialogCard(
    item: OperatorDialogCardUi,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    trailing: @Composable (() -> Unit)? = null,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(AppTheme.colors.background, RoundedCornerShape(16.dp))
            .border(1.dp, AppTheme.colors.divider, RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            AppAvatar(label = item.title.resolve(), size = 40)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.title.resolve(),
                    style = AppTheme.typography.button.copy(fontSize = 15.sp, lineHeight = 20.sp),
                    color = AppTheme.colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = item.subtitle.resolve(),
                    style = AppTheme.typography.caption,
                    color = AppTheme.colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (item.waiting != null) {
                val long = item.waitingLevel == WaitingLevel.LONG
                Text(
                    text = item.waiting.resolve(),
                    style = AppTheme.typography.caption.copy(
                        fontSize = 11.sp,
                        lineHeight = 16.sp,
                    ),
                    color = if (long) AppTheme.colors.warning else AppTheme.colors.textSecondary,
                    modifier = Modifier
                        .background(
                            color = if (long) AppTheme.colors.warningSoft else AppTheme.colors.surface,
                            shape = RoundedCornerShape(8.dp),
                        )
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    maxLines = 1,
                )
            }
            trailing?.invoke()
        }

        if (item.orderLabel != null) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = AppIcons.Receipt,
                    contentDescription = null,
                    tint = AppTheme.colors.textSecondary,
                    modifier = Modifier.size(14.dp),
                )
                Text(
                    text = item.orderLabel,
                    style = AppTheme.typography.caption,
                    color = AppTheme.colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        if (item.blocked) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = stringResource(Res.string.operator_client_blocked),
                    style = AppTheme.typography.caption,
                    color = AppTheme.colors.error,
                )
                item.blockReason?.let { reason ->
                    Text(
                        text = stringResource(Res.string.operator_client_blocked_reason, reason),
                        style = AppTheme.typography.caption,
                        color = AppTheme.colors.textSecondary,
                    )
                }
            }
        }
    }
}
