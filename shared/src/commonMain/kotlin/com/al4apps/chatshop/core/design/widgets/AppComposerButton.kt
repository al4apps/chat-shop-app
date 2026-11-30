package com.al4apps.chatshop.core.design.widgets

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.al4apps.chatshop.core.design.theme.AppTheme

/** Круглая кнопка композера: микрофон или отправка справа от поля. */
@Composable
fun AppComposerButton(
    icon: ImageVector,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Box(
        modifier = modifier
            .size(52.dp)
            .background(
                color = if (enabled) AppTheme.colors.accent else AppTheme.colors.disabledContainer,
                shape = CircleShape,
            )
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (enabled) AppTheme.colors.onAccent else AppTheme.colors.disabledContent,
            modifier = Modifier.size(24.dp),
        )
    }
}
