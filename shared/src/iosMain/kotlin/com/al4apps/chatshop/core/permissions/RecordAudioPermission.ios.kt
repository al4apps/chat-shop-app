package com.al4apps.chatshop.core.permissions

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState

/**
 * На iOS разрешение на микрофон запрашивает AVAudioSession при старте записи,
 * поэтому здесь дополнительный системный диалог не нужен.
 */
@Composable
actual fun rememberRecordAudioPermission(onResult: (Boolean) -> Unit): PermissionRequest {
    val latest = rememberUpdatedState(onResult)
    return remember {
        object : PermissionRequest {
            override fun request() = latest.value(true)
        }
    }
}
