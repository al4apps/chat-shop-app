package com.al4apps.chatshop.features.operator.admin

import com.al4apps.chatshop.features.operator.admin.model.AdminTabsUiState
import com.al4apps.chatshop.features.operator.admin.model.OperatorAdminTab
import kotlinx.coroutines.flow.StateFlow

/** Табы админ-панели: операторы, пользователи, обслуживание. */
interface OperatorAdminTabsComponent {

    val uiState: StateFlow<AdminTabsUiState>

    fun onBack()

    fun onTabSelected(tab: OperatorAdminTab)

    fun onSearchQueryChange(query: String)

    fun onAddPhoneChange(value: String)

    fun onAddOperatorClick()

    fun onAddOperatorConfirm()

    fun onOperatorMenuClick(operatorId: String, label: String)

    fun onDemoteClick(operatorId: String, label: String)

    fun onUserClick(userId: String)

    fun onCleanupClick()

    fun onCleanupConfirm()

    fun onConfirmAction()

    fun onSheetDismiss()

    fun onConfirmDismiss()
}
