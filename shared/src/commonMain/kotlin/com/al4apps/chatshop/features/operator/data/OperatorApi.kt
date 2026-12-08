package com.al4apps.chatshop.features.operator.data

import com.al4apps.chatshop.core.network.AppError
import com.al4apps.chatshop.core.network.AppResult
import com.al4apps.chatshop.features.chats.data.dto.DialogDto
import com.al4apps.chatshop.features.chats.data.dto.DialogsPageDto
import com.al4apps.chatshop.features.operator.data.dto.ReleaseAllResponse

/** Сетевые действия оператора: списки, взятие/освобождение, блокировка клиента. */
interface OperatorApi {

    /** `GET /dialogs` с рабочим scope и серверными фильтрами. */
    suspend fun getDialogs(query: DialogListQuery): AppResult<DialogsPageDto>

    /** `GET /dialogs/{id}` — актуальный снапшот. */
    suspend fun getDialog(dialogId: String): AppResult<DialogDto>

    /** `POST /dialogs/{id}/assign` — атомарно взять диалог. */
    suspend fun assign(dialogId: String): AppResult<DialogDto>

    /** `POST /dialogs/{id}/release` — вернуть свой диалог в очередь. */
    suspend fun release(dialogId: String): AppResult<DialogDto>

    /** `POST /operators/me/dialogs/release-all` — сдать все незакрытые диалоги. */
    suspend fun releaseAll(): AppResult<ReleaseAllResponse>

    /** `POST /dialogs/{id}/client/block` — заблокировать клиента своего диалога. */
    suspend fun blockClient(dialogId: String, reason: String): AppResult<DialogDto>

    /** `POST /dialogs/{id}/client/unblock` — снять блокировку. */
    suspend fun unblockClient(dialogId: String): AppResult<DialogDto>

    /** `POST /dialogs/{id}/reopen` — возобновление закрытого диалога. */
    suspend fun reopenDialog(dialogId: String): AppResult<DialogDto> =
        AppResult.Failure(AppError.Unknown)
}
