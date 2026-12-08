package com.al4apps.chatshop.features.operator.queue.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import chatshop.shared.generated.resources.Res
import chatshop.shared.generated.resources.operator_filter_apply
import chatshop.shared.generated.resources.operator_filter_blocked
import chatshop.shared.generated.resources.operator_filter_blocked_hint
import chatshop.shared.generated.resources.operator_filter_reset
import chatshop.shared.generated.resources.operator_filters_title
import com.al4apps.chatshop.core.design.theme.AppTheme
import com.al4apps.chatshop.core.design.widgets.AppPrimaryButton
import com.al4apps.chatshop.core.design.widgets.AppSecondaryButton
import com.al4apps.chatshop.core.design.widgets.AppSheet
import com.al4apps.chatshop.core.design.widgets.AppSwitchRow
import org.jetbrains.compose.resources.stringResource

/** Модальный лист фильтров очереди. */
@Composable
fun QueueFiltersSheet(
    hideBlocked: Boolean,
    onDraftChange: (Boolean) -> Unit,
    onApply: () -> Unit,
    onReset: () -> Unit,
    onDismiss: () -> Unit,
) {
    AppSheet(onDismiss = onDismiss) {
        Text(
            text = stringResource(Res.string.operator_filters_title),
            style = AppTheme.typography.title,
            color = AppTheme.colors.textPrimary,
        )
        AppSwitchRow(
            title = stringResource(Res.string.operator_filter_blocked),
            subtitle = stringResource(Res.string.operator_filter_blocked_hint),
            checked = hideBlocked,
            onCheckedChange = onDraftChange,
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AppSecondaryButton(
                text = stringResource(Res.string.operator_filter_reset),
                onClick = onReset,
                modifier = Modifier.weight(1f),
            )
            AppPrimaryButton(
                text = stringResource(Res.string.operator_filter_apply),
                onClick = onApply,
                modifier = Modifier.weight(1f),
            )
        }
    }
}
