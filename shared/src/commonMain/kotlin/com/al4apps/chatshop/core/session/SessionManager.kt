package com.al4apps.chatshop.core.session

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Единственный владелец состояния сессии. Создаётся один на приложение в AppGraph.
 *
 * Источники переходов:
 * - старт приложения — [SessionState] по наличию токенов в [TokenStorage];
 * - успешный verify — [onAuthorized];
 * - обновление профиля — [onProfileUpdated];
 * - невосстановимый 401 (refresh умер) — [onSessionExpired];
 * - выход пользователя — [onLoggedOut].
 */
class SessionManager(
    private val hasTokens: () -> Boolean = { false },
) {

    private val mutableState = MutableStateFlow(initialState())
    private val mutableUser = MutableStateFlow<SessionUser?>(null)

    val state: StateFlow<SessionState> = mutableState.asStateFlow()
    val user: StateFlow<SessionUser?> = mutableUser.asStateFlow()

    val isAuthorized: Boolean get() = mutableState.value == SessionState.Authorized
    val currentUser: SessionUser? get() = mutableUser.value

    /**
     * Помечает сессию авторизованной. Токены к этому моменту
     * уже сохранены вызывающей стороной.
     */
    fun onAuthorized(user: SessionUser? = null) {
        mutableUser.value = user
        mutableState.value = SessionState.Authorized
    }

    /** Обновляет профиль после `/me` или `PATCH /me`. */
    fun onProfileUpdated(user: SessionUser) {
        mutableUser.value = user
    }

    /**
     * Сессия умерла (refresh отклонён). Токены к этому моменту уже очищены
     * [SessionTokenCoordinator]; здесь меняется только состояние.
     */
    fun onSessionExpired() {
        mutableUser.value = null
        mutableState.value = SessionState.Unauthorized
    }

    /** Пользователь вышел: токены уже отозваны/удалены вызывающей стороной. */
    fun onLoggedOut() {
        mutableUser.value = null
        mutableState.value = SessionState.Unauthorized
    }

    private fun initialState(): SessionState = if (hasTokens()) {
        SessionState.Authorized
    } else {
        SessionState.Unauthorized
    }
}
