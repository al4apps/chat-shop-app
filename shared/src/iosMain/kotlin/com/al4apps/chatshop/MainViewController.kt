package com.al4apps.chatshop

import androidx.compose.ui.window.ComposeUIViewController
import com.al4apps.chatshop.core.media.IosImagePicker
import com.al4apps.chatshop.di.AppConfig
import com.al4apps.chatshop.di.DevConfig
import com.al4apps.chatshop.di.iosPlatformDeps
import com.al4apps.chatshop.root.DefaultRootComponent
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.ApplicationLifecycle
import platform.Foundation.NSBundle
import platform.UIKit.UIViewController

fun MainViewController(): UIViewController {
    val bundle = NSBundle.mainBundle
    val apiBaseUrl = bundle.objectForInfoDictionaryKey("ApiBaseUrl") as? String ?: ""
    val platform = iosPlatformDeps(
        appConfig = AppConfig(
            testMode = DevConfig.TEST_MODE,
            apiBaseUrl = apiBaseUrl,
        ),
    )

    val root = DefaultRootComponent(
        componentContext = DefaultComponentContext(lifecycle = ApplicationLifecycle()),
        platform = platform,
    )

    val controller = ComposeUIViewController {
        App(root)
    }
    (platform.imagePicker as? IosImagePicker)?.attach(controller)
    return controller
}
