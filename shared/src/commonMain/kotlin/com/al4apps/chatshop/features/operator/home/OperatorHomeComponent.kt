package com.al4apps.chatshop.features.operator.home

import com.al4apps.chatshop.features.operator.admin.OperatorAdminComponent
import com.al4apps.chatshop.features.operator.clientinfo.OperatorClientInfoComponent
import com.al4apps.chatshop.features.operator.dialog.OperatorDialogComponent
import com.al4apps.chatshop.features.operator.home.model.OperatorHomeTab
import com.al4apps.chatshop.features.operator.home.model.OperatorHomeUiState
import com.al4apps.chatshop.features.operator.mine.OperatorMineComponent
import com.al4apps.chatshop.features.operator.profile.OperatorProfileComponent
import com.al4apps.chatshop.features.operator.queue.OperatorQueueComponent
import com.arkivanov.decompose.router.stack.ChildStack
import com.arkivanov.decompose.value.Value
import kotlinx.coroutines.flow.StateFlow

/**
 * Shell операторского home: авторизованная среда приложения.
 *
 * Внутри живут табы, диалог, карточка клиента и админка; закрытие Home
 * останавливает сессионные сервисы.
 */
interface OperatorHomeComponent {

    val stack: Value<ChildStack<*, Child>>

    val uiState: StateFlow<OperatorHomeUiState>

    fun onTabSelected(tab: OperatorHomeTab)

    sealed interface Child {

        class Queue(val component: OperatorQueueComponent) : Child

        class Mine(val component: OperatorMineComponent) : Child

        class Profile(val component: OperatorProfileComponent) : Child

        class Dialog(val component: OperatorDialogComponent) : Child

        class ClientInfo(val component: OperatorClientInfoComponent) : Child

        class Admin(val component: OperatorAdminComponent) : Child
    }
}
