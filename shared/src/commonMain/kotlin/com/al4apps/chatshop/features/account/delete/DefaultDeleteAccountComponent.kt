package com.al4apps.chatshop.features.account.delete

import chatshop.shared.generated.resources.Res
import chatshop.shared.generated.resources.delete_account_wrong_code
import com.al4apps.chatshop.core.arch.CoroutineFeature
import com.al4apps.chatshop.core.arch.StateStore
import com.al4apps.chatshop.core.network.AppResult
import com.al4apps.chatshop.core.session.SessionManager
import com.al4apps.chatshop.core.ui.UiText
import com.al4apps.chatshop.core.ui.toUiText
import com.al4apps.chatshop.features.account.delete.model.DeleteAccountUiState
import com.al4apps.chatshop.features.account.delete.model.DeleteAccountVmState
import com.al4apps.chatshop.features.account.domain.AccountInteractor
import com.arkivanov.decompose.ComponentContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DefaultDeleteAccountComponent(
    componentContext: ComponentContext,
    private val sessionManager: SessionManager,
    private val accountInteractor: AccountInteractor,
    private val onBack: () -> Unit,
    private val assembler: DeleteAccountAssembler = DeleteAccountAssembler(),
) : DeleteAccountComponent, ComponentContext by componentContext {

    private val scope = CoroutineFeature.attachedTo(lifecycle)

    private val vm = StateStore(
        stateKeeper = stateKeeper,
        key = "DeleteAccountVmState",
        serializer = DeleteAccountVmState.serializer(),
        initialState = { DeleteAccountVmState() },
    )

    private val phone: String = sessionManager.currentUser?.phone.orEmpty()

    override val uiState: StateFlow<DeleteAccountUiState> = vm.state
        .map { assembler.assemble(phone = phone, vmState = it) }
        .stateIn(
            scope = scope,
            started = SharingStarted.Eagerly,
            initialValue = assembler.assemble(phone = phone, vmState = vm.value),
        )

    init {
        if (phone.isNotBlank()) {
            requestCode()
        }
        scope.launch {
            while (true) {
                delay(1_000)
                vm.update { state ->
                    if (state.resendSecondsLeft > 0) {
                        state.copy(resendSecondsLeft = state.resendSecondsLeft - 1)
                    } else {
                        state
                    }
                }
            }
        }
    }

    override fun onCodeChange(input: String) {
        if (vm.value.isLoading) return
        val digits = input.filter(Char::isDigit).take(DeleteAccountVmState.CODE_LENGTH)
        vm.update { it.copy(codeDigits = digits, error = null) }
    }

    override fun onDeleteClick() {
        val state = vm.value
        if (state.codeDigits.length != DeleteAccountVmState.CODE_LENGTH || state.isLoading) return

        vm.update { it.copy(isLoading = true, error = null) }
        scope.launch {
            when (val result = accountInteractor.deleteAccount(state.codeDigits)) {
                is AppResult.Success -> vm.update { it.copy(isLoading = false) }

                is AppResult.Failure -> {
                    val error = if (result.error is com.al4apps.chatshop.core.network.AppError.Unauthorized) {
                        UiText(Res.string.delete_account_wrong_code)
                    } else {
                        result.error.toUiText()
                    }
                    vm.update {
                        it.copy(
                            isLoading = false,
                            codeDigits = "",
                            error = error,
                        )
                    }
                }
            }
        }
    }

    override fun onResendClick() {
        val state = vm.value
        if (state.resendSecondsLeft > 0 || state.isLoading) return
        requestCode()
    }

    override fun onBackClick() = onBack()

    private fun requestCode() {
        if (vm.value.isLoading) return
        vm.update { it.copy(isLoading = true, error = null) }
        scope.launch {
            when (val result = accountInteractor.requestDeletionCode()) {
                is AppResult.Success -> vm.update {
                    it.copy(
                        isLoading = false,
                        resendSecondsLeft = DeleteAccountVmState.RESEND_COOLDOWN_SECONDS,
                    )
                }

                is AppResult.Failure -> vm.update {
                    it.copy(isLoading = false, error = result.error.toUiText())
                }
            }
        }
    }
}
