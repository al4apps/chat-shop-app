package com.al4apps.chatshop.features.profile

import chatshop.shared.generated.resources.Res
import chatshop.shared.generated.resources.profile_privacy
import chatshop.shared.generated.resources.profile_terms
import chatshop.shared.generated.resources.role_admin
import chatshop.shared.generated.resources.role_client
import chatshop.shared.generated.resources.role_operator
import com.al4apps.chatshop.core.session.SessionUser
import com.al4apps.chatshop.core.session.UserRole
import com.al4apps.chatshop.core.ui.UiText
import com.al4apps.chatshop.features.profile.model.ProfileDocument
import com.al4apps.chatshop.features.profile.model.ProfileExtras
import com.al4apps.chatshop.features.profile.model.ProfileOverlay
import com.al4apps.chatshop.features.profile.model.ProfileUiState
import com.al4apps.chatshop.features.profile.model.ProfileVmState

/** Собирает uiState профиля из сессии, серверных дополнений и локального черновика. */
class ProfileAssembler {

    fun assemble(
        user: SessionUser?,
        vmState: ProfileVmState,
        extras: ProfileExtras,
        overlay: ProfileOverlay?,
        isSaving: Boolean,
        error: UiText?,
    ): ProfileUiState = ProfileUiState(
        name = user?.displayName?.takeIf { it.isNotBlank() }.orEmpty(),
        phone = user?.phone.orEmpty(),
        role = user?.role?.toUiText() ?: UiText(Res.string.role_client),
        ordersCount = extras.ordersCount,
        documents = extras.toDocuments(),
        canDeleteAccount = extras.canDeleteAccount,
        overlay = overlay,
        nameDraft = vmState.nameDraft ?: user?.displayName.orEmpty(),
        isSaving = isSaving,
        error = error,
    )

    private fun ProfileExtras.toDocuments(): List<ProfileDocument>? {
        val items = buildList {
            privacyUrl?.takeIf { it.isNotBlank() }?.let {
                add(ProfileDocument(title = UiText(Res.string.profile_privacy), url = it))
            }
            termsUrl?.takeIf { it.isNotBlank() }?.let {
                add(ProfileDocument(title = UiText(Res.string.profile_terms), url = it))
            }
        }
        return items.takeIf { it.isNotEmpty() }
    }

    private fun UserRole.toUiText(): UiText = when (this) {
        UserRole.CLIENT -> UiText(Res.string.role_client)
        UserRole.OPERATOR -> UiText(Res.string.role_operator)
        UserRole.ADMIN -> UiText(Res.string.role_admin)
    }
}
