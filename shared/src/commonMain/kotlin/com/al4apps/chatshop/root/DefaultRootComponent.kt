package com.al4apps.chatshop.root

import com.al4apps.chatshop.core.arch.CoroutineFeature
import com.al4apps.chatshop.core.session.SessionState
import com.al4apps.chatshop.di.AppGraph
import com.al4apps.chatshop.di.PlatformDeps
import com.al4apps.chatshop.features.auth.DefaultAuthComponent
import com.al4apps.chatshop.features.example.DefaultExampleComponent
import com.al4apps.chatshop.features.home.DefaultHomeComponent
import com.al4apps.chatshop.features.onboarding.DefaultOnboardingComponent
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.router.stack.ChildStack
import com.arkivanov.decompose.router.stack.StackNavigation
import com.arkivanov.decompose.router.stack.childStack
import com.arkivanov.decompose.router.stack.pop
import com.arkivanov.decompose.router.stack.replaceAll
import com.arkivanov.decompose.value.Value
import com.arkivanov.essenty.lifecycle.doOnResume
import com.arkivanov.essenty.lifecycle.doOnStop
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

class DefaultRootComponent(
    componentContext: ComponentContext,
    private val platform: PlatformDeps,
) : RootComponent, ComponentContext by componentContext {

    private val graph = AppGraph(platform)

    private val navigation = StackNavigation<Config>()

    private val scope = CoroutineFeature.attachedTo(lifecycle)

    override val stack: Value<ChildStack<*, RootComponent.Child>> = childStack(
        source = navigation,
        serializer = Config.serializer(),
        initialConfiguration = when {
            graph.sessionManager.isAuthorized -> Config.Home
            graph.appPreferences.isOnboardingShown() -> Config.Auth
            else -> Config.Onboarding
        },
        handleBackButton = true,
        childFactory = ::createChild,
    )

    init {
        // Поллинг активен только на переднем плане. Флаг живёт в app-графе,
        // поэтому Home, перекрытый дочерним экраном, не теряет синхронизацию.
        lifecycle.doOnResume {
            graph.setAppForeground(true)
            if (graph.sessionManager.isAuthorized) {
                scope.launch { graph.authInteractor.refreshProfile() }
            }
        }
        lifecycle.doOnStop { graph.setAppForeground(false) }

        // Сессия умерла (невосстановимый 401) — возврат на авторизацию с любого экрана.
        scope.launch {
            graph.sessionManager.state
                .drop(1)
                .collect { state ->
                    if (state is SessionState.Unauthorized &&
                        stack.value.active.instance is RootComponent.Child.Home
                    ) {
                        navigation.replaceAll(Config.Auth)
                    }
                }
        }
    }

    private fun createChild(
        config: Config,
        context: ComponentContext,
    ): RootComponent.Child = when (config) {
        Config.Onboarding -> RootComponent.Child.Onboarding(
            DefaultOnboardingComponent(
                componentContext = context,
                appPreferences = graph.appPreferences,
                onFinished = { navigation.replaceAll(Config.Auth) },
            ),
        )

        Config.Auth -> RootComponent.Child.Auth(
            DefaultAuthComponent(
                componentContext = context,
                authInteractor = graph.authInteractor,
                onAuthorized = { navigation.replaceAll(Config.Home) },
            ),
        )

        Config.Home -> RootComponent.Child.Home(
            DefaultHomeComponent(
                componentContext = context,
                appGraph = graph,
                platform = platform,
            ),
        )

        Config.Example -> RootComponent.Child.Example(
            DefaultExampleComponent(
                componentContext = context,
                onBack = navigation::pop,
            ),
        )
    }

    @Serializable
    private sealed interface Config {

        @Serializable
        data object Onboarding : Config

        @Serializable
        data object Auth : Config

        @Serializable
        data object Home : Config

        // Витрина дизайн-системы (dev-экран; входа из прод-UI нет, вызывается при необходимости).
        @Serializable
        data object Example : Config
    }
}
