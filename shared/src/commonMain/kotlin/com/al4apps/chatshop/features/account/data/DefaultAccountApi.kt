package com.al4apps.chatshop.features.account.data

import com.al4apps.chatshop.core.network.AppResult
import com.al4apps.chatshop.core.network.apiCall
import com.al4apps.chatshop.features.account.data.dto.DeleteAccountRequest
import io.ktor.client.HttpClient
import io.ktor.client.request.delete
import io.ktor.client.request.post
import io.ktor.client.request.setBody

/** Сетевая реализация удаления аккаунта. */
class DefaultAccountApi(
    private val client: HttpClient,
) : AccountApi {

    override suspend fun requestDeletionCode(): AppResult<Unit> = apiCall {
        client.post("me/deletion/request-code")
    }

    override suspend fun deleteAccount(code: String): AppResult<Unit> = apiCall {
        client.delete("me") {
            setBody(DeleteAccountRequest(code = code))
        }
    }
}
