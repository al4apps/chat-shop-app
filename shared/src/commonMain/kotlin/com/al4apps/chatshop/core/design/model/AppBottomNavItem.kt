package com.al4apps.chatshop.core.design.model

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.vector.ImageVector

/** Пункт нижней навигации: подпись, иконка и необязательный счётчик. */
@Immutable
data class AppBottomNavItem(
    val label: String,
    val icon: ImageVector,
    val badge: Int = 0,
    val enabled: Boolean = true,
)
