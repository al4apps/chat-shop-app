package com.al4apps.chatshop.core.platform

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import platform.Foundation.NSURL
import platform.UIKit.UIViewController
import platform.UIKit.UIApplication

@Composable
actual fun rememberUrlOpener(): UrlOpener = remember {
    object : UrlOpener {
        @Suppress("DEPRECATION")
        override fun open(url: String) {
            val nsUrl = NSURL.URLWithString(url) ?: return
            UIApplication.sharedApplication.openURL(nsUrl)
        }
    }
}
