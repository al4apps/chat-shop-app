package com.al4apps.chatshop.features.chats.ui

import chatshop.shared.generated.resources.Res
import chatshop.shared.generated.resources.chat_date_today
import chatshop.shared.generated.resources.chat_date_yesterday
import com.al4apps.chatshop.core.ui.UiText
import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

/**
 * Подпись дня для разделителя в ленте: «Сегодня», «Вчера» или `dd.MM.yyyy`.
 *
 * Дата берётся в переданной зоне (в приложении — локальная зона устройства).
 */
fun dayLabelFor(
    createdAt: Instant,
    today: LocalDate,
    timeZone: TimeZone,
): UiText {
    val date = createdAt.toLocalDateTime(timeZone).date
    val yesterday = LocalDate.fromEpochDays(today.toEpochDays() - 1)

    return when (date) {
        today -> UiText(Res.string.chat_date_today)
        yesterday -> UiText(Res.string.chat_date_yesterday)
        else -> {
            val (year, month, day) = date.toString().split('-')
            UiText("$day.$month.$year")
        }
    }
}
