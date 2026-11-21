package com.al4apps.chatshop.features.operator.data

import com.al4apps.chatshop.core.network.AppResult
import com.al4apps.chatshop.features.operator.data.dto.CleanupResponse
import com.al4apps.chatshop.features.operator.data.dto.DeleteOperatorResponse
import com.al4apps.chatshop.features.operator.data.dto.OperatorSummaryDto
import com.al4apps.chatshop.features.operator.data.dto.UserCardDto
import com.al4apps.chatshop.features.operator.data.dto.UsersResponseDto

/** Админские операции операторского приложения. */
interface AdminApi {

    suspend fun getOperators(): AppResult<List<OperatorSummaryDto>>

    suspend fun createOperator(phone: String): AppResult<Unit>

    suspend fun deleteOperator(id: String): AppResult<DeleteOperatorResponse>

    suspend fun searchUsers(query: String, limit: Int = 20, offset: Long = 0): AppResult<UsersResponseDto>

    suspend fun getUser(id: String): AppResult<UserCardDto>

    suspend fun blockUser(id: String, reason: String): AppResult<Unit>

    suspend fun unblockUser(id: String): AppResult<Unit>

    suspend fun cleanupFiles(): AppResult<CleanupResponse>
}
