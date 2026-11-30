package com.al4apps.chatshop.features.operator.mine.model

import androidx.compose.runtime.Immutable
import com.al4apps.chatshop.core.ui.UiText
import com.al4apps.chatshop.features.operator.ui.model.OperatorDialogCardUi
import kotlinx.collections.immutable.ImmutableList

/** Один список «Моих»: «В работе» или «История». */
@Immutable
data class MineListUi(
    val items: ImmutableList<OperatorDialogCardUi>,
    val hasMore: Boolean,
    val isLoading: Boolean,
    val isLoadingMore: Boolean,
    val error: UiText?,
)

/** Данные экрана «Мои». */
@Immutable
data class MineUiState(
    val page: Int,
    val active: MineListUi,
    val history: MineListUi,
)
