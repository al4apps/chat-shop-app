package com.al4apps.chatshop.features.operator.data

import com.al4apps.chatshop.core.network.AppResult
import com.al4apps.chatshop.core.network.apiCall
import com.al4apps.chatshop.features.operator.data.dto.AppVersionDto
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.parameter

/** Проверка актуальной версии APK до входа в аккаунт. */
interface AppVersionApi {

    suspend fun getVersion(
        platform: String = "android",
        channel: String = "operator",
    ): AppResult<AppVersionDto>
}

class DefaultAppVersionApi(
    private val client: HttpClient,
) : AppVersionApi {

    override suspend fun getVersion(
        platform: String,
        channel: String,
    ): AppResult<AppVersionDto> = apiCall {
        client.get("app/version") {
            parameter("platform", platform)
            parameter("channel", channel)
        }
    }
}
