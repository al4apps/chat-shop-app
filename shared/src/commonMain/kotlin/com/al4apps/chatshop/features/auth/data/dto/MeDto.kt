package com.al4apps.chatshop.features.auth.data.dto

import kotlinx.serialization.Serializable

/** Профиль из `GET /me` и `PATCH /me`. */
@Serializable
data class MeDto(
    val userId: String,
    val phone: String,
    val displayName: String? = null,
    val role: String,
    val ordersCount: Long? = null,
    val canDeleteAccount: Boolean = false,
    val legal: LegalLinksDto? = null,
)

/** Тело `PATCH /me`; null или пустая строка стирают имя. */
@Serializable
data class UpdateProfileRequest(
    val displayName: String?,
)
