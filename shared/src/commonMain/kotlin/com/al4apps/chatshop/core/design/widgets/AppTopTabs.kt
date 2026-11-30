package com.al4apps.chatshop.core.design.widgets

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.al4apps.chatshop.core.design.theme.AppTheme

/**
 * Верхние табы с подчёркиванием.
 *
 * Табы делят ширину поровну, активный выделен акцентом и индикатором.
 */
@Composable
fun AppTopTabs(
    items: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val divider = AppTheme.colors.divider
    Row(
        modifier = modifier
            .fillMaxWidth()
            .drawBehind {
                val stroke = 1.dp.toPx()
                drawLine(
                    color = divider,
                    start = Offset(0f, size.height - stroke / 2f),
                    end = Offset(size.width, size.height - stroke / 2f),
                    strokeWidth = stroke,
                )
            },
    ) {
        items.forEachIndexed { index, label ->
            val active = index == selectedIndex
            Column(
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
                    .clickable { onSelect(index) },
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = label,
                        style = AppTheme.typography.button.copy(
                            fontSize = 14.sp,
                            lineHeight = 18.sp,
                        ),
                        color = if (active) AppTheme.colors.accent else AppTheme.colors.textSecondary,
                    )
                }
                Box(
                    modifier = Modifier
                        .width(if (active) 52.dp else 0.dp)
                        .height(2.dp)
                        .background(
                            color = if (active) AppTheme.colors.accent else AppTheme.colors.background,
                            shape = RoundedCornerShape(1.dp),
                        ),
                )
            }
        }
    }
}
