package com.al4apps.chatshop.features.auth.data

import com.al4apps.chatshop.core.network.AppResult
import com.al4apps.chatshop.core.network.dto.TokenPairResponse
import com.al4apps.chatshop.core.network.map
import com.al4apps.chatshop.core.network.onSuccess
import com.al4apps.chatshop.core.platform.deviceLabel
import com.al4apps.chatshop.core.session.AuthTokens
import com.al4apps.chatshop.core.session.SessionManager
import com.al4apps.chatshop.core.session.SessionUser
import com.al4apps.chatshop.core.session.TokenStorage
import com.al4apps.chatshop.core.session.UserRole
import com.al4apps.chatshop.features.auth.data.dto.LogoutRequest
import com.al4apps.chatshop.features.auth.data.dto.MeDto
import com.al4apps.chatshop.features.auth.data.dto.RequestCodeRequest
import com.al4apps.chatshop.features.auth.data.dto.UpdateProfileRequest
import com.al4apps.chatshop.features.auth.data.dto.VerifyCodeRequest
import com.al4apps.chatshop.features.auth.domain.AuthInteractor

class DefaultAuthInteractor(
    private val authApi: AuthApi,
    private val tokenStorage: TokenStorage,
    private val sessionManager: SessionManager,
) : AuthInteractor {

    override suspend fun requestCode(phone: String): AppResult<Unit> =
        authApi.requestCode(RequestCodeRequest(phone = phone))

    override suspend fun verify(phone: String, code: String): AppResult<Unit> {
        val result = authApi.verify(
            VerifyCodeRequest(
                phone = phone,
                code = code,
                device = deviceLabel(),
            ),
        )

        return when (result) {
            is AppResult.Failure -> AppResult.Failure(result.error)
            is AppResult.Success -> {
                val pair = result.value
                tokenStorage.save(
                    AuthTokens(
                        accessToken = pair.accessToken,
                        refreshToken = pair.refreshToken,
                    ),
                )
                // Временно авторизуем по роли из токена; профиль догружаем ниже.
                sessionManager.onAuthorized(
                    SessionUser(
                        userId = "",
                        phone = "",
                        displayName = null,
                        role = UserRole.fromWire(pair.role) ?: UserRole.CLIENT,
                    ),
                )
                authApi.me().onSuccess { me ->
                    sessionManager.onProfileUpdated(me.toSessionUser())
                }
                AppResult.Success(Unit)
            }
        }
    }

    override suspend fun refreshProfile(): AppResult<Unit> =
        authApi.me().onSuccess { me ->
            sessionManager.onProfileUpdated(me.toSessionUser())
            if (!sessionManager.isAuthorized) {
                sessionManager.onAuthorized(me.toSessionUser())
            }
        }.map { }

    override suspend fun updateDisplayName(displayName: String?): AppResult<Unit> =
        authApi.updateProfile(
            UpdateProfileRequest(displayName = displayName?.takeIf { it.isNotBlank() }),
        ).onSuccess { me ->
            sessionManager.onProfileUpdated(me.toSessionUser())
        }.map { }

    override suspend fun logout() {
        tokenStorage.read()?.let { tokens ->
            // Ответ сервера не важен: локальная сессия чистится в любом случае.
            authApi.logout(LogoutRequest(refreshToken = tokens.refreshToken))
        }
        tokenStorage.clear()
        sessionManager.onLoggedOut()
    }
}

private fun MeDto.toSessionUser() = SessionUser(
    userId = userId,
    phone = phone,
    displayName = displayName,
    role = UserRole.fromWire(role) ?: UserRole.CLIENT,
)
