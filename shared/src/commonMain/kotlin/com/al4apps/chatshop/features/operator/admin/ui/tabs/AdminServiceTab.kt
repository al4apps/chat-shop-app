package com.al4apps.chatshop.features.operator.admin.ui.tabs

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import chatshop.shared.generated.resources.Res
import chatshop.shared.generated.resources.operator_admin_cleanup
import chatshop.shared.generated.resources.operator_admin_maintenance
import com.al4apps.chatshop.core.design.theme.AppTheme
import com.al4apps.chatshop.core.design.widgets.AppSecondaryButton
import org.jetbrains.compose.resources.stringResource

/** Обслуживание: очистка файлов. */
@Composable
fun AdminServiceTab(onCleanupClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
    ) {
        Text(
            text = stringResource(Res.string.operator_admin_maintenance),
            style = AppTheme.typography.title,
            color = AppTheme.colors.textPrimary,
            modifier = Modifier.padding(bottom = 12.dp),
        )
        AppSecondaryButton(
            text = stringResource(Res.string.operator_admin_cleanup),
            onClick = onCleanupClick,
        )
    }
}
