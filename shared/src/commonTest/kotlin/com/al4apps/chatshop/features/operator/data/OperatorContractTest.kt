package com.al4apps.chatshop.features.operator.data

import com.al4apps.chatshop.features.operator.data.dto.AppVersionDto
import com.al4apps.chatshop.features.operator.data.dto.DeleteOperatorResponse
import com.al4apps.chatshop.features.operator.data.dto.UsersResponseDto
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class OperatorContractTest {

    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun parsesAppVersion() {
        val dto = json.decodeFromString<AppVersionDto>(
            """{"latestVersionCode":4,"latestVersionName":"0.4.0","apkUrl":"https://x/op.apk","mandatory":true,"notes":"fix"}""",
        )

        assertEquals(4, dto.latestVersionCode)
        assertEquals("0.4.0", dto.latestVersionName)
        assertEquals(true, dto.mandatory)
        assertEquals("fix", dto.notes)
    }

    @Test
    fun parsesUsersPageWithTotal() {
        val dto = json.decodeFromString<UsersResponseDto>(
            """{"items":[{"id":"1","phone":"+992","role":"CLIENT","isBlocked":false}],"total":7}""",
        )

        assertEquals(7, dto.total)
        assertEquals(1, dto.items.size)
        assertNull(dto.items.first().displayName)
    }

    @Test
    fun parsesReleasedCount() {
        val dto = json.decodeFromString<DeleteOperatorResponse>("""{"released":3}""")

        assertEquals(3, dto.released)
    }
}
