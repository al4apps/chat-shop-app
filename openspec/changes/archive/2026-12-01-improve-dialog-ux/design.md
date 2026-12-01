# Design

## Context

См. `proposal.md` — Why. Что важно из кода:

- `OperatorOrderAction` — команды заказа; `DefaultOperatorDialogComponent.onOrderAction` для `PAID/PROCESSING/COMPLETE/CANCEL` сразу вызывает `sendCommand`, подтверждение есть только у `RELEASE/CLOSE`.
- `OperatorDialogOverlay.Confirm(kind)` и `operator_confirm_*` уже используются для закрытия и освобождения — механизм переиспользуем.
- Облачко заказа (`OperatorOrderCard`) всегда рендерится в `OperatorDialogScreen`, панель действий над композером — единственная текстовая кнопка «Действия» в `OperatorComposer`.
- `order_amount` = `%1$s ₽` — единственное место с символом рубля.
- `AdminUserScreen` показывает роль, блокировку и даты; `AdminApi.createOperator(phone)` уже есть.
- `formatAdminDate()` режет ISO на `dd.MM HH:mm` для дат со временем — поэтому у даты регистрации нет года.
- `MessageItemUiState` хранит только `time` (часы:минуты), даты в модели нет; `DialogAssembler` знает `createdAt` каждого сообщения.
- Лента — `LazyColumn(reverseLayout = true)`.

## Goals / Non-Goals

**Goals:**

- Защитить состояние заказа подтверждением.
- Освободить место в диалоге, сохранив быстрый доступ к заказу.
- Убрать чужую валюту и неоднозначные даты.
- Дать админу менять роль из карточки.

**Non-Goals:**

- Доставка медиа (presigned URL) — бэкенд, отдельная задача.
- Изменение состава команд заказа и прав.

## Decisions

### 1. Подтверждения команд заказа

`OperatorConfirmKind` расширяется значениями `ORDER_PAID`, `ORDER_PROCESSING`, `ORDER_COMPLETE`, `ORDER_CANCEL`. `onOrderAction` для этих действий больше не отправляет команду, а открывает `Overlay.Confirm(kind)`; `onConfirmAction` маппит вид в тип команды и вызывает `sendCommand`.

```
Оплачен      -> Confirm(ORDER_PAID)        -> ORDER_PAID
В работу     -> Confirm(ORDER_PROCESSING)  -> ORDER_PROCESSING
Завершить    -> Confirm(ORDER_COMPLETE)    -> ORDER_COMPLETED
Отменить     -> Confirm(ORDER_CANCEL)      -> ORDER_CANCELLED  (destructive)
```

Создание и редактирование остаются в редакторе — там уже есть кнопка подтверждения.

### 2. Скрываемое облачко заказа

```
Локальное состояние: isOrderVisible = true
UI: [Действия] [Заказ]
      |            |
      |            +-- AppToggleTextButton(active = !isOrderVisible)
      +-- меню действий (как сейчас)

hasOrder && !isClosed  -> показывать кнопку и облачко по состоянию
```

- Новая кнопка дизайн-системы `AppToggleTextButton(text, active, onClick)`:
  активное состояние — текст акцента + подложка `accentSoft`, неактивное — вторичный текст без подложки; высота 44.
- «Активное» = блок скрыт (кнопка призывает показать), «неактивное» = блок показан.
- Если заказ отсутствует, кнопка не рисуется; облачко остаётся скрытым.
- Состояние хранится в `Local` компонента (не в `StateStore`: UI-предпочтение на сессию диалога) и отдаётся в `OperatorDialogState.isOrderVisible`.

### 3. Валюта

Меняется только ресурс `order_amount`: `%1$s С.`. Остальные места уже используют его; суммы без валюты (карточка заказа оператора, чипы списка) не меняются — там обозначения валюты не было.

### 4. Админка: назначение и дата

- `AdminUserUiState` получает `isPromoteConfirmVisible`; в компоненте — `onPromoteClick/onPromoteConfirm/onPromoteDismiss`.
- Кнопка «Назначить оператором» показывается для пользователя с ролью `CLIENT`; после подтверждения — `POST /admin/operators` с телефоном, затем перезагрузка карточки.
- Для даты регистрации добавляется `formatAdminDateFull()` → `dd.MM.yyyy`; `lastSeenAt` продолжает использовать короткий формат.

### 5. Разделители по датам

```
MessageItemUiState + dayLabel: UiText   // "Сегодня" | "Вчера" | "21.11.2026"
DialogAssembler: createdAt -> LocalDate(локальная TZ)
  today/вчера -> ресурсы, иначе dd.MM.yyyy
UI: при смене dayLabel между соседними элементами вставляется заголовок
    (обычный item, не stickyHeader)
```

«Сегодня/Вчера» вычисляются на момент сборки `uiState`; при смене суток лента пересобирается на следующем обновлении.

## Risks / Trade-offs

- **Лишние подтверждения замедляют работу** → подтверждения только для статусов, меняющих заказ у клиента; открытие редактора не меняется.
- **Кнопка «Заказ» конкурирует с «Действия»** → две текстовые кнопки с разными цветовыми состояниями; при отсутствии заказа остаётся одна.
- **Заголовки дат в reverse-layout** → сравнение с предыдущим элементом по `dayLabel`, ключи `date-<label>`; без sticky.
- **`createOperator` на уже оператора** → кнопка скрыта для не-CLIENT ролей; серверная ошибка показывается в карточке.

## Migration Plan

1. Кнопка-переключатель и ресурсы.
2. Подтверждения и видимость облачка.
3. Админка.
4. Разделители дат.
5. Сборка и ручная проверка.

Данные и контракт не меняются. Откат — revert.

## Open Questions

Нет.
