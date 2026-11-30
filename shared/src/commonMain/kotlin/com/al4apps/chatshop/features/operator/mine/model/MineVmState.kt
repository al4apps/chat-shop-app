package com.al4apps.chatshop.features.operator.mine.model

import kotlinx.serialization.Serializable

/** Логическое состояние «Моих»: выбранная страница пейджера. */
@Serializable
data class MineVmState(
    val page: Int = 0,
    val historyLoaded: Boolean = false,
)
