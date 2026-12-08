# Tasks

## 1. Координатор токенов

- [x] 1.1 Добавить `SessionTokenCoordinator` (`core/session`): `Mutex`, `generation`, `readInitial`/`read`/`save`/`clear`, колбэк `onTokensChanged`; проверить тестом, что `clear()` увеличивает поколение, вызывает колбэк и стирает пару.
- [x] 1.2 Реализовать `refresh(oldAccess, exchange)` и `logout(revoke)` по схеме design: сеть вне мьютекса, запоздавший refresh отбрасывается по поколению; проверить тестом, что после logout токены не восстанавливаются.
- [x] 1.3 Перевести `SessionManager` на `hasTokens: () -> Boolean`, убрать очистку хранилища из `onSessionExpired()`; обновить тесты (`OperatorSyncServiceTest`, `OutboxTestHarness`, `SessionUserTest`) — `:shared:testAndroidHostTest` зелёный.

## 2. Ktor и инвалидация кэша

- [x] 2.1 Перевести `HttpClientFactory` на координатор: `loadTokens` читает через него, refresh различает `Success`/`Rejected (401/403)`/`ServerError (5xx)`/`NetworkFailure`; 401/403 завершают сессию, 5xx и сеть — нет; проверить тестом на все исходы.
- [x] 2.2 В `AppGraph` связать координатор с клиентом: `onTokensChanged` вызывает `authProvider<BearerAuthProvider>()?.clearToken()`; проверить, что сохранение токенов при входе сбрасывает кэш.
- [x] 2.3 Проверить вручную: войти под A, выйти, войти под B — профиль сразу показывает B без перезапуска приложения.

## 3. Logout и истечение сессии

- [x] 3.1 Перевести `DefaultAuthInteractor.logout()` на `tokenCoordinator.logout`: локальная очистка до запроса, `POST /auth/logout` best effort с захваченным refresh; проверить тестом, что сетевой сбой не мешает локальному выходу.
- [x] 3.2 Проверить истечение сессии: `401`/`403` очищают токены, кэш и переводят в `Unauthorized`; `5xx` и сетевая ошибка оставляют сессию `Authorized` и токены; тест на оба класса.
- [x] 3.3 Проверить гонку refresh ↔ logout: refresh в полёте (задержан фейком) и logout не оставляют токенов в хранилище и не дают авторизоваться на следующем старте; тест с `CompletableDeferred`.

## 4. Изоляция аккаунтов клиента

- [x] 4.1 Добавить в `AppPreferences` `lastUserId()` и `setLastUserId(id)` (KSafe `prefs`); проверить тестом с фейковыми настройками.
- [x] 4.2 Добавить `LocalChatDataCleaner` с транзакционной очисткой `messages`/`files`/`dialogs`; проверить на in-memory драйвере или вручную после смены аккаунта.
- [x] 4.3 Добавить `AccountDataIsolator` и вызывать после успешного `/me` в `verify()` и `refreshProfile()`: при другом id — очистка до Home, при том же — сохранение данных; проверить тестом с фейками prefs/cleaner.
- [x] 4.4 Проверить вручную: повторный вход тем же номером сохраняет историю; вход другим номером очищает диалоги/сообщения и показывает только новые; оператор после logout по-прежнему очищает БД.

## 5. Проверка и документация

- [x] 5.1 `./gradlew :shared:testAndroidHostTest :androidApp:assembleDebug :operatorApp:assembleDebug :shared:compileKotlinIosSimulatorArm64` — всё зелёное.
- [x] 5.2 Ручная матрица: logout → вход другим номером; logout → вход тем же; истечение сессии по `401` и отдельно `5xx` (сессия остаётся живой); перезапуск приложения после logout.
- [x] 5.3 `openspec validate --specs --changes` — без ошибок.
- [x] 5.4 Зафиксировать в `docs/DEBT.md`: offline logout оставляет refresh до TTL, физический файловый кэш не удаляется.

## Workflow follow-up

- Запросить ревью и архивировать change после приёмки.
