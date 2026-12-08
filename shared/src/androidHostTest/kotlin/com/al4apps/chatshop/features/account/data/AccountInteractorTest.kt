package com.al4apps.chatshop.features.account.data

import com.al4apps.chatshop.core.network.AppError
import com.al4apps.chatshop.core.network.AppResult
import com.al4apps.chatshop.core.session.AuthTokens
import com.al4apps.chatshop.core.session.SessionManager
import com.al4apps.chatshop.core.session.SessionState
import com.al4apps.chatshop.core.session.SessionTokenCoordinator
import com.al4apps.chatshop.core.session.TokenStorage
import com.al4apps.chatshop.core.session.UserDataCleaner
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class AccountInteractorTest {

    private val tokens = AuthTokens(accessToken = "access", refreshToken = "refresh")

    @Test
    fun deletionClearsDataAndSession(): Unit = runBlocking {
        val storage = FakeTokenStorage(tokens)
        val coordinator = SessionTokenCoordinator(storage)
        val session = SessionManager(hasTokens = { true }).apply { onAuthorized() }
        val cleaner = CountingCleaner()
        val interactor = DefaultAccountInteractor(
            api = AccountApiStub(AppResult.Success(Unit)),
            dataCleaner = cleaner,
            tokens = coordinator,
            sessionManager = session,
        )

        val result = interactor.deleteAccount("123456")

        assertTrue(result is AppResult.Success)
        assertEquals(1, cleaner.calls)
        assertNull(storage.tokens)
        assertEquals(SessionState.Unauthorized, session.state.value)
    }

    @Test
    fun alreadyDeletedIsTreatedAsSuccess(): Unit = runBlocking {
        val storage = FakeTokenStorage(tokens)
        val cleaner = CountingCleaner()
        val interactor = DefaultAccountInteractor(
            api = AccountApiStub(
                AppResult.Failure(
                    AppError.Api(status = 409, title = "Conflict", detail = null, code = "already_deleted"),
                ),
            ),
            dataCleaner = cleaner,
            tokens = SessionTokenCoordinator(storage),
            sessionManager = SessionManager(hasTokens = { true }).apply { onAuthorized() },
        )

        val result = interactor.deleteAccount("123456")

        assertTrue(result is AppResult.Success)
        assertEquals(1, cleaner.calls)
        assertNull(storage.tokens)
    }

    @Test
    fun failedDeletionKeepsDataAndTokens(): Unit = runBlocking {
        val storage = FakeTokenStorage(tokens)
        val cleaner = CountingCleaner()
        val interactor = DefaultAccountInteractor(
            api = AccountApiStub(AppResult.Failure(AppError.Network)),
            dataCleaner = cleaner,
            tokens = SessionTokenCoordinator(storage),
            sessionManager = SessionManager(hasTokens = { true }).apply { onAuthorized() },
        )

        val result = interactor.deleteAccount("123456")

        assertTrue(result is AppResult.Failure)
        assertEquals(0, cleaner.calls)
        assertNotNull(storage.tokens)
    }

    @Test
    fun requestCodeIsProxied(): Unit = runBlocking {
        val api = AccountApiStub(AppResult.Success(Unit))
        val interactor = DefaultAccountInteractor(
            api = api,
            dataCleaner = CountingCleaner(),
            tokens = SessionTokenCoordinator(FakeTokenStorage(null)),
            sessionManager = SessionManager(hasTokens = { false }),
        )

        val result = interactor.requestDeletionCode()

        assertTrue(result is AppResult.Success)
        assertEquals(1, api.requestCodeCalls)
    }

    private class AccountApiStub(
        private val deleteResult: AppResult<Unit>,
    ) : AccountApi {

        var requestCodeCalls = 0

        override suspend fun requestDeletionCode(): AppResult<Unit> {
            requestCodeCalls++
            return AppResult.Success(Unit)
        }

        override suspend fun deleteAccount(code: String): AppResult<Unit> = deleteResult
    }

    private class CountingCleaner : UserDataCleaner {
        var calls = 0

        override suspend fun clearChatData() {
            calls++
        }
    }

    private class FakeTokenStorage(
        var tokens: AuthTokens?,
    ) : TokenStorage {

        override fun readInitial(): AuthTokens? = tokens

        override suspend fun read(): AuthTokens? = tokens

        override suspend fun save(tokens: AuthTokens) {
            this.tokens = tokens
        }

        override suspend fun clear() {
            tokens = null
        }
    }
}
