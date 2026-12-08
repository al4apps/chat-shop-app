package com.al4apps.chatshop.features.operator.dialog.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import chatshop.shared.generated.resources.Res
import chatshop.shared.generated.resources.operator_block_reason_title
import chatshop.shared.generated.resources.operator_cancel
import chatshop.shared.generated.resources.operator_chat_title
import chatshop.shared.generated.resources.operator_client_blocked
import chatshop.shared.generated.resources.operator_client_blocked_reason
import chatshop.shared.generated.resources.operator_confirm
import chatshop.shared.generated.resources.dialog_reopen_action
import chatshop.shared.generated.resources.dialog_reopen_explanation
import chatshop.shared.generated.resources.operator_confirm_close
import chatshop.shared.generated.resources.operator_confirm_order_cancel
import chatshop.shared.generated.resources.operator_confirm_order_complete
import chatshop.shared.generated.resources.operator_confirm_order_paid
import chatshop.shared.generated.resources.operator_confirm_order_processing
import chatshop.shared.generated.resources.operator_confirm_release
import chatshop.shared.generated.resources.operator_confirm_title
import chatshop.shared.generated.resources.operator_show_earlier
import chatshop.shared.generated.resources.operator_waiting_answer
import com.al4apps.chatshop.core.design.icons.AppIcons
import com.al4apps.chatshop.core.design.theme.AppTheme
import com.al4apps.chatshop.core.design.widgets.AppConfirmDialog
import com.al4apps.chatshop.core.design.widgets.AppPrimaryButton
import com.al4apps.chatshop.core.design.widgets.AppTopBar
import com.al4apps.chatshop.core.design.widgets.ImageViewer
import com.al4apps.chatshop.core.permissions.rememberRecordAudioPermission
import com.al4apps.chatshop.core.ui.resolve
import com.al4apps.chatshop.features.chats.dialog.ui.DateHeader
import com.al4apps.chatshop.features.chats.dialog.ui.MessageRow
import com.al4apps.chatshop.features.operator.dialog.OperatorDialogComponent
import com.al4apps.chatshop.features.operator.dialog.model.OperatorConfirmKind
import com.al4apps.chatshop.features.operator.dialog.model.OperatorDialogOverlay
import com.al4apps.chatshop.features.operator.dialog.ui.components.OperatorComposer
import com.al4apps.chatshop.features.operator.dialog.ui.components.OperatorOrderCard
import com.al4apps.chatshop.features.operator.dialog.ui.sheets.OperatorActionsSheet
import com.al4apps.chatshop.features.operator.dialog.ui.sheets.OperatorBlockReasonSheet
import com.al4apps.chatshop.features.operator.dialog.ui.sheets.OperatorOrderEditorSheet
import org.jetbrains.compose.resources.stringResource

