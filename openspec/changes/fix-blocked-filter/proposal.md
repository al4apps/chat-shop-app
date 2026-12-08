# Proposal

## Why

Бэкенд с 2026-12-01 убрал параметр `blocked` из `GET /dialogs` и ввёл `hideBlocked`: по умолчанию заблокированные клиенты видны, а `hideBlocked=true` их скрывает. Клиент всё ещё отправляет `blocked=true` при включении переключателя «Показывать заблокированных», поэтому фильтр очереди сейчас возвращает `400 invalid_filter`.

Заодно расходится смысл переключателя: по умолчанию он выключен, но список содержит заблокированных — подпись «Показывать заблокированных» не соответствует поведению.

## What Changes

- `DialogListQuery`: параметр `blocked` заменяется на `hideBlocked`; запрос уходит с `hideBlocked=true`, когда фильтр включён.
- Состояние очереди и лист фильтров переименовываются: `showBlocked` → `hideBlocked`, подпись «Скрыть заблокированных», подсказка про скрытие.
- Поведение по умолчанию: фильтр выключен — видны все, включая заблокированных; включён — заблокированные скрыты. Это совпадает с бэкендом и снимает неоднозначность.
- Спека `operator-app` обновляется под новую семантику фильтра.
- Тесты запроса и состояния очереди обновляются; проверяется, что `blocked` больше не отправляется.

Вне области изменения: другие параметры фильтрации, пагинация, отображение карточек.

## Capabilities

### New Capabilities

Нет.

### Modified Capabilities

- `operator-app`: фильтр заблокированных переименован и работает через `hideBlocked`; по умолчанию заблокированные видны.

## Impact

- `features/operator/data/DialogListQuery.kt` — параметр и query-строка.
- `features/operator/queue/**` — `QueueVmState`, `QueueUiState`, `DefaultOperatorQueueComponent`, `QueueFiltersSheet`.
- `composeResources/values/strings.xml` — подпись и подсказка фильтра.
- `openspec/specs/operator-app/spec.md` — дельта-спека.
- Тесты `OperatorDialogsStoreTest`/`DefaultOperatorQueueComponent` при необходимости.
