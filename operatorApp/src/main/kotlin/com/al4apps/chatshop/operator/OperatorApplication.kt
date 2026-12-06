package com.al4apps.chatshop.operator

import android.app.Application
import com.al4apps.chatshop.di.AppConfig
import com.al4apps.chatshop.di.AppRole
import com.al4apps.chatshop.di.PlatformDeps
import com.al4apps.chatshop.di.androidPlatformDeps

/** Точка входа операторского приложения: платформенные зависимости и роль OPERATOR. */
class OperatorApplication : Application() {

    lateinit var platformDeps: PlatformDeps
        private set

    override fun onCreate() {
        super.onCreate()
        platformDeps = androidPlatformDeps(
            context = this,
            appConfig = AppConfig(
                testMode = false,
                apiBaseUrl = BuildConfig.API_BASE_URL,
                appRole = AppRole.OPERATOR,
            ),
        )
    }
}
