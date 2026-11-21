package com.al4apps.chatshop.features.operator.update.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import chatshop.shared.generated.resources.Res
import chatshop.shared.generated.resources.operator_update_continue
import chatshop.shared.generated.resources.operator_update_download
import chatshop.shared.generated.resources.operator_update_mandatory
import chatshop.shared.generated.resources.operator_update_notes
import chatshop.shared.generated.resources.operator_update_title
import com.al4apps.chatshop.core.design.theme.AppTheme
import com.al4apps.chatshop.core.design.widgets.AppPrimaryButton
import com.al4apps.chatshop.features.operator.data.dto.AppVersionDto
import org.jetbrains.compose.resources.stringResource

@Composable
fun OperatorVersionScreen(
    info: AppVersionDto,
    onContinue: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val uriHandler = LocalUriHandler.current

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = stringResource(Res.string.operator_update_title),
                style = AppTheme.typography.title,
                color = AppTheme.colors.textPrimary,
                textAlign = TextAlign.Center,
            )
            Text(
                text = info.latestVersionName,
                style = AppTheme.typography.body,
                color = AppTheme.colors.textSecondary,
            )
            if (info.mandatory) {
                Text(
                    text = stringResource(Res.string.operator_update_mandatory),
                    style = AppTheme.typography.body,
                    color = AppTheme.colors.error,
                    textAlign = TextAlign.Center,
                )
            }
            info.notes?.takeIf { it.isNotBlank() }?.let { notes ->
                Text(
                    text = stringResource(Res.string.operator_update_notes),
                    style = AppTheme.typography.caption,
                    color = AppTheme.colors.textSecondary,
                )
                Text(
                    text = notes,
                    style = AppTheme.typography.body,
                    color = AppTheme.colors.textPrimary,
                    textAlign = TextAlign.Center,
                )
            }
            AppPrimaryButton(
                text = stringResource(Res.string.operator_update_download),
                onClick = { uriHandler.openUri(info.apkUrl) },
            )
            if (!info.mandatory) {
                AppPrimaryButton(
                    text = stringResource(Res.string.operator_update_continue),
                    onClick = onContinue,
                )
            }
        }
    }
}
