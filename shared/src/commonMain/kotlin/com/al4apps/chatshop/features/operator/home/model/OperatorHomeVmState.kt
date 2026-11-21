package com.al4apps.chatshop.features.operator.home.model

import kotlinx.serialization.Serializable

/** Вкладки операторского home. */
@Serializable
enum class OperatorTab {
    QUEUE,
    MINE,
    HISTORY,
}

/** Логическое состояние операторского home. */
@Serializable
data class OperatorHomeVmState(
    val selectedTab: OperatorTab = OperatorTab.QUEUE,
    val searchQuery: String = "",
    val blockedOnly: Boolean = false,
)
