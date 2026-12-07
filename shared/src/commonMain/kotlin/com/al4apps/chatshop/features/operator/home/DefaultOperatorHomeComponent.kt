package com.al4apps.chatshop.features.operator.home

import com.al4apps.chatshop.core.arch.CoroutineFeature
import com.al4apps.chatshop.core.arch.StateStore
import com.al4apps.chatshop.core.session.SessionManager
import com.al4apps.chatshop.di.AppGraph
import com.al4apps.chatshop.di.PlatformDeps
import com.al4apps.chatshop.features.operator.admin.DefaultOperatorAdminComponent
import com.al4apps.chatshop.features.operator.clientinfo.DefaultOperatorClientInfoComponent
import com.al4apps.chatshop.features.operator.dialog.DefaultOperatorDialogComponent
import com.al4apps.chatshop.features.operator.data.OperatorListKind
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
import com.arkivanov.decompose.router.stack.pop
import com.arkivanov.decompose.router.stack.pushNew
import com.arkivanov.decompose.router.stack.replaceAll
import com.arkivanov.decompose.value.Value
import com.arkivanov.essenty.lifecycle.doOnDestroy
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.serialization.Serializable

class DefaultOperatorHomeComponent(
    componentContext: ComponentContext,
    private val appGraph: AppGraph,
    platform: PlatformDeps,
    private val sessionManager: SessionManager,
    private val permissions: Set<Permission>,
    private val currentVersionCode: Int,
    private val onCheckUpdate: () -> Unit,
    private val onLogout: () -> Unit,
    private val onForbidden: () -> Unit,
    private val assembler: OperatorHomeAssembler = OperatorHomeAssembler(),
) : OperatorHomeComponent, ComponentContext by componentContext {

    private val scope = CoroutineFeature.attachedTo(lifecycle)
    private val navigation = StackNavigation<Config>()

    /** Сессионные сервисы: создаются вместе с Home и закрываются при его уничтожении. */
    private val graph = OperatorHomeGraph(app = appGraph, platform = platform)

    private val canAdmin: Boolean = permissions.any { permission -> permission in ADMIN_PERMISSIONS }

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
        handleBackButton = true,
        childFactory = ::createChild,
    )

    override val uiState: StateFlow<OperatorHomeUiState> = combine(
        vm.state,
        graph.dialogsStores.queue.state,
        graph.dialogsStores.mine.state,
    ) { local, queue, mine ->
        assembler.assemble(tab = local.selectedTab, queue = queue, mine = mine)
    }.stateIn(
        scope = scope,
        started = SharingStarted.Eagerly,
        initialValue = assembler.assemble(
            tab = vm.value.selectedTab,
            queue = graph.dialogsStores.queue.state.value,
            mine = graph.dialogsStores.mine.state.value,
        ),
    )

    init {
        lifecycle.doOnDestroy { graph.close() }
        graph.setActiveList(activeListFor(vm.value.selectedTab))
        graph.operatorSyncService.syncListsOnce()
    }

    override fun onTabSelected(tab: OperatorHomeTab) {
        if (vm.value.selectedTab == tab) return
        vm.update { it.copy(selectedTab = tab) }
        graph.setActiveList(activeListFor(tab))
        navigation.replaceAll(configFor(tab))
    }

    private fun activeListFor(tab: OperatorHomeTab): OperatorListKind? = when (tab) {
        OperatorHomeTab.QUEUE -> OperatorListKind.QUEUE
        OperatorHomeTab.MINE -> OperatorListKind.MINE
        OperatorHomeTab.PROFILE -> null
    }

    private fun openDialog(dialogId: String) {
        val alreadyOpen = stack.value.items.any { child ->
            val configuration = child.configuration
            configuration is Config.Dialog && configuration.dialogId == dialogId
        }
        if (alreadyOpen) return
        navigation.pushNew(Config.Dialog(dialogId))
    }

    private fun createChild(config: Config, context: ComponentContext): OperatorHomeComponent.Child =
        when (config) {
            Config.Queue -> OperatorHomeComponent.Child.Queue(
                DefaultOperatorQueueComponent(
                    componentContext = context,
                    store = graph.dialogsStores.queue,
                    operatorApi = appGraph.operatorApi,
                    dialogsRepository = appGraph.dialogsRepository,
                    onDialogSelected = ::openDialog,
                    onForbidden = onForbidden,
                    onGoToMineCallback = { onTabSelected(OperatorHomeTab.MINE) },
                ),
            )

            Config.Mine -> OperatorHomeComponent.Child.Mine(
                DefaultOperatorMineComponent(
                    componentContext = context,
                    stores = graph.dialogsStores,
                    onDialogSelected = ::openDialog,
                ),
            )

            Config.Profile -> OperatorHomeComponent.Child.Profile(
                DefaultOperatorProfileComponent(
                    componentContext = context,
                    sessionManager = sessionManager,
                    operatorApi = appGraph.operatorApi,
                    permissions = permissions,
                    currentVersionCode = currentVersionCode,
                    onAdminClickCallback = { navigation.pushNew(Config.Admin) },
                    onCheckUpdateClick = onCheckUpdate,
                    onLogoutCallback = onLogout,
                    onForbidden = onForbidden,
                ),
            )

            is Config.Dialog -> OperatorHomeComponent.Child.Dialog(
                DefaultOperatorDialogComponent(
                    componentContext = context,
                    dialogId = config.dialogId,
                    deps = graph.dialogDeps,
                    onForbidden = onForbidden,
                    onBackClick = navigation::pop,
                    onClientInfoClick = {
                        navigation.pushNew(Config.ClientInfo(config.dialogId))
                    },
                ),
            )

            is Config.ClientInfo -> OperatorHomeComponent.Child.ClientInfo(
                DefaultOperatorClientInfoComponent(
                    componentContext = context,
                    dialogId = config.dialogId,
                    dialogsRepository = appGraph.dialogsRepository,
                    adminApi = appGraph.adminApi,
                    canAdmin = canAdmin,
                    onBackClick = navigation::pop,
                ),
            )

            Config.Admin -> OperatorHomeComponent.Child.Admin(
                DefaultOperatorAdminComponent(
                    componentContext = context,
                    adminApi = appGraph.adminApi,
                    currentUserId = sessionManager.currentUser?.userId,
                    canAdmin = canAdmin,
                    onExit = navigation::pop,
                ),
            )
        }

    private fun configFor(tab: OperatorHomeTab): Config = when (tab) {
        OperatorHomeTab.QUEUE -> Config.Queue
        OperatorHomeTab.MINE -> Config.Mine
        OperatorHomeTab.PROFILE -> Config.Profile
    }

    private companion object {
        val ADMIN_PERMISSIONS = setOf(
            Permission.ADMIN_OPERATORS,
            Permission.ADMIN_USERS,
            Permission.ADMIN_MAINTENANCE,
        )
    }

    @Serializable
    private sealed interface Config {

        @Serializable
        data object Queue : Config

        @Serializable
        data object Mine : Config

        @Serializable
        data object Profile : Config

        @Serializable
        data class Dialog(val dialogId: String) : Config

        @Serializable
        data class ClientInfo(val dialogId: String) : Config

        @Serializable
        data object Admin : Config
    }
}
