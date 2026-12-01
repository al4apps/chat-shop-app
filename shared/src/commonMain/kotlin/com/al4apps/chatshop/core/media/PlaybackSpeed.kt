package com.al4apps.chatshop.core.media

import kotlin.math.abs

/** Доступные скорости воспроизведения голосовых. */
val PLAYBACK_SPEEDS: List<Float> = listOf(1f, 1.5f, 2f)

/** Следующая скорость по кругу: 1.0 -> 1.5 -> 2.0 -> 1.0. */
fun nextPlaybackSpeed(current: Float): Float {
    val index = PLAYBACK_SPEEDS.indexOfFirst { abs(it - current) < 0.01f }
    return PLAYBACK_SPEEDS[(index + 1).mod(PLAYBACK_SPEEDS.size)]
}
