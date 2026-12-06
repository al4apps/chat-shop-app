package com.al4apps.chatshop.di

import com.al4apps.chatshop.core.db.DatabaseFactory
import com.al4apps.chatshop.core.media.AudioPlayer
import com.al4apps.chatshop.core.media.AudioRecorder
import com.al4apps.chatshop.core.media.FileStore
import com.al4apps.chatshop.core.media.ImagePicker
import eu.anifantakis.lib.ksafe.KSafe
import io.ktor.client.engine.HttpClientEngine

/**
 * Платформенные зависимости, которые создаются на краю приложения.
 *
 * Содержит только то, что требует платформенного API или хранилища;
 * прикладной граф собирается под root-компонентом из этих объектов.
 */
class PlatformDeps(
    val appConfig: AppConfig,
    val vault: KSafe,
    val prefs: KSafe,
    val httpEngine: HttpClientEngine,
    val databaseFactory: DatabaseFactory,
    val fileStore: FileStore,
    val imagePicker: ImagePicker,
    val audioRecorder: AudioRecorder,
    val audioPlayer: AudioPlayer,
)
