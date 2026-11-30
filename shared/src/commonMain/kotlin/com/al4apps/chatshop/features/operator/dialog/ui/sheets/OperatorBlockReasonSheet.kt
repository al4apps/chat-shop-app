package com.al4apps.chatshop.features.operator.dialog.ui.sheets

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
import chatshop.shared.generated.resources.operator_block_reason_placeholder
import chatshop.shared.generated.resources.operator_block_reason_title
import chatshop.shared.generated.resources.operator_cancel
import chatshop.shared.generated.resources.operator_confirm
import com.al4apps.chatshop.core.design.theme.AppTheme
import com.al4apps.chatshop.core.design.widgets.AppPrimaryButton
import com.al4apps.chatshop.core.design.widgets.AppSecondaryButton
import com.al4apps.chatshop.core.design.widgets.AppSheet
import com.al4apps.chatshop.core.design.widgets.AppTextField
import org.jetbrains.compose.resources.stringResource

/** Лист с причиной блокировки клиента. */
@Composable
fun OperatorBlockReasonSheet(
    reason: String,
    onReasonChange: (String) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AppSheet(onDismiss = onDismiss) {
        Text(
            text = stringResource(Res.string.operator_block_reason_title),
            style = AppTheme.typography.title,
            color = AppTheme.colors.textPrimary,
        )
        AppTextField(
            value = reason,
            onValueChange = onReasonChange,
            placeholder = stringResource(Res.string.operator_block_reason_placeholder),
            modifier = Modifier.fillMaxWidth(),
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AppSecondaryButton(
                text = stringResource(Res.string.operator_cancel),
                onClick = onDismiss,
                modifier = Modifier.weight(1f),
            )
            AppPrimaryButton(
                text = stringResource(Res.string.operator_confirm),
                onClick = onConfirm,
                modifier = Modifier.weight(1f),
            )
        }
    }
}
