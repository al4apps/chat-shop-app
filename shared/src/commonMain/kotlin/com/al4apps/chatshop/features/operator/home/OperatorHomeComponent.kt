package com.al4apps.chatshop.features.operator.home

import com.al4apps.chatshop.features.operator.home.model.OperatorHomeUiState
import com.al4apps.chatshop.features.operator.home.model.OperatorTab
import kotlinx.coroutines.flow.StateFlow

/** Операторский home: очередь, «Мои», история и вход в админку по правам. */
interface OperatorHomeComponent {

    val uiState: StateFlow<OperatorHomeUiState>

    /** Доступно ли админ-окно (права `ADMIN_*`). */
    val canAdmin: Boolean

    fun onTabSelected(tab: OperatorTab)

    fun onSearchQueryChange(query: String)

    fun onBlockedFilterToggle()

    fun onRefresh()

    fun onLoadMore()

    fun onTakeClick(dialogId: String)

    fun onDialogClick(dialogId: String)

    fun onEndShift()

    fun onEndShiftConfirm()

    fun onEndShiftDismiss()

    fun onAdminClick()

    fun onLogout()
}
