package com.al4apps.chatshop.features.operator.root.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import chatshop.shared.generated.resources.Res
import chatshop.shared.generated.resources.operator_denied_text
import chatshop.shared.generated.resources.operator_denied_title
import chatshop.shared.generated.resources.operator_loading
import chatshop.shared.generated.resources.operator_logout
import com.al4apps.chatshop.core.design.theme.AppTheme
import com.al4apps.chatshop.core.design.widgets.AppPrimaryButton
import com.al4apps.chatshop.features.auth.ui.AuthContent
import com.al4apps.chatshop.features.operator.admin.ui.OperatorAdminScreen
import com.al4apps.chatshop.features.operator.clientinfo.ui.ClientInfoScreen
import com.al4apps.chatshop.features.operator.dialog.ui.OperatorDialogScreen
import com.al4apps.chatshop.features.operator.home.ui.OperatorHomeScreen
import com.al4apps.chatshop.features.operator.update.ui.OperatorVersionScreen
import com.al4apps.chatshop.features.operator.root.OperatorRootComponent
import com.arkivanov.decompose.extensions.compose.stack.Children
import org.jetbrains.compose.resources.stringResource

@Composable
fun OperatorRootContent(
    component: OperatorRootComponent,
    modifier: Modifier = Modifier,
) {
    Children(
        stack = component.stack,
        modifier = modifier,
    ) { child ->
        when (val instance = child.instance) {
            is OperatorRootComponent.Child.Loading -> OperatorLoadingScreen()
            is OperatorRootComponent.Child.Auth -> AuthContent(instance.component)
            is OperatorRootComponent.Child.Denied -> OperatorDeniedScreen(
                onLogout = instance.onLogout,
            )
            is OperatorRootComponent.Child.Home -> OperatorHomeScreen(instance.component)
            is OperatorRootComponent.Child.Admin -> OperatorAdminScreen(instance.component)
            is OperatorRootComponent.Child.Dialog -> OperatorDialogScreen(instance.component)
            is OperatorRootComponent.Child.ClientInfo -> ClientInfoScreen(instance.component)
            is OperatorRootComponent.Child.Update -> OperatorVersionScreen(
                info = instance.info,
                onContinue = instance.onContinue,
            )
        }
    }
}

@Composable
private fun OperatorLoadingScreen(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            CircularProgressIndicator(color = AppTheme.colors.accent)
            Text(
                text = stringResource(Res.string.operator_loading),
                style = AppTheme.typography.body,
                color = AppTheme.colors.textSecondary,
            )
        }
    }
}

@Composable
private fun OperatorDeniedScreen(
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
) {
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
                text = stringResource(Res.string.operator_denied_title),
                style = AppTheme.typography.title,
                color = AppTheme.colors.textPrimary,
                textAlign = TextAlign.Center,
            )
            Text(
                text = stringResource(Res.string.operator_denied_text),
                style = AppTheme.typography.body,
                color = AppTheme.colors.textSecondary,
                textAlign = TextAlign.Center,
            )
            AppPrimaryButton(
                text = stringResource(Res.string.operator_logout),
                onClick = onLogout,
            )
        }
    }
}
