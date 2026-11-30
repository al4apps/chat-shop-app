package com.al4apps.chatshop.features.operator.root

import com.al4apps.chatshop.core.arch.CoroutineFeature
import com.al4apps.chatshop.core.session.SessionManager
import com.al4apps.chatshop.core.session.SessionState
import com.al4apps.chatshop.features.chats.domain.DialogsRepository
import com.al4apps.chatshop.features.chats.domain.ChatsInteractor
import com.al4apps.chatshop.features.chats.domain.MessagesInteractor
import com.al4apps.chatshop.features.chats.data.ChatsApi
import com.al4apps.chatshop.core.media.ImagePicker
import com.al4apps.chatshop.core.media.AudioRecorder
import com.al4apps.chatshop.core.media.AudioPlayer
import com.al4apps.chatshop.services.sync.SyncService
import com.al4apps.chatshop.features.auth.DefaultAuthComponent
import com.al4apps.chatshop.features.auth.domain.AuthInteractor
import com.al4apps.chatshop.features.operator.admin.DefaultOperatorAdminComponent
import com.al4apps.chatshop.features.operator.data.AdminApi
import com.al4apps.chatshop.features.operator.data.AppVersionApi
import com.al4apps.chatshop.features.operator.data.OperatorApi
import com.al4apps.chatshop.features.operator.data.OperatorDialogsStores
import com.al4apps.chatshop.features.operator.data.OperatorSessionCleaner
import com.al4apps.chatshop.features.operator.data.dto.AppVersionDto
import com.al4apps.chatshop.features.operator.clientinfo.DefaultOperatorClientInfoComponent
import com.al4apps.chatshop.features.operator.dialog.DefaultOperatorDialogComponent
import com.al4apps.chatshop.features.operator.domain.Permission
import com.al4apps.chatshop.features.operator.domain.RolePermissions
import com.al4apps.chatshop.features.operator.home.DefaultOperatorHomeComponent
import com.al4apps.chatshop.services.sync.OperatorSyncService
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.router.stack.ChildStack
import com.arkivanov.decompose.router.stack.StackNavigation
import com.arkivanov.decompose.router.stack.childStack
import com.arkivanov.decompose.router.stack.pop
import com.arkivanov.decompose.router.stack.pushNew
import com.arkivanov.decompose.router.stack.replaceAll
import com.arkivanov.decompose.value.Value
import com.arkivanov.essenty.lifecycle.doOnResume
import com.arkivanov.essenty.lifecycle.doOnStop
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

