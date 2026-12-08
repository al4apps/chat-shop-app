package com.al4apps.chatshop.features.auth.data.dto

import kotlinx.serialization.Serializable

/** Абсолютные ссылки на юридические документы из `GET /me`. */
@Serializable
data class LegalLinksDto(
    val privacyUrl: String,
    val termsUrl: String,
    val deleteAccountUrl: String,
)
