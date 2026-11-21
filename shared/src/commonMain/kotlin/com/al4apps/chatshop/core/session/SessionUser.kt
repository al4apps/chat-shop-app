package com.al4apps.chatshop.core.session

/** Профиль авторизованного пользователя, полученный из `/me`. */
data class SessionUser(
    val userId: String,
    val phone: String,
    val displayName: String?,
    val role: UserRole,
) {
    /** Имя для UI: заданное имя, иначе телефон. */
    val displayLabel: String get() = displayName?.takeIf { it.isNotBlank() } ?: phone
}
