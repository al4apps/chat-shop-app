package com.al4apps.chatshop.features.profile.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import chatshop.shared.generated.resources.Res
import chatshop.shared.generated.resources.profile_cancel
import chatshop.shared.generated.resources.profile_delete_account
import chatshop.shared.generated.resources.profile_delete_confirm
import chatshop.shared.generated.resources.profile_documents
import chatshop.shared.generated.resources.profile_logout
import chatshop.shared.generated.resources.profile_logout_confirm
import chatshop.shared.generated.resources.profile_name
import chatshop.shared.generated.resources.profile_name_hint
import chatshop.shared.generated.resources.profile_orders
import chatshop.shared.generated.resources.profile_phone
import chatshop.shared.generated.resources.profile_save
import chatshop.shared.generated.resources.profile_title
import com.al4apps.chatshop.core.design.icons.AppIcons
import com.al4apps.chatshop.core.design.theme.AppTheme
import com.al4apps.chatshop.core.design.widgets.AppAvatar
import com.al4apps.chatshop.core.design.widgets.AppConfirmDialog
import com.al4apps.chatshop.core.design.widgets.AppPrimaryButton
import com.al4apps.chatshop.core.design.widgets.AppSecondaryButton
import com.al4apps.chatshop.core.design.widgets.AppSectionCard
import com.al4apps.chatshop.core.design.widgets.AppSettingsRow
import com.al4apps.chatshop.core.design.widgets.AppSheet
import com.al4apps.chatshop.core.design.widgets.AppTextField
import com.al4apps.chatshop.core.design.widgets.AppTopBar
import com.al4apps.chatshop.core.platform.rememberUrlOpener
import com.al4apps.chatshop.core.ui.resolve
import com.al4apps.chatshop.features.profile.ProfileComponent
import com.al4apps.chatshop.features.profile.model.ProfileOverlay
import org.jetbrains.compose.resources.stringResource

/** Профиль клиента: имя, телефон, документы и выход. */
@Composable
fun ProfileScreen(
    component: ProfileComponent,
    modifier: Modifier = Modifier,
) {
    val state by component.uiState.collectAsStateWithLifecycle()
    val urlOpener = rememberUrlOpener()

    when (state.overlay) {
        ProfileOverlay.NameEditor -> AppSheet(onDismiss = component::onOverlayDismiss) {
            Text(
                text = stringResource(Res.string.profile_name),
                style = AppTheme.typography.title,
                color = AppTheme.colors.textPrimary,
            )
            AppTextField(
                value = state.nameDraft,
                onValueChange = component::onNameDraftChange,
                placeholder = stringResource(Res.string.profile_name_hint),
                modifier = Modifier.fillMaxWidth(),
                isError = state.error != null,
                supportingText = state.error?.resolve(),
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AppSecondaryButton(
                    text = stringResource(Res.string.profile_cancel),
                    onClick = component::onOverlayDismiss,
                    modifier = Modifier.weight(1f),
                )
                AppPrimaryButton(
                    text = stringResource(Res.string.profile_save),
                    onClick = component::onNameSave,
                    enabled = !state.isSaving,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        ProfileOverlay.ConfirmLogout -> AppConfirmDialog(
            title = stringResource(Res.string.profile_logout),
            text = stringResource(Res.string.profile_logout_confirm),
            confirmLabel = stringResource(Res.string.profile_logout),
            dismissLabel = stringResource(Res.string.profile_cancel),
            onConfirm = component::onLogoutConfirm,
            onDismiss = component::onOverlayDismiss,
            destructive = true,
        )

        ProfileOverlay.ConfirmDelete -> AppConfirmDialog(
            title = stringResource(Res.string.profile_delete_account),
            text = stringResource(Res.string.profile_delete_confirm),
            confirmLabel = stringResource(Res.string.profile_delete_account),
            dismissLabel = stringResource(Res.string.profile_cancel),
            onConfirm = component::onDeleteConfirm,
            onDismiss = component::onOverlayDismiss,
            destructive = true,
        )

        null -> Unit
    }

    Column(modifier = modifier.fillMaxSize()) {
        AppTopBar(
            title = stringResource(Res.string.profile_title),
            onBackClick = component::onBack,
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                AppAvatar(label = state.name.ifBlank { null }, size = 76)
                Text(
                    text = state.name.ifBlank { state.phone },
                    style = AppTheme.typography.h2,
                    color = AppTheme.colors.textPrimary,
                    modifier = Modifier.padding(top = 10.dp),
                )
                Text(
                    text = state.phone,
                    style = AppTheme.typography.caption,
                    color = AppTheme.colors.textSecondary,
                    modifier = Modifier.padding(top = 2.dp),
                )
                Text(
                    text = state.role.resolve(),
                    style = AppTheme.typography.caption.copy(fontSize = 11.sp),
                    color = AppTheme.colors.info,
                    modifier = Modifier
                        .padding(top = 8.dp)
                        .background(AppTheme.colors.infoSoft, RoundedCornerShape(percent = 50))
                        .padding(horizontal = 10.dp, vertical = 3.dp),
                )
            }

            AppSectionCard {
                AppSettingsRow(
                    icon = AppIcons.Person,
                    title = stringResource(Res.string.profile_name),
                    value = state.name.ifBlank { stringResource(Res.string.profile_name_hint) },
                    onClick = component::onNameClick,
                )
                AppSettingsRow(
                    icon = AppIcons.Chat,
                    title = stringResource(Res.string.profile_phone),
                    value = state.phone,
                    chevron = false,
                    onClick = {},
                )
            }

            state.ordersCount?.let { count ->
                AppSectionCard {
                    AppSettingsRow(
                        icon = AppIcons.Receipt,
                        title = stringResource(Res.string.profile_orders),
                        value = count.toString(),
                        chevron = false,
                        onClick = {},
                    )
                }
            }

            state.documents?.let { documents ->
                AppSectionCard {
                    Text(
                        text = stringResource(Res.string.profile_documents),
                        style = AppTheme.typography.caption,
                        color = AppTheme.colors.textSecondary,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                    documents.forEach { document ->
                        AppSettingsRow(
                            icon = AppIcons.Receipt,
                            title = document.title.resolve(),
                            onClick = { urlOpener.open(document.url) },
                        )
                    }
                }
            }

            AppSectionCard {
                AppSettingsRow(
                    icon = AppIcons.Logout,
                    title = stringResource(Res.string.profile_logout),
                    destructive = true,
                    onClick = component::onLogoutClick,
                )
                if (state.canDeleteAccount) {
                    AppSettingsRow(
                        icon = AppIcons.Block,
                        title = stringResource(Res.string.profile_delete_account),
                        destructive = true,
                        onClick = component::onDeleteClick,
                    )
                }
            }
        }
    }
}
