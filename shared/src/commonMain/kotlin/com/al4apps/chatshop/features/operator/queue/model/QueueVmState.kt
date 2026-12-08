package com.al4apps.chatshop.features.operator.queue.model

import kotlinx.serialization.Serializable

/** Логическое состояние экрана очереди. */
@Serializable
data class QueueVmState(
    val searchQuery: String = "",
    val hideBlocked: Boolean = false,
    val isFilterSheetVisible: Boolean = false,
    val draftHideBlocked: Boolean = false,
)
