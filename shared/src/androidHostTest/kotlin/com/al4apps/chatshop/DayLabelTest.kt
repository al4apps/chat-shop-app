package com.al4apps.chatshop

import chatshop.shared.generated.resources.Res
import chatshop.shared.generated.resources.chat_date_today
import chatshop.shared.generated.resources.chat_date_yesterday
import com.al4apps.chatshop.core.ui.UiText
import com.al4apps.chatshop.features.chats.ui.dayLabelFor
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlin.time.Instant

class DayLabelTest {

    private val zone = TimeZone.UTC
    private val today = LocalDate(2026, 12, 1)

    @Test
    fun todayHasOwnLabel() {
        val label = dayLabelFor(Instant.parse("2026-12-01T10:00:00Z"), today, zone)

        assertEquals(UiText(Res.string.chat_date_today), label)
    }

    @Test
    fun yesterdayHasOwnLabel() {
        val label = dayLabelFor(Instant.parse("2026-11-30T23:00:00Z"), today, zone)

        assertEquals(UiText(Res.string.chat_date_yesterday), label)
    }

    @Test
    fun olderMessagesUseFullDate() {
        val label = dayLabelFor(Instant.parse("2026-11-21T10:00:00Z"), today, zone)

        assertEquals(UiText("21.11.2026"), label)
    }
}
