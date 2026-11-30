package com.al4apps.chatshop.features.chats.list

import com.al4apps.chatshop.core.ui.UiText
import com.al4apps.chatshop.core.util.toListTimestamp
import com.al4apps.chatshop.features.chats.domain.model.Dialog
import com.al4apps.chatshop.features.chats.list.model.ChatListItemUiState
import com.al4apps.chatshop.features.chats.list.model.ChatListUiState
import com.al4apps.chatshop.features.chats.ui.displayTitle
import com.al4apps.chatshop.features.chats.ui.toBadgeTone
import com.al4apps.chatshop.features.chats.ui.toUiText
import kotlinx.collections.immutable.toImmutableList

/** Собирает uiState списка из диалогов БД. */
class ChatListAssembler {

    fun assemble(
        dialogs: List<Dialog>,
        profileLabel: String? = null,
    ): ChatListUiState = ChatListUiState(
        items = dialogs.map { it.toItem() }.toImmutableList(),
        isEmpty = dialogs.isEmpty(),
        profileLabel = profileLabel,
    )

    private fun Dialog.toItem(): ChatListItemUiState = ChatListItemUiState(
        id = id,
        title = displayTitle(),
        subtitle = orderDescription
            ?.takeIf { it.isNotBlank() && orderNo > 0 }
            ?.let { UiText(it) },
        status = orderStatus?.toUiText() ?: status.toUiText(),
        statusTone = orderStatus?.toBadgeTone() ?: status.toBadgeTone(),
        amount = orderAmount
            ?.takeIf { orderStatus != null }
            ?.asDisplayString(),
        timestamp = (lastMessageAt ?: createdAt).toListTimestamp(),
    )
}
