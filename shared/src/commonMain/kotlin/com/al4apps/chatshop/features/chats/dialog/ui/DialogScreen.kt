package com.al4apps.chatshop.features.chats.dialog.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import okio.Path.Companion.toPath
import chatshop.shared.generated.resources.Res
import chatshop.shared.generated.resources.dialog_input_placeholder
import chatshop.shared.generated.resources.dialog_record
import chatshop.shared.generated.resources.dialog_send
import chatshop.shared.generated.resources.message_failed
import chatshop.shared.generated.resources.message_image_deleted
import chatshop.shared.generated.resources.message_sending
import chatshop.shared.generated.resources.order_amount
import chatshop.shared.generated.resources.order_closed_footer
import chatshop.shared.generated.resources.order_confirm_receipt
import chatshop.shared.generated.resources.order_confirming
import chatshop.shared.generated.resources.order_event_cancelled_title
import chatshop.shared.generated.resources.order_event_closed_title
import chatshop.shared.generated.resources.order_event_completed_title
import chatshop.shared.generated.resources.order_event_created_title
import chatshop.shared.generated.resources.order_event_paid_title
import chatshop.shared.generated.resources.order_event_processing_title
import chatshop.shared.generated.resources.order_processing_hint
import com.al4apps.chatshop.core.design.icons.AppIcons
import com.al4apps.chatshop.core.design.model.StatusBadgeTone
import com.al4apps.chatshop.core.design.theme.AppTheme
import chatshop.shared.generated.resources.order_event_reopened_title
import chatshop.shared.generated.resources.dialog_reopen_explanation
import chatshop.shared.generated.resources.dialog_reopen_action
import com.al4apps.chatshop.core.design.widgets.AppPrimaryButton
import com.al4apps.chatshop.core.design.widgets.AppComposerButton
import com.al4apps.chatshop.core.design.widgets.AppIconButton
import com.al4apps.chatshop.core.design.widgets.AppMessageComposer
import com.al4apps.chatshop.core.design.widgets.AppRecordingBar
import com.al4apps.chatshop.core.design.widgets.AppTopBar
import com.al4apps.chatshop.core.design.widgets.VoiceWaveform
import com.al4apps.chatshop.core.design.widgets.ImageViewer
import com.al4apps.chatshop.core.design.widgets.StatusBadge
import com.al4apps.chatshop.core.design.widgets.SystemEventCard
import com.al4apps.chatshop.core.permissions.rememberRecordAudioPermission
import com.al4apps.chatshop.core.ui.resolve
import com.al4apps.chatshop.core.util.formatSeconds
import com.al4apps.chatshop.features.chats.dialog.DialogComponent
import com.al4apps.chatshop.features.chats.dialog.model.MessageItemUiState
import com.al4apps.chatshop.features.chats.dialog.model.OrderSummaryUiState
import org.jetbrains.compose.resources.stringResource

@Composable
fun DialogScreen(
    component: DialogComponent,
    modifier: Modifier = Modifier,
) {
    val uiState by component.uiState.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()
    val recordPermission = rememberRecordAudioPermission { granted ->
        if (granted) component.onRecordStart()
    }

    // Новое сообщение (index 0 при reverseLayout) — прокрутка к низу ленты.
    LaunchedEffect(uiState.items.firstOrNull()?.localId) {
        if (uiState.items.isNotEmpty()) {
            listState.animateScrollToItem(0)
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize(),
        ) {
            AppTopBar(
                title = uiState.title.resolve(),
                onBackClick = component::onBackClick,
            )
            uiState.orderSummary?.let { OrderSummaryStrip(it) }
            LazyColumn(
                state = listState,
                reverseLayout = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                itemsIndexed(items = uiState.items, key = { _, item -> item.localId }) { index, item ->
                    MessageRow(
                        item = item,
                        isConfirmingReceipt = uiState.isConfirmingReceipt,
                        onConfirmReceipt = component::onConfirmReceipt,
                        onRetryClick = { component.onRetryClick(item.localId) },
                        onImageClick = component::onImageClick,
                        onVoiceClick = component::onVoiceClick,
                        onVoiceSpeedClick = component::onVoiceSpeedClick,
                    )
                    val next = uiState.items.getOrNull(index + 1)
                    if (next == null || next.dayLabel != item.dayLabel) {
                        DateHeader(item.dayLabel)
                    }
                }
            }
            uiState.commandError?.let { error ->
                Text(
                    text = error.resolve(),
                    style = AppTheme.typography.caption,
                    color = AppTheme.colors.error,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                )
            }
            if (uiState.isInputBlocked) {
                ClosedFooter(
                    isReopening = uiState.isReopening,
                    onReopenClick = component::onReopenClick,
                )
            } else if (uiState.isRecording) {
                AppRecordingBar(
                    seconds = uiState.recordingSeconds,
                    levels = uiState.recordingLevels,
                    onCancel = component::onRecordCancel,
                    onStop = component::onRecordStop,
                    modifier = Modifier.imePadding(),
                )
            } else {
                val showMic = uiState.canRecord && uiState.inputText.isBlank()
                AppMessageComposer(
                    text = uiState.inputText,
                    onTextChange = component::onInputChange,
                    placeholder = stringResource(Res.string.dialog_input_placeholder),
                    leading = {
                        AppIconButton(
                            icon = AppIcons.Attach,
                            contentDescription = null,
                            onClick = component::onAttachClick,
                            tint = AppTheme.colors.textSecondary,
                        )
                    },
                    trailing = {
                        if (showMic) {
                            AppComposerButton(
                                icon = AppIcons.Mic,
                                contentDescription = stringResource(Res.string.dialog_record),
                                onClick = { recordPermission.request() },
                            )
                        } else {
                            AppComposerButton(
                                icon = AppIcons.Send,
                                contentDescription = stringResource(Res.string.dialog_send),
                                onClick = component::onSendClick,
                                enabled = uiState.isSendEnabled,
                            )
                        }
                    },
                    modifier = Modifier.imePadding(),
                )
            }
        }
        uiState.fullscreenImagePath?.let { path ->
            ImageViewer(path = path, onDismiss = component::onFullscreenDismiss)
        }
    }
}

