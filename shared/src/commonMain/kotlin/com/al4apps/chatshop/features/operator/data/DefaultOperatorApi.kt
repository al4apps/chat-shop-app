package com.al4apps.chatshop.features.operator.data

import com.al4apps.chatshop.core.network.AppResult
import com.al4apps.chatshop.core.network.apiCall
import com.al4apps.chatshop.features.chats.data.dto.DialogDto
import com.al4apps.chatshop.features.chats.data.dto.DialogsPageDto
import com.al4apps.chatshop.features.operator.data.dto.BlockClientRequest
import com.al4apps.chatshop.features.operator.data.dto.ReleaseAllResponse
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody

class DefaultOperatorApi(
    private val client: HttpClient,
) : OperatorApi {

    override suspend fun getDialogs(query: DialogListQuery): AppResult<DialogsPageDto> = apiCall {
        client.get("dialogs") {
            query.toQueryParameters().forEach { (name, value) ->
                parameter(name, value)
            }
        }
    }

    override suspend fun getDialog(dialogId: String): AppResult<DialogDto> = apiCall {
        client.get("dialogs/$dialogId")
    }

    override suspend fun assign(dialogId: String): AppResult<DialogDto> = apiCall {
        client.post("dialogs/$dialogId/assign")
    }

    override suspend fun release(dialogId: String): AppResult<DialogDto> = apiCall {
        client.post("dialogs/$dialogId/release")
    }

    override suspend fun releaseAll(): AppResult<ReleaseAllResponse> = apiCall {
        client.post("operators/me/dialogs/release-all")
    }

    override suspend fun blockClient(dialogId: String, reason: String): AppResult<DialogDto> = apiCall {
        client.post("dialogs/$dialogId/client/block") {
            setBody(BlockClientRequest(reason = reason))
        }
    }

    override suspend fun unblockClient(dialogId: String): AppResult<DialogDto> = apiCall {
        client.post("dialogs/$dialogId/client/unblock")
    }

    override suspend fun reopenDialog(dialogId: String): AppResult<DialogDto> = apiCall {
        client.post("dialogs/$dialogId/reopen")
    }
}
