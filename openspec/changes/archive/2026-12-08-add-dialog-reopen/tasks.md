# Tasks

## 1. API и интеракторы

- [x] 1.1 Добавить `reopenDialog` в `ChatsApi`/`DefaultChatsApi` и `OperatorApi`/`DefaultOperatorApi`.
- [x] 1.2 Реализовать `TestChatsStore.reopenDialog` и `TestChatsApi.reopenDialog` (закрытый диалог → активный, событие `DIALOG_REOPENED`).
- [x] 1.3 Добавить `ChatsInteractor.reopenDialog` с upsert ответа; проверить тестом или тестовым режимом.

## 2. Клиентский диалог

- [x] 2.1 Добавить `onReopenClick` в `DialogComponent` и `isReopening` в vm/ui state/assembler.
- [x] 2.2 Заменить статичный `ClosedFooter` на пояснение с кнопкой «Возобновить» (заблокирована во время запроса), добавить строки.
- [x] 2.3 Обработать `409 dialog_not_closed` через `syncDialogsOnce()`; прочие ошибки — в `commandError`.

## 3. Операторский диалог

- [x] 3.1 Добавить `onReopenClick` в операторский компонент и запрос через `deps.operatorApi`; при успехе upsert, при `409` — `getDialog` + upsert, иначе `error`.
- [x] 3.2 Показать пояснение и кнопку «Возобновить» в закрытом диалоге; проверить, что после возобновления ввод и команды доступны.

## 4. Событие и строки

- [x] 4.1 Добавить карточку `DIALOG_REOPENED` в `DialogScreen` (иконка, заголовок, текст).
- [x] 4.2 Добавить строки `dialog_reopen_explanation`, `dialog_reopen_action`, `order_event_reopened_title`.

## 5. Проверка

- [x] 5.1 `./gradlew :shared:testAndroidHostTest :androidApp:assembleDebug :operatorApp:assembleDebug :shared:compileKotlinIosSimulatorArm64` — зелёное.
- [x] 5.2 Ручная проверка: клиент и оператор возобновляют закрытый диалог, ввод разблокируется, событие видно; повторный reopen обрабатывается без ошибки.
- [x] 5.3 `openspec validate --specs --changes` — без ошибок.

## Workflow follow-up

- Ревью, архив и отдельный коммит.
- Следующий change цепочки — `audit-staff-as-client`.
