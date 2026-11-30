package com.al4apps.chatshop.core.permissions

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext

@Composable
actual fun rememberRecordAudioPermission(onResult: (Boolean) -> Unit): PermissionRequest {
    val context = LocalContext.current
    val latest = rememberUpdatedState(onResult)
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted -> latest.value(granted) }

    return remember(context, launcher) {
        object : PermissionRequest {
            override fun request() {
                val granted = context.checkSelfPermission(Manifest.permission.RECORD_AUDIO) ==
                    PackageManager.PERMISSION_GRANTED

                if (granted) {
                    latest.value(true)
                } else {
                    launcher.launch(Manifest.permission.RECORD_AUDIO)
                }
            }
        }
    }
}
