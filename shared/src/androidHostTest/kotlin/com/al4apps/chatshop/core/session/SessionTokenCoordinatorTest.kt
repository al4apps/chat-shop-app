package com.al4apps.chatshop.core.session

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SessionTokenCoordinatorTest {

    private val first = AuthTokens(accessToken = "access-1", refreshToken = "refresh-1")
    private val second = AuthTokens(accessToken = "access-2", refreshToken = "refresh-2")

    @Test
    fun saveStoresTokensAndNotifies() = runBlocking {
        var changes = 0
        val storage = FakeTokenStorage()
        val coordinator = SessionTokenCoordinator(storage) { changes++ }

        coordinator.save(first)

        assertEquals(first, coordinator.read())
        assertEquals(1, changes)
    }

    @Test
    fun clearRemovesTokensAndNotifies() = runBlocking {
        var changes = 0
        val storage = FakeTokenStorage(tokens = first)
        val coordinator = SessionTokenCoordinator(storage) { changes++ }

        coordinator.clear()

        assertNull(coordinator.read())
        assertEquals(1, changes)
    }

    @Test
    fun refreshSuccessSavesNewPair() = runBlocking {
        val storage = FakeTokenStorage(tokens = first)
        val coordinator = SessionTokenCoordinator(storage)

        val outcome = coordinator.refresh(first.accessToken) {
            TokenExchangeResult.Tokens(second)
        }

        assertEquals(RefreshOutcome.Success(second), outcome)
        assertEquals(second, coordinator.read())
    }

    @Test
    fun refreshUnauthorizedClearsSession() = runBlocking {
        val storage = FakeTokenStorage(tokens = first)
        val coordinator = SessionTokenCoordinator(storage)

        val outcome = coordinator.refresh(first.accessToken) {
            TokenExchangeResult.Unauthorized
        }

        assertEquals(RefreshOutcome.Expired, outcome)
        assertNull(coordinator.read())
    }

    @Test
    fun refreshServerErrorKeepsTokens() = runBlocking {
        val storage = FakeTokenStorage(tokens = first)
        val coordinator = SessionTokenCoordinator(storage)

        val outcome = coordinator.refresh(first.accessToken) {
            TokenExchangeResult.ServerError
        }

        assertEquals(RefreshOutcome.ServerError, outcome)
        assertEquals(first, coordinator.read())
    }

    @Test
    fun refreshNetworkFailureKeepsTokens() = runBlocking {
        val storage = FakeTokenStorage(tokens = first)
        val coordinator = SessionTokenCoordinator(storage)

        val outcome = coordinator.refresh(first.accessToken) {
            TokenExchangeResult.NetworkFailure
        }

        assertEquals(RefreshOutcome.NetworkFailure, outcome)
        assertEquals(first, coordinator.read())
    }

    @Test
    fun refreshUsesCurrentPairWhenAnotherRequestRotatedIt() = runBlocking {
        val storage = FakeTokenStorage(tokens = second)
        val coordinator = SessionTokenCoordinator(storage)
        var exchangeCalled = false

        val outcome = coordinator.refresh(oldAccessToken = first.accessToken) {
            exchangeCalled = true
            TokenExchangeResult.Tokens(first)
        }

        assertEquals(RefreshOutcome.Current(second), outcome)
        assertTrue(!exchangeCalled)
    }

    @Test
    fun logoutClearsTokensBeforeRevoke() = runBlocking {
        val storage = FakeTokenStorage(tokens = first)
        val coordinator = SessionTokenCoordinator(storage)
        var revoked: String? = null

        coordinator.logout { refreshToken ->
            revoked = refreshToken
            assertNull(coordinator.read())
        }

        assertEquals(first.refreshToken, revoked)
        assertNull(coordinator.read())
    }

    @Test
    fun refreshAfterLogoutIsDiscarded() = runBlocking {
        val storage = FakeTokenStorage(tokens = first)
        val coordinator = SessionTokenCoordinator(storage)
        val gate = CompletableDeferred<Unit>()
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

        val refresh = scope.async {
            coordinator.refresh(first.accessToken) {
                gate.await()
                TokenExchangeResult.Tokens(second)
            }
        }
        delay(100)

        coordinator.logout { }
        gate.complete(Unit)

        assertEquals(RefreshOutcome.Outdated, refresh.await())
        assertNull(coordinator.read())
        scope.cancel()
    }

    @Test
    fun expiredRefreshWithoutTokensDoesNotCallExchange() = runBlocking {
        val storage = FakeTokenStorage()
        val coordinator = SessionTokenCoordinator(storage)
        var exchangeCalled = false

        val outcome = coordinator.refresh(null) {
            exchangeCalled = true
            TokenExchangeResult.Tokens(first)
        }

        assertEquals(RefreshOutcome.Expired, outcome)
        assertTrue(!exchangeCalled)
        assertNull(coordinator.readInitial())
    }

    private class FakeTokenStorage(
        var tokens: AuthTokens? = null,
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
