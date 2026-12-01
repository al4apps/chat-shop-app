package com.al4apps.chatshop.features.chats.firstorder.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import chatshop.shared.generated.resources.Res
import chatshop.shared.generated.resources.chat_list_profile
import chatshop.shared.generated.resources.dialog_input_placeholder
import chatshop.shared.generated.resources.dialog_send
import chatshop.shared.generated.resources.first_order_record
import chatshop.shared.generated.resources.first_order_subtitle
import chatshop.shared.generated.resources.first_order_title
import chatshop.shared.generated.resources.new_order_title
import com.al4apps.chatshop.core.design.icons.AppIcons
import com.al4apps.chatshop.core.design.theme.AppTheme
import com.al4apps.chatshop.core.design.widgets.AppComposerButton
import com.al4apps.chatshop.core.design.widgets.AppIconButton
import com.al4apps.chatshop.core.design.widgets.AppMessageComposer
import com.al4apps.chatshop.core.design.widgets.AppRecordingBar
import com.al4apps.chatshop.core.design.widgets.AppTopBar
import com.al4apps.chatshop.core.permissions.rememberRecordAudioPermission
import com.al4apps.chatshop.core.ui.resolve
import com.al4apps.chatshop.core.util.formatSeconds
import com.al4apps.chatshop.features.chats.firstorder.FirstOrderComponent
import org.jetbrains.compose.resources.stringResource

@Composable
fun FirstOrderScreen(
    component: FirstOrderComponent,
    modifier: Modifier = Modifier,
) {
    val uiState by component.uiState.collectAsStateWithLifecycle()
    val recordPermission = rememberRecordAudioPermission { granted ->
        if (granted) component.onRecordStart()
    }

    Column(modifier = modifier.fillMaxSize()) {
        AppTopBar(
            title = stringResource(Res.string.new_order_title),
            onBackClick = if (component.hasBack) component::onBackClick else null,
            actions = {
                AppIconButton(
                    icon = AppIcons.AccountCircle,
                    contentDescription = stringResource(Res.string.chat_list_profile),
                    onClick = component::onProfileClick,
                    tint = AppTheme.colors.textPrimary,
                )
            },
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(Res.string.first_order_title),
                style = AppTheme.typography.h1,
                color = AppTheme.colors.textPrimary,
                textAlign = TextAlign.Center,
            )
            Text(
                text = stringResource(Res.string.first_order_subtitle),
                style = AppTheme.typography.body,
                color = AppTheme.colors.textSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 12.dp),
            )
            if (uiState.isRecording) {
                Text(
                    text = formatSeconds(uiState.recordingSeconds),
                    style = AppTheme.typography.h2,
                    color = AppTheme.colors.textPrimary,
                    modifier = Modifier.padding(top = 32.dp),
                )
            } else {
                RecordButton(
                    enabled = uiState.canRecord && !uiState.isSubmitting,
                    onClick = { recordPermission.request() },
                    modifier = Modifier.padding(top = 40.dp),
                )
            }
        }
        uiState.error?.let { error ->
            Text(
                text = error.resolve(),
                style = AppTheme.typography.caption,
                color = AppTheme.colors.error,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
            )
        }
        if (uiState.isRecording) {
            AppRecordingBar(
                seconds = uiState.recordingSeconds,
                levels = uiState.recordingLevels,
                onCancel = component::onRecordCancel,
                onStop = component::onRecordStop,
                modifier = Modifier.imePadding(),
            )
        } else {
            AppMessageComposer(
                text = uiState.inputText,
                onTextChange = component::onInputChange,
                placeholder = stringResource(Res.string.dialog_input_placeholder),
                leading = {},
                trailing = {
                    AppComposerButton(
                        icon = AppIcons.Send,
                        contentDescription = stringResource(Res.string.dialog_send),
                        onClick = component::onSendClick,
                        enabled = uiState.isSendEnabled,
                    )
                },
                modifier = Modifier.imePadding(),
            )
        }
    }
}

@Composable
private fun RecordButton(
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val color = if (enabled) AppTheme.colors.accent else AppTheme.colors.disabledContainer
    Box(
        modifier = modifier
            .size(96.dp)
            .clip(CircleShape)
            .background(color = color)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = AppIcons.Mic,
            contentDescription = stringResource(Res.string.first_order_record),
            tint = if (enabled) AppTheme.colors.onAccent else AppTheme.colors.disabledContent,
            modifier = Modifier.size(40.dp),
        )
    }
}
