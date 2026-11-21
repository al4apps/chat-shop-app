package com.al4apps.chatshop.features.operator.data

import com.al4apps.chatshop.core.network.AppError
import com.al4apps.chatshop.features.chats.domain.model.Dialog
import kotlinx.datetime.Instant

/** Состояние серверной страницы операторского списка. */
data class OperatorListState(
    val items: List<Dialog> = emptyList(),
    val total: Long = 0,
    val hasMore: Boolean = false,
    val offset: Long = 0,
    val isLoading: Boolean = false,
    val isLoadingMore: Boolean = false,
    val error: AppError? = null,
    val query: DialogListQuery? = null,
    /** Время сервера в момент ответа — для расчёта ожидания. */
    val serverTime: Instant? = null,
) {
    /** Сколько ещё можно загрузить (для «показано X из Y»). */
    val shown: Int get() = items.size
}
