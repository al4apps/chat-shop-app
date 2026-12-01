package com.al4apps.chatshop.features.chats.dialog.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.al4apps.chatshop.core.design.theme.AppTheme
import com.al4apps.chatshop.core.ui.UiText
import com.al4apps.chatshop.core.ui.resolve

/** Разделитель дня в ленте. Часть списка: прокручивается вместе с сообщениями, не закрепляется. */
@Composable
internal fun DateHeader(label: UiText) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label.resolve(),
            style = AppTheme.typography.caption,
            color = AppTheme.colors.textSecondary,
            modifier = Modifier
                .background(AppTheme.colors.surface, AppTheme.shapes.medium)
                .padding(horizontal = 10.dp, vertical = 4.dp),
        )
    }
}
