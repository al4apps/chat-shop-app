package com.al4apps.chatshop.di

import android.content.Context
import com.al4apps.chatshop.core.db.DatabaseFactory
import com.al4apps.chatshop.core.media.AndroidAudioPlayer
import com.al4apps.chatshop.core.media.AndroidAudioRecorder
import com.al4apps.chatshop.core.media.AndroidImagePicker
import com.al4apps.chatshop.core.media.FileStore
import eu.anifantakis.lib.ksafe.KSafe
import io.ktor.client.engine.okhttp.OkHttp

/** Собирает платформенные зависимости Android: хранилища, движок Ktor, БД и медиа. */
fun androidPlatformDeps(
    context: Context,
    appConfig: AppConfig,
): PlatformDeps {
    val appContext = context.applicationContext
    return PlatformDeps(
        appConfig = appConfig,
        vault = KSafe(context = appContext, fileName = "vault"),
        prefs = KSafe(context = appContext, fileName = "prefs"),
        httpEngine = OkHttp.create(),
        databaseFactory = DatabaseFactory(context = appContext),
        fileStore = FileStore(context = appContext),
        imagePicker = AndroidImagePicker(),
        audioRecorder = AndroidAudioRecorder(context = appContext),
        audioPlayer = AndroidAudioPlayer(),
    )
}
