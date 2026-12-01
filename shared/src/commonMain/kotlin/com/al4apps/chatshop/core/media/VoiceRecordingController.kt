package com.al4apps.chatshop.core.media

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.time.TimeSource

/** Транзиентное состояние записи для UI. */
data class VoiceRecordingState(
    val isRecording: Boolean = false,
    val seconds: Int = 0,
    /** Уровни микрофона 0..1, последние [VoiceRecordingController.MAX_LEVELS]. */
    val levels: List<Float> = emptyList(),
)

/**
 * Управляет записью голосового: старт/стоп/отмена, таймер, живой уровень микрофона
 * и авто-стоп на лимите. Готовую запись отдаёт через [onCompleted].
 */
class VoiceRecordingController(
    private val recorder: AudioRecorder,
    private val scope: CoroutineScope,
    private val onCompleted: suspend (RecordedAudio) -> Unit,
) {

    private val mutableState = MutableStateFlow(VoiceRecordingState())
    val state: StateFlow<VoiceRecordingState> = mutableState.asStateFlow()

    val isAvailable: Boolean get() = recorder.isAvailable

    private var tickerJob: Job? = null

    fun start() {
        if (mutableState.value.isRecording) return
        scope.launch {
            if (!recorder.start()) return@launch
            mutableState.value = VoiceRecordingState(isRecording = true)
            val mark = TimeSource.Monotonic.markNow()
            tickerJob = scope.launch {
                while (isActive) {
                    delay(TICK_MS)
                    val elapsedMs = mark.elapsedNow().inWholeMilliseconds
                    val levels = (mutableState.value.levels + recorder.currentAmplitude()).takeLast(MAX_LEVELS)
                    mutableState.value = VoiceRecordingState(
                        isRecording = true,
                        seconds = (elapsedMs / 1_000).toInt(),
                        levels = levels,
                    )
                    if (elapsedMs >= VOICE_MAX_SECONDS * 1_000L) {
                        stop()
                        break
                    }
                }
            }
        }
    }

    fun stop() {
        if (!mutableState.value.isRecording) return
        tickerJob?.cancel()
        tickerJob = null
        mutableState.value = VoiceRecordingState()
        scope.launch {
            val audio = recorder.stop() ?: return@launch
            onCompleted(audio)
        }
    }

    fun cancel() {
        tickerJob?.cancel()
        tickerJob = null
        mutableState.value = VoiceRecordingState()
        recorder.cancel()
    }

    companion object {
        const val MAX_LEVELS = 40
        private const val TICK_MS = 80L
    }
}
