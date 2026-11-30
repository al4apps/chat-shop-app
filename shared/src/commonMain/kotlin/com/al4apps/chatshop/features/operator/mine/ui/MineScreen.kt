package com.al4apps.chatshop.features.operator.mine.ui

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import chatshop.shared.generated.resources.Res
import chatshop.shared.generated.resources.operator_history_empty
import chatshop.shared.generated.resources.operator_mine_active
import chatshop.shared.generated.resources.operator_mine_empty
import chatshop.shared.generated.resources.operator_mine_history
import chatshop.shared.generated.resources.operator_refresh
import chatshop.shared.generated.resources.operator_tab_mine
import chatshop.shared.generated.resources.operator_show_more
import com.al4apps.chatshop.core.design.theme.AppTheme
import com.al4apps.chatshop.core.design.widgets.AppTopBar
import com.al4apps.chatshop.core.design.widgets.AppTopTabs
import com.al4apps.chatshop.core.ui.resolve
import com.al4apps.chatshop.features.operator.mine.OperatorMineComponent
import com.al4apps.chatshop.features.operator.mine.model.MineListUi
import com.al4apps.chatshop.features.operator.ui.OperatorDialogCard
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource

/** «Мои»: два независимых списка на пейджере. */
@Composable
fun MineScreen(
    component: OperatorMineComponent,
    modifier: Modifier = Modifier,
) {
    val state by component.uiState.collectAsStateWithLifecycle()
    val pagerState = rememberPagerState(initialPage = state.page) { PAGES.size }
    val scope = rememberCoroutineScope()

    LaunchedEffect(pagerState.settledPage) {
        component.onPageSelected(pagerState.settledPage)
    }
    LaunchedEffect(state.page) {
        if (pagerState.currentPage != state.page) {
            pagerState.animateScrollToPage(state.page)
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        AppTopBar(title = stringResource(Res.string.operator_tab_mine))
        AppTopTabs(
            items = listOf(
                stringResource(Res.string.operator_mine_active),
                stringResource(Res.string.operator_mine_history),
            ),
            selectedIndex = state.page,
            onSelect = { page ->
                scope.launch { pagerState.animateScrollToPage(page) }
                component.onPageSelected(page)
            },
        )
        HorizontalPager(
            state = pagerState,
            beyondViewportPageCount = 1,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
        ) { page ->
            val list = if (page == HISTORY_PAGE) state.history else state.active
            MineList(
                list = list,
                emptyText = stringResource(
                    if (page == HISTORY_PAGE) Res.string.operator_history_empty else Res.string.operator_mine_empty,
                ),
                onDialogClick = component::onDialogClick,
                onLoadMore = { component.onLoadMore(page) },
                onRetry = { component.onRetry(page) },
            )
        }
    }
}

@Composable
private fun MineList(
    list: MineListUi,
    emptyText: String,
    onDialogClick: (String) -> Unit,
    onLoadMore: () -> Unit,
    onRetry: () -> Unit,
) {
    when {
        list.isLoading && list.items.isEmpty() -> Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            CircularProgressIndicator(color = AppTheme.colors.accent)
        }

        list.error != null && list.items.isEmpty() -> Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = list.error?.resolve().orEmpty(),
                    style = AppTheme.typography.body,
                    color = AppTheme.colors.error,
                )
                TextButton(onClick = onRetry) {
                    Text(text = stringResource(Res.string.operator_refresh))
                }
            }
        }

        list.items.isEmpty() -> Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = emptyText,
                style = AppTheme.typography.body,
                color = AppTheme.colors.textSecondary,
            )
        }

        else -> LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(items = list.items, key = { it.id }) { item ->
                OperatorDialogCard(
                    item = item,
                    onClick = { onDialogClick(item.id) },
                    trailing = {
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = item.time,
                                style = AppTheme.typography.caption,
                                color = AppTheme.colors.textSecondary,
                            )
                            if (item.unread) {
                                Box(
                                    modifier = Modifier
                                        .padding(top = 6.dp)
                                        .size(10.dp)
                                        .background(AppTheme.colors.accent, CircleShape),
                                )
                            }
                        }
                    },
                )
            }
            if (list.hasMore) {
                item {
                    TextButton(
                        onClick = onLoadMore,
                        enabled = !list.isLoadingMore,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(text = stringResource(Res.string.operator_show_more))
                    }
                }
            }
        }
    }
}

private const val HISTORY_PAGE = 1
private val PAGES = listOf(0, 1)
