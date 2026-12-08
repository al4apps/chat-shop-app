package com.al4apps.chatshop.features.account.domain

import com.al4apps.chatshop.core.network.AppResult

/** Удаление аккаунта клиента: код подтверждения, удаление и локальная очистка. */
interface AccountInteractor {

    /** Запрашивает SMS-код отдельного назначения для удаления аккаунта. */
    suspend fun requestDeletionCode(): AppResult<Unit>

    /**
     * Удаляет аккаунт по коду. При успехе или `409 already_deleted` очищает локальные
     * данные и токены и завершает сессию; при ошибке состояние не меняется.
     */
    suspend fun deleteAccount(code: String): AppResult<Unit>
}
