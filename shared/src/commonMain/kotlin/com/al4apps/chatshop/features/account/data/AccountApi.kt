package com.al4apps.chatshop.features.account.data

import com.al4apps.chatshop.core.network.AppResult

/** Удаление аккаунта: код подтверждения и удаление (CLIENT_GUIDE §3). */
interface AccountApi {

    /** `POST /me/deletion/request-code` — код отдельного назначения на текущий номер. */
    suspend fun requestDeletionCode(): AppResult<Unit>

    /** `DELETE /me {code}` — мягкое удаление аккаунта. */
    suspend fun deleteAccount(code: String): AppResult<Unit>
}
