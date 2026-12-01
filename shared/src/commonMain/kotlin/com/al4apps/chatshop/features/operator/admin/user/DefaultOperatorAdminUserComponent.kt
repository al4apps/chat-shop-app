package com.al4apps.chatshop.features.operator.admin.user

import com.al4apps.chatshop.core.arch.CoroutineFeature
import com.al4apps.chatshop.core.network.AppResult
import com.al4apps.chatshop.core.ui.UiText
import com.al4apps.chatshop.core.ui.toUiText
import chatshop.shared.generated.resources.Res
import chatshop.shared.generated.resources.operator_admin_promoted
import chatshop.shared.generated.resources.operator_reason_required
import com.al4apps.chatshop.features.operator.admin.formatAdminDateFull
import com.al4apps.chatshop.features.operator.admin.model.AdminUserUiState
import com.al4apps.chatshop.features.operator.admin.model.UserCardUi
import com.al4apps.chatshop.features.operator.data.AdminApi
import com.arkivanov.decompose.ComponentContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class DefaultOperatorAdminUserComponent(
    componentContext: ComponentContext,
    private val userId: String,
    private val adminApi: AdminApi,
    private val onBackClick: () -> Unit,
) : OperatorAdminUserComponent, ComponentContext by componentContext {

    private val scope = CoroutineFeature.attachedTo(lifecycle)
    private val mutableState = MutableStateFlow(AdminUserUiState())
    override val uiState: StateFlow<AdminUserUiState> = mutableState.asStateFlow()

    init {
        load()
    }

    override fun onBack() = onBackClick()

    override fun onBlockClick() {
        mutableState.value = mutableState.value.copy(isBlockSheetVisible = true, blockReason = "")
    }

    override fun onBlockReasonChange(value: String) {
        mutableState.value = mutableState.value.copy(blockReason = value)
    }

    override fun onBlockConfirm() {
        val reason = mutableState.value.blockReason.trim()
        if (reason.isEmpty()) {
            mutableState.value = mutableState.value.copy(error = UiText(Res.string.operator_reason_required))
            return
        }
        scope.launch {
            when (val result = adminApi.blockUser(userId, reason)) {
                is AppResult.Success -> {
                    mutableState.value = mutableState.value.copy(isBlockSheetVisible = false)
                    load()
                }

                is AppResult.Failure -> fail(result.error)
            }
        }
    }

    override fun onUnblockClick() {
        mutableState.value = mutableState.value.copy(isUnblockConfirmVisible = true)
    }

    override fun onUnblockConfirm() {
        mutableState.value = mutableState.value.copy(isUnblockConfirmVisible = false)
        scope.launch {
            when (val result = adminApi.unblockUser(userId)) {
                is AppResult.Success -> load()
                is AppResult.Failure -> fail(result.error)
            }
        }
    }

    override fun onDismissBlock() {
        mutableState.value = mutableState.value.copy(isBlockSheetVisible = false)
    }

    override fun onDismissUnblock() {
        mutableState.value = mutableState.value.copy(isUnblockConfirmVisible = false)
    }

    override fun onPromoteClick() {
        mutableState.value = mutableState.value.copy(isPromoteConfirmVisible = true)
    }

    override fun onPromoteConfirm() {
        val phone = mutableState.value.user?.phone ?: return
        mutableState.value = mutableState.value.copy(isPromoteConfirmVisible = false, message = null)
        scope.launch {
            when (val result = adminApi.createOperator(phone)) {
                is AppResult.Success -> {
                    mutableState.value = mutableState.value.copy(
                        message = UiText(Res.string.operator_admin_promoted),
                    )
                    load()
                }

                is AppResult.Failure -> fail(result.error)
            }
        }
    }

    override fun onPromoteDismiss() {
        mutableState.value = mutableState.value.copy(isPromoteConfirmVisible = false)
    }

    override fun onRetry() {
        mutableState.value = mutableState.value.copy(error = null)
        load()
    }

    private fun load() {
        scope.launch {
            mutableState.value = mutableState.value.copy(isLoading = true)
            when (val result = adminApi.getUser(userId)) {
                is AppResult.Success -> mutableState.value = mutableState.value.copy(
                    isLoading = false,
                    user = UserCardUi(
                        id = result.value.id,
                        phone = result.value.phone,
                        displayName = result.value.displayName,
                        role = result.value.role,
                        isBlocked = result.value.isBlocked,
                        blockReason = result.value.blockReason,
                        blockedAt = result.value.blockedAt,
                        dialogsCount = result.value.dialogsCount,
                        createdAt = result.value.createdAt.formatAdminDateFull(),
                    ),
                )

                is AppResult.Failure -> fail(result.error)
            }
        }
    }

    private fun fail(error: com.al4apps.chatshop.core.network.AppError) {
        mutableState.value = mutableState.value.copy(isLoading = false, error = error.toUiText())
    }
}
