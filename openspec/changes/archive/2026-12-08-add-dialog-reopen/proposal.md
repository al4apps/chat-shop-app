# Proposal

## Why

Бэкенд с 2026-12-01 поддерживает возобновление закрытого диалога через `POST /dialogs/{id}/reopen`: клиент и оператор могут продолжить переписку по заказу, не создавая новый диалог. Клиент и операторское приложение показывают закрытый диалог только для чтения и не обрабатывают событие `DIALOG_REOPENED`.

## What Changes

- В клиенте и у оператора появляется кнопка «Возобновить» в закрытом диалоге с пояснением: вопрос по заказу — возобновить диалог, новый заказ — создать новый диалог.
- API-клиенты и интеракторы получают `POST /dialogs/{id}/reopen`; ответ-снапшот сохраняется в БД, после чего ввод разблокируется.
- Обрабатывается `409 dialog_not_closed`: диалог уже открыт — приложение перечитывает снапшот и снимает блокировку ввода.
- Лента показывает `DIALOG_REOPENED` отдельной карточкой, а не общей системной плашкой.
- Спеки `messaging` и `operator-app` обновляются: закрытый диалог доступен только для чтения, но участник может его возобновить.

## Capabilities

### New Capabilities

Нет.

### Modified Capabilities

- `messaging`: закрытый диалог можно возобновить; событие `DIALOG_REOPENED` отображается карточкой.
- `operator-app`: закрытый диалог в истории можно возобновить; после возобновления ввод и команды снова доступны.

## Impact

- `features/chats/data/ChatsApi.kt`, `DefaultChatsApi`, `TestChatsApi`/`TestChatsStore` — reopen.
- `features/chats/domain/ChatsInteractor.kt`, `DefaultChatsInteractor` — reopen + upsert.
- `features/chats/dialog/**` — `DialogComponent.onReopenClick`, vm/ui state, закрытый футер, событие `DIALOG_REOPENED`.
- `features/operator/data/OperatorApi.kt`, `DefaultOperatorApi` — reopen.
- `features/operator/dialog/**` — кнопка возобновления и обработка `409`.
- `composeResources/values/strings.xml` — тексты reopen.
- `openspec/specs/messaging`, `openspec/specs/operator-app` — дельты.
