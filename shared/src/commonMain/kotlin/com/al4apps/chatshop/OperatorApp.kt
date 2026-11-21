package com.al4apps.chatshop

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.al4apps.chatshop.core.design.theme.AppTheme
import com.al4apps.chatshop.features.operator.root.OperatorRootComponent
import com.al4apps.chatshop.features.operator.root.ui.OperatorRootContent

/** Корневой composable операторского приложения. */
@Composable
fun OperatorApp(root: OperatorRootComponent) {
    AppTheme {
        OperatorRootContent(
            component = root,
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .background(AppTheme.colors.background),
        )
    }
}
