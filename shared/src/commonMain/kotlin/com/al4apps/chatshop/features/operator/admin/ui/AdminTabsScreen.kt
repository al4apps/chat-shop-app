package com.al4apps.chatshop.features.operator.admin.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import chatshop.shared.generated.resources.Res
import chatshop.shared.generated.resources.operator_admin
import chatshop.shared.generated.resources.operator_admin_operators
import chatshop.shared.generated.resources.operator_admin_tab_service
import chatshop.shared.generated.resources.operator_admin_users
import chatshop.shared.generated.resources.operator_cancel
import chatshop.shared.generated.resources.operator_confirm
import chatshop.shared.generated.resources.operator_confirm_cleanup
import chatshop.shared.generated.resources.operator_confirm_demote
import chatshop.shared.generated.resources.operator_confirm_title
import com.al4apps.chatshop.core.design.icons.AppIcons
import com.al4apps.chatshop.core.design.theme.AppTheme
import com.al4apps.chatshop.core.design.widgets.AppConfirmDialog
import com.al4apps.chatshop.core.design.widgets.AppFab
import com.al4apps.chatshop.core.design.widgets.AppSheet
import com.al4apps.chatshop.core.design.widgets.AppTopBar
import com.al4apps.chatshop.core.design.widgets.AppTopTabs
import com.al4apps.chatshop.core.ui.resolve
import com.al4apps.chatshop.features.operator.admin.OperatorAdminTabsComponent
import com.al4apps.chatshop.features.operator.admin.model.AdminConfirm
import com.al4apps.chatshop.features.operator.admin.model.AdminSheet
import com.al4apps.chatshop.features.operator.admin.model.OperatorAdminTab
import com.al4apps.chatshop.features.operator.admin.ui.components.AdminAddOperatorSheet
import com.al4apps.chatshop.features.operator.admin.ui.components.AdminOperatorActionsSheet
import com.al4apps.chatshop.features.operator.admin.ui.tabs.AdminOperatorsTab
import com.al4apps.chatshop.features.operator.admin.ui.tabs.AdminServiceTab
import com.al4apps.chatshop.features.operator.admin.ui.tabs.AdminUsersTab
import org.jetbrains.compose.resources.stringResource

/** Табы админ-панели: операторы, пользователи и обслуживание. */
@Composable
fun AdminTabsScreen(
    component: OperatorAdminTabsComponent,
    modifier: Modifier = Modifier,
) {
    val state by component.uiState.collectAsStateWithLifecycle()

    state.confirm?.let { confirm ->
        when (confirm) {
            is AdminConfirm.Demote -> AppConfirmDialog(
                title = stringResource(Res.string.operator_confirm_title),
                text = stringResource(Res.string.operator_confirm_demote, confirm.label),
                confirmLabel = stringResource(Res.string.operator_confirm),
                dismissLabel = stringResource(Res.string.operator_cancel),
                onConfirm = component::onConfirmAction,
                onDismiss = component::onConfirmDismiss,
                destructive = true,
            )

            AdminConfirm.Cleanup -> AppConfirmDialog(
                title = stringResource(Res.string.operator_confirm_title),
                text = stringResource(Res.string.operator_confirm_cleanup),
                confirmLabel = stringResource(Res.string.operator_confirm),
                dismissLabel = stringResource(Res.string.operator_cancel),
                onConfirm = component::onConfirmAction,
                onDismiss = component::onConfirmDismiss,
                destructive = true,
            )
        }
    }

    when (val sheet = state.sheet) {
        AdminSheet.AddOperator -> AdminAddOperatorSheet(
            phone = state.addPhone,
            onPhoneChange = component::onAddPhoneChange,
            onConfirm = component::onAddOperatorConfirm,
            onDismiss = component::onSheetDismiss,
        )

        is AdminSheet.OperatorActions -> AdminOperatorActionsSheet(
            label = sheet.label,
            onDemote = { component.onDemoteClick(sheet.operatorId, sheet.label) },
            onDismiss = component::onSheetDismiss,
        )

        null -> Unit
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            AppTopBar(
                title = stringResource(Res.string.operator_admin),
                onBackClick = component::onBack,
            )
            AppTopTabs(
                items = listOf(
                    stringResource(Res.string.operator_admin_operators),
                    stringResource(Res.string.operator_admin_users),
                    stringResource(Res.string.operator_admin_tab_service),
                ),
                selectedIndex = state.tab.ordinal,
                onSelect = { index -> component.onTabSelected(OperatorAdminTab.entries[index]) },
            )

            if (state.isLoading) {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(
                        color = AppTheme.colors.accent,
                        modifier = Modifier.padding(8.dp),
                    )
                }
            }
            state.message?.let {
                Text(
                    text = it.resolve(),
                    style = AppTheme.typography.caption,
                    color = AppTheme.colors.success,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                )
            }
            state.error?.let {
                Text(
                    text = it.resolve(),
                    style = AppTheme.typography.caption,
                    color = AppTheme.colors.error,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                )
            }

            when (state.tab) {
                OperatorAdminTab.OPERATORS -> AdminOperatorsTab(
                    operators = state.operators,
                    onMenuClick = component::onOperatorMenuClick,
                )

                OperatorAdminTab.USERS -> AdminUsersTab(
                    query = state.query,
                    users = state.users,
                    onQueryChange = component::onSearchQueryChange,
                    onUserClick = component::onUserClick,
                )

                OperatorAdminTab.MAINTENANCE -> AdminServiceTab(onCleanupClick = component::onCleanupClick)
            }
        }

        if (state.tab == OperatorAdminTab.OPERATORS) {
            AppFab(
                icon = AppIcons.Plus,
                contentDescription = null,
                onClick = component::onAddOperatorClick,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(24.dp),
            )
        }
    }
}
