package com.al4apps.chatshop.features.operator.root

import com.al4apps.chatshop.core.arch.CoroutineFeature
import com.al4apps.chatshop.core.session.SessionState
import com.al4apps.chatshop.di.AppGraph
import com.al4apps.chatshop.di.PlatformDeps
import com.al4apps.chatshop.features.auth.DefaultAuthComponent
import com.al4apps.chatshop.features.operator.data.OperatorSessionCleaner
import com.al4apps.chatshop.features.operator.data.dto.AppVersionDto
import com.al4apps.chatshop.features.operator.domain.Permission
import com.al4apps.chatshop.features.operator.domain.RolePermissions
import com.al4apps.chatshop.features.operator.home.DefaultOperatorHomeComponent
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.router.stack.ChildStack
import com.arkivanov.decompose.router.stack.StackNavigation
import com.arkivanov.decompose.router.stack.childStack
import com.arkivanov.decompose.router.stack.replaceAll
import com.arkivanov.decompose.value.Value
import com.arkivanov.essenty.lifecycle.doOnResume
import com.arkivanov.essenty.lifecycle.doOnStop
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

class DefaultOperatorRootComponent(
    componentContext: ComponentContext,
    private val platform: PlatformDeps,
    private val currentVersionCode: Int,
) : OperatorRootComponent, ComponentContext by componentContext {

    private val app = AppGraph(platform)

    private val navigation = StackNavigation<Config>()

    private val scope = CoroutineFeature.attachedTo(lifecycle)

    private val sessionCleaner by lazy { OperatorSessionCleaner(db = app.database) }

    private var lastPermissions: Set<Permission> = emptySet()
    private var versionChecked = false

    override val stack: Value<ChildStack<*, OperatorRootComponent.Child>> = childStack(
        source = navigation,
        serializer = Config.serializer(),
        initialConfiguration = if (app.sessionManager.isAuthorized) Config.Loading else Config.Auth,
        handleBackButton = true,
        childFactory = ::createChild,
    )

    init {
        lifecycle.doOnResume {
            app.setAppForeground(true)
            scope.launch { checkVersionOrRefresh() }
        }
        lifecycle.doOnStop {
            app.setAppForeground(false)
        }

        scope.launch {
            app.sessionManager.state
                .drop(1)
                .collect { state ->
                    if (state is SessionState.Unauthorized) {
                        navigation.replaceAll(Config.Auth)
                    }
                }
        }

        scope.launch {
            app.sessionManager.user
                .drop(1)
                .collect { routeFromSession() }
        }

        scope.launch { checkVersionOrRefresh() }
    }

    private suspend fun checkVersionOrRefresh() {
        if (!versionChecked) {
            versionChecked = true
            when (val result = app.appVersionApi.getVersion()) {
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
        if (versionChecked && app.sessionManager.isAuthorized) {
            app.authInteractor.refreshProfile()
        }
        routeFromSession()
    }

    private fun routeFromSession() {
        if (!versionChecked) return
        val user = app.sessionManager.currentUser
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
                app.sessionManager.isAuthorized && target != Config.Loading
            is OperatorRootComponent.Child.Home -> target == Config.Denied || permissionsChanged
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
            runCatching { app.operatorApi.releaseAll() }
            app.authInteractor.logout()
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
                authInteractor = app.authInteractor,
                onAuthorized = {
                    scope.launch { refreshProfileAndRoute() }
                },
            ),
        )

        Config.Denied -> OperatorRootComponent.Child.Denied(onLogout = ::logout)

        Config.Home -> {
            val permissions = app.sessionManager.currentUser
                ?.let { RolePermissions.of(it.role) }
                .orEmpty()
            OperatorRootComponent.Child.Home(
                DefaultOperatorHomeComponent(
                    componentContext = context,
                    appGraph = app,
                    platform = platform,
                    sessionManager = app.sessionManager,
                    permissions = permissions,
                    currentVersionCode = currentVersionCode,
                    onCheckUpdate = ::checkUpdateNow,
                    onLogout = ::logout,
                    onForbidden = { scope.launch { refreshProfileAndRoute() } },
                ),
            )
        }

        is Config.Update -> OperatorRootComponent.Child.Update(
            info = config.info,
            onContinue = {
                if (!config.info.mandatory) {
                    versionChecked = true
                    routeFromSession()
                }
            },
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
        data class Update(val info: AppVersionDto) : Config
    }
}
