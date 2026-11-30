package com.al4apps.chatshop.features.operator.mine

import com.al4apps.chatshop.features.operator.mine.model.MineUiState
import kotlinx.coroutines.flow.StateFlow

/** «Мои»: два списка на пейджере — «В работе» и «История». */
interface OperatorMineComponent {

    val uiState: StateFlow<MineUiState>

    fun onPageSelected(page: Int)

    fun onRetry(page: Int)

    fun onLoadMore(page: Int)

    fun onDialogClick(dialogId: String)
}
