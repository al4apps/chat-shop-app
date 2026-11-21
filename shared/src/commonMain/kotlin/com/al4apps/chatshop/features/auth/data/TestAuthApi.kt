package com.al4apps.chatshop.features.auth.data

import com.al4apps.chatshop.core.network.AppResult
import com.al4apps.chatshop.core.network.dto.TokenPairResponse
import com.al4apps.chatshop.features.auth.data.dto.LogoutRequest
import com.al4apps.chatshop.features.auth.data.dto.MeDto
import com.al4apps.chatshop.features.auth.data.dto.RequestCodeRequest
import com.al4apps.chatshop.features.auth.data.dto.UpdateProfileRequest
import com.al4apps.chatshop.features.auth.data.dto.VerifyCodeRequest

/**
 * Мок auth-API тестового режима: без сети. Принимает любой номер и код,
 * возвращает фейковую пару токенов. Подключается только через DI (`AppConfig.testMode`).
 */
class TestAuthApi : AuthApi {

    private var displayName: String? = null

    override suspend fun requestCode(request: RequestCodeRequest): AppResult<Unit> =
        AppResult.Success(Unit)

    override suspend fun verify(request: VerifyCodeRequest): AppResult<TokenPairResponse> =
        AppResult.Success(TEST_TOKENS)

    override suspend fun logout(request: LogoutRequest): AppResult<Unit> = AppResult.Success(Unit)

    override suspend fun me(): AppResult<MeDto> = AppResult.Success(meDto())

    override suspend fun updateProfile(request: UpdateProfileRequest): AppResult<MeDto> {
        displayName = request.displayName?.takeIf { it.isNotBlank() }
        return AppResult.Success(meDto())
    }

    private fun meDto() = MeDto(
        userId = TEST_USER_ID,
        phone = "+992900000000",
        displayName = displayName,
        role = "CLIENT",
    )

    private companion object {
        const val TEST_USER_ID = "test-user"

        val TEST_TOKENS = TokenPairResponse(
            accessToken = "test-access-token",
            refreshToken = "test-refresh-token",
            role = "CLIENT",
            expiresIn = Long.MAX_VALUE,
        )
    }
}
