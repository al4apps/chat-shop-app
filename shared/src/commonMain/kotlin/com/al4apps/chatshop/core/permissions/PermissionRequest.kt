package com.al4apps.chatshop.core.permissions

/**
 * Запрос разрешения из Compose.
 *
 * Создаётся через `remember*Permission`, проверяет текущий статус и при необходимости
 * показывает системный запрос; результат приходит в `onResult`.
 */
interface PermissionRequest {

    /** Запросить разрешение. При уже выданном доступе результат приходит сразу. */
    fun request()
}
