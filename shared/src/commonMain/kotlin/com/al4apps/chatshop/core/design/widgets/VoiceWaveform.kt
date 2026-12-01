package com.al4apps.chatshop.core.design.widgets

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * Детерминированная волна голосового: высоты полосок стабильны для одного файла,
 * прослушанная часть закрашивается активным цветом.
 */
@Composable
fun VoiceWaveform(
    progress: Float,
    seed: Int,
    activeColor: Color,
    inactiveColor: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val gap = 2.dp.toPx()
        val barWidth = ((size.width - gap * (BAR_COUNT - 1)) / BAR_COUNT).coerceAtLeast(1f)
        val safeProgress = progress.coerceIn(0f, 1f)

        for (index in 0 until BAR_COUNT) {
            val height = size.height * (0.22f + barHeight(seed, index) * 0.78f)
            val x = index * (barWidth + gap)
            val played = (index + 1).toFloat() / BAR_COUNT <= safeProgress
            drawRoundRect(
                color = if (played) activeColor else inactiveColor,
                topLeft = Offset(x, (size.height - height) / 2f),
                size = Size(barWidth, height),
                cornerRadius = CornerRadius(barWidth / 2f),
            )
        }
    }
}

/** Псевдослучайная высота полоски 0..1, стабильная для пары (seed, index). */
private fun barHeight(seed: Int, index: Int): Float {
    var value = seed * 31 + index * 57
    value = value xor (value shl 13)
    value = value xor (value ushr 17)
    value = value xor (value shl 5)
    return (value and 0x7FFF) / 0x7FFF.toFloat()
}

private const val BAR_COUNT = 36
