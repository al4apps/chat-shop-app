package com.al4apps.chatshop

import com.al4apps.chatshop.core.media.nextPlaybackSpeed
import kotlin.test.Test
import kotlin.test.assertEquals

class PlaybackSpeedTest {

    @Test
    fun speedCyclesThroughAllValues() {
        assertEquals(1.5f, nextPlaybackSpeed(1f))
        assertEquals(2f, nextPlaybackSpeed(1.5f))
        assertEquals(1f, nextPlaybackSpeed(2f))
    }

    @Test
    fun unknownSpeedFallsBackToFirst() {
        assertEquals(1f, nextPlaybackSpeed(0.75f))
    }
}
