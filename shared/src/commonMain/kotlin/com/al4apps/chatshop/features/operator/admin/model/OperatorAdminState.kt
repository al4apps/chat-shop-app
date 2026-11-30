package com.al4apps.chatshop.features.operator.admin.model

import androidx.compose.runtime.Immutable
import com.al4apps.chatshop.core.ui.UiText
import kotlinx.serialization.Serializable

/** Разделы админ-панели. */
enum class OperatorAdminTab {
    OPERATORS,
    USERS,
    MAINTENANCE,
}

/** Сохраняемая часть состояния админ-панели. */
@Serializable
data class AdminTabsVmState(
    val tab: OperatorAdminTab = OperatorAdminTab.OPERATORS,
    val query: String = "",
    val addPhone: String = "",
)

/** Подтверждения админ-панели. */
sealed interface AdminConfirm {
    data class Demote(val operatorId: String, val label: String) : AdminConfirm
    data object Cleanup : AdminConfirm
}

/** Листы и подтверждения админ-панели. */
sealed interface AdminSheet {
    data object AddOperator : AdminSheet
    data class OperatorActions(val operatorId: String, val label: String) : AdminSheet
}

/** Строка списка операторов. */
@Immutable
data class OperatorRowUi(
    val id: String,
    val label: String,
    val assignedCount: Long,
    val lastSeenAt: String?,
    val isBlocked: Boolean,
    val isSelf: Boolean,
)

/** Строка списка пользователей. */
@Immutable
data class UserRowUi(
    val id: String,
    val label: String,
    val role: String,
    val isBlocked: Boolean,
)

/** Карточка пользователя. */
@Immutable
data class UserCardUi(
    val id: String,
    val phone: String,
    val displayName: String?,
    val role: String,
    val isBlocked: Boolean,
    val blockReason: String?,
    val blockedAt: String?,
    val dialogsCount: Long,
    val createdAt: String?,
)

/** Данные экрана табов админки. */
@Immutable
data class AdminTabsUiState(
    val tab: OperatorAdminTab,
    val operators: List<OperatorRowUi>,
    val users: List<UserRowUi>,
    val query: String,
    val addPhone: String,
    val isLoading: Boolean,
    val message: UiText?,
    val error: UiText?,
    val sheet: AdminSheet?,
    val confirm: AdminConfirm?,
)
