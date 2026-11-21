package com.al4apps.chatshop.features.chats.data

import com.al4apps.chatshop.features.chats.data.dto.DialogDto
import com.al4apps.chatshop.features.chats.data.dto.MessageDto
import com.al4apps.chatshop.features.chats.domain.model.DialogStatus
import com.al4apps.chatshop.features.chats.domain.model.SenderRole
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class RemoteMappersTest {

    @Test
    fun mapsOperatorDialogFields() {
        val dto = DialogDto(
            id = "d1",
            status = "NEW",
            createdAt = "2026-11-15T10:00:00Z",
            queuedAt = "2026-11-15T10:05:00Z",
            assignedAt = null,
            closedAt = null,
            clientId = "c1",
            clientPhone = "+992900000000",
            clientName = null,
            clientBlocked = true,
            clientBlockReason = "Спам",
            assignedOperatorId = null,
            assignedOperatorName = null,
        )

        val dialog = assertNotNull(dto.toDomainOrNull())

        assertEquals(DialogStatus.NEW, dialog.status)
        assertEquals("c1", dialog.clientId)
        assertEquals("+992900000000", dialog.clientLabel)
        assertTrue(dialog.clientBlocked)
        assertEquals("Спам", dialog.clientBlockReason)
        assertEquals("2026-11-15T10:05:00Z", dialog.queuedAt.toString())
    }

    @Test
    fun mapsNullableContacts() {
        val dto = DialogDto(
            id = "d1",
            status = "CLOSED",
            createdAt = "2026-11-15T10:00:00Z",
            clientPhone = null,
            clientName = null,
            clientBlocked = false,
        )

        val dialog = assertNotNull(dto.toDomainOrNull())

        assertNull(dialog.clientPhone)
        assertNull(dialog.clientName)
        assertNull(dialog.clientLabel)
        assertNull(dialog.clientBlockReason)
    }

    @Test
    fun mapsSenderName() {
        val dto = MessageDto(
            seq = 10,
            dialogId = "d1",
            senderRole = "OPERATOR",
            senderName = "Али",
            type = "TEXT",
            text = "Добрый день",
            createdAt = "2026-11-15T10:00:00Z",
        )

        val message = assertNotNull(dto.toDomainOrNull())

        assertEquals(SenderRole.OPERATOR, message.senderRole)
        assertEquals("Али", message.senderName)
    }
}
