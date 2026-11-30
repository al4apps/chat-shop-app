package com.al4apps.chatshop.features.operator.profile.model

import androidx.compose.runtime.Immutable
import com.al4apps.chatshop.core.ui.UiText

/** Данные экрана профиля оператора. */
@Immutable
data class ProfileUiState(
    val name: String,
    val phone: String,
    val role: UiText,
    val canAdmin: Boolean,
    val versionCode: String,
    val isEndShiftDialogVisible: Boolean,
    val isWorking: Boolean,
    val message: UiText?,
    val error: UiText?,
)
