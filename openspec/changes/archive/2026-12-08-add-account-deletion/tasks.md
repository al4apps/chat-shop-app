# Tasks

## 1. API и интерактор

- [x] 1.1 Добавить `AccountApi`, DTO `DeleteAccountRequest` и `DefaultAccountApi` (`POST /me/deletion/request-code`, `DELETE /me`).
- [x] 1.2 Добавить `TestAccountApi` для тестового режима и подключить выбор реализации в `AppGraph`.
- [x] 1.3 Реализовать `AccountInteractor`: запрос кода, удаление, обработка `already_deleted`, очистка данных/токенов/сессии; проверить тестом, что успех и `already_deleted` вызывают очистку, ошибка — нет.

## 2. Навигация и профиль

- [x] 2.1 Добавить `Config.DeleteAccount`/`Child.DeleteAccount` в Home и передать `onDeleteAccount` из профиля (pushNew); back возвращает в профиль.
- [x] 2.2 Проверить, что кнопка «Удалить аккаунт» появляется только при `canDeleteAccount=true` и переданном обработчике.

## 3. Экран удаления

- [x] 3.1 Добавить `DeleteAccountComponent`/`DefaultDeleteAccountComponent`, `DeleteAccountVmState`/`UiState`/`Assembler`: телефон из сессии, автоматический запрос кода при открытии, таймер повторной отправки 60 с.
- [x] 3.2 Добавить `DeleteAccountScreen`: пояснение про 30 дней, номер, поле кода, повторная отправка, кнопка «Удалить аккаунт», ошибки.
- [x] 3.3 Обработать исходы: успех/`already_deleted` → очистка и Auth; неверный код → ошибка и очистка поля; прочие ошибки — текст сервера.
- [x] 3.4 Добавить строки в `composeResources/values/strings.xml` и подключить экран в `HomeContent`.

## 4. Проверка

- [x] 4.1 `./gradlew :shared:testAndroidHostTest :androidApp:assembleDebug :operatorApp:assembleDebug :shared:compileKotlinIosSimulatorArm64` — зелёное.
- [x] 4.2 Ручная проверка на стенде: открыть удаление, получить код из лога, ввести неверный → ошибка, верный → удаление, локальная БД пуста, возврат на Auth; вход тем же номером восстанавливает аккаунт.
- [x] 4.3 `openspec validate --specs --changes` — без ошибок.

## Workflow follow-up

- Ревью, архив и отдельный коммит.
- Следующий change цепочки — `add-dialog-reopen`.
