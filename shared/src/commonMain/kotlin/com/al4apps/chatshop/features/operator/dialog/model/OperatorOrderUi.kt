package com.al4apps.chatshop.features.operator.dialog.model

import androidx.compose.runtime.Immutable
import com.al4apps.chatshop.core.design.model.StatusBadgeTone
import com.al4apps.chatshop.core.ui.UiText

/** Карточка заказа в операторском диалоге. */
@Immutable
data class OperatorOrderUi(
    val no: Int,
    val status: UiText,
    val statusTone: StatusBadgeTone,
    val amount: String?,
    /** Главный шаг заказа, выносится в кнопку карточки. */
    val primary: OperatorOrderAction?,
    /** Остальные действия заказа — в меню. */
    val menuActions: List<OperatorOrderAction>,
)
