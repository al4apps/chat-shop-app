package com.al4apps.chatshop.core.permissions

import androidx.compose.runtime.Composable

/**
 * Разрешение на запись звука.
 *
 * Возвращает объект, который перед началом записи проверяет доступ и при необходимости
 * запрашивает его; результат сообщается через [onResult].
 */
@Composable
expect fun rememberRecordAudioPermission(onResult: (Boolean) -> Unit): PermissionRequest
