package com.al4apps.chatshop.features.operator.data

import com.al4apps.chatshop.features.chats.domain.model.DialogStatus
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class DialogListQueryTest {

    @Test
    fun queueQuerySendsExplicitScopeAndPaging() {
        val params = DialogListQuery.queue(limit = 50, offset = 100).toQueryParameters()

        assertEquals("scope" to "queue", params.first())
        assertEquals("limit" to "50", params[params.lastIndex - 1])
        assertEquals("offset" to "100", params.last())
        assertFalse(params.any { it.first == "status" })
    }

    @Test
    fun activeQuerySendsStatusCsvAndFilters() {
        val params = DialogListQuery.active()
            .copy(hideBlocked = true, query = "992")
            .toQueryParameters()

        assertEquals("scope" to "assigned", params.first())
        assertEquals(
            "status" to listOf(
                DialogStatus.NEW,
                DialogStatus.ASSIGNED,
                DialogStatus.ACTIVE,
            ).joinToString(",") { it.wire },
            params.first { it.first == "status" },
        )
        assertEquals("hideBlocked" to "true", params.first { it.first == "hideBlocked" })
        assertEquals("query" to "992", params.first { it.first == "query" })
    }

    @Test
    fun historyUsesOnlyClosedStatus() {
        val params = DialogListQuery.history().toQueryParameters()

        assertEquals("status" to "CLOSED", params.first { it.first == "status" })
    }

    @Test
    fun hideBlockedFalseIsNotSent() {
        val params = DialogListQuery.queue().copy(hideBlocked = false).toQueryParameters()

        assertFalse(params.any { it.first == "hideBlocked" })
        assertFalse(params.any { it.first == "blocked" })
    }

    @Test
    fun hideBlockedIsAbsentByDefault() {
        val params = DialogListQuery.queue().toQueryParameters()

        assertFalse(params.any { it.first == "hideBlocked" })
        assertFalse(params.any { it.first == "blocked" })
    }

    @Test
    fun blankQueryIsNotSent() {
        val params = DialogListQuery.queue().copy(query = "   ").toQueryParameters()

        assertFalse(params.any { it.first == "query" })
    }
}
