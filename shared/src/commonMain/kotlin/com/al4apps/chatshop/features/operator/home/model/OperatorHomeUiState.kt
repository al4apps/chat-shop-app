package com.al4apps.chatshop.features.operator.home.model

import androidx.compose.runtime.Immutable

/** Данные shell-экрана home: активная вкладка и счётчики навигации. */
@Immutable
data class OperatorHomeUiState(
    val selectedTab: OperatorHomeTab,
    val queueBadge: Int,
    val mineBadge: Int,
)
