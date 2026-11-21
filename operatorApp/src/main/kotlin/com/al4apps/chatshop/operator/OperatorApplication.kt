package com.al4apps.chatshop.operator

import android.app.Application
import com.al4apps.chatshop.di.AppConfig
import com.al4apps.chatshop.di.AppRole
import com.al4apps.chatshop.di.initKoin
import org.koin.android.ext.koin.androidContext

/** Точка входа операторского приложения: общий Koin-граф с ролью OPERATOR. */
class OperatorApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        initKoin(
            appConfig = AppConfig(
                testMode = false,
                apiBaseUrl = BuildConfig.API_BASE_URL,
                appRole = AppRole.OPERATOR,
            ),
        ) {
            androidContext(this@OperatorApplication)
        }
    }
}
