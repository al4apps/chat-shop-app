# Design

## Context

См. `proposal.md` — Why. Текущий код:

- Клиентский `DialogScreen` при `isInputBlocked` показывает статичный `ClosedFooter`; `DialogComponent` не имеет действия возобновления; `ChatsApi` не знает `/reopen`.
- Операторский `OperatorDialogScreen` при `state.isClosed` показывает текст `operator_dialog_closed` и не даёт действий.
- Оба приложения читают диалог из БД, поэтому после успешного `reopen` достаточно сохранить ответ-снапшот.
- Бэкенд: `POST /dialogs/{id}/reopen` → `200 Dialog`; `409 dialog_not_closed`; событие `DIALOG_REOPENED`.

## Goals / Non-Goals

**Goals:**

- Возобновление закрытого диалога из клиента и операторского приложения.
- Понятное пояснение и кнопка в закрытом футере.
- Корректная обработка `409` и события `DIALOG_REOPENED`.

**Non-Goals:**

- Создание нового диалога из закрытого (остаётся обычный «+»).
- Изменение серверной логики.

## Decisions

### 1. API и интеракторы

- `ChatsApi.reopenDialog(dialogId): AppResult<DialogDto>` (`POST dialogs/{id}/reopen`), реализация в `DefaultChatsApi`; тестовая — в `TestChatsApi` через `TestChatsStore.reopenDialog` (закрытый диалог → `ACTIVE`/`ASSIGNED`, `closedAt=null`, событие `DIALOG_REOPENED`).
- `ChatsInteractor.reopenDialog(dialogId): AppResult<Unit>`: при успехе `upsertFromServer`; ошибки возвращаются как есть.
- `OperatorApi.reopenDialog(dialogId): AppResult<DialogDto>` (`DefaultOperatorApi`).

### 2. Клиентский диалог

- `DialogComponent.onReopenClick()`.
- `DialogVmState.isReopening`; `DialogUiState.isReopening`.
- `ClosedFooter` получает `isReopening`, `onReopenClick`: пояснение и кнопка «Возобновить», заблокированная на время запроса.
- На `409 dialog_not_closed` — `syncService.syncDialogsOnce()` и очистка ошибки: диалог уже открыт, снапшот придёт из БД.
- На прочие ошибки — `commandError`.

### 3. Операторский диалог

- `OperatorDialogComponent.onReopenClick()`.
- В `DefaultOperatorDialogComponent` — запрос через `deps.operatorApi`; `isWorking=true` на время; при успехе `upsertFromServer`; при `409` — `getDialog` и upsert; иначе `error`.
- `OperatorDialogScreen` в ветке закрытого диалога показывает пояснение и кнопку «Возобновить» (недоступна при `isWorking`).

### 4. Событие

- В `DialogScreen.SystemMessage` добавляется ветка `DIALOG_REOPENED` до общего `SystemPill`: `SystemEventCard` с иконкой `Autorenew`, заголовком «Диалог возобновлён» и текстом события.

### 5. Тексты

- `dialog_reopen_explanation`: «Если у вас вопрос по заказу — возобновите этот диалог, история сохранится. Для нового заказа создайте новый диалог.»
- `dialog_reopen_action`: «Возобновить».
- `order_event_reopened_title`: «Диалог возобновлён».

## Risks / Trade-offs

- **`409`** → не ошибка для пользователя: перечитываем снапшот.
- **Клиентский `syncDialogsOnce` при 409** → один дополнительный запрос; приемлемо.
- **Операторская история** → после reopen диалог уходит из вкладки «История» (статус меняется); это ожидаемо.
- **Тестовый режим** → нужно поддержать reopen в `TestChatsStore`, иначе кнопка не работает в мок-режиме.

## Migration Plan

1. API/интеракторы и тестовый store.
2. Клиентский UI/состояние.
3. Операторский UI/состояние.
4. Событие и строки.
5. Сборки, тесты, ручная проверка reopen и `409`.

## Open Questions

Нет.
