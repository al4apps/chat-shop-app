package com.al4apps.chatshop.features.operator.ui.model

import androidx.compose.runtime.Immutable
import com.al4apps.chatshop.core.design.model.StatusBadgeTone
import com.al4apps.chatshop.core.ui.UiText

/** Уровень ожидания в очереди: обычный или превысивший порог. */
@Immutable
enum class WaitingLevel {
    NORMAL,
    LONG,
}

/** Карточка диалога в операторских списках (очередь и «Мои»). */
@Immutable
data class OperatorDialogCardUi(
    val id: String,
    val title: UiText,
    val subtitle: UiText,
    val waiting: UiText?,
    val waitingLevel: WaitingLevel,
    val orderLabel: String?,
    val blocked: Boolean,
    val blockReason: String?,
    val unread: Boolean,
    val time: String,
    val status: UiText?,
    val statusTone: StatusBadgeTone,
)
