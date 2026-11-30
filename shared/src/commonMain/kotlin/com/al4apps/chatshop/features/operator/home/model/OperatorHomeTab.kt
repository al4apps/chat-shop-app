package com.al4apps.chatshop.features.operator.home.model

import kotlinx.serialization.Serializable

/** Нижние вкладки операторского home. */
@Serializable
enum class OperatorHomeTab {
    QUEUE,
    MINE,
    PROFILE,
}
