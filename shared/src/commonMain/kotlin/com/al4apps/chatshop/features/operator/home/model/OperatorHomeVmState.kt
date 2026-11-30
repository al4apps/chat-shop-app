package com.al4apps.chatshop.features.operator.home.model

import kotlinx.serialization.Serializable

/** Логическое состояние home: выбранная нижняя вкладка. */
@Serializable
data class OperatorHomeVmState(
    val selectedTab: OperatorHomeTab = OperatorHomeTab.QUEUE,
)
