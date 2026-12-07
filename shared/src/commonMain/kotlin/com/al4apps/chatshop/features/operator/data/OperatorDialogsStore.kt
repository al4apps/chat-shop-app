package com.al4apps.chatshop.features.operator.data

import com.al4apps.chatshop.core.network.AppResult
import com.al4apps.chatshop.features.chats.data.toDomainOrNull
import com.al4apps.chatshop.features.chats.domain.model.Dialog
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.updateAndGet
import kotlinx.coroutines.launch
import kotlinx.datetime.Instant

/**
 * Серверные страницы операторских списков.
 *
 * Композиция списка — серверная (см. design.md): фильтры, поиск и `offset` живут на бэке.
 * Стор хранит запрос-эталон: поллинг обновляет именно его, а не дефолтные параметры.
 *
 * Обновление ([refresh]) заменяет всё загруженное окно: первая страница до 100 карточек,
 * при глубине больше 100 — остаток следующим запросом. Ответ применяется только к тому
 * поколению запроса, которое его запустило.
 */
class OperatorDialogsStore(
    private val api: OperatorApi,
    private val scope: CoroutineScope,
    private val defaultQuery: () -> DialogListQuery = { DialogListQuery.queue() },
) {

    private val mutableState = MutableStateFlow(OperatorListState())
    val state: StateFlow<OperatorListState> = mutableState.asStateFlow()

    /** Поколение запроса: защищает от применения устаревшего ответа. */
    private val generation = MutableStateFlow(0L)

    /** Загружает первую страницу для запроса, заменяя текущий список. */
    fun load(query: DialogListQuery) {
        val requestGeneration = generation.updateAndGet { it + 1 }
        mutableState.value = OperatorListState(isLoading = true, query = query)
        scope.launch {
            when (val result = api.getDialogs(query)) {
                is AppResult.Failure -> {
                    if (generation.value == requestGeneration) {
                        mutableState.value = mutableState.value.copy(
                            isLoading = false,
                            error = result.error,
                        )
                    }
                }

                is AppResult.Success -> {
                    if (generation.value != requestGeneration) return@launch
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

        val requestGeneration = generation.updateAndGet { it + 1 }
        val next = query.copy(offset = current.offset)
        mutableState.value = current.copy(isLoadingMore = true, error = null)
        scope.launch {
            when (val result = api.getDialogs(next)) {
                is AppResult.Failure -> {
                    if (generation.value == requestGeneration) {
                        mutableState.update { it.copy(isLoadingMore = false, error = result.error) }
                    }
                }

                is AppResult.Success -> {
                    if (generation.value != requestGeneration) return@launch
                    val page = result.value
                    mutableState.update { state ->
                        val knownIds = state.items.mapTo(mutableSetOf()) { it.id }
                        val newItems = page.items
                            .mapNotNull { it.toDomainOrNull() }
                            .filterNot { it.id in knownIds }
                        state.copy(
                            items = state.items + newItems,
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
    }

    /**
     * Обновляет весь загруженный диапазон текущим запросом.
     *
     * Первая страница — до [DialogListQuery.LIST_LIMIT] карточек; если загружено больше,
     * остаток догружается следующим запросом. Список заменяется атомарно и только при
     * совпадении поколения; ошибка не очищает уже показанные карточки.
     */
    fun refresh() {
        val query = mutableState.value.query ?: defaultQuery()
        val current = mutableState.value
        if (current.isLoading || current.isLoadingMore) return

        if (current.items.isEmpty()) {
            load(query)
            return
        }

        val requestGeneration = generation.updateAndGet { it + 1 }
        mutableState.value = current.copy(error = null)
        scope.launch {
            val target = maxOf(current.items.size, DialogListQuery.LIST_LIMIT).toLong()
            val collected = mutableListOf<Dialog>()
            var offset = 0L
            var total = current.total
            var hasMore = false
            var serverTime = current.serverTime

            while (offset < target) {
                val limit = minOf(DialogListQuery.LIST_LIMIT, (target - offset).toInt())
                when (val result = api.getDialogs(query.copy(limit = limit, offset = offset))) {
                    is AppResult.Failure -> {
                        if (generation.value == requestGeneration) {
                            mutableState.update { it.copy(isLoading = false, error = result.error) }
                        }
                        return@launch
                    }

                    is AppResult.Success -> {
                        val page = result.value
                        collected += page.items.mapNotNull { it.toDomainOrNull() }
                        total = page.total
                        hasMore = page.hasMore
                        serverTime = page.serverTime?.toInstantOrNull() ?: serverTime
                        offset = page.offset + page.items.size
                        // Короткая страница или конец списка — дальше загружать нечего.
                        if (page.items.size < limit || !page.hasMore) break
                    }
                }
            }

            if (generation.value != requestGeneration) return@launch
            val items = collected.distinctBy { it.id }
            mutableState.update {
                it.copy(
                    items = items,
                    total = total,
                    hasMore = hasMore,
                    offset = items.size.toLong(),
                    isLoading = false,
                    error = null,
                    serverTime = serverTime,
                )
            }
        }
    }
}

private fun String.toInstantOrNull(): Instant? = try {
    Instant.parse(this)
} catch (e: Exception) {
    null
}
