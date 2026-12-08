package com.al4apps.chatshop.features.operator.data

import com.al4apps.chatshop.features.chats.domain.model.DialogStatus

/**
 * Параметры серверного списка диалогов оператора.
 *
 * `status` — CSV-фильтр; `hideBlocked` и `query` допустимы только для queue/assigned.
 */
data class DialogListQuery(
    val scope: DialogScope,
    val statuses: List<DialogStatus> = emptyList(),
    val hideBlocked: Boolean? = null,
    val query: String? = null,
    val limit: Int = DEFAULT_LIMIT,
    val offset: Long = 0,
) {
    /** Параметры запроса в стабильном порядке; пустые значения не отправляются. */
    fun toQueryParameters(): List<Pair<String, String>> = buildList {
        add("scope" to scope.wire)
        if (statuses.isNotEmpty()) {
            add("status" to statuses.joinToString(",") { it.wire })
        }
        hideBlocked?.takeIf { it }?.let { add("hideBlocked" to "true") }
        query?.takeIf { it.isNotBlank() }?.let { add("query" to it) }
        add("limit" to limit.toString())
        add("offset" to offset.toString())
    }

    companion object {
        /** Страница истории: грузится по требованию и не поллится. */
        const val DEFAULT_LIMIT = 50

        /** Рабочее окно очереди и «Моих»: до 100 карточек на экране. */
        const val LIST_LIMIT = 100

        fun queue(limit: Int = LIST_LIMIT, offset: Long = 0) = DialogListQuery(
            scope = DialogScope.QUEUE,
            limit = limit,
            offset = offset,
        )

        fun active(limit: Int = LIST_LIMIT, offset: Long = 0) = DialogListQuery(
            scope = DialogScope.ASSIGNED,
            statuses = listOf(DialogStatus.NEW, DialogStatus.ASSIGNED, DialogStatus.ACTIVE),
            limit = limit,
            offset = offset,
        )

        fun history(limit: Int = DEFAULT_LIMIT, offset: Long = 0) = DialogListQuery(
            scope = DialogScope.ASSIGNED,
            statuses = listOf(DialogStatus.CLOSED),
            limit = limit,
            offset = offset,
        )
    }
}
