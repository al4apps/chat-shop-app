package com.al4apps.chatshop.features.operator.admin

/**
 * Форматирует серверную дату (`2026-11-21T14:48:11Z`) в короткую подпись админки.
 *
 * Возвращает `21.11 14:48` для даты со временем и `21.11.2026` для даты без времени.
 */
fun String.formatAdminDate(): String {
    val datePart = substringBefore('T')
    val parts = datePart.split('-')
    if (parts.size != 3) return this
    val day = parts[2]
    val month = parts[1]
    val year = parts[0]
    val time = substringAfter('T', "").take(5).takeIf { it.length == 5 && it.contains(':') }
    return if (time != null) "$day.$month $time" else "$day.$month.$year"
}

/** Полная дата `dd.MM.yyyy` — для даты регистрации, где год обязателен. */
fun String.formatAdminDateFull(): String {
    val parts = substringBefore('T').split('-')
    if (parts.size != 3) return this
    return "${parts[2]}.${parts[1]}.${parts[0]}"
}
