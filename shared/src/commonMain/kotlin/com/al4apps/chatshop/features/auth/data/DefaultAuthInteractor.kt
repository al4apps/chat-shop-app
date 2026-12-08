package com.al4apps.chatshop.features.auth.data

import com.al4apps.chatshop.core.network.AppResult
import com.al4apps.chatshop.core.network.map
import com.al4apps.chatshop.core.network.onSuccess
import com.al4apps.chatshop.core.platform.deviceLabel
import com.al4apps.chatshop.core.session.AccountDataIsolator
import com.al4apps.chatshop.core.session.AuthTokens
import com.al4apps.chatshop.core.session.LegalLinks
import com.al4apps.chatshop.core.session.SessionManager
import com.al4apps.chatshop.core.session.SessionTokenCoordinator
import com.al4apps.chatshop.core.session.SessionUser
import com.al4apps.chatshop.core.session.UserRole
import com.al4apps.chatshop.features.auth.data.dto.LogoutRequest
import com.al4apps.chatshop.features.auth.data.dto.MeDto
import com.al4apps.chatshop.features.auth.data.dto.RequestCodeRequest
import com.al4apps.chatshop.features.auth.data.dto.UpdateProfileRequest
import com.al4apps.chatshop.features.auth.data.dto.VerifyCodeRequest
import com.al4apps.chatshop.features.auth.domain.AuthInteractor

class DefaultAuthInteractor(
    private val authApi: AuthApi,
    private val tokens: SessionTokenCoordinator,
    private val sessionManager: SessionManager,
    private val accountDataIsolator: AccountDataIsolator,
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
                tokens.save(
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
                val me = authApi.me()
                if (me is AppResult.Success) {
                    accountDataIsolator.onProfile(me.value.userId)
                    sessionManager.onProfileUpdated(me.value.toSessionUser())
                }
                AppResult.Success(Unit)
            }
        }
    }

    override suspend fun refreshProfile(): AppResult<Unit> {
        val result = authApi.me()
        if (result is AppResult.Success) {
            accountDataIsolator.onProfile(result.value.userId)
            sessionManager.onProfileUpdated(result.value.toSessionUser())
            if (!sessionManager.isAuthorized) {
                sessionManager.onAuthorized(result.value.toSessionUser())
            }
        }
        return result.map { }
    }

    override suspend fun updateDisplayName(displayName: String?): AppResult<Unit> =
        authApi.updateProfile(
            UpdateProfileRequest(displayName = displayName?.takeIf { it.isNotBlank() }),
        ).onSuccess { me ->
            sessionManager.onProfileUpdated(me.toSessionUser())
        }.map { }

    override suspend fun logout() {
        tokens.logout { refreshToken ->
            // Ответ сервера не важен: локальная сессия уже очищена координатором.
            authApi.logout(LogoutRequest(refreshToken = refreshToken))
        }
        sessionManager.onLoggedOut()
    }
}

private fun MeDto.toSessionUser() = SessionUser(
    userId = userId,
    phone = phone,
    displayName = displayName,
    role = UserRole.fromWire(role) ?: UserRole.CLIENT,
    ordersCount = ordersCount,
    canDeleteAccount = canDeleteAccount,
    legal = legal?.let {
        LegalLinks(
            privacyUrl = it.privacyUrl,
            termsUrl = it.termsUrl,
            deleteAccountUrl = it.deleteAccountUrl,
        )
    },
)
