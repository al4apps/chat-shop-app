package com.al4apps.chatshop.features.operator.dialog.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import okio.Path.Companion.toPath
import chatshop.shared.generated.resources.Res
import chatshop.shared.generated.resources.operator_block_client
import chatshop.shared.generated.resources.operator_block_reason_placeholder
import chatshop.shared.generated.resources.operator_block_reason_title
import chatshop.shared.generated.resources.operator_cancel
import chatshop.shared.generated.resources.operator_chat_title
import chatshop.shared.generated.resources.operator_client_blocked
import chatshop.shared.generated.resources.operator_client_blocked_reason
import chatshop.shared.generated.resources.operator_close_dialog
import chatshop.shared.generated.resources.operator_confirm
import chatshop.shared.generated.resources.operator_confirm_close
import chatshop.shared.generated.resources.operator_confirm_release
import chatshop.shared.generated.resources.operator_confirm_title
import chatshop.shared.generated.resources.operator_dialog_closed
import chatshop.shared.generated.resources.operator_load_older
import chatshop.shared.generated.resources.operator_order_amount
import chatshop.shared.generated.resources.operator_order_amount_hint
import chatshop.shared.generated.resources.operator_order_cancel
import chatshop.shared.generated.resources.operator_order_complete
import chatshop.shared.generated.resources.operator_order_create
import chatshop.shared.generated.resources.operator_order_description
import chatshop.shared.generated.resources.operator_order_edit
import chatshop.shared.generated.resources.operator_order_new
import chatshop.shared.generated.resources.operator_order_paid
import chatshop.shared.generated.resources.operator_order_processing
import chatshop.shared.generated.resources.operator_release
import chatshop.shared.generated.resources.operator_retry
import chatshop.shared.generated.resources.operator_unblock_client
import com.al4apps.chatshop.core.design.theme.AppTheme
import com.al4apps.chatshop.core.design.widgets.AppInlinePrimaryButton
import com.al4apps.chatshop.core.design.widgets.AppTextField
import com.al4apps.chatshop.core.design.widgets.AppTopBar
import com.al4apps.chatshop.core.design.widgets.MessageInputBar
import com.al4apps.chatshop.core.ui.resolve
import com.al4apps.chatshop.features.chats.dialog.ui.MessageRow
import com.al4apps.chatshop.features.chats.dialog.ui.OrderSummaryStrip
import com.al4apps.chatshop.features.operator.dialog.OperatorDialogComponent
import com.al4apps.chatshop.features.operator.dialog.model.OperatorDialogConfirmation
import com.al4apps.chatshop.features.operator.dialog.model.OperatorOrderAction
import org.jetbrains.compose.resources.stringResource

