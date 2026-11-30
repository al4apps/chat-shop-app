package com.al4apps.chatshop.features.operator.admin

import com.al4apps.chatshop.features.operator.admin.user.OperatorAdminUserComponent
import com.arkivanov.decompose.router.stack.ChildStack
import com.arkivanov.decompose.value.Value

/** Админ-панель: табы и карточка пользователя поверх них. */
interface OperatorAdminComponent {

    val stack: Value<ChildStack<*, Child>>

    sealed interface Child {

        class Tabs(val component: OperatorAdminTabsComponent) : Child

        class User(val component: OperatorAdminUserComponent) : Child
    }
}
