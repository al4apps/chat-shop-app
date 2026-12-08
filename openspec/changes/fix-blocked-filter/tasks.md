# Tasks

## 1. Модель запроса

- [x] 1.1 Заменить `blocked` на `hideBlocked` в `DialogListQuery` и `toQueryParameters`; в query-строку добавлять только `hideBlocked=true`; обновить KDoc.
- [x] 1.2 Обновить тесты запроса: `hideBlocked=true` присутствует, `blocked` отсутствует, `hideBlocked=false/null` не отправляется.

## 2. Состояние и UI очереди

- [x] 2.1 Переименовать `showBlocked`/`draftShowBlocked` в `hideBlocked`/`draftHideBlocked` в `QueueVmState`, `QueueUiState`, `QueueAssembler`.
- [x] 2.2 В `DefaultOperatorQueueComponent` строить `currentQuery()` с `hideBlocked`; черновик/применение/сброс фильтра и восстановление состояния при пересоздании таба — через новое поле.
- [x] 2.3 Переименовать параметры и подписи в `QueueFiltersSheet`: «Скрыть заблокированных», новая подсказка; обновить `operator_filter_blocked` и hint в `strings.xml`.
- [x] 2.4 Проверить, что в коде очереди не осталось `blocked`/`showBlocked` (grep по фиче).

## 3. Спека и проверка

- [x] 3.1 Обновить дельту `operator-app` (REMOVED старое требование + ADDED «Очередь: поиск, фильтры и пагинация») и прогнать `openspec validate --changes`.
- [x] 3.2 `./gradlew :shared:testAndroidHostTest :operatorApp:assembleDebug :androidApp:assembleDebug` — зелёное.
- [x] 3.3 Ручная проверка на стенде: фильтр выключен — заблокированные видны; включён — скрыты; поллинг и поиск сохраняют фильтр; в запросе нет `blocked`, нет `400 invalid_filter`.
- [x] 3.4 Зафиксировать в `docs/BACKLOG.md`/`DEBT.md`, если по ходу найдутся остатки старой семантики (например, в тестовых данных).

## Workflow follow-up

- Ревью, затем архив change и отдельный коммит `fix(operator): фильтр заблокированных через hideBlocked`.
- Следующий change цепочки — `wire-me-profile`.
