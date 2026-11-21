package com.al4apps.chatshop.features.operator.data.dto

import kotlinx.serialization.Serializable

/** Публичный ответ `GET /api/v1/app/version`. */
@Serializable
data class AppVersionDto(
    val latestVersionCode: Int,
    val latestVersionName: String,
    val apkUrl: String,
    val mandatory: Boolean = false,
    val notes: String? = null,
)
