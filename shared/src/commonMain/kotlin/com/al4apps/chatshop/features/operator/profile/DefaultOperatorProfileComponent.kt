package com.al4apps.chatshop.features.operator.profile

import com.al4apps.chatshop.core.arch.CoroutineFeature
import com.al4apps.chatshop.core.network.AppResult
import com.al4apps.chatshop.core.session.SessionManager
import com.al4apps.chatshop.core.ui.UiText
import com.al4apps.chatshop.core.ui.toUiText
import chatshop.shared.generated.resources.Res
import chatshop.shared.generated.resources.operator_released_count
import com.al4apps.chatshop.features.operator.data.OperatorApi
import com.al4apps.chatshop.features.operator.domain.OperatorError
import com.al4apps.chatshop.features.operator.domain.Permission
import com.al4apps.chatshop.features.operator.profile.model.ProfileUiState
import com.arkivanov.decompose.ComponentContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DefaultOperatorProfileComponent(
    componentContext: ComponentContext,
    sessionManager: SessionManager,
    private val operatorApi: OperatorApi,
    permissions: Set<Permission>,
    currentVersionCode: Int,
    private val onAdminClickCallback: () -> Unit,
    private val onCheckUpdateClick: () -> Unit,
    private val onLogoutCallback: () -> Unit,
    private val onForbidden: () -> Unit,
    private val assembler: ProfileAssembler = ProfileAssembler(),
) : OperatorProfileComponent, ComponentContext by componentContext {

    private val scope = CoroutineFeature.attachedTo(lifecycle)
    private val feedback = MutableStateFlow(ProfileFeedback())
    private val canAdmin = permissions.any { it in ADMIN_PERMISSIONS }
    private val versionCode = currentVersionCode.toString()

    override val uiState: StateFlow<ProfileUiState> = combine(
        sessionManager.user,
        feedback,
    ) { user, local ->
        assembler.assemble(
            user = user,
            canAdmin = canAdmin,
            versionCode = versionCode,
            isEndShiftDialogVisible = local.showEndShiftConfirm,
            isWorking = local.isWorking,
            message = local.message,
            error = local.error,
        )
    }.stateIn(
        scope = scope,
        started = SharingStarted.Eagerly,
        initialValue = assembler.assemble(
            user = sessionManager.currentUser,
            canAdmin = canAdmin,
            versionCode = versionCode,
            isEndShiftDialogVisible = false,
            isWorking = false,
            message = null,
            error = null,
        ),
    )

    override fun onEndShift() {
        feedback.value = feedback.value.copy(showEndShiftConfirm = true)
    }

    override fun onEndShiftConfirm() {
        feedback.value = feedback.value.copy(showEndShiftConfirm = false, isWorking = true, error = null)
        scope.launch {
            when (val result = operatorApi.releaseAll()) {
                is AppResult.Success -> feedback.value = ProfileFeedback(
                    message = UiText(Res.string.operator_released_count, result.value.released.toString()),
                )

                is AppResult.Failure -> {
                    feedback.value = feedback.value.copy(
                        isWorking = false,
                        error = result.error.toUiText(),
                    )
                    if (OperatorError.requiresProfileRefresh(result.error)) onForbidden()
                }
            }
        }
    }

    override fun onEndShiftDismiss() {
        feedback.value = feedback.value.copy(showEndShiftConfirm = false)
    }

    override fun onAdminClick() {
        if (canAdmin) onAdminClickCallback()
    }

    override fun onCheckUpdate() {
        onCheckUpdateClick()
    }

    override fun onLogout() {
        onLogoutCallback()
    }

    private companion object {
        val ADMIN_PERMISSIONS = setOf(
            Permission.ADMIN_OPERATORS,
            Permission.ADMIN_USERS,
            Permission.ADMIN_MAINTENANCE,
        )
    }
}
