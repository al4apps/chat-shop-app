package com.al4apps.chatshop.core.session

/** Роль пользователя на сервере. */
enum class UserRole(val wire: String) {
    CLIENT("CLIENT"),
    OPERATOR("OPERATOR"),
    ADMIN("ADMIN"),
    ;

    companion object {
        fun fromWire(value: String?): UserRole? =
            entries.firstOrNull { it.wire == value }
    }
}
