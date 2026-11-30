package com.al4apps.chatshop.features.operator.admin.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.al4apps.chatshop.features.operator.admin.OperatorAdminComponent
import com.al4apps.chatshop.features.operator.admin.user.ui.AdminUserScreen
import com.arkivanov.decompose.extensions.compose.stack.Children

/** Админ-панель: табы и карточка пользователя. */
@Composable
fun OperatorAdminScreen(
    component: OperatorAdminComponent,
    modifier: Modifier = Modifier,
) {
    Children(stack = component.stack, modifier = modifier) { child ->
        when (val instance = child.instance) {
            is OperatorAdminComponent.Child.Tabs -> AdminTabsScreen(instance.component)
            is OperatorAdminComponent.Child.User -> AdminUserScreen(instance.component)
        }
    }
}
