# Design

## Context

См. `proposal.md` — Why. Текущий код:

- `DialogListQuery` содержит `blocked: Boolean?` и отправляет `blocked` в query-строке.
- `QueueVmState`/`QueueUiState` хранят `showBlocked`/`draftShowBlocked`; `DefaultOperatorQueueComponent.currentQuery()` кладёт `blocked = showBlocked.takeIf { it }`.
- `QueueFiltersSheet` рисует переключатель «Показывать заблокированных»; `strings.xml` содержит `operator_filter_blocked` и подсказку.
- Бэкенд (`API_CHANGELOG` 2026-12-01) удалил `blocked`, добавил `hideBlocked`; `blocked` → `400 invalid_filter`, `hideBlocked` допустим только для `scope=queue|assigned`.

## Goals / Non-Goals

**Goals:**

- Очередь снова фильтруется без `400`, семантика совпадает с бэкендом.
- Подпись переключателя соответствует действию.
- Никаких следов `blocked` в клиентском запросе.

**Non-Goals:**

- Фильтр заблокированных в «Моих»/истории.
- Изменение пагинации, поиска и поллинга.
- Серверные изменения.

## Decisions

### 1. `DialogListQuery`: `blocked` → `hideBlocked`

- Поле `blocked` удаляется, добавляется `hideBlocked: Boolean?`.
- В query-строку попадает только `hideBlocked=true`; `false` и `null` не отправляются (дефолт сервера — все видны).
- KDoc обновляется: параметр допустим только для `queue/assigned`.

### 2. Очередь: `showBlocked` → `hideBlocked`

- `QueueVmState`: `showBlocked`/`draftShowBlocked` → `hideBlocked`/`draftHideBlocked`.
- `QueueUiState` и `QueueAssembler` зеркалят переименование.
- `DefaultOperatorQueueComponent.currentQuery()`: `hideBlocked = local.hideBlocked.takeIf { it }`.
- `onFilterClick`: черновик заполняется текущим `hideBlocked`;
  `onFilterApply/onFilterReset` сбрасывают в новое поле.
- При пересоздании таба поиск/фильтр восстанавливаются из запроса стора, как сейчас, но через `hideBlocked`.

### 3. UI и строки

- Заголовок листа остаётся «Фильтры очереди».
- Переключатель: «Скрыть заблокированных».
- Подсказка: «Заблокированные клиенты исчезнут из списка» (вместо «останутся в списке»).
- Переменные листа (`showBlocked`, `onDraftChange`) переименовываются в `hideBlocked`/`onHideBlockedChange`, чтобы не было двойного отрицания.

### 4. Спека

Требование `operator-app` меняет имя: «Очередь: фильтры и пагинация» → «Очередь: поиск, фильтры и пагинация», потому что сценарий «Только заблокированные» больше не существует. В дельте используется `REMOVED` + `ADDED` с причиной и миграцией; сценарии поиска, пагинации, поллинга и окна 100 сохраняются в новом требовании. Добавляются сценарии «Скрыть заблокированных» и «По умолчанию видны все».

## Risks / Trade-offs

- **Пользовательская подпись меняется** → оператор увидит «Скрыть заблокированных» вместо «Показывать заблокированных». Это осознанно: старое поведение по умолчанию и так показывало заблокированных.
- **Пока клиент не обновлён, фильтр возвращает 400** → изменение выпускается сразу после бэкенда; до обновления фильтр лучше не трогать.
- **`hideBlocked` нельзя отправлять в `scope=mine`** → очередь всегда `queue`, «Мои» фильтр не отправляет.

## Migration Plan

1. Модель запроса и тесты.
2. Состояние/компонент/лист/строки.
3. Спека и сборки.
4. Проверка на стенде: фильтр включён — заблокированные скрыты; выключен — видны; поллинг не сбрасывает; в логах нет `blocked` и нет `400 invalid_filter`.

Откат — revert; данные не меняются.

## Open Questions

Нет.
