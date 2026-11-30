package com.al4apps.chatshop.features.operator.home

import com.al4apps.chatshop.features.operator.data.OperatorListState
import com.al4apps.chatshop.features.operator.home.model.OperatorHomeTab
import com.al4apps.chatshop.features.operator.home.model.OperatorHomeUiState

/** Собирает uiState shell-экрана home: активная вкладка и счётчики. */
class OperatorHomeAssembler {

    fun assemble(
        tab: OperatorHomeTab,
        queue: OperatorListState,
        mine: OperatorListState,
    ): OperatorHomeUiState = OperatorHomeUiState(
        selectedTab = tab,
        queueBadge = queue.total.coerceIn(0L, MAX_BADGE).toInt(),
        mineBadge = mine.items.count { (it.lastMessageSeq ?: 0L) > it.lastReadSeq }
            .coerceIn(0, MAX_BADGE_INT),
    )

    private companion object {
        const val MAX_BADGE = 99L
        const val MAX_BADGE_INT = 99
    }
}
