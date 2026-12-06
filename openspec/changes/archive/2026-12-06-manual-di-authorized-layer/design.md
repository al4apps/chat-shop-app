# Design

## Context

См. `proposal.md` — Why. Что важно из кода:

- `ChatShopApp`/`OperatorApplication` вызывают `initKoin`, а `MainActivity`/`OperatorMainActivity` достают 10–17 зависимостей через `get()` и передают их в `DefaultRootComponent`/`DefaultOperatorRootComponent`.
- `DefaultRootComponent` создаёт `DefaultHomeComponent`, `DefaultHomeComponent` создаёт экраны; зависимости идут цепочкой конструкторов.
- `AppModules.kt` содержит общий Koin-граф; `createdAtStart` запускает `OutboxService`, `FileDownloadService`, `OperatorSyncService`, `TestDataInitializer` до первого экрана.
- `SyncService`/`OperatorSyncService` держат собственный `isForeground`, которым управляет Root через `doOnResume/doOnStop`.
- Операторский Root: `Loading`, `Auth`, `Denied`, `Home`, `Admin`, `Update`, `Dialog`, `ClientInfo` — всё в одном стеке.
- Операторский Home: `childStack` из `Queue/Mine/Profile`, `handleBackButton = false`, нижняя навигация рисуется всегда.
- `OperatorDialogsStores` — синглтон Koin; `OperatorSessionCleaner` чистит БД, но не сторы.

Ограничения: Decompose 3.5 (`childStack`, `StateStore`, `retainedComponent`), общий код в `commonMain`, платформенные объекты создаются на краю приложения, компоненты принимают зависимости конструктором.

## Goals / Non-Goals

**Goals:**

- Activity/Application знают только платформу; прикладной граф собирается под Root.
- Home — авторизованная среда: сессионные сервисы создаются и умирают вместе с ним.
- Операторское дерево навигации соответствует правилу «всё авторизованное — под Home».
- Читаемые конструкторы: узкий набор зависимостей, контейнер — только когда без него тесно.
- Koin удалён; один способ собирать граф — ручные контейнеры.

**Non-Goals:**

- Исправление поллинга/пагинации очереди (фильтры, страницы, merge) — отдельный change.
- Push-уведомления и фоновые сценарии вне процесса.
- Изменение состава REST-запросов и БД-схемы.
- Разделение Home на «сессионный» и «навигационный» компоненты: Home и есть сессионный слой.

## Decisions

### 1. Три уровня контейнеров

```
PlatformDeps        создаёт Application (Android) / MainViewController (iOS)
  KSafe vault + prefs, HttpClientEngine, DatabaseFactory, FileStore,
  ImagePicker, AudioRecorder, AudioPlayer, AppConfig

AppGraph(platform)  создаёт Root, живёт с root-компонентом
  ApiConfig, Json, HttpClient, plain HttpClient, TokenStorage,
  SessionManager, AppPreferences, ChatShopDatabase,
  AuthApi/ChatsApi/SyncApi/OperatorApi/AdminApi/AppVersionApi,
  AuthInteractor, Dialogs/Messages/FilesRepository,
  ChatsInteractor, MessagesInteractor,
  appForeground: MutableStateFlow<Boolean>

HomeGraph(appGraph) создаёт Home, закрывается в doOnDestroy
  CoroutineScope(SupervisorJob + Dispatchers.Default)
  SyncService, OutboxService, FileDownloadService
  (оператор дополнительно) OperatorSyncService, OperatorDialogsStores
  close() -> scope.cancel()
```

Почему ручные контейнеры, а не Koin scopes: нужен один способ на всё приложение, тестируемость без DI-фреймворка и явный список того, что создаётся. Koin scopes дали бы меньше кода, но оставили бы глобальный локатор и рантайм-ошибки параметров.

Альтернатива «Koin остаётся только для платформы» отклонена: после переноса платформы в `PlatformDeps` Koin не создаёт ничего, кроме самого себя.

### 2. Кто и когда создаёт граф

- `PlatformDeps` собирается один раз в `Application.onCreate` (Android) и в `MainViewController` (iOS). Activity получает его из Application и передаёт в `retainedComponent`.
- `AppGraph` создаётся в инициализаторе свойства `DefaultRootComponent`: `private val graph = AppGraph(platformDeps, appConfig)`. `sessionManager` нужен до `childStack` для стартового маршрута, поэтому граф создаётся до стека.
- `HomeGraph` создаётся в `init` `DefaultHomeComponent`/`DefaultOperatorHomeComponent` и закрывается в `lifecycle.doOnDestroy`. `CoroutineFeature` Home отменяет только собственный scope, поэтому закрытие графа — явное.
- `AppGraph` не закрывается: его объекты живут в процессе, как и root.

### 3. Foreground — app-уровень, не lifecycle Home

Когда поверх Home пушится Dialog/Admin/ClientInfo, lifecycle Home уходит в STOPPED. Если бы сервисы слушали lifecycle Home, поллинг открытого диалога останавливался бы. Поэтому:

- `AppGraph.appForeground: MutableStateFlow<Boolean>`; Root обновляет его в `doOnResume/doOnStop`.
- `SyncService`/`OperatorSyncService` принимают `StateFlow<Boolean>` и комбинируют с `SessionState`; публичные `onAppForeground/onAppBackground` удаляются.
- `OutboxService`/`FileDownloadService` уже зависят только от `SessionState` — их логика не меняется, меняется только владелец scope.

### 4. Операторская навигация

```
Root:  Loading | Auth | Denied | Update | Home
Home:  Queue | Mine | Profile | Dialog(id) | ClientInfo(id) | Admin
```

