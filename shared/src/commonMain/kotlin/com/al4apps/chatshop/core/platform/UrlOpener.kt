package com.al4apps.chatshop.core.platform

import androidx.compose.runtime.Composable

/** Открывает внешнюю ссылку (браузер, почта, телефон) средствами платформы. */
interface UrlOpener {

    /** Открыть ссылку; при неподдерживаемой схеме вызов игнорируется. */
    fun open(url: String)
}

@Composable
expect fun rememberUrlOpener(): UrlOpener
