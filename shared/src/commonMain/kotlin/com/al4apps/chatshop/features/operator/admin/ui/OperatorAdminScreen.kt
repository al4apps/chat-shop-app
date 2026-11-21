package com.al4apps.chatshop.features.operator.admin.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import chatshop.shared.generated.resources.Res
import chatshop.shared.generated.resources.operator_admin
import chatshop.shared.generated.resources.operator_admin_add_operator
import chatshop.shared.generated.resources.operator_admin_block
import chatshop.shared.generated.resources.operator_admin_cleaned
import chatshop.shared.generated.resources.operator_admin_cleanup
import chatshop.shared.generated.resources.operator_admin_demote
import chatshop.shared.generated.resources.operator_admin_last_seen
import chatshop.shared.generated.resources.operator_admin_last_seen_never
import chatshop.shared.generated.resources.operator_admin_load
import chatshop.shared.generated.resources.operator_admin_open
import chatshop.shared.generated.resources.operator_client_blocked
import chatshop.shared.generated.resources.operator_admin_maintenance
import chatshop.shared.generated.resources.operator_admin_operators
import chatshop.shared.generated.resources.operator_admin_phone_placeholder
import chatshop.shared.generated.resources.operator_admin_search_hint
import chatshop.shared.generated.resources.operator_admin_title
import chatshop.shared.generated.resources.operator_admin_unblock
import chatshop.shared.generated.resources.operator_admin_users
import chatshop.shared.generated.resources.operator_block_reason_placeholder
import chatshop.shared.generated.resources.operator_block_reason_title
import chatshop.shared.generated.resources.operator_cancel
import chatshop.shared.generated.resources.operator_confirm
import chatshop.shared.generated.resources.operator_confirm_cleanup
import chatshop.shared.generated.resources.operator_confirm_demote
import chatshop.shared.generated.resources.operator_confirm_title
import chatshop.shared.generated.resources.operator_confirm_unblock
import chatshop.shared.generated.resources.operator_retry_error
import com.al4apps.chatshop.core.design.theme.AppTheme
import com.al4apps.chatshop.core.design.widgets.AppInlinePrimaryButton
import com.al4apps.chatshop.core.design.widgets.AppTextField
import com.al4apps.chatshop.core.design.widgets.AppTopBar
import com.al4apps.chatshop.core.ui.resolve
import com.al4apps.chatshop.features.operator.admin.OperatorAdminComponent
import com.al4apps.chatshop.features.operator.admin.model.OperatorAdminConfirmation
import com.al4apps.chatshop.features.operator.admin.model.OperatorAdminState
import com.al4apps.chatshop.features.operator.admin.model.OperatorAdminTab
import com.al4apps.chatshop.features.operator.admin.model.OperatorRowUi
import com.al4apps.chatshop.features.operator.admin.model.UserRowUi
import org.jetbrains.compose.resources.stringResource

@Composable
fun OperatorAdminScreen(
    component: OperatorAdminComponent,
    modifier: Modifier = Modifier,
) {
    val state by component.state.collectAsStateWithLifecycle()

    Column(modifier = modifier.fillMaxSize()) {
        AppTopBar(
            title = stringResource(Res.string.operator_admin_title),
            onBackClick = component::onBack,
        )
        TabRow(
            selectedTabIndex = state.selectedTab.ordinal,
            containerColor = AppTheme.colors.background,
            contentColor = AppTheme.colors.accent,
        ) {
            OperatorAdminTab.entries.forEach { tab ->
                Tab(
                    selected = state.selectedTab == tab,
                    onClick = { component.onTabSelected(tab) },
                    text = { Text(stringResource(tab.titleRes()), style = AppTheme.typography.button) },
                )
            }
        }

        state.message?.let {
            Text(
                text = it.resolve(),
                style = AppTheme.typography.caption,
                color = AppTheme.colors.accent,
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

        when (state.selectedTab) {
            OperatorAdminTab.OPERATORS -> OperatorsTab(state, component)
            OperatorAdminTab.USERS -> UsersTab(state, component)
            OperatorAdminTab.MAINTENANCE -> MaintenanceTab(component)
        }

        if (state.isLoading) {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = AppTheme.colors.accent)
            }
        }
    }

    state.confirmation?.let { confirmation ->
        val text = when (confirmation) {
            is OperatorAdminConfirmation.Demote ->
                stringResource(Res.string.operator_confirm_demote, confirmation.label)
            is OperatorAdminConfirmation.Unblock ->
                stringResource(Res.string.operator_confirm_unblock, confirmation.label)
            OperatorAdminConfirmation.Cleanup ->
                stringResource(Res.string.operator_confirm_cleanup)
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
}

@Composable
private fun OperatorsTab(state: OperatorAdminState, component: OperatorAdminComponent) {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            AppTextField(
                value = state.addPhone,
                onValueChange = component::onAddPhoneChange,
                modifier = Modifier.weight(1f),
                placeholder = stringResource(Res.string.operator_admin_phone_placeholder),
                singleLine = true,
            )
            AppInlinePrimaryButton(
                text = stringResource(Res.string.operator_admin_add_operator),
                onClick = component::onAddOperator,
            )
        }
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(items = state.operators, key = { it.id }) { operator ->
                OperatorRow(operator = operator, onDemote = { component.onDemoteClick(operator.id) })
            }
        }
    }
}

