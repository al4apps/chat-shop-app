package com.al4apps.chatshop.features.operator.admin

import com.al4apps.chatshop.features.operator.data.AdminApi
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.router.stack.ChildStack
import com.arkivanov.decompose.router.stack.StackNavigation
import com.arkivanov.decompose.router.stack.childStack
import com.arkivanov.decompose.router.stack.pop
import com.arkivanov.decompose.router.stack.pushNew
import com.arkivanov.decompose.value.Value
import kotlinx.serialization.Serializable

class DefaultOperatorAdminComponent(
    componentContext: ComponentContext,
    private val adminApi: AdminApi,
    private val currentUserId: String?,
    private val canAdmin: Boolean,
    private val onExit: () -> Unit,
) : OperatorAdminComponent, ComponentContext by componentContext {

    private val navigation = StackNavigation<Config>()

    init {
        if (!canAdmin) onExit()
    }

    override val stack: Value<ChildStack<*, OperatorAdminComponent.Child>> = childStack(
        source = navigation,
        serializer = Config.serializer(),
        initialConfiguration = Config.Tabs,
        handleBackButton = true,
        childFactory = ::createChild,
    )

    private fun createChild(
        config: Config,
        context: ComponentContext,
    ): OperatorAdminComponent.Child = when (config) {
        Config.Tabs -> OperatorAdminComponent.Child.Tabs(
            DefaultOperatorAdminTabsComponent(
                componentContext = context,
                adminApi = adminApi,
                currentUserId = currentUserId,
                onBackClick = onExit,
                onUserSelected = { userId -> navigation.pushNew(Config.User(userId)) },
            ),
        )

        is Config.User -> OperatorAdminComponent.Child.User(
            com.al4apps.chatshop.features.operator.admin.user.DefaultOperatorAdminUserComponent(
                componentContext = context,
                userId = config.userId,
                adminApi = adminApi,
                onBackClick = navigation::pop,
            ),
        )
    }

    @Serializable
    private sealed interface Config {

        @Serializable
        data object Tabs : Config

        @Serializable
        data class User(val userId: String) : Config
    }
}
