package com.al4apps.chatshop.features.chats.ui

import chatshop.shared.generated.resources.Res
import chatshop.shared.generated.resources.dialog_title_default
import chatshop.shared.generated.resources.order_number
import com.al4apps.chatshop.core.ui.UiText
import com.al4apps.chatshop.features.chats.domain.model.Dialog

/**
 * Единое правило заголовка диалога для списка и шапки экрана.
 *
 * «Заказ №N» при наличии номера, иначе описание заказа, иначе «Диалог».
 * Локальная нумерация не применяется.
 */
fun Dialog.displayTitle(): UiText = when {
    orderNo > 0 -> UiText(Res.string.order_number, orderNo.toString())
    !orderDescription.isNullOrBlank() -> UiText(orderDescription)
    else -> UiText(Res.string.dialog_title_default)
}
