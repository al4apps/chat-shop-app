package com.al4apps.chatshop.features.account.data

import com.al4apps.chatshop.core.network.AppResult

/** Тестовый режим: удаление аккаунта без сети. */
class TestAccountApi : AccountApi {

    override suspend fun requestDeletionCode(): AppResult<Unit> = AppResult.Success(Unit)

    override suspend fun deleteAccount(code: String): AppResult<Unit> = AppResult.Success(Unit)
}
