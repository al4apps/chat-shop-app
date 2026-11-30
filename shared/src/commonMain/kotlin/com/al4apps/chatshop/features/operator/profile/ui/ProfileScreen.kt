package com.al4apps.chatshop.features.operator.profile.ui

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import chatshop.shared.generated.resources.Res
import chatshop.shared.generated.resources.operator_admin
import chatshop.shared.generated.resources.operator_cancel
import chatshop.shared.generated.resources.operator_confirm
import chatshop.shared.generated.resources.operator_confirm_shift_end
import chatshop.shared.generated.resources.operator_confirm_title
import chatshop.shared.generated.resources.operator_logout
import chatshop.shared.generated.resources.operator_profile
import chatshop.shared.generated.resources.operator_profile_check_update
import chatshop.shared.generated.resources.operator_profile_shift_hint
import chatshop.shared.generated.resources.operator_profile_version
import chatshop.shared.generated.resources.operator_shift_end
import com.al4apps.chatshop.core.design.icons.AppIcons
import com.al4apps.chatshop.core.design.theme.AppTheme
import com.al4apps.chatshop.core.design.widgets.AppAvatar
import com.al4apps.chatshop.core.design.widgets.AppConfirmDialog
import com.al4apps.chatshop.core.design.widgets.AppTopBar
import com.al4apps.chatshop.core.ui.resolve
import com.al4apps.chatshop.features.operator.profile.OperatorProfileComponent
import org.jetbrains.compose.resources.stringResource

/** Профиль оператора: данные, конец смены, админка, обновление и выход. */
@Composable
fun ProfileScreen(
    component: OperatorProfileComponent,
    modifier: Modifier = Modifier,
) {
    val state by component.uiState.collectAsStateWithLifecycle()

    if (state.isEndShiftDialogVisible) {
        AppConfirmDialog(
            title = stringResource(Res.string.operator_confirm_title),
            text = stringResource(Res.string.operator_confirm_shift_end),
            confirmLabel = stringResource(Res.string.operator_confirm),
            dismissLabel = stringResource(Res.string.operator_cancel),
            onConfirm = component::onEndShiftConfirm,
            onDismiss = component::onEndShiftDismiss,
            destructive = true,
        )
    }

    Column(modifier = modifier.fillMaxSize()) {
        AppTopBar(title = stringResource(Res.string.operator_profile))
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Identity(
                name = state.name,
                phone = state.phone,
                role = state.role.resolve(),
            )

            state.message?.let { message ->
                Text(
                    text = message.resolve(),
                    style = AppTheme.typography.caption,
                    color = AppTheme.colors.success,
                )
            }
            state.error?.let { error ->
                Text(
                    text = error.resolve(),
                    style = AppTheme.typography.caption,
                    color = AppTheme.colors.error,
                )
            }

            SettingsCard {
                SettingsRow(
                    icon = AppIcons.Logout,
                    title = stringResource(Res.string.operator_shift_end),
                    subtitle = stringResource(Res.string.operator_profile_shift_hint),
                    onClick = component::onEndShift,
                )
            }

            SettingsCard {
                if (state.canAdmin) {
                    SettingsRow(
                        icon = AppIcons.Shield,
                        title = stringResource(Res.string.operator_admin),
                        onClick = component::onAdminClick,
                    )
                    SettingsDivider()
                }
                SettingsRow(
                    icon = AppIcons.Download,
                    title = stringResource(Res.string.operator_profile_check_update),
                    value = stringResource(Res.string.operator_profile_version, state.versionCode),
                    onClick = component::onCheckUpdate,
                )
            }

            SettingsCard {
                SettingsRow(
                    icon = AppIcons.Logout,
                    title = stringResource(Res.string.operator_logout),
                    tint = AppTheme.colors.error,
                    onClick = component::onLogout,
                )
            }
        }
    }
}

@Composable
private fun Identity(name: String, phone: String, role: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        AppAvatar(label = name, size = 76)
        Text(
            text = name,
            style = AppTheme.typography.h2,
            color = AppTheme.colors.textPrimary,
            modifier = Modifier.padding(top = 10.dp),
            textAlign = TextAlign.Center,
        )
        Text(
            text = phone,
            style = AppTheme.typography.caption,
            color = AppTheme.colors.textSecondary,
            modifier = Modifier.padding(top = 2.dp),
        )
        Box(
            modifier = Modifier
                .padding(top = 8.dp)
                .background(AppTheme.colors.infoSoft, RoundedCornerShape(percent = 50))
                .padding(horizontal = 12.dp, vertical = 5.dp),
        ) {
            Text(
                text = role,
                style = AppTheme.typography.caption.copy(fontSize = 11.sp),
                color = AppTheme.colors.info,
            )
        }
    }
}

@Composable
private fun SettingsCard(content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(AppTheme.colors.background, RoundedCornerShape(16.dp))
            .border(1.dp, AppTheme.colors.divider, RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .padding(horizontal = 16.dp, vertical = 4.dp),
    ) {
        content()
    }
}

@Composable
private fun SettingsDivider() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 32.dp)
            .size(width = 1.dp, height = 1.dp)
            .background(AppTheme.colors.divider),
    )
}

@Composable
private fun SettingsRow(
    icon: ImageVector,
    title: String,
    onClick: () -> Unit,
    subtitle: String? = null,
    value: String? = null,
    tint: androidx.compose.ui.graphics.Color = AppTheme.colors.textSecondary,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(20.dp),
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = AppTheme.typography.body,
                color = if (tint == AppTheme.colors.error) AppTheme.colors.error else AppTheme.colors.textPrimary,
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = AppTheme.typography.caption,
                    color = AppTheme.colors.textSecondary,
                )
            }
        }
        if (value != null) {
            Text(
                text = value,
                style = AppTheme.typography.caption,
                color = AppTheme.colors.textSecondary,
            )
        }
        Icon(
            imageVector = AppIcons.ChevronRight,
            contentDescription = null,
            tint = AppTheme.colors.divider,
            modifier = Modifier.size(18.dp),
        )
    }
}
