package com.al4apps.chatshop.features.operator.dialog.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import chatshop.shared.generated.resources.Res
import chatshop.shared.generated.resources.dialog_actions
import chatshop.shared.generated.resources.dialog_input_placeholder
import chatshop.shared.generated.resources.dialog_record
import chatshop.shared.generated.resources.dialog_record_cancel
import chatshop.shared.generated.resources.dialog_record_stop
import chatshop.shared.generated.resources.dialog_send
import com.al4apps.chatshop.core.design.icons.AppIcons
import com.al4apps.chatshop.core.design.theme.AppTheme
import com.al4apps.chatshop.core.design.widgets.AppFab
import com.al4apps.chatshop.core.design.widgets.AppIconButton
import com.al4apps.chatshop.core.design.widgets.AppMessageComposer
import com.al4apps.chatshop.core.design.widgets.AppTextButton
import com.al4apps.chatshop.core.util.formatSeconds
import org.jetbrains.compose.resources.stringResource

/**
 * Композер операторского диалога: вложение внутри поля, отправка или голос справа,
 * а над полем — кнопка действий, когда поле пустое.
 */
@Composable
fun OperatorComposer(
    text: String,
    isSendEnabled: Boolean,
    onTextChange: (String) -> Unit,
    onSendClick: () -> Unit,
    onAttachClick: (() -> Unit)?,
    canRecord: Boolean,
    isRecording: Boolean,
    recordingSeconds: Int,
    onRecordStart: () -> Unit,
    onRecordStop: () -> Unit,
    onRecordCancel: () -> Unit,
    actionsVisible: Boolean,
    onActionsClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (isRecording) {
        RecordingBar(
            seconds = recordingSeconds,
            onCancel = onRecordCancel,
            onStop = onRecordStop,
            modifier = modifier,
        )
        return
    }

    val showMic = canRecord && text.isBlank()
    AppMessageComposer(
        text = text,
        onTextChange = onTextChange,
        placeholder = stringResource(Res.string.dialog_input_placeholder),
        modifier = modifier.imePadding(),
        leading = {
            if (onAttachClick != null) {
                AppIconButton(
                    icon = AppIcons.Attach,
                    contentDescription = null,
                    onClick = onAttachClick,
                    tint = AppTheme.colors.textSecondary,
                )
            }
        },
        trailing = {
            if (showMic) {
                CircleAction(
                    icon = AppIcons.Mic,
                    contentDescription = stringResource(Res.string.dialog_record),
                    onClick = onRecordStart,
                )
            } else {
                CircleAction(
                    icon = AppIcons.Send,
                    contentDescription = stringResource(Res.string.dialog_send),
                    onClick = onSendClick,
                    enabled = isSendEnabled,
                )
            }
        },
        actions = if (actionsVisible) {
            {
                AppTextButton(
                    text = stringResource(Res.string.dialog_actions),
                    onClick = onActionsClick,
                )
            }
        } else {
            null
        },
    )
}

@Composable
private fun CircleAction(
    icon: ImageVector,
    contentDescription: String?,
    onClick: () -> Unit,
    enabled: Boolean = true,
) {
    Box(
        modifier = Modifier
            .size(52.dp)
            .background(
                color = if (enabled) AppTheme.colors.accent else AppTheme.colors.disabledContainer,
                shape = CircleShape,
            ),
        contentAlignment = Alignment.Center,
    ) {
        AppIconButton(
            icon = icon,
            contentDescription = contentDescription,
            onClick = onClick,
            enabled = enabled,
            tint = if (enabled) AppTheme.colors.onAccent else AppTheme.colors.disabledContent,
        )
    }
}

@Composable
private fun RecordingBar(
    seconds: Int,
    onCancel: () -> Unit,
    onStop: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(AppTheme.colors.background)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        AppIconButton(
            icon = AppIcons.Close,
            contentDescription = stringResource(Res.string.dialog_record_cancel),
            onClick = onCancel,
            tint = AppTheme.colors.textSecondary,
        )
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .background(AppTheme.colors.error, CircleShape),
            )
            Text(
                text = formatSeconds(seconds),
                style = AppTheme.typography.body,
                color = AppTheme.colors.textPrimary,
            )
        }
        AppIconButton(
            icon = AppIcons.Send,
            contentDescription = stringResource(Res.string.dialog_record_stop),
            onClick = onStop,
            tint = AppTheme.colors.accent,
        )
    }
}
