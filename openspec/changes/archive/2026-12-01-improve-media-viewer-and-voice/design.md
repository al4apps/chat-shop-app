# Design

## Context

См. `proposal.md` — Why. Что важно из кода:

- Полноэкранный просмотр — `FullscreenImage` в `DialogScreen.kt` и такой же оверлей в `OperatorDialogScreen.kt`: чёрный `Box`, `AsyncImage(Fit)`, закрытие по тапу и `BackCallback` в компоненте.
- Запись — `AndroidAudioRecorder` (`MediaRecorder`, `MIC`, AAC 96 kbps, 44.1 kHz) и `IosAudioRecorder` (`AVAudioRecorder`, AAC 96 kbps). `VoiceRecordingController` тикает раз в секунду и хранит только `seconds`.
- Воспроизведение — `AndroidAudioPlayer` / `IosAudioPlayer` с тикером 500 мс и `positionSec: Int`.
- UI голосового — `VoiceContent` с `LinearProgressIndicator`, временем и кнопкой play/pause.

## Goals / Non-Goals

**Goals:**

- Зум и управляемое закрытие для фото в обоих приложениях.
- Живая волна при записи и меньшее потребление диска.
- Плавное воспроизведение и скорость.

**Non-Goals:**

- Opus, запись по удержанию, WebRTC/RNNoise — отдельные изменения.
- Изменение API, форматов хранения и бэкенда.

## Decisions

### 1. Просмотр изображения — общий оверлей на ZoomImage

```
DialogScreen / OperatorDialogScreen
  uiState.fullscreenImagePath != null
    -> ImageViewer(path, onDismiss)        core/design/widgets/ImageViewer.kt
         Box(black)
           CoilZoomAsyncImage(zoomState)   ← zoomimage-compose-coil3
           BackHandler { onDismiss() }
           Close button (44 dp, top-left, safe inset)
           Box(background click) -> onDismiss
```

- Зависимость: `io.github.panpf.zoomimage:zoomimage-compose-coil3:1.4.0` (Apache 2.0, Android/iOS). Версия 1.5.0 требует `compileSdk 37`, проект собран под 36, поэтому берём последнюю совместимую — 1.4.0.
- Состояние остаётся в `vmState` диалога (`fullscreenImagePath`), отдельного маршрута нет — просмотр по-прежнему переживает пересоздание.
- Тап по фону закрывает, тап по картинке — нет (клик обрабатывает только фон; зум-жесты не конфликтуют).
- Старые `FullscreenImage` и дублирующий оверлей оператора удаляются.

### 2. Живой уровень записи

```
AudioRecorder
  + fun currentAmplitude(): Float      // 0..1, 0 — тишина

AndroidAudioRecorder
  MediaRecorder.maxAmplitude / 32767, sqrt для восприятия
IosAudioRecorder
  isMeteringEnabled = true; updateMeters(); averagePower(dB) -> нормализация из -60..0

VoiceRecordingController
  тикер 80 мс: seconds + levels: List<Float> (последние 40 значений)
  UI рисует полоски высотой levels[i], сдвиг влево
```

`currentAmplitude()` — синхронный и дешёвый, поэтому опрос идёт в существующем таймере контроллера, без новых корутин. Запись короче секунды отсекается в рекордере (уже реализовано) и дополнительно проверяется в контроллере по монотонному времени.

### 3. Параметры записи

| Параметр | Было | Стало |
|---|---|---|
| Источник (Android) | `MIC` | `VOICE_COMMUNICATION` (аппаратные NS/AGC/AEC) |
| Каналы | по умолчанию | явно 1 (моно) |
| Битрейт | 96 kbps | 48 kbps |
| Частота | 44.1 kHz | 44.1 kHz (без изменения) |
| iOS сессия | `.playAndRecord` | `.voiceChat` режим при записи |

`VOICE_COMMUNICATION` может менять тембр и на части устройств отключать AGC — проверяем на 2–3 устройствах; при деградации откатываемся на `MIC` с сохранением 48 kbps.

### 4. Воспроизведение: миллисекунды, тикер, скорость

```
AudioPlaybackState(
  playingId, isPlaying,
  positionMs: Long,     // вместо positionSec
  speed: Float,         // 1.0 / 1.5 / 2.0
)

Android: MediaPlayer.playbackParams = PlaybackParams().setSpeed(speed)  (API 23+)
         применять после start() и при смене скорости; ошибки глушим
iOS:     player.enableRate = true; player.rate = speed

тикер: 100 мс
UI:     target = positionMs / durationMs
        animateFloatAsState(target, tween(120, LinearEasing))
```

Скорость — глобальная для плеера: переключение на пузыре меняет её для текущего и следующих голосовых до `stop()`. Позиция при смене скорости не сбрасывается.

### 5. UI пузыря

```
+------------------------------------------------------+
| (play)   ||| |||| |||  ... волна ...      [ 1.0× ]   |
|          00:12 / 00:34                               |
|                                              21:57   |
+------------------------------------------------------+
```

- Прогресс — детерминированная волна из 36 полосок: высоты стабильны по `fileId`,
  прослушанная часть закрашивается полностью, остальное — 30% прозрачности.
  Волна обновляется через `animateFloatAsState` (~120 мс), без скачков.
- Кнопка скорости — статичное место в конце строки прогресса, pill 42×26 с радиусом 999,
  всегда видна (не прыгает рядом со счётчиком), меньше кнопки play (40×40).
- Ширина пузыря увеличена до 300 dp, чтобы волна и pill не сжимали друг друга.
- Время — `0:12 / 0:34` под волной; метка сообщения — в правом нижнем углу.

## Risks / Trade-offs

- **Новая зависимость** → ZoomImage тянет coil3-интеграцию; проверяем сборку Android и iOS и размер APK.
- **`VOICE_COMMUNICATION` неоднороден по устройствам** → сравнение на эмуляторе и реальном устройстве; фолбэк на `MIC` без изменения битрейта.
- **`PlaybackParams` на старых прошивках** → вызов в `runCatching`, при ошибке скорость остаётся 1.0×.
- **Метеринг iOS требует `isMeteringEnabled`** → включаем при старте записи, иначе уровень всегда 0.
- **Плавность через анимацию** → при пропуске тика анимация догоняет; при паузе прогресс фиксируется.

## Migration Plan

1. Зависимость и просмотрщик.
2. Метеринг и волна.
3. Параметры записи и проверка размера.
4. Плеер: мс, скорость, плавный UI.
5. Тесты, сборка, ручная матрица.

Данные и контракт не меняются, старые m4a продолжают играть. Откат — revert.

## Open Questions

Нет.
