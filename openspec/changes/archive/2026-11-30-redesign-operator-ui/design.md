# Design

## Context

См. `proposal.md` — Why. Ниже только то, что формирует решение.

Текущий код:

- `DefaultOperatorHomeComponent` — один компонент на очередь, «Мои» и историю. Списки живут не в нём: `OperatorDialogsStores` создаются один раз в DI и хранят `OperatorListState` (items, offset, hasMore, serverTime). Значит пересоздание компонента вкладки не теряет данные.
- `DefaultOperatorAdminComponent` — один компонент и один экранный файл на три раздела и диалоги.
- `DefaultOperatorDialogComponent` держит ленту через вложенный `DefaultDialogComponent` (клиентский) и пять независимых флагов видимости.
- `OperatorDialogScreen` — 329 строк: шапка, полоса ожидания, карточка заказа, строка из восьми текстовых кнопок, лента, композер и три диалога.
- Дизайн-система: `AppTopBar`, `AppButton`, `AppTextField`, `AppIconButton`, `AppBadge`, `MessageInputBar`, `SystemEventCard`. Нет нижней навигации, табов, шитов, чипов, FAB, свитча, аватара. `StatusBadgeTone` — только `ACCENT/NEUTRAL/ERROR`.
- `HorizontalPager` уже используется в онбординге (Compose Multiplatform 1.11.1), `ModalBottomSheet` из material3 1.11.0-alpha07 в проекте ещё не подключён.
- Decompose 3.5.0: доступны `childStack`, `StateStore`, `stateKeeper`.

Ограничения данных (проверено по контракту и DTO):

- `DialogDto` не содержит текста последнего сообщения → превью в карточке не рисуем.
- `DialogListQuery` не содержит `sort` → сортировки в фильтрах нет.
- У диалога нет статуса «отменён» — только `NEW/ASSIGNED/ACTIVE/CLOSED/UNKNOWN`.
- Нет эндпоинта статистики смены.

## Goals / Non-Goals

**Goals:**

- Каждый экран — отдельный компонент со своим `vmState`, `uiState` и `Assembler`.
- Навигация читается по дереву компонентов: таб → экран → шит.
- Переиспользуемые элементы уходят в дизайн-систему, а не остаются в фиче.
- Визуал соответствует согласованному макету, кроме мест, где нет данных.

**Non-Goals:**

- Не менять клиентское приложение и общий `MessageInputBar`.
- Не менять сетевой контракт и не добавлять поля на бэкенде.
- Не вводить realtime, push, передачу диалогов и серверный read-state.
- Не тащить DI-контейнер или новые библиотеки: только существующие Compose Multiplatform, material3 и Decompose.

## Decisions

### 1. Home — shell с тремя дочерними компонентами

```
OperatorHomeComponent (shell)
  stack: childStack<Queue | Mine | Profile>
  ui: нижняя навигация + Children(stack)

  Queue   = OperatorQueueComponent    store: queue
  Mine    = OperatorMineComponent     stores: mine, history
  Profile = OperatorProfileComponent  session: SessionManager.user
```

Почему не оставлять один компонент: у трёх экранов разные данные, действия и диалоги; один `vmState` смешивает поиск, фильтры, смену и профиль. Почему не `childPages`: нужен один активный таб, а не свайп по всем трём.

Переключение таба — `navigation.replaceAll(Config.Queue)`, поэтому бэкстек не растёт. Состояние таба хранится в `OperatorHomeVmState` через `StateStore` + `stateKeeper` и восстанавливается после пересоздания компонента.

Альтернатива — оставить один компонент и разложить только UI-файлы: дешевле, но не решает «бог-компонент» и оставляет `endShift`/`logout` в общем состоянии.

### 2. «Мои» — пейджер из двух страниц, данные грузятся по требованию

```
HorizontalPager(2) + rememberPagerState
  page 0 «В работе» : LazyColumn + rememberLazyListState   <- stores.mine
  page 1 «История»  : LazyColumn + rememberLazyListState   <- stores.history
```

Обе страницы остаются в композиции (`beyondViewportPageCount = 1`), поэтому прокрутка каждой сохраняется при свайпе и возврате. Данные грузятся лениво: `mine` — на init, `history` — при первом `settledPage == 1` (флаг `historyLoaded` в `vmState`), дальше только `refresh` при входе на страницу. Иначе получим лишний запрос при каждом открытии «Моих».

Альтернатива — два вложенных компонента в `childStack`: даёт изоляцию, но теряет прокрутку и требует перезагрузки при каждом свайпе. Для двух списков одного типа это лишнее.

### 3. Админка — shell со стеком, табы внутри одного экрана

```
OperatorAdminComponent (shell)
  stack: childStack<Tabs(tab) | User(id)>

OperatorAdminTabsComponent? — нет: табы живут vmState'ом в Tabs-экране
  ui/AdminOperatorsTab.kt | AdminUsersTab.kt | AdminServiceTab.kt
```

Табы — не самостоятельные экраны: у них нет своей навигации, они делят один `AdminApi` и один экран. Отдельным компонентом становится только карточка пользователя, потому что это push с возвратом и своим состоянием блокировки.

`Tab` хранится в `OperatorAdminVmState`, поэтому возврат из карточки открывает тот же раздел с сохранённым поиском. Поиск по пользователям живёт в `vmState` и переживает пересоздание через `StateStore`.

### 4. Диалог — один компонент и `sealed` оверлей

