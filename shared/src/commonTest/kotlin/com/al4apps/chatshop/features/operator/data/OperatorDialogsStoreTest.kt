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

    @Test
    fun refreshUsesCurrentQuery() {
        val api = RespondingApi { query -> page(query, ids = listOf("1"), total = 1, hasMore = false) }
        val store = OperatorDialogsStore(api, CoroutineScope(Dispatchers.Unconfined))
        val query = DialogListQuery.queue().copy(query = "910", hideBlocked = true)

        store.load(query)
        store.refresh()

        val request = api.requests.last()
        assertEquals("910", request.query)
        assertEquals(true, request.hideBlocked)
        assertEquals(DialogListQuery.LIST_LIMIT, request.limit)
        assertEquals(0L, request.offset)
    }

    @Test
    fun refreshWithoutLoadedQueryUsesDefault() {
        val api = RespondingApi { query -> page(query, ids = listOf("1"), total = 1, hasMore = false) }
        val store = OperatorDialogsStore(
            api = api,
            scope = CoroutineScope(Dispatchers.Unconfined),
            defaultQuery = { DialogListQuery.active() },
        )

        store.refresh()

        assertEquals(DialogScope.ASSIGNED, api.requests.single().scope)
        assertEquals(DialogListQuery.LIST_LIMIT, api.requests.single().limit)
    }

    @Test
    fun refreshKeepsLoadedPagesAndLoadsWindow() {
        val api = GeneratingApi(total = 150)
        val store = OperatorDialogsStore(api, CoroutineScope(Dispatchers.Unconfined))

        store.load(DialogListQuery.queue())
        store.loadMore()
        assertEquals(150, store.state.value.items.size)

        store.refresh()

        assertEquals(150, store.state.value.items.size)
        assertEquals(150L, store.state.value.offset)
        assertEquals(listOf(100, 50), api.requests.takeLast(2).map { it.limit })
        assertEquals(listOf(0L, 100L), api.requests.takeLast(2).map { it.offset })
    }

    @Test
    fun refreshFailureKeepsLoadedItems() {
        val api = GeneratingApi(total = 3).apply { fail = true }
        val store = OperatorDialogsStore(api, CoroutineScope(Dispatchers.Unconfined))

        api.fail = false
        store.load(DialogListQuery.queue())
        assertEquals(3, store.state.value.items.size)

        api.fail = true
        store.refresh()

        assertEquals(3, store.state.value.items.size)
        assertNotNull(store.state.value.error)
    }

    private fun page(
        offset: Long,
        ids: List<String>,
        total: Long,
        hasMore: Boolean,
    ) = page(
        query = DialogListQuery.queue().copy(offset = offset),
        ids = ids,
        total = total,
        hasMore = hasMore,
    )

    private fun page(
        query: DialogListQuery,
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
        limit = query.limit,
        offset = query.offset,
        serverTime = "2026-11-15T10:01:00Z",
    )

    private class RespondingApi(
        private val responder: (DialogListQuery) -> DialogsPageDto,
    ) : OperatorApi {

        val requests = mutableListOf<DialogListQuery>()

        override suspend fun getDialogs(query: DialogListQuery): AppResult<DialogsPageDto> {
            requests += query
            return AppResult.Success(responder(query))
        }

        override suspend fun getDialog(dialogId: String) = AppResult.Failure(AppError.Unknown)

        override suspend fun assign(dialogId: String) = AppResult.Failure(AppError.Unknown)

        override suspend fun release(dialogId: String) = AppResult.Failure(AppError.Unknown)

        override suspend fun releaseAll() = AppResult.Failure(AppError.Unknown)

        override suspend fun blockClient(dialogId: String, reason: String) =
            AppResult.Failure(AppError.Unknown)

        override suspend fun unblockClient(dialogId: String) =
            AppResult.Failure(AppError.Unknown)
    }

    /** Отдаёт карточки по offset/limit в пределах [total]. */
    private class GeneratingApi(
        private val total: Int,
    ) : OperatorApi {

        var fail: Boolean = false
        val requests = mutableListOf<DialogListQuery>()

        override suspend fun getDialogs(query: DialogListQuery): AppResult<DialogsPageDto> {
            requests += query
            if (fail) return AppResult.Failure(AppError.Network)

            val start = query.offset.toInt()
            val end = minOf(start + query.limit, total)
            val ids = (start until end).map { "id$it" }
            return AppResult.Success(
                DialogsPageDto(
                    items = ids.map { id ->
                        DialogDto(
                            id = id,
                            status = "NEW",
                            createdAt = "2026-11-15T10:00:00Z",
                            queuedAt = "2026-11-15T10:00:00Z",
                        )
                    },
                    total = total.toLong(),
                    hasMore = end < total,
                    limit = query.limit,
                    offset = query.offset,
                    serverTime = "2026-11-15T10:01:00Z",
                ),
            )
        }

        override suspend fun getDialog(dialogId: String) = AppResult.Failure(AppError.Unknown)

        override suspend fun assign(dialogId: String) = AppResult.Failure(AppError.Unknown)

        override suspend fun release(dialogId: String) = AppResult.Failure(AppError.Unknown)

        override suspend fun releaseAll() = AppResult.Failure(AppError.Unknown)

        override suspend fun blockClient(dialogId: String, reason: String) =
            AppResult.Failure(AppError.Unknown)

        override suspend fun unblockClient(dialogId: String) =
            AppResult.Failure(AppError.Unknown)
    }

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