@Composable
fun OperatorDialogScreen(
    component: OperatorDialogComponent,
    modifier: Modifier = Modifier,
) {
    val feed by component.feed.uiState.collectAsStateWithLifecycle()
    val state by component.state.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()

    LaunchedEffect(feed.items.firstOrNull()?.localId) {
        if (feed.items.isNotEmpty()) {
            listState.animateScrollToItem(0)
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            AppTopBar(
                title = state.clientLabel ?: stringResource(Res.string.operator_chat_title),
                onBackClick = component::onBack,
            )

            if (state.clientBlocked) {
                Text(
                    text = stringResource(Res.string.operator_client_blocked),
                    style = AppTheme.typography.caption,
                    color = AppTheme.colors.error,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(AppTheme.colors.error.copy(alpha = 0.08f))
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                )
                state.clientBlockReason?.let { reason ->
                    Text(
                        text = stringResource(Res.string.operator_client_blocked_reason, reason),
                        style = AppTheme.typography.caption,
                        color = AppTheme.colors.textSecondary,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                    )
                }
            }

            feed.orderSummary?.let { OrderSummaryStrip(it) }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                TextButton(onClick = component::onLoadOlder) {
                    Text(text = stringResource(Res.string.operator_load_older))
                }
                state.actions.forEach { action ->
                    TextButton(onClick = { component.onOrderAction(action) }) {
                        Text(text = stringResource(action.labelRes()))
                    }
                }
                if (!state.isClosed) {
                    TextButton(onClick = component::onRelease) {
                        Text(text = stringResource(Res.string.operator_release))
                    }
                    TextButton(onClick = component::onCloseDialog) {
                        Text(text = stringResource(Res.string.operator_close_dialog))
                    }
                }
                if (state.clientBlocked) {
                    TextButton(onClick = component::onUnblockClick) {
                        Text(text = stringResource(Res.string.operator_unblock_client))
                    }
                } else {
                    TextButton(onClick = component::onBlockClick) {
                        Text(text = stringResource(Res.string.operator_block_client))
                    }
                }
            }

            LazyColumn(
                state = listState,
                reverseLayout = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(items = feed.items, key = { it.localId }) { item ->
                    MessageRow(
                        item = item.copy(showConfirmAction = false),
                        isConfirmingReceipt = false,
                        onConfirmReceipt = {},
                        onRetryClick = { component.feed.onRetryClick(item.localId) },
                        onImageClick = component.feed::onImageClick,
                        onVoiceClick = component.feed::onVoiceClick,
                    )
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

            if (state.isWorking) {
                CircularProgressIndicator(
                    color = AppTheme.colors.accent,
                    modifier = Modifier.padding(8.dp),
                )
            }

            if (feed.isInputBlocked || state.isClosed) {
                Text(
                    text = stringResource(Res.string.operator_dialog_closed),
                    style = AppTheme.typography.caption,
                    color = AppTheme.colors.textSecondary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(AppTheme.colors.surface)
                        .padding(16.dp),
                )
            } else {
                MessageInputBar(
                    text = feed.inputText,
                    isSendEnabled = feed.isSendEnabled,
                    onTextChange = component.feed::onInputChange,
                    onSendClick = component.feed::onSendClick,
                    onAttachClick = component.feed::onAttachClick,
                    canRecord = feed.canRecord,
                    isRecording = feed.isRecording,
                    recordingSeconds = feed.recordingSeconds,
                    onRecordStart = component.feed::onRecordStart,
                    onRecordStop = component.feed::onRecordStop,
                    onRecordCancel = component.feed::onRecordCancel,
                    modifier = Modifier.imePadding(),
                )
            }
        }

        feed.fullscreenImagePath?.let { path ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(androidx.compose.ui.graphics.Color.Black)
                    .clickable(onClick = component.feed::onFullscreenDismiss),
                contentAlignment = Alignment.Center,
            ) {
                coil3.compose.AsyncImage(
                    model = path.toPath(),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
    }

    state.confirmation?.let { confirmation ->
        val text = when (confirmation) {
            OperatorDialogConfirmation.RELEASE -> stringResource(Res.string.operator_confirm_release)
            OperatorDialogConfirmation.CLOSE -> stringResource(Res.string.operator_confirm_close)
        }
        AlertDialog(
            onDismissRequest = component::onDismissConfirmation,
            title = { Text(stringResource(Res.string.operator_confirm_title)) },
            text = { Text(text) },
            confirmButton = {
                TextButton(onClick = component::onConfirmAction) {
                    Text(stringResource(Res.string.operator_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = component::onDismissConfirmation) {
                    Text(stringResource(Res.string.operator_cancel))
                }
            },
        )
    }

    if (state.isBlockDialogVisible) {
        AlertDialog(
            onDismissRequest = component::onBlockDismiss,
            title = { Text(stringResource(Res.string.operator_block_reason_title)) },
            text = {
                AppTextField(
                    value = state.blockReason,
                    onValueChange = component::onBlockReasonChange,
                    placeholder = stringResource(Res.string.operator_block_reason_placeholder),
                )
            },
            confirmButton = {
                TextButton(onClick = component::onBlockConfirm) {
                    Text(stringResource(Res.string.operator_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = component::onBlockDismiss) {
                    Text(stringResource(Res.string.operator_cancel))
                }
            },
        )
    }

    if (state.isOrderDialogVisible) {
        AlertDialog(
            onDismissRequest = component::onOrderDismiss,
            title = {
                Text(
                    stringResource(
                        if (state.isEditOffer) {
                            Res.string.operator_order_edit
                        } else {
                            Res.string.operator_order_new
                        },
                    ),
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppTextField(
                        value = state.orderDescription,
                        onValueChange = component::onOrderDescriptionChange,
                        placeholder = stringResource(Res.string.operator_order_description),
                    )
                    AppTextField(
                        value = state.orderAmountInput,
                        onValueChange = component::onOrderAmountChange,
                        placeholder = stringResource(Res.string.operator_order_amount_hint),
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = component::onOrderConfirm) {
                    Text(stringResource(Res.string.operator_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = component::onOrderDismiss) {
                    Text(stringResource(Res.string.operator_cancel))
                }
            },
        )
    }
}

private fun OperatorOrderAction.labelRes() = when (this) {
    OperatorOrderAction.CREATE -> Res.string.operator_order_create
    OperatorOrderAction.EDIT -> Res.string.operator_order_edit
    OperatorOrderAction.PAID -> Res.string.operator_order_paid
    OperatorOrderAction.PROCESSING -> Res.string.operator_order_processing
    OperatorOrderAction.COMPLETE -> Res.string.operator_order_complete
    OperatorOrderAction.CANCEL -> Res.string.operator_order_cancel
}
