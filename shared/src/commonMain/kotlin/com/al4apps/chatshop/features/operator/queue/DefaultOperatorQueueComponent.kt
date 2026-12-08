package com.al4apps.chatshop.features.operator.queue

import com.al4apps.chatshop.core.arch.CoroutineFeature
import com.al4apps.chatshop.core.arch.StateStore
import com.al4apps.chatshop.core.network.AppResult
import com.al4apps.chatshop.core.ui.UiText
import com.al4apps.chatshop.core.ui.toUiText
import chatshop.shared.generated.resources.Res
import chatshop.shared.generated.resources.operator_dialog_own
import chatshop.shared.generated.resources.operator_dialog_taken
import chatshop.shared.generated.resources.operator_limit_reached
import com.al4apps.chatshop.features.chats.data.toDomainOrNull
import com.al4apps.chatshop.features.chats.domain.DialogsRepository
import com.al4apps.chatshop.features.operator.data.DialogListQuery
import com.al4apps.chatshop.features.operator.data.OperatorApi
import com.al4apps.chatshop.features.operator.data.OperatorDialogsStore
import com.al4apps.chatshop.features.operator.domain.OperatorError
import com.al4apps.chatshop.features.operator.domain.OperatorErrorKind
import com.al4apps.chatshop.features.operator.queue.model.QueueUiState
import com.al4apps.chatshop.features.operator.queue.model.QueueVmState
import com.arkivanov.decompose.ComponentContext
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DefaultOperatorQueueComponent(
    componentContext: ComponentContext,
    private val store: OperatorDialogsStore,
    private val operatorApi: OperatorApi,
    private val dialogsRepository: DialogsRepository,
    private val onDialogSelected: (String) -> Unit,
    private val onForbidden: () -> Unit,
    private val onGoToMineCallback: () -> Unit,
    private val assembler: QueueAssembler = QueueAssembler(),
) : OperatorQueueComponent, ComponentContext by componentContext {

    private val scope = CoroutineFeature.attachedTo(lifecycle)

    private val vm = StateStore(
        stateKeeper = stateKeeper,
        key = "OperatorQueueVmState",
        serializer = QueueVmState.serializer(),
        // После пересоздания таба восстанавливаем поиск и фильтр из запроса стора,
        // иначе поле пустое, а список остаётся отфильтрованным.
        initialState = {
            val query = store.state.value.query
            QueueVmState(
                searchQuery = query?.query.orEmpty(),
                hideBlocked = query?.hideBlocked == true,
                draftHideBlocked = query?.hideBlocked == true,
            )
        },
    )

    private val actionError = MutableStateFlow<UiText?>(null)
    private var searchJob: Job? = null

    override val uiState: StateFlow<QueueUiState> = combine(
        vm.state,
        store.state,
        actionError,
    ) { local, list, error ->
        assembler.assemble(vmState = local, list = list, actionError = error)
    }.stateIn(
        scope = scope,
        started = SharingStarted.Eagerly,
        initialValue = assembler.assemble(
            vmState = vm.value,
            list = store.state.value,
            actionError = null,
        ),
    )

    init {
        if (store.state.value.items.isEmpty() && !store.state.value.isLoading) {
            reload()
        }
    }

    override fun onSearchQueryChange(query: String) {
        vm.update { it.copy(searchQuery = query) }
        searchJob?.cancel()
        searchJob = scope.launch {
            delay(SEARCH_DEBOUNCE_MS)
            if (query.isBlank() || query.length >= MIN_QUERY_LENGTH) {
                reload()
            }
        }
    }

    override fun onFilterClick() {
        vm.update { it.copy(isFilterSheetVisible = true, draftHideBlocked = it.hideBlocked) }
    }

    override fun onFilterDraftChange(hideBlocked: Boolean) {
        vm.update { it.copy(draftHideBlocked = hideBlocked) }
    }

    override fun onFilterApply() {
        vm.update { it.copy(hideBlocked = it.draftHideBlocked, isFilterSheetVisible = false) }
        reload()
    }

    override fun onFilterReset() {
        vm.update { it.copy(hideBlocked = false, draftHideBlocked = false, isFilterSheetVisible = false) }
        reload()
    }

    override fun onFilterDismiss() {
        vm.update { it.copy(isFilterSheetVisible = false) }
    }

    override fun onRetry() {
        actionError.value = null
        reload()
    }

    override fun onLoadMore() {
        store.loadMore()
    }

    override fun onDialogClick(dialogId: String) {
        scope.launch {
            when (val result = operatorApi.assign(dialogId)) {
                is AppResult.Failure -> {
                    actionError.value = result.error.toQueueMessage()
                    if (OperatorError.requiresProfileRefresh(result.error)) {
                        onForbidden()
                    }
                    store.refresh()
                }

                is AppResult.Success -> {
                    result.value.toDomainOrNull()?.let { dialog ->
                        dialogsRepository.upsertFromServer(listOf(dialog))
                    }
                    store.refresh()
                    onDialogSelected(dialogId)
                }
            }
        }
    }

    override fun onGoToMine() = onGoToMineCallback()

    private fun reload() {
        actionError.value = null
        store.load(currentQuery())
    }

    private fun currentQuery(): DialogListQuery {
        val local = vm.value
        return DialogListQuery.queue().copy(
            hideBlocked = local.hideBlocked.takeIf { it },
            query = local.searchQuery.takeIf { it.length >= MIN_QUERY_LENGTH },
        )
    }

    private fun com.al4apps.chatshop.core.network.AppError.toQueueMessage(): UiText =
        when (OperatorError.classify(this)) {
            OperatorErrorKind.AlreadyAssigned -> UiText(Res.string.operator_dialog_taken)
            OperatorErrorKind.LimitReached -> UiText(Res.string.operator_limit_reached)
            OperatorErrorKind.OwnDialog -> UiText(Res.string.operator_dialog_own)
            else -> this.toUiText()
        }

    private companion object {
        const val SEARCH_DEBOUNCE_MS = 300L
        const val MIN_QUERY_LENGTH = 2
    }
}
