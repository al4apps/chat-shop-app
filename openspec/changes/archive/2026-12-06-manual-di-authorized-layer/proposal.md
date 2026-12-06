# Proposal

## Why

Сейчас Activity — композиционный корень всего приложения: `MainActivity`/`OperatorMainActivity` достают из Koin 10–17 зависимостей и передают их в корневой компонент, а тот протаскивает их через Home вниз. Из-за этого прикладные сервисы создаются до первого экрана, а Koin-граф остаётся глобальным и непрозрачным.

В операторском приложении та же проблема на уровне навигации: `Dialog`, `Admin` и `ClientInfo` — соседи Home в стеке Root. Авторизованная среда не имеет границы, поэтому сессионные сервисы (поллинг, outbox, загрузка файлов, операторские сторы) нельзя привязать к её времени жизни — они живут в app-scope и переживают logout.

Нужна ручная DI с явными слоями и Home как авторизованной средой в обоих приложениях: сервисы создаются и умирают вместе с Home, а Activity знает только платформу.

## What Changes

- **BREAKING (внутренний API)**: `DefaultRootComponent` и `DefaultOperatorRootComponent` перестают принимать прикладные зависимости; entrypoints передают только `PlatformDeps` и `AppConfig`.
- Вводится ручной DI из трёх уровней: `PlatformDeps` (Application/Activity) → `AppGraph` (создаётся под Root) → `HomeGraph`/`SessionGraph` (создаётся под Home и закрывается при его уничтожении).
- Контейнер создаётся только для фичи с несколькими дочерними компонентами; дочерние компоненты получают узкий набор зависимостей, а не контейнер. Если конструктор компонента разрастается — зависимости переносятся в контейнер фичи.
- Koin удаляется из проекта: `initKoin`, `AppModules`, `platformModule` и зависимость `koin-*` из Gradle; платформенные объекты собираются в `PlatformDeps` на краю приложения.
- Операторская навигация перестраивается: `Dialog`, `ClientInfo` и `Admin` открываются внутри `Home`; соседями Home остаются только `Loading`, `Auth`, `Denied` и `Update`. Нижняя навигация показывается только на табах.
- Сессионные сервисы (`SyncService`, `OutboxService`, `FileDownloadService`, `OperatorSyncService`, `OperatorDialogsStores`) создаются в `HomeGraph` и останавливаются при закрытии Home (logout, потеря сессии, обязательное обновление).
- Сигнал переднего плана переносится в `AppGraph`: Home, перекрытый дочерним экраном, остаётся «живым», поэтому поллинг открытого диалога не останавливается.
- Документация (`docs/PLAN.md`, `docs/PROJECT.md`) приводится в соответствие с новой схемой DI и навигации.

Вне области изменения: исправление поллинга и пагинации очереди (фильтры и загруженные страницы) — отдельная задача.

## Capabilities

### New Capabilities

Нет.

### Modified Capabilities

- `app-navigation`: Home объявляется авторизованной средой: все экраны после входа — его дети, а закрытие Home завершает сессионные сервисы.
- `operator-app`: меняется требование к навигации — диалог, карточка клиента и админка открываются внутри Home; нижняя навигация только на табах.
- `sync-and-files`: поллинг, outbox и загрузка файлов живут в авторизованной среде: стартуют с Home, останавливаются при его закрытии и продолжают работать, когда Home перекрыт детальным экраном.

## Impact

- `androidApp`, `operatorApp`, iOS `MainViewController` — новые entrypoints без Koin.
- `shared/.../di/**` — удаление Koin-модулей, появление `PlatformDeps`, `AppGraph`.
- `shared/.../root/**`, `shared/.../features/home/**`, `shared/.../features/operator/root/**`, `shared/.../features/operator/home/**` — новые конструкторы, `HomeGraph`.
- `shared/.../services/**` — сервисы получают scope авторизованной среды и app-foreground из графа.
- `gradle/libs.versions.toml`, `shared/build.gradle.kts` — удаление Koin.
- `openspec/specs/app-navigation`, `openspec/specs/operator-app`, `openspec/specs/sync-and-files` — дельта-спеки.
