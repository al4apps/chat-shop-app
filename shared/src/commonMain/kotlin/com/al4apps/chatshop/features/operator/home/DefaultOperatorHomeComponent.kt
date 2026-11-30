package com.al4apps.chatshop.features.operator.home

import com.al4apps.chatshop.core.arch.CoroutineFeature
import com.al4apps.chatshop.core.arch.StateStore
import com.al4apps.chatshop.core.session.SessionManager
import com.al4apps.chatshop.features.chats.domain.DialogsRepository
import com.al4apps.chatshop.features.operator.data.OperatorApi
import com.al4apps.chatshop.features.operator.data.OperatorDialogsStores
import com.al4apps.chatshop.features.operator.domain.Permission
import com.al4apps.chatshop.features.operator.home.model.OperatorHomeTab
import com.al4apps.chatshop.features.operator.home.model.OperatorHomeUiState
import com.al4apps.chatshop.features.operator.home.model.OperatorHomeVmState
import com.al4apps.chatshop.features.operator.mine.DefaultOperatorMineComponent
import com.al4apps.chatshop.features.operator.profile.DefaultOperatorProfileComponent
import com.al4apps.chatshop.features.operator.queue.DefaultOperatorQueueComponent
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.router.stack.ChildStack
import com.arkivanov.decompose.router.stack.StackNavigation
import com.arkivanov.decompose.router.stack.childStack
import com.arkivanov.decompose.router.stack.replaceAll
import com.arkivanov.decompose.value.Value
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.serialization.Serializable

class DefaultOperatorHomeComponent(
    componentContext: ComponentContext,
    private val stores: OperatorDialogsStores,
    private val operatorApi: OperatorApi,
    private val dialogsRepository: DialogsRepository,
    private val sessionManager: SessionManager,
    private val permissions: Set<Permission>,
    private val currentVersionCode: Int,
    private val onDialogSelected: (String) -> Unit,
    private val onAdminClick: () -> Unit,
    private val onCheckUpdate: () -> Unit,
    private val onLogout: () -> Unit,
    private val onForbidden: () -> Unit,
    private val assembler: OperatorHomeAssembler = OperatorHomeAssembler(),
) : OperatorHomeComponent, ComponentContext by componentContext {

    private val scope = CoroutineFeature.attachedTo(lifecycle)
    private val navigation = StackNavigation<Config>()

    private val vm = StateStore(
        stateKeeper = stateKeeper,
        key = "OperatorHomeVmState",
        serializer = OperatorHomeVmState.serializer(),
        initialState = { OperatorHomeVmState() },
    )

    override val stack: Value<ChildStack<*, OperatorHomeComponent.Child>> = childStack(
        source = navigation,
        serializer = Config.serializer(),
        initialConfiguration = configFor(vm.value.selectedTab),
        handleBackButton = false,
        childFactory = ::createChild,
    )

    override val uiState: StateFlow<OperatorHomeUiState> = combine(
        vm.state,
        stores.queue.state,
        stores.mine.state,
    ) { local, queue, mine ->
        assembler.assemble(tab = local.selectedTab, queue = queue, mine = mine)
    }.stateIn(
        scope = scope,
        started = SharingStarted.Eagerly,
        initialValue = assembler.assemble(
            tab = vm.value.selectedTab,
            queue = stores.queue.state.value,
            mine = stores.mine.state.value,
        ),
    )

    override fun onTabSelected(tab: OperatorHomeTab) {
        if (vm.value.selectedTab == tab) return
        vm.update { it.copy(selectedTab = tab) }
        navigation.replaceAll(configFor(tab))
    }

    private fun createChild(config: Config, context: ComponentContext): OperatorHomeComponent.Child =
        when (config) {
            Config.Queue -> OperatorHomeComponent.Child.Queue(
                DefaultOperatorQueueComponent(
                    componentContext = context,
                    store = stores.queue,
                    operatorApi = operatorApi,
                    dialogsRepository = dialogsRepository,
                    onDialogSelected = onDialogSelected,
                    onForbidden = onForbidden,
                    onGoToMineCallback = { onTabSelected(OperatorHomeTab.MINE) },
                ),
            )

            Config.Mine -> OperatorHomeComponent.Child.Mine(
                DefaultOperatorMineComponent(
                    componentContext = context,
                    stores = stores,
                    onDialogSelected = onDialogSelected,
                ),
            )

            Config.Profile -> OperatorHomeComponent.Child.Profile(
                DefaultOperatorProfileComponent(
                    componentContext = context,
                    sessionManager = sessionManager,
                    operatorApi = operatorApi,
                    permissions = permissions,
                    currentVersionCode = currentVersionCode,
                    onAdminClickCallback = onAdminClick,
                    onCheckUpdateClick = onCheckUpdate,
                    onLogoutCallback = onLogout,
                    onForbidden = onForbidden,
                ),
            )
        }

    private fun configFor(tab: OperatorHomeTab): Config = when (tab) {
        OperatorHomeTab.QUEUE -> Config.Queue
        OperatorHomeTab.MINE -> Config.Mine
        OperatorHomeTab.PROFILE -> Config.Profile
    }

    @Serializable
    private sealed interface Config {

        @Serializable
        data object Queue : Config

        @Serializable
        data object Mine : Config

        @Serializable
        data object Profile : Config
    }
}
