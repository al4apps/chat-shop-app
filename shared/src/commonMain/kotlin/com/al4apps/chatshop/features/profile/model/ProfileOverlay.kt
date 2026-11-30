package com.al4apps.chatshop.features.profile.model

import androidx.compose.runtime.Immutable
import com.al4apps.chatshop.core.ui.UiText

/** Ссылка на юридический документ. */
@Immutable
data class ProfileDocument(
    val title: UiText,
    val url: String,
)

/** Оверлей профиля: одновременно может быть открыт только один. */
sealed interface ProfileOverlay {

    data object NameEditor : ProfileOverlay

    data object ConfirmLogout : ProfileOverlay

    data object ConfirmDelete : ProfileOverlay
}
