package com.al4apps.chatshop.features.operator.home.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import chatshop.shared.generated.resources.Res
import chatshop.shared.generated.resources.operator_admin
import chatshop.shared.generated.resources.operator_app_title
import chatshop.shared.generated.resources.operator_client
import chatshop.shared.generated.resources.operator_client_blocked
import chatshop.shared.generated.resources.operator_client_blocked_reason
import chatshop.shared.generated.resources.operator_history_empty
import chatshop.shared.generated.resources.operator_logout
import chatshop.shared.generated.resources.operator_mine_empty
import chatshop.shared.generated.resources.operator_queue_empty
import chatshop.shared.generated.resources.operator_retry_error
import chatshop.shared.generated.resources.operator_search_placeholder
import chatshop.shared.generated.resources.operator_confirm
import chatshop.shared.generated.resources.operator_confirm_shift_end
import chatshop.shared.generated.resources.operator_confirm_title
import chatshop.shared.generated.resources.operator_cancel
import chatshop.shared.generated.resources.operator_shift_end
import chatshop.shared.generated.resources.operator_show_more
import chatshop.shared.generated.resources.operator_tab_history
import chatshop.shared.generated.resources.operator_tab_mine
import chatshop.shared.generated.resources.operator_tab_queue
import chatshop.shared.generated.resources.operator_take
import chatshop.shared.generated.resources.order_amount
import chatshop.shared.generated.resources.order_number
import com.al4apps.chatshop.core.design.theme.AppTheme
import com.al4apps.chatshop.core.design.widgets.AppInlinePrimaryButton
import com.al4apps.chatshop.core.design.widgets.AppTextField
import com.al4apps.chatshop.core.design.widgets.AppTopBar
import com.al4apps.chatshop.core.design.widgets.StatusBadge
import com.al4apps.chatshop.core.ui.resolve
import com.al4apps.chatshop.features.operator.home.OperatorHomeComponent
import com.al4apps.chatshop.features.operator.home.model.OperatorDialogCardUi
import com.al4apps.chatshop.features.operator.home.model.OperatorListUi
import com.al4apps.chatshop.features.operator.home.model.OperatorTab
import org.jetbrains.compose.resources.stringResource

