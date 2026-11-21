package com.al4apps.chatshop.features.operator.home

import chatshop.shared.generated.resources.Res
import chatshop.shared.generated.resources.operator_waiting_minutes
import com.al4apps.chatshop.core.network.AppError
import com.al4apps.chatshop.core.ui.UiText
import com.al4apps.chatshop.core.ui.toUiText
import com.al4apps.chatshop.core.util.toListTimestamp
import com.al4apps.chatshop.features.chats.domain.model.Dialog
import com.al4apps.chatshop.features.chats.ui.toBadgeTone
import com.al4apps.chatshop.features.chats.ui.toUiText
import com.al4apps.chatshop.features.operator.data.OperatorListState
import com.al4apps.chatshop.features.operator.home.model.OperatorDialogCardUi
import com.al4apps.chatshop.features.operator.home.model.OperatorHomeUiState
import com.al4apps.chatshop.features.operator.home.model.OperatorHomeVmState
import com.al4apps.chatshop.features.operator.home.model.OperatorListUi
import kotlinx.collections.immutable.toImmutableList

/** Собирает uiState операторского home из серверных страниц и локального vmState. */
class OperatorHomeAssembler {

    fun assemble(
        vmState: OperatorHomeVmState,
        queue: OperatorListState,
        mine: OperatorListState,
        history: OperatorListState,
        canAdmin: Boolean,
        actionError: AppError?,
        shiftMessage: UiText? = null,
        isEndShiftDialogVisible: Boolean = false,
    ): OperatorHomeUiState = OperatorHomeUiState(
        selectedTab = vmState.selectedTab,
        queue = queue.toUi(),
        mine = mine.toUi(),
        history = history.toUi(),
        searchQuery = vmState.searchQuery,
        blockedOnly = vmState.blockedOnly,
        canAdmin = canAdmin,
        actionError = actionError?.toUiText(),
        shiftMessage = shiftMessage,
        isEndShiftDialogVisible = isEndShiftDialogVisible,
    )

    private fun OperatorListState.toUi(): OperatorListUi = OperatorListUi(
        items = items.map { it.toCard(serverTimeMillis = serverTime?.toEpochMilliseconds()) }.toImmutableList(),
        total = total,
        hasMore = hasMore,
        isLoading = isLoading,
        isLoadingMore = isLoadingMore,
        error = error?.toUiText(),
    )

    private fun Dialog.toCard(serverTimeMillis: Long?): OperatorDialogCardUi {
        val waitingMinutes = serverTimeMillis
            ?.let { (it - waitingSince.toEpochMilliseconds()) / 60_000 }
            ?.takeIf { it >= 0 }

        return OperatorDialogCardUi(
            id = id,
            clientLabel = clientLabel,
            clientBlocked = clientBlocked,
            clientBlockReason = clientBlockReason,
            status = status.toUiText(),
            statusTone = status.toBadgeTone(),
            orderNo = orderNo,
            orderStatus = orderStatus?.toUiText(),
            orderAmount = orderAmount?.asDisplayString(),
            waiting = waitingMinutes?.let {
                UiText(Res.string.operator_waiting_minutes, it.toString())
            },
            timestamp = (lastMessageAt ?: createdAt).toListTimestamp(),
            hasUnread = (lastMessageSeq ?: 0L) > lastReadSeq,
        )
    }
}
