package com.al4apps.chatshop.features.auth.data.dto

import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class MeDtoTest {

    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun parsesServerProfileExtras() {
        val dto = json.decodeFromString<MeDto>(
            """
            {
              "userId": "user-1",
              "phone": "+992910000777",
              "displayName": "Фара",
              "role": "CLIENT",
              "ordersCount": 12,
              "canDeleteAccount": true,
              "legal": {
                "privacyUrl": "https://example.com/privacy",
                "termsUrl": "https://example.com/terms",
                "deleteAccountUrl": "https://example.com/delete-account"
              }
            }
            """.trimIndent(),
        )

        assertEquals(12L, dto.ordersCount)
        assertTrue(dto.canDeleteAccount)
        val legal = assertNotNull(dto.legal)
        assertEquals("https://example.com/privacy", legal.privacyUrl)
        assertEquals("https://example.com/terms", legal.termsUrl)
        assertEquals("https://example.com/delete-account", legal.deleteAccountUrl)
    }

    @Test
    fun parsesProfileWithoutOptionalFields() {
        val dto = json.decodeFromString<MeDto>(
            """{"userId":"user-1","phone":"+992","role":"CLIENT"}""",
        )

        assertEquals(null, dto.ordersCount)
        assertEquals(false, dto.canDeleteAccount)
        assertEquals(null, dto.legal)
    }
}
