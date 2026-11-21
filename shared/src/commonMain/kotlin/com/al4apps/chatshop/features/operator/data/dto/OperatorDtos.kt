package com.al4apps.chatshop.features.operator.data.dto

import kotlinx.serialization.Serializable

/** Ответ `POST /operators/me/dialogs/release-all`. */
@Serializable
data class ReleaseAllResponse(
    val released: Int = 0,
)

/** Тело блокировки клиента: причина обязательна. */
@Serializable
data class BlockClientRequest(
    val reason: String,
)
