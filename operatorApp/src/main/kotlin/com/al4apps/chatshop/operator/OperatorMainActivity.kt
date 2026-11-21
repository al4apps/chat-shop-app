package com.al4apps.chatshop.operator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.al4apps.chatshop.OperatorApp
import com.al4apps.chatshop.core.session.SessionManager
import com.al4apps.chatshop.features.auth.domain.AuthInteractor
import com.al4apps.chatshop.features.chats.domain.DialogsRepository
import com.al4apps.chatshop.features.chats.domain.ChatsInteractor
import com.al4apps.chatshop.features.chats.domain.MessagesInteractor
import com.al4apps.chatshop.features.chats.data.ChatsApi
import com.al4apps.chatshop.core.media.ImagePicker
import com.al4apps.chatshop.core.media.AudioRecorder
import com.al4apps.chatshop.core.media.AudioPlayer
import com.al4apps.chatshop.services.sync.SyncService
import com.al4apps.chatshop.features.operator.data.AdminApi
import com.al4apps.chatshop.features.operator.data.AppVersionApi
import com.al4apps.chatshop.features.operator.data.OperatorApi
import com.al4apps.chatshop.features.operator.data.OperatorDialogsStores
import com.al4apps.chatshop.features.operator.data.OperatorSessionCleaner
import com.al4apps.chatshop.features.operator.root.DefaultOperatorRootComponent
import com.al4apps.chatshop.services.sync.OperatorSyncService
import com.arkivanov.decompose.retainedComponent
import org.koin.android.ext.android.get

class OperatorMainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        val root = retainedComponent { componentContext ->
            DefaultOperatorRootComponent(
                componentContext = componentContext,
                sessionManager = get<SessionManager>(),
                authInteractor = get<AuthInteractor>(),
                syncService = get<OperatorSyncService>(),
                dialogsStores = get<OperatorDialogsStores>(),
                operatorApi = get<OperatorApi>(),
                dialogsRepository = get<DialogsRepository>(),
                chatsInteractor = get<ChatsInteractor>(),
                messagesInteractor = get<MessagesInteractor>(),
                chatsApi = get<ChatsApi>(),
                imagePicker = get<ImagePicker>(),
                audioRecorder = get<AudioRecorder>(),
                audioPlayer = get<AudioPlayer>(),
                clientSyncService = get<SyncService>(),
                sessionCleaner = get<OperatorSessionCleaner>(),
                adminApi = get<AdminApi>(),
                appVersionApi = get<AppVersionApi>(),
                currentVersionCode = BuildConfig.VERSION_CODE,
            )
        }

        setContent {
            OperatorApp(root)
        }
    }
}
