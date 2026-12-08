package com.al4apps.chatshop.features.operator.queue

import chatshop.shared.generated.resources.Res
import chatshop.shared.generated.resources.operator_client
import chatshop.shared.generated.resources.operator_waiting_chip
import chatshop.shared.generated.resources.operator_waiting_days
import chatshop.shared.generated.resources.operator_waiting_hours
import com.al4apps.chatshop.core.ui.UiText
import com.al4apps.chatshop.core.ui.toUiText
import com.al4apps.chatshop.core.util.toListTimestamp
import com.al4apps.chatshop.features.chats.domain.model.Dialog
import com.al4apps.chatshop.features.chats.ui.toBadgeTone
import com.al4apps.chatshop.features.chats.ui.toUiText
import com.al4apps.chatshop.features.operator.data.OperatorListState
import com.al4apps.chatshop.features.operator.queue.model.QueueUiState
import com.al4apps.chatshop.features.operator.queue.model.QueueVmState
import com.al4apps.chatshop.features.operator.ui.model.OperatorDialogCardUi
import com.al4apps.chatshop.features.operator.ui.model.WaitingLevel
import kotlinx.collections.immutable.toImmutableList

/** Собирает uiState очереди из серверной страницы и локального vmState. */
class QueueAssembler {

    fun assemble(
        vmState: QueueVmState,
        list: OperatorListState,
        actionError: UiText? = null,
    ): QueueUiState = QueueUiState(
        items = list.items.map { it.toCard(serverTimeMillis = list.serverTime?.toEpochMilliseconds()) }.toImmutableList(),
        total = list.total,
        hasMore = list.hasMore,
        isLoading = list.isLoading,
        isLoadingMore = list.isLoadingMore,
        error = list.error?.toUiText(),
        actionError = actionError,
        searchQuery = vmState.searchQuery,
        hideBlocked = vmState.hideBlocked,
        isFilterSheetVisible = vmState.isFilterSheetVisible,
        draftHideBlocked = vmState.draftHideBlocked,
    )

    private fun Dialog.toCard(serverTimeMillis: Long?): OperatorDialogCardUi {
        val waitingMinutes = serverTimeMillis
            ?.let { (it - waitingSince.toEpochMilliseconds()) / 60_000 }
            ?.takeIf { it >= 0 }
        val statusUi = status.toUiText()

        return OperatorDialogCardUi(
            id = id,
            title = clientLabel?.let { UiText(it) } ?: UiText(Res.string.operator_client),
            subtitle = if (!clientName.isNullOrBlank() && !clientPhone.isNullOrBlank()) {
                UiText(clientPhone)
            } else {
                statusUi
            },
            waiting = waitingMinutes?.toInt()?.let { formatWaiting(it) },
            waitingLevel = if ((waitingMinutes ?: 0L) >= LONG_WAITING_MINUTES) {
                WaitingLevel.LONG
            } else {
                WaitingLevel.NORMAL
            },
            orderLabel = if (orderNo > 0) {
                listOfNotNull("№$orderNo", orderAmount?.asDisplayString()).joinToString(" · ")
            } else {
                null
            },
            blocked = clientBlocked,
            blockReason = clientBlockReason,
            unread = (lastMessageSeq ?: 0L) > lastReadSeq,
            time = (lastMessageAt ?: createdAt).toListTimestamp(),
            status = statusUi,
            statusTone = status.toBadgeTone(),
        )
    }

    private fun formatWaiting(minutes: Int): UiText = when {
        minutes >= MINUTES_IN_DAY -> UiText(
            Res.string.operator_waiting_days,
            (minutes / MINUTES_IN_DAY).toString(),
        )

        minutes >= MINUTES_IN_HOUR -> UiText(
            Res.string.operator_waiting_hours,
            (minutes / MINUTES_IN_HOUR).toString(),
        )

        else -> UiText(Res.string.operator_waiting_chip, minutes.toString())
    }

    companion object {
        private const val MINUTES_IN_HOUR = 60
        private const val MINUTES_IN_DAY = 1440
        const val LONG_WAITING_MINUTES = 5
    }
}
