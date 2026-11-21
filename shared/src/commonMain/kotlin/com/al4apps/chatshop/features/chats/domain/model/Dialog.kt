package com.al4apps.chatshop.features.chats.domain.model

import com.al4apps.chatshop.core.util.Money
import kotlinx.datetime.Instant

/** Диалог с проекцией текущего заказа (CLIENT_GUIDE §4, §7). */
data class Dialog(
    val id: String,
    val status: DialogStatus,
    val orderStatus: OrderStatus?,
    val orderAmount: Money?,
    val orderDescription: String?,
    /** Порядковый номер заказа в диалоге; 0 — заказов ещё не было. */
    val orderNo: Int,
    val lastMessageAt: Instant?,
    val lastMessageSeq: Long?,
    val createdAt: Instant,
    val hasOperator: Boolean,
    /** Когда диалог попал в очередь; обновляется при release. */
    val queuedAt: Instant? = null,
    val assignedAt: Instant? = null,
    val closedAt: Instant? = null,
    val clientId: String? = null,
    val clientPhone: String? = null,
    val clientName: String? = null,
    val clientBlocked: Boolean = false,
    val clientBlockReason: String? = null,
    val assignedOperatorId: String? = null,
    val assignedOperatorName: String? = null,
    /** Локальный курсор прочтения (только у операторского приложения). */
    val lastReadSeq: Long = 0,
) {
    /** Время ожидания в очереди: серверный `queuedAt`, иначе `createdAt`. */
    val waitingSince: Instant get() = queuedAt ?: createdAt

    /** Имя клиента для UI: имя, телефон или нейтральная подпись. */
    val clientLabel: String?
        get() = clientName?.takeIf { it.isNotBlank() }
            ?: clientPhone?.takeIf { it.isNotBlank() }
}
