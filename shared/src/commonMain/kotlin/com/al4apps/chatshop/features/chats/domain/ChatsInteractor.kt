package com.al4apps.chatshop.features.chats.domain

import com.al4apps.chatshop.core.network.AppResult
import com.al4apps.chatshop.features.chats.domain.model.Dialog
import kotlinx.coroutines.flow.Flow

/** Сценарии работы с диалогами. */
interface ChatsInteractor {

    /**
     * Поток диалогов из локальной БД (единственный источник истины для UI),
     * отсортированных по последней активности.
     */
    fun observeDialogs(): Flow<List<Dialog>>

    /**
     * Поток одного диалога из БД (проекция статуса/заказа).
     *
     * @return null в потоке, если диалога нет локально.
     */
    fun observeDialog(id: String): Flow<Dialog?>

    /** Есть ли хотя бы один диалог локально (роутинг: первый заказ vs список). */
    suspend fun hasDialogs(): Boolean

    /**
     * Создаёт новый диалог.
     *
     * Поведение: `POST /dialogs`; успешный ответ кэшируется в БД до возврата.
     *
     * @return id созданного диалога; ошибки: сеть, сервер (problem+json).
     */
    suspend fun createDialog(): AppResult<String>

    /**
     * Подтверждает получение заказа командой `ORDER_COMPLETED`.
     *
     * Поведение: `POST /dialogs/{id}/commands`; ответ-снапшот сохраняется в БД
     * транзакционно. Само SYSTEM-событие в ленте появится при следующем опросе.
     *
     * @return `Success(Unit)` после сохранения снапшота; `Failure` с ошибкой
     *   `403`/`409`/сети — без автоматического ретрая.
     */
    suspend fun confirmOrderReceived(dialogId: String): AppResult<Unit>

    /**
     * Возобновляет закрытый диалог (`POST /dialogs/{id}/reopen`).
     *
     * Поведение: ответ-снапшот сохраняется в БД; `409 dialog_not_closed` возвращается
     * как ошибка, вызывающий перечитывает диалог.
     */
    suspend fun reopenDialog(dialogId: String): AppResult<Unit>
}
