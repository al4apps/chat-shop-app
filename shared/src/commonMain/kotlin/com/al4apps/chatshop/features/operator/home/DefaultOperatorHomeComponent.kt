package com.al4apps.chatshop.features.operator.home

import com.al4apps.chatshop.core.arch.CoroutineFeature
import com.al4apps.chatshop.core.arch.StateStore
import com.al4apps.chatshop.core.network.AppError
import com.al4apps.chatshop.core.network.AppResult
import com.al4apps.chatshop.core.ui.UiText
import chatshop.shared.generated.resources.Res
import chatshop.shared.generated.resources.operator_released_count
import com.al4apps.chatshop.features.chats.data.toDomainOrNull
import com.al4apps.chatshop.features.chats.domain.DialogsRepository
import com.al4apps.chatshop.features.operator.data.DialogListQuery
import com.al4apps.chatshop.features.operator.data.OperatorApi
import com.al4apps.chatshop.features.operator.data.OperatorDialogsStores
import com.al4apps.chatshop.features.operator.data.OperatorDialogsStore
import com.al4apps.chatshop.features.operator.domain.OperatorError
import com.al4apps.chatshop.features.operator.domain.Permission
import com.al4apps.chatshop.features.operator.home.model.OperatorHomeUiState
import com.al4apps.chatshop.features.operator.home.model.OperatorHomeVmState
import com.al4apps.chatshop.features.operator.home.model.OperatorTab
import com.al4apps.chatshop.services.sync.OperatorSyncService
import com.arkivanov.decompose.ComponentContext
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DefaultOperatorHomeComponent(
    componentContext: ComponentContext,
    private val stores: OperatorDialogsStores,
    private val operatorApi: OperatorApi,
    private val dialogsRepository: DialogsRepository,
    private val syncService: OperatorSyncService,
    permissions: Set<Permission>,
    private val onDialogSelected: (String) -> Unit,
    private val onAdminClickCallback: () -> Unit,
    private val onLogoutCallback: () -> Unit,
    private val onForbidden: () -> Unit,
    private val assembler: OperatorHomeAssembler = OperatorHomeAssembler(),
) : OperatorHomeComponent, ComponentContext by componentContext {

    private val scope = CoroutineFeature.attachedTo(lifecycle)

    private val store = StateStore(
        stateKeeper = stateKeeper,
        key = "OperatorHomeVmState",
        serializer = OperatorHomeVmState.serializer(),
        initialState = { OperatorHomeVmState() },
    )

    private val feedback = MutableStateFlow(Feedback())
    private var searchJob: Job? = null

    override val canAdmin: Boolean = permissions.any { it in ADMIN_PERMISSIONS }

    override val uiState: StateFlow<OperatorHomeUiState> = combine(
        store.state,
        stores.queue.state,
        stores.mine.state,
        stores.history.state,
        feedback,
    ) { vmState, queue, mine, history, localFeedback ->
        assembler.assemble(
            vmState = vmState,
            queue = queue,
            mine = mine,
            history = history,
            canAdmin = canAdmin,
            actionError = localFeedback.error,
            shiftMessage = localFeedback.shiftMessage,
            isEndShiftDialogVisible = localFeedback.showShiftConfirm,
        )
    }.stateIn(
        scope = scope,
        started = SharingStarted.Eagerly,
        initialValue = assembler.assemble(
            vmState = store.value,
            queue = stores.queue.state.value,
            mine = stores.mine.state.value,
            history = stores.history.state.value,
            canAdmin = canAdmin,
            actionError = null,
            shiftMessage = null,
            isEndShiftDialogVisible = false,
        ),
    )

    init {
        reloadSelected()
    }

    override fun onTabSelected(tab: OperatorTab) {
        store.update { it.copy(selectedTab = tab) }
        reloadSelected()
    }

    override fun onSearchQueryChange(query: String) {
        store.update { it.copy(searchQuery = query) }
        searchJob?.cancel()
        searchJob = scope.launch {
            delay(SEARCH_DEBOUNCE_MS)
            if (query.isBlank() || query.length >= MIN_QUERY_LENGTH) {
                reloadSelected()
            }
        }
    }

    override fun onBlockedFilterToggle() {
        store.update { it.copy(blockedOnly = !it.blockedOnly) }
        reloadSelected()
    }

    override fun onRefresh() {
        feedback.value = feedback.value.copy(error = null)
        syncService.syncListsOnce()
        currentStore().refresh(currentQuery())
    }

    override fun onLoadMore() {
        currentStore().loadMore()
    }

    override fun onTakeClick(dialogId: String) {
        scope.launch {
            when (val result = operatorApi.assign(dialogId)) {
                is AppResult.Failure -> handleError(result.error)
                is AppResult.Success -> {
                    result.value.toDomainOrNull()?.let { dialog ->
                        dialogsRepository.upsertFromServer(listOf(dialog))
                    }
                    stores.queue.refresh()
                    onDialogSelected(dialogId)
                }
            }
        }
    }

    override fun onDialogClick(dialogId: String) {
        onDialogSelected(dialogId)
    }

    override fun onEndShift() {
        feedback.value = feedback.value.copy(showShiftConfirm = true)
    }

    override fun onEndShiftConfirm() {
        feedback.value = feedback.value.copy(showShiftConfirm = false)
        scope.launch {
            when (val result = operatorApi.releaseAll()) {
                is AppResult.Success -> {
                    feedback.value = Feedback(
                        shiftMessage = UiText(
                            Res.string.operator_released_count,
                            result.value.released.toString(),
                        ),
                    )
                    syncService.syncListsOnce()
                    reloadSelected()
                }
                is AppResult.Failure -> handleError(result.error)
            }
        }
    }

    override fun onEndShiftDismiss() {
        feedback.value = feedback.value.copy(showShiftConfirm = false)
    }

    override fun onAdminClick() {
        if (canAdmin) onAdminClickCallback()
    }

    override fun onLogout() {
        onLogoutCallback()
    }

    private fun currentQuery(): DialogListQuery {
        val vm = store.value
        return when (vm.selectedTab) {
            OperatorTab.QUEUE -> DialogListQuery.queue().withFilters(vm)
            OperatorTab.MINE -> DialogListQuery.active().withFilters(vm)
            OperatorTab.HISTORY -> DialogListQuery.history().withFilters(vm)
        }
    }

    private fun reloadSelected() {
        currentStore().load(currentQuery())
    }

    private fun DialogListQuery.withFilters(vm: OperatorHomeVmState): DialogListQuery = copy(
        blocked = vm.blockedOnly.takeIf { it },
        query = vm.searchQuery.takeIf { it.length >= MIN_QUERY_LENGTH },
    )

    private fun currentStore(): OperatorDialogsStore = when (store.value.selectedTab) {
        OperatorTab.QUEUE -> stores.queue
        OperatorTab.MINE -> stores.mine
        OperatorTab.HISTORY -> stores.history
    }

    private fun handleError(error: AppError) {
        feedback.value = feedback.value.copy(error = error)
        if (OperatorError.requiresProfileRefresh(error)) {
            onForbidden()
        }
    }

    private companion object {
        const val SEARCH_DEBOUNCE_MS = 300L
        const val MIN_QUERY_LENGTH = 2

        val ADMIN_PERMISSIONS = setOf(
            Permission.ADMIN_OPERATORS,
            Permission.ADMIN_USERS,
            Permission.ADMIN_MAINTENANCE,
        )
    }

    private data class Feedback(
        val error: AppError? = null,
        val shiftMessage: UiText? = null,
        val showShiftConfirm: Boolean = false,
    )
}
