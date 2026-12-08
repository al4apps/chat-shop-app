package com.al4apps.chatshop.features.chats.data.test

import com.al4apps.chatshop.core.network.AppError
import com.al4apps.chatshop.core.network.AppResult
import com.al4apps.chatshop.features.chats.data.ChatsApi
import com.al4apps.chatshop.features.chats.data.dto.DialogDto
import com.al4apps.chatshop.features.chats.data.dto.MessageDto
import com.al4apps.chatshop.features.chats.data.dto.OrderCommandRequest
import com.al4apps.chatshop.features.chats.data.dto.SendMessageRequest

/**
 * Мок действий фичи чатов: создание диалога и отправка сообщений «уходят» в
 * in-memory [TestChatsStore] и возвращаются как серверные без сети.
 */
class TestChatsApi(
    private val store: TestChatsStore,
) : ChatsApi {

    override suspend fun createDialog(): AppResult<DialogDto> =
        AppResult.Success(store.createDialog())

    override suspend fun sendTextMessage(
        dialogId: String,
        request: SendMessageRequest,
    ): AppResult<MessageDto> = AppResult.Success(
        store.addClientText(
            dialogId = dialogId,
            text = request.text,
            clientMessageId = request.clientMessageId,
        ),
    )

    override suspend fun sendImage(
        dialogId: String,
        bytes: ByteArray,
        mime: String,
        fileName: String,
        clientMessageId: String,
    ): AppResult<MessageDto> = AppResult.Success(
        store.addClientFile(
            dialogId = dialogId,
            type = "IMAGE",
            mime = mime,
            size = bytes.size.toLong(),
            durationSec = null,
            clientMessageId = clientMessageId,
        ),
    )

    override suspend fun sendVoice(
        dialogId: String,
        bytes: ByteArray,
        mime: String,
        fileName: String,
        durationSec: Int,
        clientMessageId: String,
    ): AppResult<MessageDto> = AppResult.Success(
        store.addClientFile(
            dialogId = dialogId,
            type = "VOICE",
            mime = mime,
            size = bytes.size.toLong(),
            durationSec = durationSec,
            clientMessageId = clientMessageId,
        ),
    )

    override suspend fun reopenDialog(dialogId: String): AppResult<DialogDto> =
        store.reopenDialog(dialogId)?.let { AppResult.Success(it) }
            ?: AppResult.Failure(
                AppError.Api(
                    status = 409,
                    title = "Conflict",
                    detail = "Диалог уже открыт",
                    code = "dialog_not_closed",
                ),
            )

    override suspend fun sendOrderCommand(
        dialogId: String,
        request: OrderCommandRequest,
    ): AppResult<DialogDto> {
        if (request.type != "ORDER_COMPLETED") {
            return AppResult.Failure(
                AppError.Api(status = 403, title = "Forbidden", detail = "Команда недоступна клиенту"),
            )
        }
        val dialog = store.completeOrder(dialogId)
            ?: return AppResult.Failure(
                AppError.Api(
                    status = 409,
                    title = "Conflict",
                    detail = "Заказ уже завершён или отменён",
                ),
            )
        return AppResult.Success(dialog)
    }
}
