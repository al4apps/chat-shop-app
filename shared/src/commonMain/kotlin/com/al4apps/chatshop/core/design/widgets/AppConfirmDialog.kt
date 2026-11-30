package com.al4apps.chatshop.core.design.widgets

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import com.al4apps.chatshop.core.design.theme.AppTheme

/**
 * Диалог подтверждения действия.
 *
 * Для разрушающего действия кнопка подтверждения окрашивается в цвет ошибки.
 */
@Composable
fun AppConfirmDialog(
    title: String,
    text: String,
    confirmLabel: String,
    dismissLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    destructive: Boolean = false,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = title,
                style = AppTheme.typography.title,
                color = AppTheme.colors.textPrimary,
            )
        },
        text = {
            Text(
                text = text,
                style = AppTheme.typography.body,
                color = AppTheme.colors.textSecondary,
            )
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(
                    text = confirmLabel,
                    style = AppTheme.typography.button,
                    color = if (destructive) AppTheme.colors.error else AppTheme.colors.accent,
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = dismissLabel,
                    style = AppTheme.typography.button,
                    color = AppTheme.colors.textSecondary,
                )
            }
        },
        containerColor = AppTheme.colors.background,
    )
}
