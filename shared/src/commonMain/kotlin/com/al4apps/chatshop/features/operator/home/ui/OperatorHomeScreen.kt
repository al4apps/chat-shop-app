package com.al4apps.chatshop.features.operator.home.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import chatshop.shared.generated.resources.Res
import chatshop.shared.generated.resources.operator_profile
import chatshop.shared.generated.resources.operator_tab_mine
import chatshop.shared.generated.resources.operator_tab_queue
import com.al4apps.chatshop.core.design.icons.AppIcons
import com.al4apps.chatshop.core.design.model.AppBottomNavItem
import com.al4apps.chatshop.core.design.widgets.AppBottomNav
import com.al4apps.chatshop.features.operator.home.OperatorHomeComponent
import com.al4apps.chatshop.features.operator.home.model.OperatorHomeTab
import com.al4apps.chatshop.features.operator.mine.ui.MineScreen
import com.al4apps.chatshop.features.operator.profile.ui.ProfileScreen
import com.al4apps.chatshop.features.operator.queue.ui.QueueScreen
import com.arkivanov.decompose.extensions.compose.stack.Children
import org.jetbrains.compose.resources.stringResource

/** Shell операторского home: активный экран и нижняя навигация. */
@Composable
fun OperatorHomeScreen(
    component: OperatorHomeComponent,
    modifier: Modifier = Modifier,
) {
    val state by component.uiState.collectAsStateWithLifecycle()

    Column(modifier = modifier.fillMaxSize()) {
        Children(
            stack = component.stack,
            modifier = Modifier.weight(1f),
        ) { child ->
            when (val instance = child.instance) {
                is OperatorHomeComponent.Child.Queue -> QueueScreen(instance.component)
                is OperatorHomeComponent.Child.Mine -> MineScreen(instance.component)
                is OperatorHomeComponent.Child.Profile -> ProfileScreen(instance.component)
            }
        }
        AppBottomNav(
            items = listOf(
                AppBottomNavItem(
                    label = stringResource(Res.string.operator_tab_queue),
                    icon = AppIcons.Inbox,
                    badge = state.queueBadge,
                ),
                AppBottomNavItem(
                    label = stringResource(Res.string.operator_tab_mine),
                    icon = AppIcons.Forum,
                    badge = state.mineBadge,
                ),
                AppBottomNavItem(
                    label = stringResource(Res.string.operator_profile),
                    icon = AppIcons.AccountCircle,
                ),
            ),
            selectedIndex = state.selectedTab.ordinal,
            onSelect = { index -> component.onTabSelected(OperatorHomeTab.entries[index]) },
        )
    }
}
