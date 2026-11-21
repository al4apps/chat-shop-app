package com.al4apps.chatshop.features.operator.admin

import com.al4apps.chatshop.core.arch.CoroutineFeature
import com.al4apps.chatshop.core.network.AppError
import com.al4apps.chatshop.core.network.AppResult
import com.al4apps.chatshop.core.ui.UiText
import com.al4apps.chatshop.core.ui.toUiText
import com.al4apps.chatshop.features.operator.admin.model.OperatorAdminConfirmation
import com.al4apps.chatshop.features.operator.admin.model.OperatorAdminState
import com.al4apps.chatshop.features.operator.admin.model.OperatorAdminTab
import com.al4apps.chatshop.features.operator.admin.model.OperatorRowUi
import com.al4apps.chatshop.features.operator.admin.model.UserCardUi
import com.al4apps.chatshop.features.operator.admin.model.UserRowUi
import com.al4apps.chatshop.features.operator.data.AdminApi
import com.arkivanov.decompose.ComponentContext
import chatshop.shared.generated.resources.Res
import chatshop.shared.generated.resources.operator_admin_cleaned
import chatshop.shared.generated.resources.operator_admin_operator_added
import chatshop.shared.generated.resources.operator_reason_required
import chatshop.shared.generated.resources.operator_released_count
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class DefaultOperatorAdminComponent(
    componentContext: ComponentContext,
    private val adminApi: AdminApi,
    private val onBackClick: () -> Unit,
) : OperatorAdminComponent, ComponentContext by componentContext {

    private val scope = CoroutineFeature.attachedTo(lifecycle)
    private val mutableState = MutableStateFlow(OperatorAdminState())
    override val state: StateFlow<OperatorAdminState> = mutableState.asStateFlow()

    private var searchJob: Job? = null

    init {
        loadOperators()
    }

    override fun onBack() = onBackClick()

    override fun onTabSelected(tab: OperatorAdminTab) {
        mutableState.value = mutableState.value.copy(selectedTab = tab, error = null)
    }

    override fun onSearchQueryChange(query: String) {
        mutableState.value = mutableState.value.copy(query = query)
        searchJob?.cancel()
        searchJob = scope.launch {
            delay(SEARCH_DEBOUNCE_MS)
            if (query.length >= 2) {
                searchUsers(query)
            } else if (query.isEmpty()) {
                mutableState.value = mutableState.value.copy(users = emptyList(), selectedUser = null)
            }
        }
    }

    override fun onAddPhoneChange(value: String) {
        mutableState.value = mutableState.value.copy(addPhone = value)
    }

    override fun onAddOperator() {
        val phone = state.value.addPhone.trim()
        if (phone.isEmpty()) return
        scope.launch {
            mutableState.value = mutableState.value.copy(isLoading = true, error = null)
            when (val result = adminApi.createOperator(phone)) {
                is AppResult.Success -> {
                    mutableState.value = mutableState.value.copy(
                        isLoading = false,
                        addPhone = "",
                        message = UiText(Res.string.operator_admin_operator_added),
                    )
                    loadOperators()
                }
                is AppResult.Failure -> fail(result.error)
            }
        }
    }

    override fun onDemoteClick(operatorId: String) {
        val label = state.value.operators.firstOrNull { it.id == operatorId }?.label.orEmpty()
        mutableState.value = mutableState.value.copy(
            confirmation = OperatorAdminConfirmation.Demote(operatorId, label),
        )
    }

    override fun onUserClick(userId: String) {
        scope.launch {
            when (val result = adminApi.getUser(userId)) {
                is AppResult.Success -> {
                    mutableState.value = mutableState.value.copy(
                        selectedUser = UserCardUi(
                            id = result.value.id,
                            phone = result.value.phone,
                            displayName = result.value.displayName,
                            role = result.value.role,
                            isBlocked = result.value.isBlocked,
                            blockReason = result.value.blockReason,
                            blockedAt = result.value.blockedAt,
                            dialogsCount = result.value.dialogsCount,
                        ),
                    )
                }
                is AppResult.Failure -> fail(result.error)
            }
        }
    }

    override fun onBlockClick(userId: String) {
        mutableState.value = mutableState.value.copy(
            isBlockDialogVisible = true,
            blockTargetId = userId,
            blockReason = "",
        )
    }

    override fun onBlockReasonChange(value: String) {
        mutableState.value = mutableState.value.copy(blockReason = value)
    }

    override fun onBlockConfirm() {
        val id = state.value.blockTargetId ?: return
        val reason = state.value.blockReason.trim()
        if (reason.isEmpty()) {
            mutableState.value = mutableState.value.copy(
                error = UiText(Res.string.operator_reason_required),
            )
            return
        }
        scope.launch {
            when (val result = adminApi.blockUser(id, reason)) {
                is AppResult.Success -> {
                    mutableState.value = mutableState.value.copy(
                        isBlockDialogVisible = false,
                        blockTargetId = null,
                        blockReason = "",
                    )
                    onUserClick(id)
                }
                is AppResult.Failure -> fail(result.error)
            }
        }
    }

    override fun onBlockDismiss() {
        mutableState.value = mutableState.value.copy(
            isBlockDialogVisible = false,
            blockTargetId = null,
            blockReason = "",
        )
    }

    override fun onUnblockClick(userId: String) {
        val label = state.value.selectedUser?.displayName ?: state.value.selectedUser?.phone.orEmpty()
        mutableState.value = mutableState.value.copy(
            confirmation = OperatorAdminConfirmation.Unblock(userId, label),
        )
    }

    override fun onCleanupClick() {
        mutableState.value = mutableState.value.copy(
            confirmation = OperatorAdminConfirmation.Cleanup,
        )
    }

    override fun onConfirmAction() {
        when (val confirmation = state.value.confirmation) {
            null -> Unit
            is OperatorAdminConfirmation.Demote -> {
                mutableState.value = mutableState.value.copy(confirmation = null)
                demote(confirmation.operatorId)
            }
            is OperatorAdminConfirmation.Unblock -> {
                mutableState.value = mutableState.value.copy(confirmation = null)
                unblock(confirmation.userId)
            }
            OperatorAdminConfirmation.Cleanup -> {
                mutableState.value = mutableState.value.copy(confirmation = null)
                cleanup()
            }
        }
    }

    override fun onDismissConfirmation() {
        mutableState.value = mutableState.value.copy(confirmation = null)
    }

    private fun demote(operatorId: String) {
        scope.launch {
            when (val result = adminApi.deleteOperator(operatorId)) {
                is AppResult.Success -> {
                    mutableState.value = mutableState.value.copy(
                        message = UiText(
                            Res.string.operator_released_count,
                            result.value.released.toString(),
                        ),
                    )
                    loadOperators()
                }
                is AppResult.Failure -> fail(result.error)
            }
        }
    }

    private fun unblock(userId: String) {
        scope.launch {
            when (val result = adminApi.unblockUser(userId)) {
                is AppResult.Success -> onUserClick(userId)
                is AppResult.Failure -> fail(result.error)
            }
        }
    }

    private fun cleanup() {
        scope.launch {
            when (val result = adminApi.cleanupFiles()) {
                is AppResult.Success -> mutableState.value = mutableState.value.copy(
                    message = UiText(
                        Res.string.operator_admin_cleaned,
                        result.value.cleaned.toString(),
                    ),
                )
                is AppResult.Failure -> fail(result.error)
            }
        }
    }

    private fun loadOperators() {
        scope.launch {
            mutableState.value = mutableState.value.copy(isLoading = true, error = null)
            when (val result = adminApi.getOperators()) {
                is AppResult.Success -> mutableState.value = mutableState.value.copy(
                    isLoading = false,
                    operators = result.value.map { operator ->
                        OperatorRowUi(
                            id = operator.id,
                            label = operator.displayName ?: operator.phone,
                            assignedCount = operator.assignedCount,
                            lastSeenAt = operator.lastSeenAt,
                            isBlocked = operator.isBlocked,
                        )
                    },
                )
                is AppResult.Failure -> fail(result.error)
            }
        }
    }

    private fun searchUsers(query: String) {
        scope.launch {
            mutableState.value = mutableState.value.copy(isLoading = true, error = null)
            when (val result = adminApi.searchUsers(query)) {
                is AppResult.Success -> mutableState.value = mutableState.value.copy(
                    isLoading = false,
                    users = result.value.items.map { user ->
                        UserRowUi(
                            id = user.id,
                            label = user.displayName ?: user.phone,
                            role = user.role,
                            isBlocked = user.isBlocked,
                        )
                    },
                )
                is AppResult.Failure -> fail(result.error)
            }
        }
    }

    private fun fail(error: AppError) {
        mutableState.value = mutableState.value.copy(
            isLoading = false,
            error = error.toUiText(),
        )
    }

    private companion object {
        const val SEARCH_DEBOUNCE_MS = 300L
    }
}
