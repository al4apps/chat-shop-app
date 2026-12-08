package com.al4apps.chatshop.features.account.data

import com.al4apps.chatshop.core.network.AppError
import com.al4apps.chatshop.core.network.AppResult
import com.al4apps.chatshop.core.session.SessionManager
import com.al4apps.chatshop.core.session.SessionTokenCoordinator
import com.al4apps.chatshop.core.session.UserDataCleaner
import com.al4apps.chatshop.features.account.domain.AccountInteractor

class DefaultAccountInteractor(
    private val api: AccountApi,
    private val dataCleaner: UserDataCleaner,
    private val tokens: SessionTokenCoordinator,
    private val sessionManager: SessionManager,
) : AccountInteractor {

    override suspend fun requestDeletionCode(): AppResult<Unit> = api.requestDeletionCode()

    override suspend fun deleteAccount(code: String): AppResult<Unit> =
        when (val result = api.deleteAccount(code)) {
            is AppResult.Success -> {
                finishDeletion()
                result
            }

            is AppResult.Failure -> {
                if (result.error.isAlreadyDeleted()) {
                    finishDeletion()
                    AppResult.Success(Unit)
                } else {
                    result
                }
            }
        }

    /**
     * Локальный выход после удаления. Сервер уже отозвал refresh/device-токены,
     * поэтому `POST /auth/logout` не нужен.
     */
    private suspend fun finishDeletion() {
        dataCleaner.clearChatData()
        tokens.clear()
        sessionManager.onLoggedOut()
    }

    private fun AppError.isAlreadyDeleted(): Boolean =
        this is AppError.Api && code == "already_deleted"
}
