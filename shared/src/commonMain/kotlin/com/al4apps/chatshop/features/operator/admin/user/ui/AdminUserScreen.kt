package com.al4apps.chatshop.features.operator.admin.user.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import chatshop.shared.generated.resources.Res
import chatshop.shared.generated.resources.operator_admin_block
import chatshop.shared.generated.resources.operator_admin_dialogs_count
import chatshop.shared.generated.resources.operator_admin_promote
import chatshop.shared.generated.resources.operator_admin_registered
import chatshop.shared.generated.resources.operator_admin_title
import chatshop.shared.generated.resources.operator_admin_unblock
import chatshop.shared.generated.resources.operator_admin_user_title
import chatshop.shared.generated.resources.operator_cancel
import chatshop.shared.generated.resources.operator_client_blocked
import chatshop.shared.generated.resources.operator_client_blocked_reason
import chatshop.shared.generated.resources.operator_confirm
import chatshop.shared.generated.resources.operator_confirm_title
import chatshop.shared.generated.resources.operator_refresh
import chatshop.shared.generated.resources.operator_role_admin
import com.al4apps.chatshop.core.design.icons.AppIcons
import com.al4apps.chatshop.core.design.theme.AppTheme
import com.al4apps.chatshop.core.design.widgets.AppAvatar
import com.al4apps.chatshop.core.design.widgets.AppConfirmDialog
import com.al4apps.chatshop.core.design.widgets.AppPrimaryButton
import com.al4apps.chatshop.core.design.widgets.AppSecondaryButton
import com.al4apps.chatshop.core.design.widgets.AppTopBar
import com.al4apps.chatshop.core.ui.resolve
import com.al4apps.chatshop.features.operator.admin.user.OperatorAdminUserComponent
import com.al4apps.chatshop.features.operator.dialog.ui.sheets.OperatorBlockReasonSheet
import org.jetbrains.compose.resources.stringResource

/** Карточка пользователя в админ-панели. */
@Composable
fun AdminUserScreen(
    component: OperatorAdminUserComponent,
    modifier: Modifier = Modifier,
) {
    val state by component.uiState.collectAsStateWithLifecycle()
    val user = state.user

    if (state.isPromoteConfirmVisible) {
        AppConfirmDialog(
            title = stringResource(Res.string.operator_confirm_title),
            text = stringResource(Res.string.operator_admin_promote),
            confirmLabel = stringResource(Res.string.operator_confirm),
            dismissLabel = stringResource(Res.string.operator_cancel),
            onConfirm = component::onPromoteConfirm,
            onDismiss = component::onPromoteDismiss,
        )
    }

    if (state.isUnblockConfirmVisible) {
        AppConfirmDialog(
            title = stringResource(Res.string.operator_confirm_title),
            text = stringResource(Res.string.operator_admin_unblock),
            confirmLabel = stringResource(Res.string.operator_confirm),
            dismissLabel = stringResource(Res.string.operator_cancel),
            onConfirm = component::onUnblockConfirm,
            onDismiss = component::onDismissUnblock,
        )
    }

    if (state.isBlockSheetVisible) {
        OperatorBlockReasonSheet(
            reason = state.blockReason,
            onReasonChange = component::onBlockReasonChange,
            onConfirm = component::onBlockConfirm,
            onDismiss = component::onDismissBlock,
        )
    }

    Column(modifier = modifier.fillMaxSize()) {
        AppTopBar(
            title = stringResource(Res.string.operator_admin_user_title),
            onBackClick = component::onBack,
        )

        state.message?.let {
            Text(
                text = it.resolve(),
                style = AppTheme.typography.caption,
                color = AppTheme.colors.success,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
            )
        }

        state.error?.let {
            Text(
                text = it.resolve(),
                style = AppTheme.typography.caption,
                color = AppTheme.colors.error,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
            )
        }

        if (user == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = state.error?.resolve() ?: stringResource(Res.string.operator_admin_title),
                    style = AppTheme.typography.body,
                    color = AppTheme.colors.textSecondary,
                )
            }
            return@Column
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                AppAvatar(label = user.displayName ?: user.phone, size = 64)
                Text(
                    text = user.displayName ?: user.phone,
                    style = AppTheme.typography.h2,
                    color = AppTheme.colors.textPrimary,
                    modifier = Modifier.padding(top = 10.dp),
                )
                Text(
                    text = user.phone,
                    style = AppTheme.typography.caption,
                    color = AppTheme.colors.textSecondary,
                )
                Row(
                    modifier = Modifier.padding(top = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Tag(text = user.role)
                    if (user.isBlocked) {
                        Tag(
                            text = stringResource(Res.string.operator_client_blocked),
                            container = AppTheme.colors.dangerSoft,
                            content = AppTheme.colors.error,
                        )
                    }
                }
            }

            if (user.isBlocked && user.blockReason != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(AppTheme.colors.dangerSoft, RoundedCornerShape(14.dp))
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = AppIcons.Lock,
                        contentDescription = null,
                        tint = AppTheme.colors.error,
                        modifier = Modifier.size(18.dp),
                    )
                    Column {
                        Text(
                            text = stringResource(Res.string.operator_client_blocked_reason, user.blockReason),
                            style = AppTheme.typography.body.copy(fontSize = 13.sp),
                            color = AppTheme.colors.textPrimary,
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(AppTheme.colors.background, RoundedCornerShape(16.dp))
                    .border(1.dp, AppTheme.colors.divider, RoundedCornerShape(16.dp))
                    .padding(horizontal = 16.dp, vertical = 4.dp),
            ) {
                InfoRow(
                    label = stringResource(Res.string.operator_admin_dialogs_count),
                    value = user.dialogsCount.toString(),
                )
                if (user.createdAt != null) {
                    InfoRow(
                        label = stringResource(Res.string.operator_admin_registered),
                        value = user.createdAt.orEmpty(),
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (!user.isBlocked && user.role == "CLIENT") {
                AppSecondaryButton(
                    text = stringResource(Res.string.operator_admin_promote),
                    onClick = component::onPromoteClick,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            if (user.isBlocked) {
                AppPrimaryButton(
                    text = stringResource(Res.string.operator_admin_unblock),
                    onClick = component::onUnblockClick,
                    modifier = Modifier.fillMaxWidth(),
                )
            } else {
                AppPrimaryButton(
                    text = stringResource(Res.string.operator_admin_block),
                    onClick = component::onBlockClick,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun Tag(
    text: String,
    container: androidx.compose.ui.graphics.Color = AppTheme.colors.surface,
    content: androidx.compose.ui.graphics.Color = AppTheme.colors.textSecondary,
) {
    Text(
        text = text,
        style = AppTheme.typography.caption.copy(fontSize = 11.sp),
        color = content,
        modifier = Modifier
            .background(container, RoundedCornerShape(percent = 50))
            .padding(horizontal = 10.dp, vertical = 3.dp),
    )
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = AppTheme.typography.body.copy(fontSize = 14.sp),
            color = AppTheme.colors.textSecondary,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = value,
            style = AppTheme.typography.button.copy(fontSize = 14.sp),
            color = AppTheme.colors.textPrimary,
        )
    }
}
