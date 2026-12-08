package com.al4apps.chatshop.core.session

/** Профиль авторизованного пользователя, полученный из `/me`. */
data class SessionUser(
    val userId: String,
    val phone: String,
    val displayName: String?,
    val role: UserRole,
    val ordersCount: Long? = null,
    val canDeleteAccount: Boolean = false,
    val legal: LegalLinks? = null,
) {
    /** Имя для UI: заданное имя, иначе телефон. */
    val displayLabel: String get() = displayName?.takeIf { it.isNotBlank() } ?: phone
}
