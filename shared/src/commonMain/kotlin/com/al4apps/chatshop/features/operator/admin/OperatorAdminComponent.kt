package com.al4apps.chatshop.features.operator.admin

import com.al4apps.chatshop.features.operator.admin.model.OperatorAdminState
import com.al4apps.chatshop.features.operator.admin.model.OperatorAdminTab
import kotlinx.coroutines.flow.StateFlow

interface OperatorAdminComponent {

    val state: StateFlow<OperatorAdminState>

    fun onBack()

    fun onTabSelected(tab: OperatorAdminTab)

    fun onSearchQueryChange(query: String)

    fun onAddPhoneChange(value: String)

    fun onAddOperator()

    fun onDemoteClick(operatorId: String)

    fun onUserClick(userId: String)

    fun onBlockClick(userId: String)

    fun onBlockReasonChange(value: String)

    fun onBlockConfirm()

    fun onBlockDismiss()

    fun onUnblockClick(userId: String)

    fun onCleanupClick()

    fun onConfirmAction()

    fun onDismissConfirmation()
}
