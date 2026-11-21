package com.al4apps.chatshop.features.operator.data

import com.al4apps.chatshop.core.network.AppResult
import com.al4apps.chatshop.features.chats.data.toDomainOrNull
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Серверные страницы операторских списков.
 *
 * Композиция списка — серверная (см. design.md): фильтры, поиск и `offset` живут на бэке.
 * Стор только склеивает страницы и убирает дубли по `id`.
 */
class OperatorDialogsStore(
    private val api: OperatorApi,
    private val scope: CoroutineScope,
) {

    private val mutableState = MutableStateFlow(OperatorListState())
    val state: StateFlow<OperatorListState> = mutableState.asStateFlow()

    /** Загружает первую страницу для запроса, заменяя текущий список. */
    fun load(query: DialogListQuery) {
        mutableState.value = OperatorListState(isLoading = true, query = query)
        scope.launch {
            when (val result = api.getDialogs(query)) {
                is AppResult.Failure -> {
                    mutableState.value = mutableState.value.copy(
                        isLoading = false,
                        error = result.error,
                    )
                }

                is AppResult.Success -> {
                    val page = result.value
                    val items = page.items.mapNotNull { it.toDomainOrNull() }
                    mutableState.value = OperatorListState(
                        items = items.distinctBy { it.id },
                        total = page.total,
                        hasMore = page.hasMore,
                        offset = page.offset + page.items.size,
                        isLoading = false,
                        query = query,
                        serverTime = page.serverTime?.toInstantOrNull(),
                    )
                }
            }
        }
    }

    /** Сбрасывает фильтр и загружает заново. */
    fun reload(query: DialogListQuery) = load(query)

    /** Догружает следующую страницу текущего запроса. */
    fun loadMore() {
        val current = mutableState.value
        val query = current.query ?: return
        if (!current.hasMore || current.isLoading || current.isLoadingMore) return

        val next = query.copy(offset = current.offset)
        mutableState.value = current.copy(isLoadingMore = true, error = null)
        scope.launch {
            when (val result = api.getDialogs(next)) {
                is AppResult.Failure -> {
                    mutableState.value = mutableState.value.copy(
                        isLoadingMore = false,
                        error = result.error,
                    )
                }

                is AppResult.Success -> {
                    val page = result.value
                    val knownIds = mutableState.value.items.mapTo(mutableSetOf()) { it.id }
                    val newItems = page.items
                        .mapNotNull { it.toDomainOrNull() }
                        .filterNot { it.id in knownIds }
                    mutableState.value = mutableState.value.copy(
                        items = mutableState.value.items + newItems,
                        total = page.total,
                        hasMore = page.hasMore,
                        offset = page.offset + page.items.size,
                        isLoadingMore = false,
                        serverTime = page.serverTime?.toInstantOrNull(),
                    )
                }
            }
        }
    }

    /**
     * Обновляет список с первой страницы, не очищая его перед запросом.
     * Используется поллингом: карточки не мигают и не теряют прокрутку.
     */
    fun refresh(query: DialogListQuery) {
        val current = mutableState.value
        if (current.query != query) {
            load(query)
            return
        }
        if (current.isLoading) return

        mutableState.value = current.copy(
            isLoading = current.items.isEmpty(),
            error = null,
        )
        scope.launch {
            when (val result = api.getDialogs(query.copy(offset = 0))) {
                is AppResult.Failure -> {
                    mutableState.value = mutableState.value.copy(
                        isLoading = false,
                        error = result.error,
                    )
                }

                is AppResult.Success -> {
                    val page = result.value
                    mutableState.value = mutableState.value.copy(
                        items = page.items.mapNotNull { it.toDomainOrNull() }.distinctBy { it.id },
                        total = page.total,
                        hasMore = page.hasMore,
                        offset = page.offset + page.items.size,
                        isLoading = false,
                        error = null,
                        serverTime = page.serverTime?.toInstantOrNull(),
                    )
                }
            }
        }
    }

    /** Поллинг текущего запроса. */
    fun refresh() {
        val query = mutableState.value.query ?: return
        refresh(query)
    }
}

private fun String.toInstantOrNull() = try {
    kotlinx.datetime.Instant.parse(this)
} catch (e: Exception) {
    null
}
