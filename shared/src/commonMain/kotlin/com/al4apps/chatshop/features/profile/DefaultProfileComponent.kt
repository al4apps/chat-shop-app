package com.al4apps.chatshop.features.profile

import com.al4apps.chatshop.core.arch.CoroutineFeature
import com.al4apps.chatshop.core.arch.StateStore
import com.al4apps.chatshop.core.network.AppResult
import com.al4apps.chatshop.core.session.SessionManager
import com.al4apps.chatshop.core.ui.UiText
import com.al4apps.chatshop.core.ui.toUiText
import com.al4apps.chatshop.features.auth.domain.AuthInteractor
import com.al4apps.chatshop.features.profile.model.ProfileOverlay
import com.al4apps.chatshop.features.profile.model.ProfileUiState
import com.al4apps.chatshop.features.profile.model.ProfileVmState
import com.arkivanov.decompose.ComponentContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DefaultProfileComponent(
    componentContext: ComponentContext,
    private val sessionManager: SessionManager,
    private val authInteractor: AuthInteractor,
    private val onBackClick: () -> Unit,
    private val onDeleteAccount: (() -> Unit)? = null,
    private val assembler: ProfileAssembler = ProfileAssembler(),
) : ProfileComponent, ComponentContext by componentContext {

    private val scope = CoroutineFeature.attachedTo(lifecycle)

    private val vm = StateStore(
        stateKeeper = stateKeeper,
        key = "ProfileVmState",
        serializer = ProfileVmState.serializer(),
        initialState = { ProfileVmState() },
    )

    private val feedback = MutableStateFlow(Feedback())

    override val uiState: StateFlow<ProfileUiState> = combine(
        sessionManager.user,
        vm.state,
        feedback,
    ) { user, localVm, localFeedback ->
        assembler.assemble(
            user = user,
            vmState = localVm,
            canDeleteAccount = user?.canDeleteAccount == true && onDeleteAccount != null,
            overlay = localFeedback.overlay,
            isSaving = localFeedback.isSaving,
            error = localFeedback.error,
        )
    }.stateIn(
        scope = scope,
        started = SharingStarted.Eagerly,
        initialValue = assembler.assemble(
            user = sessionManager.currentUser,
            vmState = vm.value,
            canDeleteAccount = sessionManager.currentUser?.canDeleteAccount == true &&
                onDeleteAccount != null,
            overlay = null,
            isSaving = false,
            error = null,
        ),
    )

    init {
        // Профиль — единственное место, где клиент гарантированно видит свой номер и имя,
        // поэтому перечитываем /me при открытии экрана.
        scope.launch { authInteractor.refreshProfile() }
    }

    override fun onBack() = onBackClick()

    override fun onNameClick() {
        val name = sessionManager.currentUser?.displayName.orEmpty()
        vm.update { it.copy(nameDraft = name) }
        feedback.value = feedback.value.copy(overlay = ProfileOverlay.NameEditor, error = null)
    }

    override fun onNameDraftChange(value: String) {
        vm.update { it.copy(nameDraft = value) }
    }

    override fun onNameSave() {
        val value = vm.value.nameDraft.orEmpty().trim()
        feedback.value = feedback.value.copy(isSaving = true, error = null)
        scope.launch {
            when (val result = authInteractor.updateDisplayName(value.takeIf { it.isNotBlank() })) {
                is AppResult.Success -> {
                    feedback.value = feedback.value.copy(isSaving = false, overlay = null)
                    vm.update { it.copy(nameDraft = null) }
                }

                is AppResult.Failure -> feedback.value = feedback.value.copy(
                    isSaving = false,
                    error = result.error.toUiText(),
                )
            }
        }
    }

    override fun onOverlayDismiss() {
        feedback.value = feedback.value.copy(overlay = null)
    }

    override fun onLogoutClick() {
        feedback.value = feedback.value.copy(overlay = ProfileOverlay.ConfirmLogout)
    }

    override fun onLogoutConfirm() {
        feedback.value = feedback.value.copy(overlay = null)
        scope.launch { authInteractor.logout() }
    }

    override fun onDeleteClick() {
        if (sessionManager.currentUser?.canDeleteAccount != true || onDeleteAccount == null) return
        feedback.value = feedback.value.copy(overlay = ProfileOverlay.ConfirmDelete)
    }

    override fun onDeleteConfirm() {
        feedback.value = feedback.value.copy(overlay = null)
        onDeleteAccount?.invoke()
    }

    private data class Feedback(
        val overlay: ProfileOverlay? = null,
        val isSaving: Boolean = false,
        val error: UiText? = null,
    )
}
