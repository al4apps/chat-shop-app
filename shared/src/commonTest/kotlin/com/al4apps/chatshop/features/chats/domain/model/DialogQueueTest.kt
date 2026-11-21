package com.al4apps.chatshop.features.chats.domain.model

import kotlinx.datetime.Instant
import kotlin.test.Test
import kotlin.test.assertEquals

class DialogQueueTest {

    @Test
    fun waitingSinceFallsBackToCreatedAt() {
        val created = Instant.fromEpochMilliseconds(1_000)
        val dialog = dialog(createdAt = created, queuedAt = null)

        assertEquals(created, dialog.waitingSince)
    }

    @Test
    fun waitingSinceUsesQueuedAt() {
        val created = Instant.fromEpochMilliseconds(1_000)
        val queued = Instant.fromEpochMilliseconds(2_000)
        val dialog = dialog(createdAt = created, queuedAt = queued)

        assertEquals(queued, dialog.waitingSince)
    }

    @Test
    fun clientLabelPrefersNameThenPhone() {
        assertEquals(
            "Али",
            dialog(createdAt = Instant.fromEpochMilliseconds(0)).copy(
                clientName = "Али",
                clientPhone = "+992900000000",
            ).clientLabel,
        )
        assertEquals(
            "+992900000000",
            dialog(createdAt = Instant.fromEpochMilliseconds(0)).copy(
                clientName = null,
                clientPhone = "+992900000000",
            ).clientLabel,
        )
    }

    private fun dialog(createdAt: Instant, queuedAt: Instant? = null) = Dialog(
        id = "d1",
        status = DialogStatus.NEW,
        orderStatus = null,
        orderAmount = null,
        orderDescription = null,
        orderNo = 0,
        lastMessageAt = null,
        lastMessageSeq = null,
        createdAt = createdAt,
        hasOperator = false,
        queuedAt = queuedAt,
    )
}
