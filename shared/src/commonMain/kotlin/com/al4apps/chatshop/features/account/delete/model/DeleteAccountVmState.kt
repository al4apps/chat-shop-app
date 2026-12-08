package com.al4apps.chatshop.features.account.delete.model

import com.al4apps.chatshop.core.ui.UiText
import kotlinx.serialization.Serializable

/** Логическое состояние экрана удаления аккаунта. */
@Serializable
data class DeleteAccountVmState(
    val codeDigits: String = "",
    val isLoading: Boolean = false,
    val resendSecondsLeft: Int = RESEND_COOLDOWN_SECONDS,
    val error: UiText? = null,
) {

    companion object {
        const val CODE_LENGTH = 6
        const val RESEND_COOLDOWN_SECONDS = 60
    }
}
