package com.al4apps.chatshop.core.network

import com.al4apps.chatshop.core.network.dto.RefreshTokenRequest
import com.al4apps.chatshop.core.network.dto.TokenPairResponse
import com.al4apps.chatshop.core.session.AuthTokens
import com.al4apps.chatshop.core.session.RefreshOutcome
import com.al4apps.chatshop.core.session.SessionManager
import com.al4apps.chatshop.core.session.SessionTokenCoordinator
import com.al4apps.chatshop.core.session.TokenExchangeResult
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.auth.Auth
import io.ktor.client.plugins.auth.providers.BearerTokens
import io.ktor.client.plugins.auth.providers.bearer
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

/**
 * Собирает единственный [HttpClient] приложения:
 * - base URL из [ApiConfig], JSON через kotlinx.serialization;
 * - Bearer-авторизация: access подставляется во все запросы, кроме auth-эндпоинтов;
 * - `401/403` → refresh через [SessionTokenCoordinator]; параллельные запросы ждут один refresh;
 * - `401/403` от refresh — сессия завершается, `5xx`/сеть — запрос падает, сессия живёт.
 */
class HttpClientFactory(
    private val engine: HttpClientEngine,
    private val config: ApiConfig,
    private val json: Json,
    private val tokens: SessionTokenCoordinator,
    private val sessionManager: SessionManager,
) {

    fun create(): HttpClient = HttpClient(engine) {
        expectSuccess = false

        install(ContentNegotiation) {
            json(json)
        }

        install(Logging) {
            level = LogLevel.INFO
            sanitizeHeader { it == HttpHeaders.Authorization }
        }

        defaultRequest {
            url("${config.baseUrl}/")
            contentType(ContentType.Application.Json)
        }

        install(Auth) {
            bearer {
                loadTokens {
                    tokens.read()?.let { BearerTokens(it.accessToken, it.refreshToken) }
                }
                refreshTokens {
                    val outcome = tokens.refresh(oldTokens?.accessToken) { refreshToken ->
                        try {
                            val response = client.post("auth/refresh") {
                                markAsRefreshTokenRequest()
                                setBody(RefreshTokenRequest(refreshToken = refreshToken))
                            }
                            when {
                                response.status.isSuccess() -> {
                                    val pair = response.body<TokenPairResponse>()
                                    TokenExchangeResult.Tokens(
                                        tokens = AuthTokens(
                                            accessToken = pair.accessToken,
                                            refreshToken = pair.refreshToken,
                                        ),
                                    )
                                }

                                response.status == HttpStatusCode.Unauthorized ||
                                    response.status == HttpStatusCode.Forbidden ->
                                    TokenExchangeResult.Unauthorized

                                else -> TokenExchangeResult.ServerError
                            }
                        } catch (e: Exception) {
                            TokenExchangeResult.NetworkFailure
                        }
                    }
                    when (outcome) {
                        is RefreshOutcome.Success -> BearerTokens(
                            accessToken = outcome.tokens.accessToken,
                            refreshToken = outcome.tokens.refreshToken,
                        )

                        is RefreshOutcome.Current -> BearerTokens(
                            accessToken = outcome.tokens.accessToken,
                            refreshToken = outcome.tokens.refreshToken,
                        )

                        RefreshOutcome.Expired -> {
                            sessionManager.onSessionExpired()
                            null
                        }

                        RefreshOutcome.ServerError,
                        RefreshOutcome.NetworkFailure,
                        RefreshOutcome.Outdated,
                        -> null
                    }
                }
                sendWithoutRequest { request ->
                    "auth" !in request.url.encodedPathSegments
                }
            }
        }
    }

}
