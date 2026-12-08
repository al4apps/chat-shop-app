package com.al4apps.chatshop.features.account.delete

import chatshop.shared.generated.resources.Res
import chatshop.shared.generated.resources.delete_account_code_subtitle
import chatshop.shared.generated.resources.delete_account_confirm_action
import chatshop.shared.generated.resources.delete_account_resend
import chatshop.shared.generated.resources.delete_account_resend_in
import com.al4apps.chatshop.core.design.model.ButtonUiState
import com.al4apps.chatshop.core.ui.UiText
import com.al4apps.chatshop.features.account.delete.model.DeleteAccountUiState
import com.al4apps.chatshop.features.account.delete.model.DeleteAccountVmState

/** Собирает состояние экрана удаления из номера сессии и vmState. */
class DeleteAccountAssembler {

    fun assemble(phone: String, vmState: DeleteAccountVmState): DeleteAccountUiState =
        DeleteAccountUiState(
            subtitle = UiText(Res.string.delete_account_code_subtitle, formatPhone(phone)),
            codeDigits = vmState.codeDigits,
            isLoading = vmState.isLoading,
            error = vmState.error,
            resendButton = ButtonUiState(
                text = if (vmState.resendSecondsLeft > 0) {
                    UiText(
                        Res.string.delete_account_resend_in,
                        vmState.resendSecondsLeft.toString(),
                    )
                } else {
                    UiText(Res.string.delete_account_resend)
                },
                enabled = vmState.resendSecondsLeft == 0 && !vmState.isLoading,
            ),
            deleteButton = ButtonUiState(
                text = UiText(Res.string.delete_account_confirm_action),
                enabled = vmState.codeDigits.length == DeleteAccountVmState.CODE_LENGTH &&
                    !vmState.isLoading &&
                    phone.isNotBlank(),
            ),
        )

    private fun formatPhone(phone: String): String {
        val digits = phone.removePrefix("+992")
        if (digits.length != 9) return phone
        return "+992 $digits"
    }
}