/** Операторский диалог: заказ, лента, композер и единое меню действий. */
@Composable
fun OperatorDialogScreen(
    component: OperatorDialogComponent,
    modifier: Modifier = Modifier,
) {
    val feed by component.feed.uiState.collectAsStateWithLifecycle()
    val state by component.state.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()

    LaunchedEffect(feed.items.firstOrNull()?.localId) {
        if (feed.items.isNotEmpty()) listState.animateScrollToItem(0)
    }

    val actionsVisible = !state.isClosed && feed.inputText.isBlank() && !feed.isRecording
    val recordPermission = rememberRecordAudioPermission { granted ->
        if (granted) component.feed.onRecordStart()
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            AppTopBar(
                title = state.clientPhone.ifBlank { stringResource(Res.string.operator_chat_title) },
                subtitle = state.clientName,
                onBackClick = component::onBack,
                onTitleClick = component::onClientClick,
            )

            if (state.clientBlocked) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(AppTheme.colors.dangerSoft)
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                ) {
                    Text(
                        text = stringResource(Res.string.operator_client_blocked),
                        style = AppTheme.typography.caption,
                        color = AppTheme.colors.error,
                    )
                    state.clientBlockReason?.let { reason ->
                        Text(
                            text = stringResource(Res.string.operator_client_blocked_reason, reason),
                            style = AppTheme.typography.caption,
                            color = AppTheme.colors.textSecondary,
                        )
                    }
                }
            }

            if (!state.isClosed && state.waitingMinutes != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(AppTheme.colors.warningSoft)
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = AppIcons.Schedule,
                        contentDescription = null,
                        tint = AppTheme.colors.warning,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = stringResource(Res.string.operator_waiting_answer, state.waitingMinutes.toString()),
                        style = AppTheme.typography.caption,
                        color = AppTheme.colors.warning,
                    )
                }
            }

            if (!state.isClosed && state.isOrderVisible) {
                state.order?.let { order ->
                    OperatorOrderCard(
                        order = order,
                        onAction = component::onOrderAction,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                        editable = true,
                    )
                }
            }

            LazyColumn(
                state = listState,
                reverseLayout = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 8.dp,
                    bottom = if (actionsVisible) 16.dp else 8.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                itemsIndexed(items = feed.items, key = { _, item -> item.localId }) { index, item ->
                    MessageRow(
                        item = item.copy(showConfirmAction = false),
                        isConfirmingReceipt = false,
                        onConfirmReceipt = {},
                        onRetryClick = { component.feed.onRetryClick(item.localId) },
                        onImageClick = component.feed::onImageClick,
                        onVoiceClick = component.feed::onVoiceClick,
                        onVoiceSpeedClick = component.feed::onVoiceSpeedClick,
                    )
                    val next = feed.items.getOrNull(index + 1)
                    if (next == null || next.dayLabel != item.dayLabel) {
                        DateHeader(item.dayLabel)
                    }
                }
                if (state.hasOlder && !state.isClosed) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                        ) {
                            Row(
                                modifier = Modifier
                                    .background(AppTheme.colors.surface, RoundedCornerShape(percent = 50))
                                    .clickable(onClick = component::onLoadOlder)
                                    .padding(horizontal = 14.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = AppIcons.ArrowUpward,
                                    contentDescription = null,
                                    tint = AppTheme.colors.textSecondary,
                                    modifier = Modifier.size(14.dp),
                                )
                                Text(
                                    text = stringResource(Res.string.operator_show_earlier),
                                    style = AppTheme.typography.caption.copy(fontSize = 12.sp),
                                    color = AppTheme.colors.textSecondary,
                                )
                            }
                        }
                    }
                }
            }

            state.error?.let { error ->
                Text(
                    text = error.resolve(),
                    style = AppTheme.typography.caption,
                    color = AppTheme.colors.error,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                )
            }

            if (feed.isInputBlocked || state.isClosed) {
                Column(
                    modifier = Modifier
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
                    AppPrimaryButton(
                        text = stringResource(Res.string.dialog_reopen_action),
                        onClick = component::onReopenClick,
                        enabled = !state.isWorking,
                        modifier = Modifier.padding(top = 12.dp),
                    )
                }
            } else {
                OperatorComposer(
                    text = feed.inputText,
                    isSendEnabled = feed.isSendEnabled,
                    onTextChange = component.feed::onInputChange,
                    onSendClick = component.feed::onSendClick,
                    onAttachClick = component.feed::onAttachClick,
                    canRecord = feed.canRecord,
                    isRecording = feed.isRecording,
                    recordingSeconds = feed.recordingSeconds,
                    recordingLevels = feed.recordingLevels,
                    onRecordStart = { recordPermission.request() },
                    onRecordStop = component.feed::onRecordStop,
                    onRecordCancel = component.feed::onRecordCancel,
                    actionsVisible = actionsVisible,
                    onActionsClick = component::onActionsClick,
                    showOrderToggle = state.hasOrder && !state.isClosed,
                    orderVisible = state.isOrderVisible,
                    onOrderToggle = component::onOrderVisibilityClick,
                )
            }
        }

        feed.fullscreenImagePath?.let { path ->
            ImageViewer(path = path, onDismiss = component.feed::onFullscreenDismiss)
        }
    }

    when (val overlay = state.overlay) {
        OperatorDialogOverlay.Menu -> OperatorActionsSheet(
            orderActions = state.order?.menuActions.orEmpty(),
            canManage = !state.isClosed,
            clientBlocked = state.clientBlocked,
            onOrderAction = component::onOrderAction,
            onRelease = component::onRelease,
            onClose = component::onCloseDialog,
            onBlock = component::onBlockClick,
            onUnblock = component::onUnblockClick,
            onDismiss = component::onOverlayDismiss,
        )

        OperatorDialogOverlay.OrderEditor -> OperatorOrderEditorSheet(
            isEdit = state.isEditOffer,
            description = state.orderDescription,
            amount = state.orderAmountInput,
            onDescriptionChange = component::onOrderDescriptionChange,
            onAmountChange = component::onOrderAmountChange,
            onConfirm = component::onOrderConfirm,
            onDismiss = component::onOverlayDismiss,
        )

        OperatorDialogOverlay.BlockReason -> OperatorBlockReasonSheet(
            reason = state.blockReason,
            onReasonChange = component::onBlockReasonChange,
            onConfirm = component::onBlockConfirm,
            onDismiss = component::onOverlayDismiss,
        )

        is OperatorDialogOverlay.Confirm -> AppConfirmDialog(
            title = stringResource(Res.string.operator_confirm_title),
            text = stringResource(
                when (overlay.kind) {
                    OperatorConfirmKind.RELEASE -> Res.string.operator_confirm_release
                    OperatorConfirmKind.CLOSE -> Res.string.operator_confirm_close
                    OperatorConfirmKind.BLOCK -> Res.string.operator_block_reason_title
                    OperatorConfirmKind.ORDER_PAID -> Res.string.operator_confirm_order_paid
                    OperatorConfirmKind.ORDER_PROCESSING -> Res.string.operator_confirm_order_processing
                    OperatorConfirmKind.ORDER_COMPLETE -> Res.string.operator_confirm_order_complete
                    OperatorConfirmKind.ORDER_CANCEL -> Res.string.operator_confirm_order_cancel
                },
            ),
            confirmLabel = stringResource(Res.string.operator_confirm),
            dismissLabel = stringResource(Res.string.operator_cancel),
            onConfirm = component::onConfirmAction,
            onDismiss = component::onOverlayDismiss,
            destructive = overlay.kind == OperatorConfirmKind.CLOSE ||
                overlay.kind == OperatorConfirmKind.ORDER_CANCEL,
        )

        null -> Unit
    }
}
