package com.al4apps.chatshop.features.operator.queue.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import chatshop.shared.generated.resources.Res
import chatshop.shared.generated.resources.operator_go_to_mine
import chatshop.shared.generated.resources.operator_queue_empty
import chatshop.shared.generated.resources.operator_queue_empty_hint
import chatshop.shared.generated.resources.operator_refresh
import chatshop.shared.generated.resources.operator_search_placeholder
import chatshop.shared.generated.resources.operator_show_more
import chatshop.shared.generated.resources.operator_tab_queue
import chatshop.shared.generated.resources.operator_take
import com.al4apps.chatshop.core.design.icons.AppIcons
import com.al4apps.chatshop.core.design.theme.AppTheme
import com.al4apps.chatshop.core.design.widgets.AppFilterButton
import com.al4apps.chatshop.core.design.widgets.AppInlinePrimaryButton
import com.al4apps.chatshop.core.design.widgets.AppSearchField
import com.al4apps.chatshop.core.design.widgets.AppTopBar
import com.al4apps.chatshop.core.ui.resolve
import com.al4apps.chatshop.features.operator.queue.OperatorQueueComponent
import com.al4apps.chatshop.features.operator.ui.OperatorDialogCard
import com.al4apps.chatshop.features.operator.ui.OperatorEmptyState
import org.jetbrains.compose.resources.stringResource

/** Очередь: поиск, фильтр и список диалогов с взятием по тапу. */
@Composable
fun QueueScreen(
    component: OperatorQueueComponent,
    modifier: Modifier = Modifier,
) {
    val state by component.uiState.collectAsStateWithLifecycle()

    if (state.isFilterSheetVisible) {
        QueueFiltersSheet(
            showBlocked = state.draftShowBlocked,
            onDraftChange = component::onFilterDraftChange,
            onApply = component::onFilterApply,
            onReset = component::onFilterReset,
            onDismiss = component::onFilterDismiss,
        )
    }

    Column(modifier = modifier.fillMaxSize()) {
        AppTopBar(title = stringResource(Res.string.operator_tab_queue))

        AppSearchField(
            value = state.searchQuery,
            onValueChange = component::onSearchQueryChange,
            placeholder = stringResource(Res.string.operator_search_placeholder),
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            trailing = {
                AppFilterButton(
                    onClick = component::onFilterClick,
                    active = state.showBlocked,
                )
            },
        )

        state.actionError?.let { error ->
            Text(
                text = error.resolve(),
                style = AppTheme.typography.caption,
                color = AppTheme.colors.error,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
            )
        }

        when {
            state.isLoading && state.items.isEmpty() -> CenteredProgress()

            state.error != null && state.items.isEmpty() -> CenteredError(
                text = state.error?.resolve().orEmpty(),
                onRetry = component::onRetry,
            )

            state.items.isEmpty() -> OperatorEmptyState(
                icon = AppIcons.Inbox,
                title = stringResource(Res.string.operator_queue_empty),
                text = stringResource(Res.string.operator_queue_empty_hint),
                primaryLabel = stringResource(Res.string.operator_refresh),
                onPrimary = component::onRetry,
                secondaryLabel = stringResource(Res.string.operator_go_to_mine),
                onSecondary = component::onGoToMine,
            )

            else -> LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(items = state.items, key = { it.id }) { item ->
                    OperatorDialogCard(
                        item = item,
                        onClick = { component.onDialogClick(item.id) },
                        trailing = {
                            AppInlinePrimaryButton(
                                text = stringResource(Res.string.operator_take),
                                onClick = { component.onDialogClick(item.id) },
                            )
                        },
                    )
                }
                if (state.hasMore) {
                    item {
                        TextButton(
                            onClick = component::onLoadMore,
                            enabled = !state.isLoadingMore,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            if (state.isLoadingMore) {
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
                Text(text = stringResource(Res.string.operator_refresh))
            }
        }
    }
}
