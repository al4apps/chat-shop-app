package com.al4apps.chatshop.features.operator.admin.model

/** Разделы админ-панели. */
enum class OperatorAdminTab {
    OPERATORS,
    USERS,
    MAINTENANCE,
}

data class OperatorAdminState(
    val selectedTab: OperatorAdminTab = OperatorAdminTab.OPERATORS,
    val operators: List<OperatorRowUi> = emptyList(),
    val users: List<UserRowUi> = emptyList(),
    val query: String = "",
    val selectedUser: UserCardUi? = null,
    val isLoading: Boolean = false,
    val error: com.al4apps.chatshop.core.ui.UiText? = null,
    val message: com.al4apps.chatshop.core.ui.UiText? = null,
    val addPhone: String = "",
    val isBlockDialogVisible: Boolean = false,
    val blockReason: String = "",
    val blockTargetId: String? = null,
    val confirmation: OperatorAdminConfirmation? = null,
)

sealed interface OperatorAdminConfirmation {
    data class Demote(val operatorId: String, val label: String) : OperatorAdminConfirmation
    data class Unblock(val userId: String, val label: String) : OperatorAdminConfirmation
    data object Cleanup : OperatorAdminConfirmation
}

data class OperatorRowUi(
    val id: String,
    val label: String,
    val assignedCount: Long,
    val lastSeenAt: String?,
    val isBlocked: Boolean,
)

data class UserRowUi(
    val id: String,
    val label: String,
    val role: String,
    val isBlocked: Boolean,
)

data class UserCardUi(
    val id: String,
    val phone: String,
    val displayName: String?,
    val role: String,
    val isBlocked: Boolean,
    val blockReason: String?,
    val blockedAt: String?,
    val dialogsCount: Long,
)
