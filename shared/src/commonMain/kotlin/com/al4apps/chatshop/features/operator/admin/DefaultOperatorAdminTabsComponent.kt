package com.al4apps.chatshop.features.operator.admin

import com.al4apps.chatshop.core.arch.CoroutineFeature
import com.al4apps.chatshop.core.arch.StateStore
import com.al4apps.chatshop.core.network.AppError
import com.al4apps.chatshop.core.network.AppResult
import com.al4apps.chatshop.core.ui.UiText
import com.al4apps.chatshop.core.ui.toUiText
import chatshop.shared.generated.resources.Res
import chatshop.shared.generated.resources.operator_admin_cleaned
import chatshop.shared.generated.resources.operator_admin_operator_added
import chatshop.shared.generated.resources.operator_released_count
import com.al4apps.chatshop.features.operator.admin.model.AdminConfirm
import com.al4apps.chatshop.features.operator.admin.model.AdminSheet
import com.al4apps.chatshop.features.operator.admin.model.AdminTabsUiState
import com.al4apps.chatshop.features.operator.admin.model.AdminTabsVmState
import com.al4apps.chatshop.features.operator.admin.model.OperatorAdminTab
import com.al4apps.chatshop.features.operator.admin.model.OperatorRowUi
import com.al4apps.chatshop.features.operator.admin.model.UserRowUi
import com.al4apps.chatshop.features.operator.data.AdminApi
import com.arkivanov.decompose.ComponentContext
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DefaultOperatorAdminTabsComponent(
    componentContext: ComponentContext,
    private val adminApi: AdminApi,
    private val currentUserId: String?,
    private val onBackClick: () -> Unit,
    private val onUserSelected: (String) -> Unit,
) : OperatorAdminTabsComponent, ComponentContext by componentContext {

    private val scope = CoroutineFeature.attachedTo(lifecycle)

    private val vm = StateStore(
        stateKeeper = stateKeeper,
        key = "OperatorAdminTabsVmState",
        serializer = AdminTabsVmState.serializer(),
        initialState = { AdminTabsVmState() },
    )

    private val local = MutableStateFlow(Local())
    private var searchJob: Job? = null

    override val uiState: StateFlow<AdminTabsUiState> = combine(vm.state, local) { state, current ->
        AdminTabsUiState(
            tab = state.tab,
            operators = current.operators,
            users = current.users,
            query = state.query,
            addPhone = state.addPhone,
            isLoading = current.isLoading,
            message = current.message,
            error = current.error,
            sheet = current.sheet,
            confirm = current.confirm,
        )
    }.stateIn(
        scope = scope,
        started = SharingStarted.Eagerly,
        initialValue = AdminTabsUiState(
            tab = vm.value.tab,
            operators = emptyList(),
            users = emptyList(),
            query = vm.value.query,
            addPhone = vm.value.addPhone,
            isLoading = true,
            message = null,
            error = null,
            sheet = null,
            confirm = null,
        ),
    )

    init {
        loadOperators()
        if (vm.value.query.length >= MIN_QUERY_LENGTH) {
            searchUsers(vm.value.query)
        }
    }

    override fun onBack() = onBackClick()

    override fun onTabSelected(tab: OperatorAdminTab) {
        vm.update { it.copy(tab = tab) }
        local.value = local.value.copy(error = null)
    }

    override fun onSearchQueryChange(query: String) {
        vm.update { it.copy(query = query) }
        searchJob?.cancel()
        searchJob = scope.launch {
            delay(SEARCH_DEBOUNCE_MS)
            when {
                query.length >= MIN_QUERY_LENGTH -> searchUsers(query)
                query.isEmpty() -> local.value = local.value.copy(users = emptyList())
            }
        }
    }

    override fun onAddPhoneChange(value: String) {
        vm.update { it.copy(addPhone = value) }
    }

    override fun onAddOperatorClick() {
        vm.update { it.copy(addPhone = "") }
        local.value = local.value.copy(sheet = AdminSheet.AddOperator, error = null)
    }

    override fun onAddOperatorConfirm() {
        val phone = vm.value.addPhone.trim()
        if (phone.isEmpty()) return
        local.value = local.value.copy(isLoading = true, error = null)
        scope.launch {
            when (val result = adminApi.createOperator(phone)) {
                is AppResult.Success -> {
                    local.value = local.value.copy(
                        isLoading = false,
                        sheet = null,
                        message = UiText(Res.string.operator_admin_operator_added),
                    )
                    vm.update { it.copy(addPhone = "") }
                    loadOperators()
                }

                is AppResult.Failure -> fail(result.error)
            }
        }
    }

    override fun onOperatorMenuClick(operatorId: String, label: String) {
        local.value = local.value.copy(sheet = AdminSheet.OperatorActions(operatorId, label))
    }

    override fun onDemoteClick(operatorId: String, label: String) {
        local.value = local.value.copy(sheet = null, confirm = AdminConfirm.Demote(operatorId, label))
    }

    override fun onUserClick(userId: String) {
        onUserSelected(userId)
    }

    override fun onCleanupClick() {
        local.value = local.value.copy(confirm = AdminConfirm.Cleanup)
    }

    override fun onCleanupConfirm() {
        local.value = local.value.copy(confirm = null, isLoading = true, error = null)
        scope.launch {
            when (val result = adminApi.cleanupFiles()) {
                is AppResult.Success -> local.value = local.value.copy(
                    isLoading = false,
                    message = UiText(Res.string.operator_admin_cleaned, result.value.cleaned.toString()),
                )

                is AppResult.Failure -> fail(result.error)
            }
        }
    }

    override fun onConfirmAction() {
        when (val confirm = local.value.confirm) {
            is AdminConfirm.Demote -> {
                local.value = local.value.copy(confirm = null)
                demote(confirm.operatorId)
            }

            AdminConfirm.Cleanup -> onCleanupConfirm()
            null -> Unit
        }
    }

    override fun onSheetDismiss() {
        local.value = local.value.copy(sheet = null)
    }

    override fun onConfirmDismiss() {
        local.value = local.value.copy(confirm = null)
    }

    private fun loadOperators() {
        scope.launch {
            local.value = local.value.copy(isLoading = true)
            when (val result = adminApi.getOperators()) {
                is AppResult.Success -> local.value = local.value.copy(
                    isLoading = false,
                    operators = result.value.map { operator ->
                        OperatorRowUi(
                            id = operator.id,
                            label = operator.displayName?.takeIf { it.isNotBlank() } ?: operator.phone,
                            assignedCount = operator.assignedCount,
                            lastSeenAt = operator.lastSeenAt?.formatAdminDate(),
                            isBlocked = operator.isBlocked,
                            isSelf = operator.id == currentUserId,
                        )
                    },
                )

                is AppResult.Failure -> fail(result.error)
            }
        }
    }

    private fun searchUsers(query: String) {
        scope.launch {
            local.value = local.value.copy(isLoading = true, error = null)
            when (val result = adminApi.searchUsers(query)) {
                is AppResult.Success -> local.value = local.value.copy(
                    isLoading = false,
                    users = result.value.items.map { user ->
                        UserRowUi(
                            id = user.id,
                            label = user.displayName?.takeIf { it.isNotBlank() } ?: user.phone,
                            role = user.role,
                            isBlocked = user.isBlocked,
                        )
                    },
                )

                is AppResult.Failure -> fail(result.error)
            }
        }
    }

    private fun demote(operatorId: String) {
        scope.launch {
            local.value = local.value.copy(isLoading = true, error = null)
            when (val result = adminApi.deleteOperator(operatorId)) {
                is AppResult.Success -> {
                    local.value = local.value.copy(
                        isLoading = false,
                        message = UiText(Res.string.operator_released_count, result.value.released.toString()),
                    )
                    loadOperators()
                }

                is AppResult.Failure -> fail(result.error)
            }
        }
    }

    private fun fail(error: AppError) {
        local.value = local.value.copy(isLoading = false, error = error.toUiText())
    }

    private data class Local(
        val operators: List<OperatorRowUi> = emptyList(),
        val users: List<UserRowUi> = emptyList(),
        val isLoading: Boolean = false,
        val message: UiText? = null,
        val error: UiText? = null,
        val sheet: AdminSheet? = null,
        val confirm: AdminConfirm? = null,
    )

    private companion object {
        const val SEARCH_DEBOUNCE_MS = 300L
        const val MIN_QUERY_LENGTH = 2
    }
}
