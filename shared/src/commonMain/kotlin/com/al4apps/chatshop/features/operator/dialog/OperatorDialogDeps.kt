package com.al4apps.chatshop.features.operator.dialog

import com.al4apps.chatshop.core.media.AudioPlayer
import com.al4apps.chatshop.core.media.AudioRecorder
import com.al4apps.chatshop.core.media.ImagePicker
import com.al4apps.chatshop.features.chats.data.ChatsApi
import com.al4apps.chatshop.features.chats.domain.ChatsInteractor
import com.al4apps.chatshop.features.chats.domain.DialogsRepository
import com.al4apps.chatshop.features.chats.domain.MessagesInteractor
import com.al4apps.chatshop.features.operator.data.OperatorApi
import com.al4apps.chatshop.services.sync.OperatorSyncService
import com.al4apps.chatshop.services.sync.SyncService

/**
 * Зависимости операторского диалога.
 *
 * Конструктор диалога иначе разрастается больше десяти параметров; контейнер
 * собирает их в одном месте и передаётся одним аргументом.
 */
class OperatorDialogDeps(
    val chatsInteractor: ChatsInteractor,
    val messagesInteractor: MessagesInteractor,
    val chatsApi: ChatsApi,
    val operatorApi: OperatorApi,
    val dialogsRepository: DialogsRepository,
    val operatorSyncService: OperatorSyncService,
    val syncService: SyncService,
    val imagePicker: ImagePicker,
    val audioRecorder: AudioRecorder,
    val audioPlayer: AudioPlayer,
)
