package com.al4apps.chatshop.features.operator.data

import com.al4apps.chatshop.core.network.AppResult
import com.al4apps.chatshop.core.network.apiCall
import com.al4apps.chatshop.core.network.map
import com.al4apps.chatshop.features.operator.data.dto.AdminBlockUserRequest
import com.al4apps.chatshop.features.operator.data.dto.CleanupResponse
import com.al4apps.chatshop.features.operator.data.dto.CreateOperatorRequest
import com.al4apps.chatshop.features.operator.data.dto.DeleteOperatorResponse
import com.al4apps.chatshop.features.operator.data.dto.OperatorSummaryDto
import com.al4apps.chatshop.features.operator.data.dto.OperatorsResponseDto
import com.al4apps.chatshop.features.operator.data.dto.UserCardDto
import com.al4apps.chatshop.features.operator.data.dto.UserSummaryDto
import com.al4apps.chatshop.features.operator.data.dto.UsersResponseDto
import io.ktor.client.HttpClient
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody

class DefaultAdminApi(
    private val client: HttpClient,
) : AdminApi {

    override suspend fun getOperators(): AppResult<List<OperatorSummaryDto>> = apiCall<OperatorsResponseDto> {
        client.get("admin/operators")
    }.map { it.items }

    override suspend fun createOperator(phone: String): AppResult<Unit> = apiCall<UserSummaryDto> {
        client.post("admin/operators") {
            setBody(CreateOperatorRequest(phone = phone))
        }
    }.map { }

    override suspend fun deleteOperator(id: String): AppResult<DeleteOperatorResponse> = apiCall {
        client.delete("admin/operators/$id")
    }

    override suspend fun searchUsers(
        query: String,
        limit: Int,
        offset: Long,
    ): AppResult<UsersResponseDto> = apiCall {
        client.get("admin/users") {
            parameter("query", query)
            parameter("limit", limit)
            parameter("offset", offset)
        }
    }

    override suspend fun getUser(id: String): AppResult<UserCardDto> = apiCall {
        client.get("admin/users/$id")
    }

    override suspend fun blockUser(id: String, reason: String): AppResult<Unit> = apiCall<UserSummaryDto> {
        client.post("admin/users/$id/block") {
            setBody(AdminBlockUserRequest(reason = reason))
        }
    }.map { }

    override suspend fun unblockUser(id: String): AppResult<Unit> = apiCall<UserSummaryDto> {
        client.post("admin/users/$id/unblock")
    }.map { }

    override suspend fun cleanupFiles(): AppResult<CleanupResponse> = apiCall {
        client.post("admin/maintenance/files-cleanup")
    }
}
