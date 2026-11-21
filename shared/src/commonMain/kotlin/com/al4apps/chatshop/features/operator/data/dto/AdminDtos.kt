package com.al4apps.chatshop.features.operator.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class OperatorSummaryDto(
    val id: String,
    val phone: String,
    val displayName: String? = null,
    val isBlocked: Boolean = false,
    val assignedCount: Long = 0,
    val lastSeenAt: String? = null,
)

@Serializable
data class OperatorsResponseDto(
    val items: List<OperatorSummaryDto> = emptyList(),
)

@Serializable
data class UserSummaryDto(
    val id: String,
    val phone: String,
    val displayName: String? = null,
    val role: String,
    val isBlocked: Boolean = false,
)

@Serializable
data class UsersResponseDto(
    val items: List<UserSummaryDto> = emptyList(),
    val total: Long = 0,
)

@Serializable
data class UserCardDto(
    val id: String,
    val phone: String,
    val displayName: String? = null,
    val role: String,
    val isBlocked: Boolean = false,
    val blockReason: String? = null,
    val blockedAt: String? = null,
    val createdAt: String,
    val dialogsCount: Long = 0,
)

@Serializable
data class CreateOperatorRequest(
    val phone: String,
)

@Serializable
data class DeleteOperatorResponse(
    val released: Int = 0,
)

@Serializable
data class AdminBlockUserRequest(
    val reason: String,
)

@Serializable
data class CleanupResponse(
    val cleaned: Int = 0,
)
