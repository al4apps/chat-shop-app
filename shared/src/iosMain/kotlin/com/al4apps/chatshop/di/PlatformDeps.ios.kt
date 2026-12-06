package com.al4apps.chatshop.di

import com.al4apps.chatshop.core.db.DatabaseFactory
import com.al4apps.chatshop.core.media.FileStore
import com.al4apps.chatshop.core.media.IosAudioPlayer
import com.al4apps.chatshop.core.media.IosAudioRecorder
import com.al4apps.chatshop.core.media.IosImagePicker
import eu.anifantakis.lib.ksafe.KSafe
import io.ktor.client.engine.darwin.Darwin

/** Собирает платформенные зависимости iOS: хранилища, движок Ktor, БД и медиа. */
fun iosPlatformDeps(appConfig: AppConfig): PlatformDeps = PlatformDeps(
    appConfig = appConfig,
    vault = KSafe(fileName = "vault"),
    prefs = KSafe(fileName = "prefs"),
    httpEngine = Darwin.create(),
    databaseFactory = DatabaseFactory(),
    fileStore = FileStore(),
    imagePicker = IosImagePicker(),
    audioRecorder = IosAudioRecorder(),
    audioPlayer = IosAudioPlayer(),
)
