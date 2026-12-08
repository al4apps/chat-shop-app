package com.al4apps.chatshop.features.home

import com.al4apps.chatshop.core.arch.CoroutineFeature
import com.al4apps.chatshop.di.AppGraph
import com.al4apps.chatshop.di.PlatformDeps
import com.al4apps.chatshop.features.account.delete.DefaultDeleteAccountComponent
import com.al4apps.chatshop.features.chats.dialog.DefaultDialogComponent
import com.al4apps.chatshop.features.chats.firstorder.DefaultFirstOrderComponent
import com.al4apps.chatshop.features.chats.list.DefaultChatListComponent
import com.al4apps.chatshop.features.profile.DefaultProfileComponent
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.router.stack.ChildStack
import com.arkivanov.decompose.router.stack.StackNavigation
import com.arkivanov.decompose.router.stack.childStack
import com.arkivanov.decompose.router.stack.pop
import com.arkivanov.decompose.router.stack.pushNew
import com.arkivanov.decompose.router.stack.replaceAll
import com.arkivanov.decompose.router.stack.replaceCurrent
import com.arkivanov.decompose.value.Value
import com.arkivanov.essenty.lifecycle.doOnDestroy
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

class DefaultHomeComponent(
    componentContext: ComponentContext,
    private val appGraph: AppGraph,
    private val platform: PlatformDeps,
) : HomeComponent, ComponentContext by componentContext {

    private val navigation = StackNavigation<Config>()

    private val scope = CoroutineFeature.attachedTo(lifecycle)

    /** Сессионные сервисы: создаются вместе с Home и закрываются при его уничтожении. */
    private val graph = ClientHomeGraph(app = appGraph, platform = platform)

    override val stack: Value<ChildStack<*, HomeComponent.Child>> = childStack(
        source = navigation,
        serializer = Config.serializer(),
        initialConfiguration = Config.Bootstrap,
        handleBackButton = true,
        childFactory = ::createChild,
    )

    init {
        lifecycle.doOnDestroy { graph.close() }

        // Bootstrap выполняется только на старте; после пересоздания процесса
        // стек восстановится сам, и активный конфиг будет не Bootstrap.
        if (stack.value.active.instance is HomeComponent.Child.Bootstrap) {
            scope.launch {
                graph.syncService.syncDialogsOnce()
                val target = if (appGraph.chatsInteractor.hasDialogs()) {
                    Config.ChatList
                } else {
                    Config.FirstOrder
                }
                navigation.replaceAll(target)
            }
        }
    }

    private fun createChild(
        config: Config,
        context: ComponentContext,
    ): HomeComponent.Child = when (config) {
        Config.Bootstrap -> HomeComponent.Child.Bootstrap

        Config.ChatList -> HomeComponent.Child.ChatList(
            DefaultChatListComponent(
                componentContext = context,
                chatsInteractor = appGraph.chatsInteractor,
                sessionManager = appGraph.sessionManager,
                onDialogSelected = { dialogId -> navigation.pushNew(Config.Dialog(dialogId)) },
                onNewOrder = { navigation.pushNew(Config.NewOrder) },
                onProfileSelected = { navigation.pushNew(Config.Profile) },
            ),
        )

        Config.FirstOrder -> HomeComponent.Child.FirstOrder(
            DefaultFirstOrderComponent(
                componentContext = context,
                chatsInteractor = appGraph.chatsInteractor,
                messagesInteractor = appGraph.messagesInteractor,
                audioRecorder = platform.audioRecorder,
                // Первый заказ — корень (списка ещё нет). После отправки: список + диалог.
                onOrderStarted = { dialogId ->
                    navigation.replaceAll(Config.ChatList, Config.Dialog(dialogId))
                },
                onProfileSelected = { navigation.pushNew(Config.Profile) },
            ),
        )

        Config.NewOrder -> HomeComponent.Child.FirstOrder(
            DefaultFirstOrderComponent(
                componentContext = context,
                chatsInteractor = appGraph.chatsInteractor,
                messagesInteractor = appGraph.messagesInteractor,
                audioRecorder = platform.audioRecorder,
                // Открыт поверх списка через «+». Диалог создаётся лениво — только при
                // отправке; выход назад без отправки не плодит пустых диалогов.
                onOrderStarted = { dialogId ->
                    navigation.replaceCurrent(Config.Dialog(dialogId))
                },
                onBack = navigation::pop,
                onProfileSelected = { navigation.pushNew(Config.Profile) },
            ),
        )

        Config.Profile -> HomeComponent.Child.Profile(
            DefaultProfileComponent(
                componentContext = context,
                sessionManager = appGraph.sessionManager,
                authInteractor = appGraph.authInteractor,
                onBackClick = navigation::pop,
                onDeleteAccount = { navigation.pushNew(Config.DeleteAccount) },
            ),
        )

        Config.DeleteAccount -> HomeComponent.Child.DeleteAccount(
            DefaultDeleteAccountComponent(
                componentContext = context,
                sessionManager = appGraph.sessionManager,
                accountInteractor = appGraph.accountInteractor,
                onBack = navigation::pop,
            ),
        )

        is Config.Dialog -> HomeComponent.Child.Dialog(
            DefaultDialogComponent(
                componentContext = context,
                dialogId = config.dialogId,
                chatsInteractor = appGraph.chatsInteractor,
                messagesInteractor = appGraph.messagesInteractor,
                syncService = graph.syncService,
                imagePicker = platform.imagePicker,
                audioRecorder = platform.audioRecorder,
                audioPlayer = platform.audioPlayer,
                onBack = navigation::pop,
            ),
        )
    }

    @Serializable
    private sealed interface Config {

        @Serializable
        data object Bootstrap : Config

        @Serializable
        data object ChatList : Config

        @Serializable
        data object FirstOrder : Config

        // Новый заказ, открытый через «+» поверх списка (ленивое создание диалога).
        @Serializable
        data object NewOrder : Config

        @Serializable
        data class Dialog(val dialogId: String) : Config

        @Serializable
        data object Profile : Config

        @Serializable
        data object DeleteAccount : Config
    }
}
