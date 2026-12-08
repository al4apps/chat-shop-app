# Design

## Context

См. `proposal.md` — Why. Текущий код:

- `MeDto` содержит только `userId/phone/displayName/role`; `DefaultAuthInteractor.toSessionUser()` теряет остальные поля.
- `SessionUser` — четыре поля; `ProfileAssembler` использует `ProfileExtras`, который `DefaultHomeComponent` никогда не заполняет (`ProfileExtras()` по умолчанию).
- `ProfileScreen` уже умеет рисовать `ordersCount`, `documents` и строку удаления по `ProfileUiState`.
- Клиентский `DefaultRootComponent` на resume только выставляет `appForeground`; `/me` обновляет лишь экран профиля при открытии.
- После `fix-session-logout` `refreshProfile()` вызывает `AccountDataIsolator` и обновляет `SessionUser` — его можно переиспользовать.

## Goals / Non-Goals

**Goals:**

- Данные `/me` доходят до профиля: заказы, документы, признак удаления.
- Роль и профиль обновляются на старте и при возврате из фона.
- Убрать мёртвый `ProfileExtras`.

**Non-Goals:**

- Флоу удаления аккаунта (следующий change `add-account-deletion`).
- Отображение `deleteAccountUrl` в профиле.
- Обновление `/me` после любого `403` (отдельный аудит).

## Decisions

### 1. DTO и модель

`MeDto`:

```kotlin
data class LegalLinksDto(
    val privacyUrl: String,
    val termsUrl: String,
    val deleteAccountUrl: String,
)

data class MeDto(
    val userId: String,
    val phone: String,
    val displayName: String? = null,
    val role: String,
    val ordersCount: Long? = null,
    val canDeleteAccount: Boolean = false,
    val legal: LegalLinksDto? = null,
)
```

`SessionUser` получает `ordersCount: Long?`, `canDeleteAccount: Boolean`, `legal: LegalLinks?` (доменная модель в `core/session`). Все поля с дефолтами, чтобы не ломать существующие создания в тестах.

`DefaultAuthInteractor.toSessionUser()` маппит `legal` один в один.

### 2. ProfileAssembler без ProfileExtras

- `ProfileExtras` удаляется.
- `assemble(user, vmState, canDeleteAccount, overlay, isSaving, error)`:
  - `ordersCount = user?.ordersCount`;
  - `documents = user?.legal?.toDocuments()` (только `privacyUrl`/`termsUrl`, оба непустые);
  - `canDeleteAccount = canDeleteAccount`.
- `DefaultProfileComponent` больше не принимает `extras`; считает `canDeleteAccount = user?.canDeleteAccount == true && onDeleteAccount != null`. Пока `onDeleteAccount` не передан (это сделает `add-account-deletion`), строка удаления скрыта — неработающая кнопка в промежуточном коммите не появляется.
- `onDeleteClick` проверяет то же условие.

### 3. Обновление `/me`

- `DefaultRootComponent` в `doOnResume` при `sessionManager.isAuthorized` запускает `authInteractor.refreshProfile()` в своём scope.
- `refreshProfile()` уже обновляет `SessionUser`, поэтому UI профиля и шапки получают новые данные без открытия экрана.
- Ошибка refresh игнорируется на уровне Root (профиль остаётся с предыдущими данными); экран профиля при открытии всё равно делает собственный refresh.

### 4. Документы

- Секция «Документы» показывается только если пришёл `legal` хотя бы с одной ссылкой.
- Ссылки открываются существующим `urlOpener` во внешнем браузере.
- `deleteAccountUrl` сохраняется в модели, но в этом change не отображается — это URL для Google Play и следующего флоу.

## Risks / Trade-offs

- **Лишний `/me` на каждый resume** → один лёгкий запрос; при ошибке ничего не ломается, данные остаются прежними.
- **Кнопка удаления скрыта до следующего change** → осознанно: `canDeleteAccount` уже в модели, но экшен появится вместе с флоу.
- **`ordersCount` сейчас `null`** → секция «Заказы» не рисуется, как и требует контракт.
- **Операторское приложение** использует тот же `SessionUser`, но его профиль строится своим ассемблером и новых полей не показывает — поведение не меняется.

## Migration Plan

1. DTO/модель/маппинг + тесты.
2. ProfileAssembler/компонент/тесты.
3. Refresh в Root.
4. Сборки и ручная проверка: документы и заказы, обновление роли после смены в БД, скрытая кнопка удаления.

Откат — revert; контракт уже поддерживает поля.

## Open Questions

Нет.
