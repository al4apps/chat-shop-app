package com.al4apps.chatshop.features.operator.mine

import chatshop.shared.generated.resources.Res
import chatshop.shared.generated.resources.operator_client
import com.al4apps.chatshop.core.ui.UiText
import com.al4apps.chatshop.core.ui.toUiText
import com.al4apps.chatshop.core.util.toListTimestamp
import com.al4apps.chatshop.features.chats.domain.model.Dialog
import com.al4apps.chatshop.features.chats.ui.toBadgeTone
import com.al4apps.chatshop.features.chats.ui.toUiText
import com.al4apps.chatshop.features.operator.data.OperatorListState
import com.al4apps.chatshop.features.operator.mine.model.MineListUi
import com.al4apps.chatshop.features.operator.mine.model.MineUiState
import com.al4apps.chatshop.features.operator.mine.model.MineVmState
import com.al4apps.chatshop.features.operator.ui.model.OperatorDialogCardUi
import com.al4apps.chatshop.features.operator.ui.model.WaitingLevel
import kotlinx.collections.immutable.toImmutableList

/** Собирает uiState «Моих» из двух серверных списков. */
class MineAssembler {

    fun assemble(
        vmState: MineVmState,
        active: OperatorListState,
        history: OperatorListState,
    ): MineUiState = MineUiState(
        page = vmState.page,
        active = active.toUi(),
        history = history.toUi(),
    )

    private fun OperatorListState.toUi(): MineListUi = MineListUi(
        items = items.map { it.toCard() }.toImmutableList(),
        hasMore = hasMore,
        isLoading = isLoading,
        isLoadingMore = isLoadingMore,
        error = error?.toUiText(),
    )

    private fun Dialog.toCard(): OperatorDialogCardUi {
        val statusUi = status.toUiText()
        return OperatorDialogCardUi(
            id = id,
            title = clientLabel?.let { UiText(it) } ?: UiText(Res.string.operator_client),
            subtitle = if (!clientName.isNullOrBlank() && !clientPhone.isNullOrBlank()) {
                UiText(clientPhone)
            } else {
                statusUi
            },
            waiting = null,
            waitingLevel = WaitingLevel.NORMAL,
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
}
