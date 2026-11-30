package com.al4apps.chatshop.features.operator.clientinfo.ui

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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import chatshop.shared.generated.resources.Res
import chatshop.shared.generated.resources.operator_admin_dialogs_count
import chatshop.shared.generated.resources.operator_admin_registered
import chatshop.shared.generated.resources.operator_client_blocked
import chatshop.shared.generated.resources.operator_client_blocked_reason
import chatshop.shared.generated.resources.operator_client_info_title
import chatshop.shared.generated.resources.operator_refresh
import com.al4apps.chatshop.core.design.icons.AppIcons
import com.al4apps.chatshop.core.design.theme.AppTheme
import com.al4apps.chatshop.core.design.widgets.AppAvatar
import com.al4apps.chatshop.core.design.widgets.AppTopBar
import com.al4apps.chatshop.core.ui.resolve
import com.al4apps.chatshop.features.operator.clientinfo.OperatorClientInfoComponent
import org.jetbrains.compose.resources.stringResource

/** Карточка клиента, открытая из диалога. */
@Composable
fun ClientInfoScreen(
    component: OperatorClientInfoComponent,
    modifier: Modifier = Modifier,
) {
    val state by component.uiState.collectAsStateWithLifecycle()

    Column(modifier = modifier.fillMaxSize()) {
        AppTopBar(
            title = stringResource(Res.string.operator_client_info_title),
            onBackClick = component::onBack,
        )

        state.error?.let {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = it.resolve(),
                    style = AppTheme.typography.caption,
                    color = AppTheme.colors.error,
                    modifier = Modifier.weight(1f),
                )
                TextButton(onClick = component::onRetry) {
                    Text(text = stringResource(Res.string.operator_refresh))
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                AppAvatar(label = state.name ?: state.phone, size = 64)
                Text(
                    text = state.phone,
                    style = AppTheme.typography.h2,
                    color = AppTheme.colors.textPrimary,
                    modifier = Modifier.padding(top = 10.dp),
                )
                state.name?.let { name ->
                    Text(
                        text = name,
                        style = AppTheme.typography.body,
                        color = AppTheme.colors.textSecondary,
                    )
                }
                Row(
                    modifier = Modifier.padding(top = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    state.role?.let { Tag(text = it) }
                    if (state.isBlocked) {
                        Tag(
                            text = stringResource(Res.string.operator_client_blocked),
                            container = AppTheme.colors.dangerSoft,
                            content = AppTheme.colors.error,
                        )
                    }
                }
            }

            val blockReason = state.blockReason
            if (state.isBlocked && blockReason != null) {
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
                    Text(
                        text = stringResource(Res.string.operator_client_blocked_reason, blockReason),
                        style = AppTheme.typography.body.copy(fontSize = 13.sp),
                        color = AppTheme.colors.textPrimary,
                    )
                }
            }

            if (state.dialogsCount != null || state.registeredAt != null) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(AppTheme.colors.background, RoundedCornerShape(16.dp))
                        .border(1.dp, AppTheme.colors.divider, RoundedCornerShape(16.dp))
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                ) {
                    state.dialogsCount?.let { count ->
                        InfoRow(
                            label = stringResource(Res.string.operator_admin_dialogs_count),
                            value = count.toString(),
                        )
                    }
                    state.registeredAt?.let { date ->
                        InfoRow(
                            label = stringResource(Res.string.operator_admin_registered),
                            value = date,
                        )
                    }
                }
            }

            if (state.isLoading) {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    androidx.compose.material3.CircularProgressIndicator(color = AppTheme.colors.accent)
                }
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
