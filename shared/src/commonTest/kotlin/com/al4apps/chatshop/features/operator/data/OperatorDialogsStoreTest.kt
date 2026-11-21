package com.al4apps.chatshop.features.operator.data

import com.al4apps.chatshop.core.network.AppError
import com.al4apps.chatshop.core.network.AppResult
import com.al4apps.chatshop.features.chats.data.dto.DialogDto
import com.al4apps.chatshop.features.chats.data.dto.DialogsPageDto
import com.al4apps.chatshop.features.operator.data.dto.ReleaseAllResponse
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class OperatorDialogsStoreTest {

    @Test
    fun loadsFirstPageAndDeduplicatesNext() {
        val api = FakeOperatorApi(
            pages = mutableListOf(
                page(offset = 0, ids = listOf("1", "2"), total = 3, hasMore = true),
                page(offset = 2, ids = listOf("2", "3"), total = 3, hasMore = false),
            ),
        )
        val store = OperatorDialogsStore(api, CoroutineScope(Dispatchers.Unconfined))

        store.load(DialogListQuery.queue())
        assertEquals(listOf("1", "2"), store.state.value.items.map { it.id })
        assertEquals(3, store.state.value.total)
        assertTrue(store.state.value.hasMore)

        store.loadMore()
        assertEquals(listOf("1", "2", "3"), store.state.value.items.map { it.id })
        assertFalse(store.state.value.hasMore)
    }

    @Test
    fun newFilterResetsItems() {
        val api = FakeOperatorApi(
            pages = mutableListOf(
                page(offset = 0, ids = listOf("1", "2"), total = 2, hasMore = false),
                page(offset = 0, ids = listOf("9"), total = 1, hasMore = false),
            ),
        )
        val store = OperatorDialogsStore(api, CoroutineScope(Dispatchers.Unconfined))

        store.load(DialogListQuery.queue())
        store.load(DialogListQuery.active())

        assertEquals(listOf("9"), store.state.value.items.map { it.id })
        assertEquals(1, store.state.value.total)
    }

    @Test
    fun failureExposesError() {
        val api = FakeOperatorApi(pages = mutableListOf(null))
        val store = OperatorDialogsStore(api, CoroutineScope(Dispatchers.Unconfined))

        store.load(DialogListQuery.queue())

        assertNotNull(store.state.value.error)
        assertFalse(store.state.value.isLoading)
    }

    private fun page(
        offset: Long,
        ids: List<String>,
        total: Long,
        hasMore: Boolean,
    ) = DialogsPageDto(
        items = ids.map { id ->
            DialogDto(
                id = id,
                status = "NEW",
                createdAt = "2026-11-15T10:00:00Z",
                queuedAt = "2026-11-15T10:00:00Z",
            )
        },
        total = total,
        hasMore = hasMore,
        limit = 50,
        offset = offset,
        serverTime = "2026-11-15T10:01:00Z",
    )

    private class FakeOperatorApi(
        private val pages: MutableList<DialogsPageDto?>,
    ) : OperatorApi {

        override suspend fun getDialogs(query: DialogListQuery): AppResult<DialogsPageDto> {
            val page = pages.removeFirstOrNull()
                ?: return AppResult.Failure(AppError.Api(status = 500, title = "Error", detail = null))
            return if (page == null) {
                AppResult.Failure(AppError.Network)
            } else {
                AppResult.Success(page)
            }
        }

        override suspend fun getDialog(dialogId: String) =
            AppResult.Failure(AppError.Unknown)

        override suspend fun assign(dialogId: String) =
            AppResult.Failure(AppError.Unknown)

        override suspend fun release(dialogId: String) =
            AppResult.Failure(AppError.Unknown)

        override suspend fun releaseAll() =
            AppResult.Failure(AppError.Unknown)

        override suspend fun blockClient(dialogId: String, reason: String) =
            AppResult.Failure(AppError.Unknown)

        override suspend fun unblockClient(dialogId: String) =
            AppResult.Failure(AppError.Unknown)
    }
}
