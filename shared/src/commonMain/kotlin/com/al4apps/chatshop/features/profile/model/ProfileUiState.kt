package com.al4apps.chatshop.features.profile.model

import androidx.compose.runtime.Immutable
import com.al4apps.chatshop.core.ui.UiText
import kotlinx.serialization.Serializable

/** Сохраняемая часть состояния профиля: черновик имени. */
@Serializable
data class ProfileVmState(
    val nameDraft: String? = null,
)

/** Данные экрана профиля клиента. */
@Immutable
data class ProfileUiState(
    val name: String,
    val phone: String,
    val role: UiText,
    val ordersCount: Long?,
    val documents: List<ProfileDocument>?,
    val canDeleteAccount: Boolean,
    val overlay: ProfileOverlay?,
    val nameDraft: String,
    val isSaving: Boolean,
    val error: UiText?,
)

/** Дополнительные данные профиля, которых пока нет в контракте `/me`. */
@Immutable
data class ProfileExtras(
    val ordersCount: Long? = null,
    val privacyUrl: String? = null,
    val termsUrl: String? = null,
    val canDeleteAccount: Boolean = false,
)
