package com.al4apps.chatshop.features.account.data.dto

import kotlinx.serialization.Serializable

/** Тело `DELETE /me`: код подтверждения удаления. */
@Serializable
data class DeleteAccountRequest(
    val code: String,
)
