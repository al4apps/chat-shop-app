package com.al4apps.chatshop.core.design.widgets

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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

/** Панель записи голосового: живая волна уровня, таймер, отмена и отправка. */
@Composable
fun AppRecordingBar(
    seconds: Int,
    onCancel: () -> Unit,
    onStop: () -> Unit,
    modifier: Modifier = Modifier,
    levels: List<Float> = emptyList(),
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
            RecordingLevelBars(levels = levels, modifier = Modifier.weight(1f))
        }
        AppIconButton(
            icon = AppIcons.Send,
            contentDescription = stringResource(Res.string.dialog_record_stop),
            onClick = onStop,
            tint = AppTheme.colors.accent,
        )
    }
}

/** Полоски уровня микрофона: высота следует за последними значениями амплитуды. */
@Composable
fun RecordingLevelBars(
    levels: List<Float>,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.height(24.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        levels.forEach { level ->
            val height = (MIN_BAR_DP + (MAX_BAR_DP - MIN_BAR_DP) * level.coerceIn(0f, 1f))
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height(height.dp)
                    .background(AppTheme.colors.accent, RoundedCornerShape(2.dp)),
            )
        }
    }
}

private const val MIN_BAR_DP = 4f
private const val MAX_BAR_DP = 24f
