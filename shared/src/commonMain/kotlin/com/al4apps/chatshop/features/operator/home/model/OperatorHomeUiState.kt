package com.al4apps.chatshop.features.operator.home.model

import androidx.compose.runtime.Immutable
import com.al4apps.chatshop.core.design.model.StatusBadgeTone
import com.al4apps.chatshop.core.ui.UiText
import kotlinx.collections.immutable.ImmutableList

@Immutable
data class OperatorHomeUiState(
    val selectedTab: OperatorTab,
    val queue: OperatorListUi,
    val mine: OperatorListUi,
    val history: OperatorListUi,
    val searchQuery: String,
    val blockedOnly: Boolean,
    val canAdmin: Boolean,
    val actionError: UiText?,
    val shiftMessage: UiText?,
    val isEndShiftDialogVisible: Boolean,
)

@Immutable
data class OperatorListUi(
    val items: ImmutableList<OperatorDialogCardUi>,
    val total: Long,
    val hasMore: Boolean,
    val isLoading: Boolean,
    val isLoadingMore: Boolean,
    val error: UiText?,
)

@Immutable
data class OperatorDialogCardUi(
    val id: String,
    val clientLabel: String?,
    val clientBlocked: Boolean,
    val clientBlockReason: String?,
    val status: UiText,
    val statusTone: StatusBadgeTone,
    val orderNo: Int,
    val orderStatus: UiText?,
    val orderAmount: String?,
    val waiting: UiText?,
    val timestamp: String,
    val hasUnread: Boolean,
)