- Табы переключаются `replaceAll` (как сейчас), детальные экраны — `pushNew` поверх таба.
- `handleBackButton = true`; back из детального экрана — `pop`.
- Повторное открытие уже верхнего диалога не пушит дубль (проверка активной конфигурации).
- Нижняя навигация видна только на табах: Home отдаёт признак в `uiState` (или UI проверяет тип активной конфигурации).
- Админка и карточка клиента открываются из Home; back возвращает в профиль/диалог соответственно.
- Root больше не принимает `onDialogSelected`, `onAdminClick`, `onClientInfoClick`, `dialogsStores`, `operatorApi`, `dialogsRepository`, `chatsInteractor`, `messagesInteractor`, `chatsApi`, медиа и sync-сервисы: они уходят в графы Home.
- `syncListsOnce()` переносится из `refreshProfileAndRoute` в старт Home; Root по-прежнему обновляет профиль и маршрутизирует.
- `Update` остаётся соседом Home и по-прежнему делает `replaceAll`: обязательное обновление останавливает сессионные сервисы. Вариант «пушить Update поверх Home» отклонён: для mandatory фоновые сервисы должны остановиться.

### 5. Правила контейнеров и конструкторов

- По умолчанию компонент получает только нужные ему зависимости (узкий набор), а не контейнер.
- Контейнер создаётся для фичи с несколькими дочерними компонентами: `AppGraph` (Root), `HomeGraph` (Home). У `Admin` контейнера нет: один общий `adminApi`, внутренний стек уже в компоненте.
- Если конструктор разрастается (порог — больше 8 зависимостей), зависимости группируются в контейнер фичи. Первый кандидат — `DefaultOperatorDialogComponent` (18 параметров): получает `OperatorDialogDeps` (интеракторы, API, репозиторий, sync-сервисы, медиа) и отдельно `dialogId` + колбэки.
- Контейнеры создают детей фабричными методами (`HomeGraph.queue(ctx, ...)`, `HomeGraph.dialog(ctx, ...)`), чтобы Home не разрастался блоками конструирования, а дети оставались с явными параметрами.

### 6. Удаление Koin

- Удаляются `di/InitKoin.kt`, `di/AppModules.kt`, `di/PlatformModule.kt` и оба `actual`.
- `AppConfig`/`DevConfig` остаются как конфигурация entrypoint (переносятся в `di/` без Koin-импортов).
- Квалификаторы `KSAFE_VAULT`/`KSAFE_PREFS`/`PLAIN_HTTP_CLIENT` заменяются полями `PlatformDeps`/`AppGraph`.
- `Koin` убирается из `libs.versions.toml`, `shared/build.gradle.kts` (`androidMain` и `commonMain`), `androidApp/build.gradle.kts`, `operatorApp/build.gradle.kts`.
- iOS: `MainViewController` собирает `PlatformDeps` напрямую (KSafe, Darwin, DatabaseFactory, FileStore, медиа) вместо `KoinPlatform.getKoin()`.

### 7. Тестовый режим

- `TestDataInitializer` и тестовые API остаются в `AppGraph` (выбор реализации по `AppConfig.testMode`).
- `TestAutoReplyService` переносится в `HomeGraph`: он работает только в диалоге авторизованной среды.

## Risks / Trade-offs

- **Два графа во время миграции** (Koin ещё стартует, но UI уже собирает вручную) → сначала убрать вызов `initKoin` из entrypoints, только потом создавать графы; Koin-файлы удалить последним шагом.
- **Пропуск остановки сервисов** при закрытии Home → `HomeGraph.close()` в `doOnDestroy` + тест-сценарий logout/Unauthorized.
- **Поллинг диалога при перекрытом Home** → foreground берётся из `AppGraph`, а не из lifecycle Home.
- **Update уничтожает Home** → сторы и фильтры теряются, после «Продолжить» сессия пересоздаётся; принято, зафиксировать в задаче проверки.
- **Порядок logout оператора** → `releaseAll()` и очистка БД выполняются до `replaceAll(Auth)`, пока Home ещё жив; иначе загрузка/отправка могут обратиться к очищенной БД.
- **Процесс умер и восстановился** → root и графы пересоздаются, Home восстанавливается из стека; `PENDING`-сообщения подхватит новый outbox.
- **Удаление Koin затронет сборку** → проверить все `koin-*` импорты и зависимости, включая `androidApp`/`operatorApp`.
- **iOS-специфика** → `KSafe`/engine/file store создаются в `MainViewController`; `ImagePicker.attach` остаётся там же.

## Migration Plan

1. **Платформа и app-граф.** Добавить `PlatformDeps` и `AppGraph`; переписать `ChatShopApp`/`OperatorApplication` и `MainActivity`/`OperatorMainActivity`; поправить iOS-entrypoint; убрать вызов `initKoin`. Проверка: оба APK собираются, приложение стартует, авторизация и списки работают.
2. **Сессионная среда.** Добавить `HomeGraph` (клиент и оператор), перенести sync/outbox/downloader/stores, ввести `appForeground` в `AppGraph`, перестроить дерево оператора, убрать session-сервисы из Root. Проверка: logout останавливает поллинг; диалог поверх Home продолжает поллинг; back из детальных экранов возвращает на таб.
3. **Удаление Koin и документация.** Удалить Koin-файлы и зависимости, обновить `docs/PLAN.md` и `docs/PROJECT.md`. Проверка: полная сборка, `:shared:testAndroidHostTest`, iOS-компиляция, поиск `koin` по репозиторию пуст.

Откат — revert коммита фазы. Данные и контракт API не меняются.

## Open Questions

Нет.