class DefaultOperatorRootComponent(
    componentContext: ComponentContext,
    private val sessionManager: SessionManager,
    private val authInteractor: AuthInteractor,
    private val syncService: OperatorSyncService,
    private val dialogsStores: OperatorDialogsStores,
    private val operatorApi: OperatorApi,
    private val dialogsRepository: DialogsRepository,
    private val chatsInteractor: ChatsInteractor,
    private val messagesInteractor: MessagesInteractor,
    private val chatsApi: ChatsApi,
    private val imagePicker: ImagePicker,
    private val audioRecorder: AudioRecorder,
    private val audioPlayer: AudioPlayer,
    private val clientSyncService: SyncService,
    private val sessionCleaner: OperatorSessionCleaner,
    private val adminApi: AdminApi,
    private val appVersionApi: AppVersionApi,
    private val currentVersionCode: Int,
) : OperatorRootComponent, ComponentContext by componentContext {

    private val navigation = StackNavigation<Config>()

    private val scope = CoroutineFeature.attachedTo(lifecycle)

    private var lastPermissions: Set<Permission> = emptySet()
    private var versionChecked = false

    override val stack: Value<ChildStack<*, OperatorRootComponent.Child>> = childStack(
        source = navigation,
        serializer = Config.serializer(),
        initialConfiguration = if (sessionManager.isAuthorized) Config.Loading else Config.Auth,
        handleBackButton = true,
        childFactory = ::createChild,
    )

    init {
        lifecycle.doOnResume {
            syncService.onAppForeground()
            clientSyncService.onAppForeground()
            scope.launch { checkVersionOrRefresh() }
        }
        lifecycle.doOnStop {
            syncService.onAppBackground()
            clientSyncService.onAppBackground()
        }

        scope.launch {
            sessionManager.state
                .drop(1)
                .collect { state ->
                    if (state is SessionState.Unauthorized) {
                        navigation.replaceAll(Config.Auth)
                    }
                }
        }

        scope.launch {
            sessionManager.user
                .drop(1)
                .collect { routeFromSession() }
        }

        scope.launch { checkVersionOrRefresh() }
    }

    private suspend fun checkVersionOrRefresh() {
        if (!versionChecked) {
            versionChecked = true
            when (val result = appVersionApi.getVersion()) {
                is com.al4apps.chatshop.core.network.AppResult.Success -> {
                    val info = result.value
                    if (info.latestVersionCode > currentVersionCode) {
                        navigation.replaceAll(Config.Update(info))
                        return
                    }
                }
                is com.al4apps.chatshop.core.network.AppResult.Failure -> Unit
            }
        }
        refreshProfileAndRoute()
    }

    private suspend fun refreshProfileAndRoute() {
        if (versionChecked && sessionManager.isAuthorized) {
            authInteractor.refreshProfile()
        }
        routeFromSession()
        if (sessionManager.isAuthorized) {
            syncService.syncListsOnce()
        }
    }

    private fun routeFromSession() {
        if (!versionChecked) return
        val user = sessionManager.currentUser
        val permissions = user?.let { RolePermissions.of(it.role) }.orEmpty()
        val target = when (destinationFor(user)) {
            OperatorDestination.LOADING -> Config.Loading
            OperatorDestination.DENIED -> Config.Denied
            OperatorDestination.HOME -> Config.Home
        }

        val permissionsChanged = permissions != lastPermissions
        lastPermissions = permissions

        val current = stack.value.active.instance
        val shouldRoute = when (current) {
            is OperatorRootComponent.Child.Auth ->
                sessionManager.isAuthorized && target != Config.Loading
            is OperatorRootComponent.Child.Home -> target == Config.Denied || permissionsChanged
            is OperatorRootComponent.Child.Admin -> target == Config.Denied || permissionsChanged
            is OperatorRootComponent.Child.Dialog -> target == Config.Denied || permissionsChanged
            is OperatorRootComponent.Child.ClientInfo -> target == Config.Denied || permissionsChanged
            is OperatorRootComponent.Child.Update -> false
            else -> true
        }
        if (shouldRoute && stack.value.active.configuration != target) {
            navigation.replaceAll(target)
        }
    }

    private fun checkUpdateNow() {
        versionChecked = false
        scope.launch { checkVersionOrRefresh() }
    }

    private fun logout() {
        scope.launch {
            runCatching { operatorApi.releaseAll() }
            authInteractor.logout()
            sessionCleaner.clear()
            navigation.replaceAll(Config.Auth)
        }
    }

    private fun createChild(
        config: Config,
        context: ComponentContext,
    ): OperatorRootComponent.Child = when (config) {
        Config.Loading -> OperatorRootComponent.Child.Loading

        Config.Auth -> OperatorRootComponent.Child.Auth(
            DefaultAuthComponent(
                componentContext = context,
                authInteractor = authInteractor,
                onAuthorized = {
                    scope.launch { refreshProfileAndRoute() }
                },
            ),
        )

        Config.Denied -> OperatorRootComponent.Child.Denied(onLogout = ::logout)

        Config.Home -> {
            val permissions = sessionManager.currentUser
                ?.let { RolePermissions.of(it.role) }
                .orEmpty()
            OperatorRootComponent.Child.Home(
                DefaultOperatorHomeComponent(
                    componentContext = context,
                    stores = dialogsStores,
                    operatorApi = operatorApi,
                    dialogsRepository = dialogsRepository,
                    sessionManager = sessionManager,
                    permissions = permissions,
                    currentVersionCode = currentVersionCode,
                    onDialogSelected = { dialogId -> navigation.pushNew(Config.Dialog(dialogId)) },
                    onAdminClick = { navigation.pushNew(Config.Admin) },
                    onCheckUpdate = ::checkUpdateNow,
                    onLogout = ::logout,
                    onForbidden = { scope.launch { refreshProfileAndRoute() } },
                ),
            )
        }

        Config.Admin -> OperatorRootComponent.Child.Admin(
            DefaultOperatorAdminComponent(
                componentContext = context,
                adminApi = adminApi,
                currentUserId = sessionManager.currentUser?.userId,
                canAdmin = sessionManager.currentUser
                    ?.let { RolePermissions.of(it.role) }
                    ?.any { permission -> permission in ADMIN_PERMISSIONS }
                    ?: false,
                onExit = navigation::pop,
            ),
        )

        is Config.Update -> OperatorRootComponent.Child.Update(
            info = config.info,
            onContinue = {
                if (!config.info.mandatory) {
                    versionChecked = true
                    routeFromSession()
                }
            },
        )

        is Config.Dialog -> OperatorRootComponent.Child.Dialog(
            DefaultOperatorDialogComponent(
                componentContext = context,
                dialogId = config.dialogId,
                chatsInteractor = chatsInteractor,
                messagesInteractor = messagesInteractor,
                chatsApi = chatsApi,
                operatorApi = operatorApi,
                dialogsRepository = dialogsRepository,
                operatorSyncService = syncService,
                syncService = clientSyncService,
                imagePicker = imagePicker,
                audioRecorder = audioRecorder,
                audioPlayer = audioPlayer,
                onForbidden = { scope.launch { refreshProfileAndRoute() } },
                onBackClick = navigation::pop,
                onClientInfoClick = { navigation.pushNew(Config.ClientInfo(config.dialogId)) },
            ),
        )

        is Config.ClientInfo -> OperatorRootComponent.Child.ClientInfo(
            DefaultOperatorClientInfoComponent(
                componentContext = context,
                dialogId = config.dialogId,
                dialogsRepository = dialogsRepository,
                adminApi = adminApi,
                canAdmin = sessionManager.currentUser
                    ?.let { RolePermissions.of(it.role) }
                    ?.any { permission -> permission in ADMIN_PERMISSIONS }
                    ?: false,
                onBackClick = navigation::pop,
            ),
        )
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
        data object Loading : Config

        @Serializable
        data object Auth : Config

        @Serializable
        data object Denied : Config

        @Serializable
        data object Home : Config

        @Serializable
        data object Admin : Config

        @Serializable
        data class Update(val info: AppVersionDto) : Config

        @Serializable
        data class Dialog(val dialogId: String) : Config

        @Serializable
        data class ClientInfo(val dialogId: String) : Config
    }
}
