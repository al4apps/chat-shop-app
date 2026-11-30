package com.al4apps.chatshop.features.operator.mine

import com.al4apps.chatshop.core.arch.CoroutineFeature
import com.al4apps.chatshop.core.arch.StateStore
import com.al4apps.chatshop.features.operator.data.DialogListQuery
import com.al4apps.chatshop.features.operator.data.OperatorDialogsStore
import com.al4apps.chatshop.features.operator.data.OperatorDialogsStores
import com.al4apps.chatshop.features.operator.mine.model.MineUiState
import com.al4apps.chatshop.features.operator.mine.model.MineVmState
import com.arkivanov.decompose.ComponentContext
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

class DefaultOperatorMineComponent(
    componentContext: ComponentContext,
    stores: OperatorDialogsStores,
    private val onDialogSelected: (String) -> Unit,
    private val assembler: MineAssembler = MineAssembler(),
) : OperatorMineComponent, ComponentContext by componentContext {

    private val activeStore: OperatorDialogsStore = stores.mine
    private val historyStore: OperatorDialogsStore = stores.history

    private val vm = StateStore(
        stateKeeper = stateKeeper,
        key = "OperatorMineVmState",
        serializer = MineVmState.serializer(),
        initialState = { MineVmState() },
    )

    override val uiState: StateFlow<MineUiState> = combine(
        vm.state,
        activeStore.state,
        historyStore.state,
    ) { local, active, history ->
        assembler.assemble(vmState = local, active = active, history = history)
    }.stateIn(
        scope = CoroutineFeature.attachedTo(lifecycle),
        started = SharingStarted.Eagerly,
        initialValue = assembler.assemble(
            vmState = vm.value,
            active = activeStore.state.value,
            history = historyStore.state.value,
        ),
    )

    init {
        if (activeStore.state.value.items.isEmpty() && !activeStore.state.value.isLoading) {
            activeStore.load(DialogListQuery.active())
        }
        if (vm.value.historyLoaded && historyStore.state.value.items.isEmpty()) {
            historyStore.load(DialogListQuery.history())
        }
    }

    override fun onPageSelected(page: Int) {
        vm.update { it.copy(page = page) }
        if (page == HISTORY_PAGE && !vm.value.historyLoaded) {
            vm.update { it.copy(historyLoaded = true) }
            historyStore.load(DialogListQuery.history())
        }
    }

    override fun onRetry(page: Int) {
        if (page == HISTORY_PAGE) {
            historyStore.load(DialogListQuery.history())
        } else {
            activeStore.load(DialogListQuery.active())
        }
    }

    override fun onLoadMore(page: Int) {
        if (page == HISTORY_PAGE) historyStore.loadMore() else activeStore.loadMore()
    }

    override fun onDialogClick(dialogId: String) {
        onDialogSelected(dialogId)
    }

    private companion object {
        const val HISTORY_PAGE = 1
    }
}