@Composable
internal fun OrderSummaryStrip(
    summary: OrderSummaryUiState,
    modifier: Modifier = Modifier,
) {
    val parts = listOfNotNull(
        summary.description,
        summary.amount?.let { stringResource(Res.string.order_amount, it) },
    )
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (parts.isNotEmpty()) {
            Text(
                text = parts.joinToString(" · "),
                style = AppTheme.typography.caption,
                color = AppTheme.colors.textSecondary,
                modifier = Modifier.weight(1f),
                maxLines = 1,
            )
        }
        StatusBadge(text = summary.status, tone = summary.tone)
    }
}

@Composable
private fun ClosedFooter(
    isReopening: Boolean,
    onReopenClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(AppTheme.colors.surface)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(Res.string.dialog_reopen_explanation),
            style = AppTheme.typography.caption,
            color = AppTheme.colors.textSecondary,
        )
        Spacer(modifier = Modifier.size(12.dp))
        AppPrimaryButton(
            text = stringResource(Res.string.dialog_reopen_action),
            onClick = onReopenClick,
            enabled = !isReopening,
        )
    }
}

@Composable
private fun ImageContent(
    item: MessageItemUiState,
    onImageClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = AppTheme.shapes.medium
    Box(
        modifier = modifier
            .size(220.dp)
            .clip(shape)
            .background(AppTheme.colors.disabledContainer),
        contentAlignment = Alignment.Center,
    ) {
        when {
            item.isFileDeleted -> Text(
                text = stringResource(Res.string.message_image_deleted),
                style = AppTheme.typography.caption,
                color = AppTheme.colors.textSecondary,
            )

            item.imagePath != null -> AsyncImage(
                model = item.imagePath.toPath(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clickable { onImageClick(item.imagePath) },
            )

            else -> CircularProgressIndicator(color = AppTheme.colors.accent)
        }
    }
}

@Composable
private fun VoiceContent(
    item: MessageItemUiState,
    onVoiceClick: (fileId: String, path: String, durationSec: Int) -> Unit,
    onSpeedClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val onAccent = item.isMine
    val contentColor = if (onAccent) AppTheme.colors.onAccent else AppTheme.colors.textPrimary
    val secondaryColor = if (onAccent) {
        AppTheme.colors.onAccent.copy(alpha = 0.7f)
    } else {
        AppTheme.colors.textSecondary
    }
    val trackColor = contentColor.copy(alpha = 0.3f)
    val ready = item.voicePath != null && !item.isFileDeleted
    val durationMs = item.voiceDurationSec * 1_000f
    val progressTarget = if (durationMs > 0f) {
        (item.voicePositionMs / durationMs).coerceIn(0f, 1f)
    } else {
        0f
    }
    val progress by animateFloatAsState(
        targetValue = progressTarget,
        animationSpec = tween(durationMillis = 120, easing = LinearEasing),
    )
    val shownSeconds = if (item.isVoicePlaying) {
        (item.voicePositionMs / 1_000).toInt()
    } else {
        item.voiceDurationSec
    }
    val seed = (item.voiceFileId ?: item.localId.toString()).hashCode()

    Row(
        modifier = modifier.padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(contentColor.copy(alpha = 0.15f))
                .clickable(enabled = ready) {
                    onVoiceClick(item.voiceFileId!!, item.voicePath!!, item.voiceDurationSec)
                },
            contentAlignment = Alignment.Center,
        ) {
            when {
                item.isFileDeleted -> Icon(
                    imageVector = AppIcons.Close,
                    contentDescription = null,
                    tint = secondaryColor,
                    modifier = Modifier.size(20.dp),
                )

                !ready -> CircularProgressIndicator(
                    color = contentColor,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(20.dp),
                )

                item.isVoicePlaying -> Icon(
                    imageVector = AppIcons.Pause,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(22.dp),
                )

                else -> Icon(
                    imageVector = AppIcons.Play,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(22.dp),
                )
            }
        }

        Column(
            modifier = Modifier.width(166.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            VoiceWaveform(
                progress = progress,
                seed = seed,
                activeColor = contentColor,
                inactiveColor = trackColor,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(28.dp),
            )
            Text(
                text = "${formatSeconds(shownSeconds)} / ${formatSeconds(item.voiceDurationSec)}",
                style = AppTheme.typography.caption,
                color = secondaryColor,
            )
        }

        SpeedPill(
            speed = item.voiceSpeed,
            contentColor = contentColor,
            onClick = onSpeedClick,
        )
    }
}

/** Скорость воспроизведения: статичное место справа, размер меньше кнопки play. */
@Composable
private fun SpeedPill(
    speed: Float,
    contentColor: Color,
    onClick: () -> Unit,
) {
    val label = when {
        speed < 1.25f -> "1.0×"
        speed < 1.75f -> "1.5×"
        else -> "2.0×"
    }
    Box(
        modifier = Modifier
            .size(width = 48.dp, height = 32.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(contentColor.copy(alpha = 0.16f))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = AppTheme.typography.caption.copy(
                fontSize = 11.sp,
                lineHeight = 14.sp,
                fontWeight = FontWeight.SemiBold,
            ),
            color = contentColor,
        )
    }
}

@Composable
internal fun MessageRow(
    item: MessageItemUiState,
    isConfirmingReceipt: Boolean,
    onConfirmReceipt: () -> Unit,
    onRetryClick: () -> Unit,
    onImageClick: (String) -> Unit,
    onVoiceClick: (fileId: String, path: String, durationSec: Int) -> Unit,
    onVoiceSpeedClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    when {
        item.isSystem -> SystemMessage(
            item = item,
            isConfirmingReceipt = isConfirmingReceipt,
            onConfirmReceipt = onConfirmReceipt,
            modifier = modifier,
        )

        else -> ChatBubble(
            item = item,
            onRetryClick = onRetryClick,
            onImageClick = onImageClick,
            onVoiceClick = onVoiceClick,
            onVoiceSpeedClick = onVoiceSpeedClick,
            modifier = modifier,
        )
    }
}

@Composable
private fun SystemMessage(
    item: MessageItemUiState,
    isConfirmingReceipt: Boolean,
    onConfirmReceipt: () -> Unit,
    modifier: Modifier = Modifier,
) {
    when {
        item.eventType == "DIALOG_CLOSED" -> SystemEventCard(
            icon = AppIcons.Lock,
            title = stringResource(Res.string.order_event_closed_title),
            subtitle = item.text.ifBlank { stringResource(Res.string.order_closed_footer) },
            tone = StatusBadgeTone.NEUTRAL,
            modifier = modifier,
        )

        item.eventType == "DIALOG_REOPENED" -> SystemEventCard(
            icon = AppIcons.Autorenew,
            title = stringResource(Res.string.order_event_reopened_title),
            subtitle = item.text,
            tone = StatusBadgeTone.ACCENT,
            modifier = modifier,
        )

        item.eventType?.startsWith("ORDER_") == true -> OrderEventCard(
            item = item,
            isConfirmingReceipt = isConfirmingReceipt,
            onConfirmReceipt = onConfirmReceipt,
            modifier = modifier,
        )

        else -> SystemPill(text = item.text, modifier = modifier)
    }
}

@Composable
private fun OrderEventCard(
    item: MessageItemUiState,
    isConfirmingReceipt: Boolean,
    onConfirmReceipt: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val event = item.orderEvent
    val amount = event?.amount?.let { stringResource(Res.string.order_amount, it) }
    val eventType = item.eventType.orEmpty()
    val presentation = when (eventType) {
        "ORDER_CREATED" -> Triple(
            AppIcons.Receipt,
            StatusBadgeTone.ACCENT,
            event?.orderNo
                ?.let { stringResource(Res.string.order_event_created_title, it.toString()) }
                ?: item.text,
        )

        "ORDER_PAID" -> Triple(
            AppIcons.Payment,
            StatusBadgeTone.ACCENT,
            stringResource(Res.string.order_event_paid_title),
        )

        "ORDER_PROCESSING" -> Triple(
            AppIcons.Package,
            StatusBadgeTone.ACCENT,
            stringResource(Res.string.order_event_processing_title),
        )

        "ORDER_COMPLETED" -> Triple(
            AppIcons.CheckCircle,
            StatusBadgeTone.ACCENT,
            stringResource(Res.string.order_event_completed_title),
        )

        "ORDER_CANCELLED" -> Triple(
            AppIcons.Cancel,
            StatusBadgeTone.ERROR,
            stringResource(Res.string.order_event_cancelled_title),
        )

        else -> null
    }
    if (presentation == null) {
        SystemPill(text = item.text, modifier = modifier)
        return
    }

    val subtitle = when (eventType) {
        "ORDER_CREATED" -> listOfNotNull(event?.description, amount)
            .joinToString(" · ")
            .ifBlank { item.text }

        "ORDER_PROCESSING" -> listOfNotNull(
            amount,
            stringResource(Res.string.order_processing_hint),
        ).joinToString(" · ")

        "ORDER_PAID" -> amount ?: item.text
        "ORDER_COMPLETED" -> amount ?: item.text
        "ORDER_CANCELLED" -> amount ?: item.text
        else -> item.text
    }
    val actionLabel = if (item.showConfirmAction) {
        stringResource(
            if (isConfirmingReceipt) Res.string.order_confirming else Res.string.order_confirm_receipt,
        )
    } else {
        null
    }

    SystemEventCard(
        icon = presentation.first,
        title = presentation.third,
        subtitle = subtitle,
        tone = presentation.second,
        modifier = modifier,
        actionLabel = actionLabel,
        isActionEnabled = !isConfirmingReceipt,
        onAction = if (item.showConfirmAction) onConfirmReceipt else null,
    )
}

@Composable
private fun SystemPill(
    text: String,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = AppTheme.typography.caption,
            color = AppTheme.colors.textSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .background(
                    color = AppTheme.colors.surface,
                    shape = AppTheme.shapes.medium,
                )
                .padding(horizontal = 12.dp, vertical = 6.dp),
        )
    }
}

