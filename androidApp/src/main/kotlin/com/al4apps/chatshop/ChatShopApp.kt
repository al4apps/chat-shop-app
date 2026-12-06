package com.al4apps.chatshop

import android.app.Application
import com.al4apps.chatshop.di.AppConfig
import com.al4apps.chatshop.di.DevConfig
import com.al4apps.chatshop.di.PlatformDeps
import com.al4apps.chatshop.di.androidPlatformDeps

class ChatShopApp : Application() {

    lateinit var platformDeps: PlatformDeps
        private set

    override fun onCreate() {
        super.onCreate()
        platformDeps = androidPlatformDeps(
            context = this,
            appConfig = AppConfig(
                testMode = DevConfig.TEST_MODE,
                apiBaseUrl = BuildConfig.API_BASE_URL,
            ),
        )
    }
}
