package com.al4apps.chatshop.features.operator.queue

import com.al4apps.chatshop.features.operator.queue.model.QueueUiState
import kotlinx.coroutines.flow.StateFlow

/** Очередь: поиск, лист фильтров, пагинация и взятие диалога. */
interface OperatorQueueComponent {

    val uiState: StateFlow<QueueUiState>

    fun onSearchQueryChange(query: String)

    fun onFilterClick()

    fun onFilterDraftChange(showBlocked: Boolean)

    fun onFilterApply()

    fun onFilterReset()

    fun onFilterDismiss()

    fun onRetry()

    fun onLoadMore()

    /** Тап по карточке: взять диалог и открыть его. */
    fun onDialogClick(dialogId: String)

    /** Переход в «Мои» из пустого состояния. */
    fun onGoToMine()
}