@Composable
fun OperatorHomeScreen(
    component: OperatorHomeComponent,
    modifier: Modifier = Modifier,
) {
    val uiState by component.uiState.collectAsStateWithLifecycle()
    val currentList = when (uiState.selectedTab) {
        OperatorTab.QUEUE -> uiState.queue
        OperatorTab.MINE -> uiState.mine
        OperatorTab.HISTORY -> uiState.history
    }

    Column(modifier = modifier.fillMaxSize()) {
        AppTopBar(
            title = stringResource(Res.string.operator_app_title),
            actions = {
                if (component.canAdmin) {
                    TextButton(onClick = component::onAdminClick) {
                        Text(
                            text = stringResource(Res.string.operator_admin),
                            color = AppTheme.colors.accent,
                        )
                    }
                }
                TextButton(onClick = component::onEndShift) {
                    Text(
                        text = stringResource(Res.string.operator_shift_end),
                        color = AppTheme.colors.textSecondary,
                    )
                }
                TextButton(onClick = component::onLogout) {
                    Text(
                        text = stringResource(Res.string.operator_logout),
                        color = AppTheme.colors.textSecondary,
                    )
                }
            },
        )

        TabRow(
            selectedTabIndex = uiState.selectedTab.ordinal,
            containerColor = AppTheme.colors.background,
            contentColor = AppTheme.colors.accent,
        ) {
            OperatorTab.entries.forEach { tab ->
                Tab(
                    selected = uiState.selectedTab == tab,
                    onClick = { component.onTabSelected(tab) },
                    text = {
                        Text(
                            text = stringResource(tab.titleRes()),
                            style = AppTheme.typography.button,
                        )
                    },
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            AppTextField(
                value = uiState.searchQuery,
                onValueChange = component::onSearchQueryChange,
                modifier = Modifier.weight(1f),
                placeholder = stringResource(Res.string.operator_search_placeholder),
                singleLine = true,
            )
            TextButton(onClick = component::onBlockedFilterToggle) {
                Text(
                    text = stringResource(Res.string.operator_client_blocked),
                    color = if (uiState.blockedOnly) {
                        AppTheme.colors.error
                    } else {
                        AppTheme.colors.textSecondary
                    },
                )
            }
        }

        uiState.shiftMessage?.let { message ->
            Text(
                text = message.resolve(),
                style = AppTheme.typography.caption,
                color = AppTheme.colors.accent,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
        }

        uiState.actionError?.let { error ->
            Text(
                text = error.resolve(),
                style = AppTheme.typography.caption,
                color = AppTheme.colors.error,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
        }

        when {
            currentList.isLoading && currentList.items.isEmpty() -> CenteredProgress()
            currentList.error != null && currentList.items.isEmpty() -> CenteredError(
                text = currentList.error.resolve(),
                onRetry = component::onRefresh,
            )
            currentList.items.isEmpty() -> CenteredText(
                text = stringResource(uiState.selectedTab.emptyRes()),
            )
            else -> DialogList(
                items = currentList.items,
                isQueue = uiState.selectedTab == OperatorTab.QUEUE,
                isLoadingMore = currentList.isLoadingMore,
                hasMore = currentList.hasMore,
                onTake = component::onTakeClick,
                onOpen = component::onDialogClick,
                onLoadMore = component::onLoadMore,
            )
        }
    }

    if (uiState.isEndShiftDialogVisible) {
        AlertDialog(
            onDismissRequest = component::onEndShiftDismiss,
            title = { Text(stringResource(Res.string.operator_confirm_title)) },
            text = { Text(stringResource(Res.string.operator_confirm_shift_end)) },
            confirmButton = {
                TextButton(onClick = component::onEndShiftConfirm) {
                    Text(stringResource(Res.string.operator_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = component::onEndShiftDismiss) {
                    Text(stringResource(Res.string.operator_cancel))
                }
            },
        )
    }
}

@Composable
private fun DialogList(
    items: List<OperatorDialogCardUi>,
    isQueue: Boolean,
    isLoadingMore: Boolean,
    hasMore: Boolean,
    onTake: (String) -> Unit,
    onOpen: (String) -> Unit,
    onLoadMore: () -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(items = items, key = { it.id }) { item ->
            OperatorDialogCard(
                item = item,
                isQueue = isQueue,
                onTake = { onTake(item.id) },
                onOpen = { onOpen(item.id) },
            )
        }
        if (hasMore) {
            item {
                TextButton(
                    onClick = onLoadMore,
                    enabled = !isLoadingMore,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    if (isLoadingMore) {
                        CircularProgressIndicator(
                            color = AppTheme.colors.accent,
                            modifier = Modifier.padding(4.dp),
                        )
                    } else {
                        Text(text = stringResource(Res.string.operator_show_more))
                    }
                }
            }
        }
    }
}

@Composable
private fun OperatorDialogCard(
    item: OperatorDialogCardUi,
    isQueue: Boolean,
    onTake: () -> Unit,
    onOpen: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(AppTheme.colors.background, AppTheme.shapes.medium)
            .border(1.dp, AppTheme.colors.divider, AppTheme.shapes.medium)
            .clickable(enabled = !isQueue, onClick = onOpen)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = item.clientLabel ?: stringResource(Res.string.operator_client),
                style = AppTheme.typography.title,
                color = AppTheme.colors.textPrimary,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            StatusBadge(text = item.status, tone = item.statusTone)
        }

        item.waiting?.let {
            Text(
                text = it.resolve(),
                style = AppTheme.typography.caption,
                color = AppTheme.colors.textSecondary,
            )
        }

        if (item.orderNo > 0) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(Res.string.order_number, item.orderNo.toString()),
                    style = AppTheme.typography.caption,
                    color = AppTheme.colors.textSecondary,
                )
                item.orderStatus?.let {
                    Text(
                        text = it.resolve(),
                        style = AppTheme.typography.caption,
                        color = AppTheme.colors.accent,
                    )
                }
                item.orderAmount?.let {
                    Text(
                        text = stringResource(Res.string.order_amount, it),
                        style = AppTheme.typography.caption,
                        color = AppTheme.colors.textPrimary,
                    )
                }
            }
        }

        if (item.clientBlocked) {
            Text(
                text = stringResource(Res.string.operator_client_blocked),
                style = AppTheme.typography.caption,
                color = AppTheme.colors.error,
            )
            item.clientBlockReason?.let { reason ->
                Text(
                    text = stringResource(Res.string.operator_client_blocked_reason, reason),
                    style = AppTheme.typography.caption,
                    color = AppTheme.colors.textSecondary,
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = if (item.hasUnread) "• ${item.timestamp}" else item.timestamp,
                style = AppTheme.typography.caption,
                color = if (item.hasUnread) AppTheme.colors.accent else AppTheme.colors.textSecondary,
            )
            if (isQueue) {
                AppInlinePrimaryButton(
                    text = stringResource(Res.string.operator_take),
                    onClick = onTake,
                )
            }
        }
    }
}

@Composable
private fun CenteredProgress() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(color = AppTheme.colors.accent)
    }
}

@Composable
private fun CenteredError(text: String, onRetry: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = text, style = AppTheme.typography.body, color = AppTheme.colors.error)
            TextButton(onClick = onRetry) {
                Text(text = stringResource(Res.string.operator_retry_error))
            }
        }
    }
}

@Composable
private fun CenteredText(text: String) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(text = text, style = AppTheme.typography.body, color = AppTheme.colors.textSecondary)
    }
}

private fun OperatorTab.titleRes() = when (this) {
    OperatorTab.QUEUE -> Res.string.operator_tab_queue
    OperatorTab.MINE -> Res.string.operator_tab_mine
    OperatorTab.HISTORY -> Res.string.operator_tab_history
}

private fun OperatorTab.emptyRes() = when (this) {
    OperatorTab.QUEUE -> Res.string.operator_queue_empty
    OperatorTab.MINE -> Res.string.operator_mine_empty
    OperatorTab.HISTORY -> Res.string.operator_history_empty
}
