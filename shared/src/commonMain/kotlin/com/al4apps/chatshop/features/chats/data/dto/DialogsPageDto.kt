package com.al4apps.chatshop.features.chats.data.dto

import kotlinx.serialization.Serializable

/** Ответ `GET /dialogs`. */
@Serializable
data class DialogsPageDto(
    val items: List<DialogDto> = emptyList(),
    val total: Long = 0,
    val hasMore: Boolean = false,
    val limit: Int = items.size,
    val offset: Long = 0,
    val serverTime: String? = null,
)
