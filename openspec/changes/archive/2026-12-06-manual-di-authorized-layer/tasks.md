# Tasks

## 1. Платформа и app-граф

- [x] 1.1 Добавить `PlatformDeps` с полями `vault`, `prefs`, `httpEngine`, `databaseFactory`, `fileStore`, `imagePicker`, `audioRecorder`, `audioPlayer`, `appConfig`; собирать его в `ChatShopApp.onCreate` и `OperatorApplication.onCreate`; проверить, что `PlatformDeps` доступен из Activity и оба приложения компилируются.
- [x] 1.2 Добавить `AppGraph(platformDeps)` с ленивыми полями: конфиг, `Json`, оба `HttpClient`, `TokenStorage`, `SessionManager`, `AppPreferences`, `ChatShopDatabase`, API, репозитории, интеракторы, `appForeground`; проверить сборку и отсутствие создания объектов до первого обращения (логи или отладка).
- [x] 1.3 Переписать `DefaultRootComponent` (клиент) на `(componentContext, platformDeps, appConfig)` с созданием `AppGraph`; убрать `get()` и вызов `initKoin` из `ChatShopApp`/`MainActivity`; проверить запуск, онбординг, вход и открытие списка.
- [x] 1.4 Переписать `DefaultOperatorRootComponent`, `OperatorApplication`, `OperatorMainActivity` и iOS `MainViewController` на `PlatformDeps`; проверить сборку обеих Android-сборок и `:shared:compileKotlinIosSimulatorArm64`.
- [x] 1.5 Убедиться, что после удаления `initKoin` фоновые сервисы не создаются дважды; проверить, что при старте нет двух подписок на outbox/поллинг (логи, отсутствие дублей сообщений).

## 2. Клиент: авторизованная среда

- [x] 2.1 Добавить `ClientHomeGraph(appGraph)` с `CoroutineScope`, `SyncService`, `OutboxService`, `FileDownloadService` и `close()`; создавать в `DefaultHomeComponent.init`, закрывать в `doOnDestroy`; проверить, что после logout циклы поллинга и отправки останавливаются.
- [x] 2.2 Перевести `SyncService` на `StateFlow<Boolean>` из `AppGraph.appForeground` вместо `onAppForeground/onAppBackground`; обновлять флаг в `DefaultRootComponent` на resume/stop; проверить, что поллинг продолжается при открытом диалоге и останавливается в фоне.
- [x] 2.3 Передать `AppGraph` в `DefaultHomeComponent` и раздать детям узкие зависимости; Bootstrap брать `syncService` из `HomeGraph`; проверить сценарии Bootstrap → список/первый заказ и открытие диалога.
- [x] 2.4 Проверить вручную: logout останавливает сервисы, `PENDING`-сообщения остаются в БД и уходят после повторного входа; экран внутри Home (диалог, профиль) не уничтожает Home.

## 3. Оператор: Home как авторизованная среда

- [x] 3.1 Перенести `Dialog`, `ClientInfo` и `Admin` в стек `DefaultOperatorHomeComponent`; расширить `Config`, включить `handleBackButton = true`, добавить `pushNew`/`pop` и защиту от дубля верхнего диалога; проверить навигацию: очередь/мои → диалог → карточка клиента → назад, профиль → админка → назад.
- [x] 3.2 Показывать нижнюю навигацию только на табах: добавить признак в `uiState` или проверку активной конфигурации в `OperatorHomeScreen`; проверить, что на диалоге, карточке клиента и в админке навигация скрыта.
- [x] 3.3 Добавить `OperatorHomeGraph(appGraph)` с `OperatorDialogsStores`, `OperatorSyncService`, общими `SyncService`/`OutboxService`/`FileDownloadService`, scope и `close()`; убрать сессионные зависимости из `DefaultOperatorRootComponent`; перенести `syncListsOnce()` в старт Home; проверить, что logout останавливает все циклы, а диалог поверх Home продолжает поллинг.
- [x] 3.4 Ввести `OperatorDialogDeps` для `DefaultOperatorDialogComponent` (интеракторы, API, репозиторий, sync-сервисы, медиа) и оставить в конструкторе только `dialogId`, deps и колбэки; проверить отправку сообщений, заказы и голосовые в диалоге.
- [x] 3.5 Раздать остальным детям Home узкие зависимости через фабричные методы `OperatorHomeGraph`; проверить, что конструкторы не превышают 8 зависимостей и экраны собираются без контейнера.
- [x] 3.6 Перенести `TestDataInitializer` в `AppGraph`, `TestAutoReplyService` — в `HomeGraph`; проверить тестовый режим (флаг `TEST_MODE = true`): БД очищается на старте, автоответы работают в диалоге.

## 4. Удаление Koin и документация

- [x] 4.1 Удалить `InitKoin.kt`, `AppModules.kt`, `PlatformModule.kt` и `actual`-файлы; перенести `AppConfig`/`DevConfig` без Koin-импортов; проверить, что `grep -rn koin shared androidApp operatorApp --include=*.kt` не находит совпадений.
- [x] 4.2 Убрать `koin-core`/`koin-android` из `libs.versions.toml` и build-файлов `shared`, `androidApp`, `operatorApp`; проверить `./gradlew :androidApp:assembleDebug :operatorApp:assembleDebug`.
- [x] 4.3 Обновить `docs/PLAN.md` (DI: `PlatformDeps` → `AppGraph` → `HomeGraph`, Koin удалён) и `docs/PROJECT.md` (структура `di/`, авторизованная среда); проверить, что описание совпадает с фактическими классами.

## 5. Интеграционная проверка

- [x] 5.1 Прогнать `./gradlew :shared:testAndroidHostTest :androidApp:assembleDebug :operatorApp:assembleDebug :shared:compileKotlinIosSimulatorArm64` — всё зелёное.
- [x] 5.2 Прогнать `openspec validate --specs --changes` — без ошибок.
- [x] 5.3 Ручная матрица на эмуляторе: клиент — вход/выход, Bootstrap, диалог, фон/передний план; оператор — табы, диалог, карточка клиента, админка, logout, обязательное обновление; проверить, что после logout поллинг и отправка остановлены.
- [x] 5.4 Проверить spec-сценарии: Home как авторизованная среда, навигация оператора, сервисы авторизованной среды — каждый сценарий имеет наблюдаемое подтверждение.

## Workflow follow-up

- Запросить ревью изменений до архивации.
- Архивировать change после прохождения ревью и ручной матрицы.