@Composable
private fun OperatorRow(operator: OperatorRowUi, onDemote: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(AppTheme.colors.background, AppTheme.shapes.medium)
            .border(1.dp, AppTheme.colors.divider, AppTheme.shapes.medium)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = operator.label,
                style = AppTheme.typography.title,
                color = AppTheme.colors.textPrimary,
                modifier = Modifier.weight(1f),
            )
            if (operator.isBlocked) {
                Text(
                    text = stringResource(Res.string.operator_client_blocked),
                    style = AppTheme.typography.caption,
                    color = AppTheme.colors.error,
                )
            }
        }
        Text(
            text = stringResource(Res.string.operator_admin_load, operator.assignedCount.toString()),
            style = AppTheme.typography.caption,
            color = AppTheme.colors.textSecondary,
        )
        Text(
            text = operator.lastSeenAt?.let {
                stringResource(Res.string.operator_admin_last_seen, it)
            } ?: stringResource(Res.string.operator_admin_last_seen_never),
            style = AppTheme.typography.caption,
            color = AppTheme.colors.textSecondary,
        )
        TextButton(onClick = onDemote) {
            Text(text = stringResource(Res.string.operator_admin_demote))
        }
    }
}

@Composable
private fun UsersTab(state: OperatorAdminState, component: OperatorAdminComponent) {
    Column(modifier = Modifier.fillMaxSize()) {
        AppTextField(
            value = state.query,
            onValueChange = component::onSearchQueryChange,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            placeholder = stringResource(Res.string.operator_admin_search_hint),
            singleLine = true,
        )
        state.selectedUser?.let { user ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .border(1.dp, AppTheme.colors.divider, AppTheme.shapes.medium)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = user.displayName ?: user.phone,
                    style = AppTheme.typography.title,
                    color = AppTheme.colors.textPrimary,
                )
                Text(text = user.phone, style = AppTheme.typography.caption, color = AppTheme.colors.textSecondary)
                Text(text = user.role, style = AppTheme.typography.caption, color = AppTheme.colors.accent)
                Text(
                    text = stringResource(Res.string.operator_admin_load, user.dialogsCount.toString()),
                    style = AppTheme.typography.caption,
                    color = AppTheme.colors.textSecondary,
                )
                user.blockReason?.let {
                    Text(text = it, style = AppTheme.typography.caption, color = AppTheme.colors.error)
                }
                if (user.isBlocked) {
                    TextButton(onClick = { component.onUnblockClick(user.id) }) {
                        Text(stringResource(Res.string.operator_admin_unblock))
                    }
                } else {
                    TextButton(onClick = { component.onBlockClick(user.id) }) {
                        Text(stringResource(Res.string.operator_admin_block))
                    }
                }
            }
        }
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(items = state.users, key = { it.id }) { user ->
                UserRow(user = user, onClick = { component.onUserClick(user.id) })
            }
        }
    }
}

@Composable
private fun UserRow(user: UserRowUi, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(AppTheme.colors.background, AppTheme.shapes.medium)
            .border(1.dp, AppTheme.colors.divider, AppTheme.shapes.medium)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = user.label, style = AppTheme.typography.title, color = AppTheme.colors.textPrimary)
            Text(text = user.role, style = AppTheme.typography.caption, color = AppTheme.colors.textSecondary)
        }
        if (user.isBlocked) {
            Text(
                text = stringResource(Res.string.operator_client_blocked),
                style = AppTheme.typography.caption,
                color = AppTheme.colors.error,
            )
        }
        TextButton(onClick = onClick) { Text(text = stringResource(Res.string.operator_admin_open)) }
    }
}

@Composable
private fun MaintenanceTab(component: OperatorAdminComponent) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = stringResource(Res.string.operator_admin_maintenance),
            style = AppTheme.typography.title,
            color = AppTheme.colors.textPrimary,
        )
        AppInlinePrimaryButton(
            text = stringResource(Res.string.operator_admin_cleanup),
            onClick = component::onCleanupClick,
        )
    }
}

private fun OperatorAdminTab.titleRes() = when (this) {
    OperatorAdminTab.OPERATORS -> Res.string.operator_admin_operators
    OperatorAdminTab.USERS -> Res.string.operator_admin_users
    OperatorAdminTab.MAINTENANCE -> Res.string.operator_admin_maintenance
}
