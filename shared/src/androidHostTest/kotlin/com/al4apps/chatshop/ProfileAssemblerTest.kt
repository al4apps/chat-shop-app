package com.al4apps.chatshop

import chatshop.shared.generated.resources.Res
import chatshop.shared.generated.resources.role_admin
import chatshop.shared.generated.resources.role_client
import com.al4apps.chatshop.core.session.LegalLinks
import com.al4apps.chatshop.core.session.SessionUser
import com.al4apps.chatshop.core.session.UserRole
import com.al4apps.chatshop.core.ui.UiText
import com.al4apps.chatshop.features.profile.ProfileAssembler
import com.al4apps.chatshop.features.profile.model.ProfileVmState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ProfileAssemblerTest {

    private val assembler = ProfileAssembler()

    @Test
    fun withoutServerDataSectionsAreHidden() {
        val state = assembler.assemble(
            user = user(),
            vmState = ProfileVmState(),
            canDeleteAccount = false,
            overlay = null,
            isSaving = false,
            error = null,
        )

        assertEquals("Далер", state.name)
        assertEquals("+992900000002", state.phone)
        assertEquals(UiText(Res.string.role_client), state.role)
        assertNull(state.ordersCount)
        assertNull(state.documents)
        assertEquals(false, state.canDeleteAccount)
    }

    @Test
    fun serverDataFillsOrdersDocumentsAndDeletion() {
        val state = assembler.assemble(
            user = user(
                ordersCount = 12,
                legal = LegalLinks(
                    privacyUrl = "https://example.com/privacy",
                    termsUrl = "https://example.com/terms",
                    deleteAccountUrl = "https://example.com/delete-account",
                ),
            ),
            vmState = ProfileVmState(),
            canDeleteAccount = true,
            overlay = null,
            isSaving = false,
            error = null,
        )

        assertEquals(12L, state.ordersCount)
        assertEquals(2, state.documents?.size)
        assertTrue(state.canDeleteAccount)
        assertEquals("https://example.com/privacy", state.documents?.first()?.url)
    }

    @Test
    fun nameDraftOverridesServerName() {
        val state = assembler.assemble(
            user = user(),
            vmState = ProfileVmState(nameDraft = "Азиз"),
            canDeleteAccount = false,
            overlay = null,
            isSaving = false,
            error = null,
        )

        assertEquals("Азиз", state.nameDraft)
        assertEquals("Далер", state.name)
    }

    @Test
    fun roleIsMappedToText() {
        val state = assembler.assemble(
            user = user(role = UserRole.ADMIN),
            vmState = ProfileVmState(),
            canDeleteAccount = false,
            overlay = null,
            isSaving = false,
            error = null,
        )

        assertEquals(UiText(Res.string.role_admin), state.role)
    }

    private fun user(
        role: UserRole = UserRole.CLIENT,
        ordersCount: Long? = null,
        legal: LegalLinks? = null,
    ) = SessionUser(
        userId = "user-1",
        phone = "+992900000002",
        displayName = "Далер",
        role = role,
        ordersCount = ordersCount,
        legal = legal,
    )
}
