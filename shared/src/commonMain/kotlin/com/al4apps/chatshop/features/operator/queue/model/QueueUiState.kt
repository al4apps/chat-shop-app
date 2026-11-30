package com.al4apps.chatshop.features.operator.queue.model

import androidx.compose.runtime.Immutable
import com.al4apps.chatshop.core.ui.UiText
import com.al4apps.chatshop.features.operator.ui.model.OperatorDialogCardUi
import kotlinx.collections.immutable.ImmutableList

/** Данные экрана очереди. */
@Immutable
data class QueueUiState(
    val items: ImmutableList<OperatorDialogCardUi>,
    val total: Long,
    val hasMore: Boolean,
    val isLoading: Boolean,
    val isLoadingMore: Boolean,
    val error: UiText?,
    val actionError: UiText?,
    val searchQuery: String,
    val showBlocked: Boolean,
    val isFilterSheetVisible: Boolean,
    val draftShowBlocked: Boolean,
)
