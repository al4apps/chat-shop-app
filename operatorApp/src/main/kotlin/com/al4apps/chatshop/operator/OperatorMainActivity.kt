package com.al4apps.chatshop.operator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.activity.result.contract.ActivityResultContracts.RequestPermission
import androidx.lifecycle.lifecycleScope
import com.al4apps.chatshop.OperatorApp
import com.al4apps.chatshop.core.session.SessionManager
import com.al4apps.chatshop.features.auth.domain.AuthInteractor
import com.al4apps.chatshop.features.chats.domain.DialogsRepository
import com.al4apps.chatshop.features.chats.domain.ChatsInteractor
import com.al4apps.chatshop.features.chats.domain.MessagesInteractor
import com.al4apps.chatshop.features.chats.data.ChatsApi
import com.al4apps.chatshop.core.coroutines.AppDispatchers
import com.al4apps.chatshop.core.media.AndroidAudioRecorder
import com.al4apps.chatshop.core.media.AndroidImagePicker
import com.al4apps.chatshop.core.media.ImagePicker
import com.al4apps.chatshop.core.media.PickedImage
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
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.koin.android.ext.android.get

class OperatorMainActivity : ComponentActivity() {

    private val imagePicker: ImagePicker = get()
    private val audioRecorder: AudioRecorder = get()

    private val pickMedia = registerForActivityResult(PickVisualMedia()) { uri ->
        val picker = imagePicker as? AndroidImagePicker ?: return@registerForActivityResult
        if (uri == null) {
            picker.deliverResult(null)
            return@registerForActivityResult
        }
        lifecycleScope.launch {
            val picked = withContext(AppDispatchers.io) { readImage(uri) }
            picker.deliverResult(picked)
        }
    }

    private val requestMic = registerForActivityResult(RequestPermission()) { granted ->
        (audioRecorder as? AndroidAudioRecorder)?.deliverPermission(granted)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        (imagePicker as? AndroidImagePicker)?.attach {
            pickMedia.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly))
        }
        (audioRecorder as? AndroidAudioRecorder)?.attach {
            requestMic.launch(android.Manifest.permission.RECORD_AUDIO)
        }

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

    override fun onDestroy() {
        (imagePicker as? AndroidImagePicker)?.detach()
        (audioRecorder as? AndroidAudioRecorder)?.detach()
        super.onDestroy()
    }

    private fun readImage(uri: android.net.Uri): PickedImage? {
        val resolver = contentResolver
        val mime = resolver.getType(uri) ?: "image/jpeg"
        val bytes = resolver.openInputStream(uri)?.use { it.readBytes() } ?: return null
        return PickedImage(bytes = bytes, mime = mime)
    }
}
