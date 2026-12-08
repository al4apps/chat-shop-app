package com.al4apps.chatshop.core.session

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** Результат сетевого обмена refresh-токена на новую пару. */
sealed interface TokenExchangeResult {

    /** Сервер выдал новую пару. */
    data class Tokens(val tokens: AuthTokens) : TokenExchangeResult

    /** `401`/`403`: refresh-токен недействителен. */
    data object Unauthorized : TokenExchangeResult

    /** Прочие ответы сервера (`5xx` и т.п.); сессию не трогаем. */
    data object ServerError : TokenExchangeResult

    /** Сеть недоступна; сессию не трогаем. */
    data object NetworkFailure : TokenExchangeResult
}

/** Итог обновления пары токенов. */
sealed interface RefreshOutcome {

    /** Пара обновлена и сохранена. */
    data class Success(val tokens: AuthTokens) : RefreshOutcome

    /** Другой запрос уже обновил пару — используем актуальную из хранилища. */
    data class Current(val tokens: AuthTokens) : RefreshOutcome

    /** Сессия завершена: `401`/`403` или токенов не было. */
    data object Expired : RefreshOutcome

    /** Сервер ответил ошибкой (`5xx`); токены сохранены. */
    data object ServerError : RefreshOutcome

    /** Сетевая ошибка; токены сохранены. */
    data object NetworkFailure : RefreshOutcome

    /** За время запроса прошёл logout — ответ не применяем. */
    data object Outdated : RefreshOutcome
}

/**
 * Единственный владелец пары токенов.
 *
 * Сериализует чтение, сохранение, очистку, refresh и logout одним мьютексом.
 * Сетевой обмен идёт вне блокировки; запоздавший ответ refresh отбрасывается,
 * если за это время сессию очистили (поколение изменилось).
 */
class SessionTokenCoordinator(
    private val storage: TokenStorage,
    private val onTokensChanged: () -> Unit = {},
) {

    private val mutex = Mutex()

    /** Поколение хранилища: меняется при каждой очистке. */
    private var generation: Long = 0

    /** Синхронное чтение для выбора стартового экрана. */
    fun readInitial(): AuthTokens? = storage.readInitial()

    suspend fun read(): AuthTokens? = mutex.withLock { storage.read() }

    suspend fun save(tokens: AuthTokens) {
        mutex.withLock { saveLocked(tokens) }
    }

    suspend fun clear() {
        mutex.withLock { clearLocked() }
    }

    /**
     * Обновляет пару токенов.
     *
     * @param oldAccessToken access-токен, с которым столкнулись; если в хранилище уже
     *   другая пара, возвращается [RefreshOutcome.Current] без запроса.
     * @param exchange сетевой обмен refresh-токена на новую пару.
     */
    suspend fun refresh(
        oldAccessToken: String?,
        exchange: suspend (refreshToken: String) -> TokenExchangeResult,
    ): RefreshOutcome {
        val snapshot = mutex.withLock {
            val current = storage.read() ?: return RefreshOutcome.Expired
            if (oldAccessToken != null && current.accessToken != oldAccessToken) {
                return RefreshOutcome.Current(current)
            }
            current to generation
        }

        val exchangeResult = exchange(snapshot.first.refreshToken)

        return mutex.withLock {
            if (generation != snapshot.second) return@withLock RefreshOutcome.Outdated
            when (exchangeResult) {
                is TokenExchangeResult.Tokens -> {
                    saveLocked(exchangeResult.tokens)
                    RefreshOutcome.Success(exchangeResult.tokens)
                }

                TokenExchangeResult.Unauthorized -> {
                    clearLocked()
                    RefreshOutcome.Expired
                }

                TokenExchangeResult.ServerError -> RefreshOutcome.ServerError
                TokenExchangeResult.NetworkFailure -> RefreshOutcome.NetworkFailure
            }
        }
    }

    /**
     * Локально завершает сессию и best-effort отзывает refresh-токен на сервере.
     *
     * Очистка выполняется до сетевого вызова: запоздавший refresh не сможет сохранить
     * токены после logout.
     */
    suspend fun logout(revoke: suspend (refreshToken: String) -> Unit) {
        val tokens = mutex.withLock {
            val current = storage.read()
            clearLocked()
            current
        }
        if (tokens != null) {
            runCatching { revoke(tokens.refreshToken) }
        }
    }

    private suspend fun saveLocked(tokens: AuthTokens) {
        storage.save(tokens)
        onTokensChanged()
    }

    private suspend fun clearLocked() {
        storage.clear()
        generation += 1
        onTokensChanged()
    }
}