```
OperatorDialogState
  header: DialogHeaderUi
  wait: WaitUi?
  order: OrderCardUi?
  overlay: Overlay?  = OrderActions | Menu | Confirm(ConfirmKind) | OrderEditor | BlockReason
  error: UiText?
```

Пять флагов (`isBlockDialogVisible`, `isOrderDialogVisible`, `isEditOffer`, `confirmation`, ...) заменяются одним полем — два листа физически не могут быть открыты одновременно. `ConfirmKind` перечисляет release/close/block/shift-end/demote/unblock/cleanup, поэтому подтверждения переиспользуют один виджет.

Лента остаётся вложенным `DefaultDialogComponent` — не дублируем отправку, медиа и outbox.

### 5. Композер — новый виджет для оператора, `MessageInputBar` не трогаем

`MessageInputBar` используется клиентским диалогом и первым заказом; его переделка изменила бы клиент без согласования. Поэтому:

- `AppMessageComposer` в дизайн-системе: поле на всю ширину, слот слева внутри поля, круглая кнопка справа (голос/отправка), опциональная строка FAB над полем.
- Операторская обвязка (`onActionsClick`, показ FAB только при пустом поле) — в `OperatorComposer`, который вызывает колбэки `feed`.

Нижний отступ ленты задаётся состоянием: `bottomPadding = if (composer.actionsVisible) 64.dp else 0.dp` — FAB не перекрывает последнее сообщение.

### 6. FAB действий и меню

FAB «…» (48, акцент, мягкая тень) живёт в отдельной строке над полем ввода, поэтому не перекрывает его по Z. Нажатие открывает `Overlay.Menu` — единый лист: действия заказа, освободить, закрыть, блокировать/разблокировать. `⋮` из шапки удаляется, чтобы не было двух входов.

Пока поле непустое, FAB скрыт. Это осознанный компромисс: во время набора оператор занят текстом, а действия доступны после отправки или очистки поля.

### 7. Где что лежит

```
features/operator/home/     shell: OperatorHomeComponent, Default, model/OperatorHomeVmState, ui/
features/operator/queue/    OperatorQueueComponent, Default, QueueAssembler, model/, ui/
features/operator/mine/     OperatorMineComponent, Default, MineAssembler, model/, ui/
features/operator/profile/  OperatorProfileComponent, Default, ProfileAssembler, model/, ui/
features/operator/dialog/   прежний пакет + ui/components/, ui/sheets/
features/operator/admin/    shell + admin/user/ (экран карточки)
features/operator/ui/       OperatorDialogCard, OperatorStatusChip, OperatorAvatar, OperatorEmptyState
core/design/widgets/        AppBottomNav, AppTopTabs, AppSearchField, AppChip, AppSwitchRow,
                            AppSheet, AppFab, AppConfirmDialog, AppAvatar, AppMessageComposer
```

`OperatorDialogCard` — один виджет на очередь и «Мои»: слот действия (`Взять` / «Открыть» + непрочитанные) передаётся снаружи.

### 8. Права и действия

`canAdmin` переезжает из home в профиль: `Permission.ADMIN_*` проверяется там же, где рисуется пункт. `endShift` и `logout` остаются в компоненте профиля и вызывают колбэки root-компонента — root по-прежнему владеет `releaseAll` при выходе.

### 9. Тоны и цвета

`StatusBadgeTone` расширяется до `WARNING/SUCCESS/INFO`; `AppColors` получает `warning/warningSoft/success/successSoft/info/infoSoft/dangerSoft`. Маппинг: ожидание и «Ожидает оплаты» → warning, «Оплачен»/«Отвечен»/«Закрыт» → success, роль и служебные отметки → info, блокировка и «Отменить» → error.

## Risks / Trade-offs

- **Пейджер держит две страницы в композиции** → ленивая загрузка истории по `settledPage` и флаг в `vmState`, чтобы не было двух запросов на вход.
- **`childStack` пересоздаёт компонент вкладки** → данные лежат в общих сторах, пользовательские настройки — в `StateStore` + `stateKeeper`; на пересоздание не завязано ни одного сетевого эффекта, кроме `refresh` при входе.
- **`ModalBottomSheet` в материале alpha** → обёртка `AppSheet` в одном месте; если API поедет, правится один файл. При проблемах на Android — замена на `Dialog` с нижней анимацией без изменения вызывающего кода.
- **Большой diff** → задачи идут слоями: сначала дизайн-система, потом экраны; каждый слой собирается и проверяется отдельно.
- **Макет расходится со спекой в «Моих»** → сценарии `Фильтр по статусу` и `Поиск в «Моих»` остаются в спеке с прошлого изменения, но контролов в «Моих» это изменение не добавляет (как и макет). Расхождение осознанное: если поиск нужен, он добавляется отдельным изменением вместе с местом в макете.
- **Превью сообщения из макета не реализуется** → карточка показывает метаданные; если бэкенд добавит `lastMessageText`, карточка расширяется одним полем без переделки списка.

## Migration Plan

1. Дизайн-система: тоны/цвета, затем виджеты. Клиентское приложение продолжает работать на старых виджетах.
2. Home: shell + Queue, затем Mine, затем Profile. До готовности всех трёх табов Home показывает заглушки.
3. Диалог: композер и оверлеи.
4. Админка: табы, затем карточка пользователя.
5. Удаление мёртвого кода: `OperatorTab.HISTORY`, старые действия из `OperatorHomeComponent`, неиспользуемые строки.

Миграций данных нет. Откат — revert коммита: изменение не трогает БД, контракт и клиент.

## Open Questions

Нет. Всё, что могло изменить спеки или план задач, решено выше.