@Composable
private fun ChatBubble(
    item: MessageItemUiState,
    onRetryClick: () -> Unit,
    onImageClick: (String) -> Unit,
    onVoiceClick: (fileId: String, path: String, durationSec: Int) -> Unit,
    onVoiceSpeedClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = if (item.isMine) Alignment.End else Alignment.Start,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 300.dp)
                .background(
                    color = if (item.isMine) AppTheme.colors.accent else AppTheme.colors.surface,
                    shape = AppTheme.shapes.large,
                )
                .padding(
                    horizontal = if (item.isImage) 4.dp else 12.dp,
                    vertical = if (item.isImage) 4.dp else 8.dp,
                ),
        ) {
            when {
                item.isImage -> ImageContent(item = item, onImageClick = onImageClick)
                item.isVoice -> VoiceContent(item = item, onVoiceClick = onVoiceClick, onSpeedClick = onVoiceSpeedClick)
                else -> Text(
                    text = item.text,
                    style = AppTheme.typography.body,
                    color = if (item.isMine) AppTheme.colors.onAccent else AppTheme.colors.textPrimary,
                )
            }
            Text(
                text = item.time,
                style = AppTheme.typography.caption,
                color = if (item.isMine) {
                    AppTheme.colors.onAccent.copy(alpha = 0.7f)
                } else {
                    AppTheme.colors.textSecondary
                },
                modifier = Modifier
                    .align(Alignment.End)
                    .padding(horizontal = if (item.isImage) 6.dp else 0.dp),
            )
        }
        when {
            item.isSending -> Text(
                text = stringResource(Res.string.message_sending),
                style = AppTheme.typography.caption,
                color = AppTheme.colors.textSecondary,
            )

            item.isFailed -> Text(
                text = stringResource(Res.string.message_failed),
                style = AppTheme.typography.caption,
                color = AppTheme.colors.error,
                modifier = Modifier.clickable(onClick = onRetryClick),
            )
        }
    }
}
