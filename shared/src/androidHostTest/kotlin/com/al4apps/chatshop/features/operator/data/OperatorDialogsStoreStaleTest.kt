package com.al4apps.chatshop.features.operator.data

import com.al4apps.chatshop.core.network.AppError
import com.al4apps.chatshop.core.network.AppResult
import com.al4apps.chatshop.features.chats.data.dto.DialogDto
import com.al4apps.chatshop.features.chats.data.dto.DialogsPageDto
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals

class OperatorDialogsStoreStaleTest {

    @Test
    fun staleResponseDoesNotOverrideNewFilter() = runBlocking {
        val gate = CompletableDeferred<Unit>()
        val api = GatedOperatorApi(oldResponseGate = gate)
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
        val store = OperatorDialogsStore(api, scope)

        store.load(DialogListQuery.queue().copy(query = "old"))
        delay(100)

        store.load(DialogListQuery.queue().copy(query = "new"))
        delay(100)

        gate.complete(Unit)
        delay(200)

        assertEquals("new", store.state.value.query?.query)
        assertEquals(listOf("new"), store.state.value.items.map { it.id })

        scope.cancel()
    }

    private class GatedOperatorApi(
        private val oldResponseGate: CompletableDeferred<Unit>,
    ) : OperatorApi {

        override suspend fun getDialogs(query: DialogListQuery): AppResult<DialogsPageDto> {
            if (query.query == "old") {
                oldResponseGate.await()
                return AppResult.Success(page(id = "old", offset = query.offset))
            }
            return AppResult.Success(page(id = "new", offset = query.offset))
        }

        private fun page(id: String, offset: Long) = DialogsPageDto(
            items = listOf(
                DialogDto(
                    id = id,
                    status = "NEW",
                    createdAt = "2026-11-15T10:00:00Z",
                    queuedAt = "2026-11-15T10:00:00Z",
                ),
            ),
            total = 1,
            hasMore = false,
            limit = 100,
            offset = offset,
            serverTime = "2026-11-15T10:01:00Z",
        )

        override suspend fun getDialog(dialogId: String) = AppResult.Failure(AppError.Unknown)

        override suspend fun assign(dialogId: String) = AppResult.Failure(AppError.Unknown)

        override suspend fun release(dialogId: String) = AppResult.Failure(AppError.Unknown)

        override suspend fun releaseAll() = AppResult.Failure(AppError.Unknown)

        override suspend fun blockClient(dialogId: String, reason: String) =
            AppResult.Failure(AppError.Unknown)

        override suspend fun unblockClient(dialogId: String) =
            AppResult.Failure(AppError.Unknown)
    }
}
