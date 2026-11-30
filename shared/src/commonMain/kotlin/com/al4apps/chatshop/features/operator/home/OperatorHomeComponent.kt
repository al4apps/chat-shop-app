package com.al4apps.chatshop.features.operator.home

import com.al4apps.chatshop.features.operator.home.model.OperatorHomeTab
import com.al4apps.chatshop.features.operator.home.model.OperatorHomeUiState
import com.al4apps.chatshop.features.operator.mine.OperatorMineComponent
import com.al4apps.chatshop.features.operator.profile.OperatorProfileComponent
import com.al4apps.chatshop.features.operator.queue.OperatorQueueComponent
import com.arkivanov.decompose.router.stack.ChildStack
import com.arkivanov.decompose.value.Value
import kotlinx.coroutines.flow.StateFlow

/** Shell операторского home: нижняя навигация и три дочерних экрана. */
interface OperatorHomeComponent {

    val stack: Value<ChildStack<*, Child>>

    val uiState: StateFlow<OperatorHomeUiState>

    fun onTabSelected(tab: OperatorHomeTab)

    sealed interface Child {

        class Queue(val component: OperatorQueueComponent) : Child

        class Mine(val component: OperatorMineComponent) : Child

        class Profile(val component: OperatorProfileComponent) : Child
    }
}
