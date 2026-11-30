package com.al4apps.chatshop.features.operator.profile

import androidx.compose.runtime.Immutable
import chatshop.shared.generated.resources.Res
import chatshop.shared.generated.resources.operator_role_admin
import chatshop.shared.generated.resources.operator_role_client
import chatshop.shared.generated.resources.operator_role_operator
import com.al4apps.chatshop.core.session.SessionUser
import com.al4apps.chatshop.core.session.UserRole
import com.al4apps.chatshop.core.ui.UiText
import com.al4apps.chatshop.features.operator.profile.model.ProfileUiState

/** Собирает uiState профиля из сессии и локального состояния. */
class ProfileAssembler {

    fun assemble(
        user: SessionUser?,
        canAdmin: Boolean,
        versionCode: String,
        isEndShiftDialogVisible: Boolean,
        isWorking: Boolean,
        message: UiText?,
        error: UiText?,
    ): ProfileUiState = ProfileUiState(
        name = user?.displayLabel.orEmpty(),
        phone = user?.phone.orEmpty(),
        role = user?.role?.toUiText() ?: UiText(Res.string.operator_role_client),
        canAdmin = canAdmin,
        versionCode = versionCode,
        isEndShiftDialogVisible = isEndShiftDialogVisible,
        isWorking = isWorking,
        message = message,
        error = error,
    )

    private fun UserRole.toUiText(): UiText = when (this) {
        UserRole.ADMIN -> UiText(Res.string.operator_role_admin)
        UserRole.OPERATOR -> UiText(Res.string.operator_role_operator)
        UserRole.CLIENT -> UiText(Res.string.operator_role_client)
    }
}

/** Локальное состояние профиля до сборки uiState. */
@Immutable
data class ProfileFeedback(
    val showEndShiftConfirm: Boolean = false,
    val isWorking: Boolean = false,
    val message: UiText? = null,
    val error: UiText? = null,
)
