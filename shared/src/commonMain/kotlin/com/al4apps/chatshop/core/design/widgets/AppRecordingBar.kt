package com.al4apps.chatshop.core.design.widgets

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import chatshop.shared.generated.resources.Res
import chatshop.shared.generated.resources.dialog_record_cancel
import chatshop.shared.generated.resources.dialog_record_stop
import com.al4apps.chatshop.core.design.icons.AppIcons
import com.al4apps.chatshop.core.design.theme.AppTheme
import com.al4apps.chatshop.core.util.formatSeconds
import org.jetbrains.compose.resources.stringResource

/** Панель записи голосового: таймер, отмена и отправка. */
@Composable
fun AppRecordingBar(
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
