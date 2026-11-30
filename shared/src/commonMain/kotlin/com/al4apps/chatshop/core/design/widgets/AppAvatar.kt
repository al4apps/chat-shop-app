package com.al4apps.chatshop.core.design.widgets

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.al4apps.chatshop.core.design.icons.AppIcons
import com.al4apps.chatshop.core.design.theme.AppTheme

/**
 * Круглый аватар с инициалами.
 *
 * Показывает первые буквы двух слов имени; при отсутствии имени — иконку пользователя.
 */
@Composable
fun AppAvatar(
    label: String?,
    modifier: Modifier = Modifier,
    size: Int = 40,
) {
    val words = label
        ?.trim()
        ?.split(' ')
        ?.filter { word -> word.any { it.isLetter() } }
        .orEmpty()
    val initials = words
        .take(2)
        .mapNotNull { it.firstOrNull()?.uppercaseChar() }
        .joinToString("")

    Box(
        modifier = modifier
            .size(size.dp)
            .clip(CircleShape)
            .background(AppTheme.colors.surface),
        contentAlignment = Alignment.Center,
    ) {
        if (initials.isNotBlank()) {
            Text(
                text = initials,
                style = AppTheme.typography.title.copy(
                    fontSize = (size * 0.35f).sp,
                    fontWeight = FontWeight.SemiBold,
                ),
                color = AppTheme.colors.textSecondary,
            )
        } else {
            Icon(
                imageVector = AppIcons.Person,
                contentDescription = null,
                tint = AppTheme.colors.textSecondary,
                modifier = Modifier.size((size * 0.5f).dp),
            )
        }
    }
}
