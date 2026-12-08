# Design

## Context

См. `proposal.md` — Why. Что важно из кода:

- `ProfileScreen` уже показывает «Удалить аккаунт» при `state.canDeleteAccount`, а `DefaultProfileComponent` имеет подтверждение и колбэк `onDeleteAccount`, который Home сейчас не передаёт.
- `canDeleteAccount` и `legal` уже приходят из `/me` в `SessionUser` (change `wire-me-profile`).
- `LocalChatDataCleaner` удаляет `messages/files/dialogs`; `SessionTokenCoordinator` владеет токенами; `SessionManager` меняет состояние сессии.
- Бэкенд: `POST /me/deletion/request-code` → `202`; `DELETE /me {code}` → `204`; неверный код → `401`; `409 already_deleted`; `403` (`action=account.delete`) для сотрудников.

## Goals / Non-Goals

**Goals:**

- Рабочий флоу удаления аккаунта из профиля с отдельным экраном кода.
- Локальные данные и токены очищаются после удаления.
- Понятные ошибки: неверный код, уже удалён, отказ по правам.

**Non-Goals:**

- Отображение `deleteAccountUrl` в профиле.
- Специальная обработка `401 account_deleted` на всех запросах (сессия и так завершится).
- Удаление физического файлового кэша.

## Decisions

### 1. API и интерактор

```kotlin
interface AccountApi {
    suspend fun requestDeletionCode(): AppResult<Unit>          // POST /me/deletion/request-code
    suspend fun deleteAccount(code: String): AppResult<Unit>    // DELETE /me {code}
}
```

- `DefaultAccountApi` — сетевой; `TestAccountApi` — всегда успех для тестового режима.
- `AccountInteractor` (`features/account/domain`):
  - `requestDeletionCode()` — проксирует API;
  - `deleteAccount(code)`:
    - `Success` → `finishDeletion()`;
    - `Failure` с `code == "already_deleted"` → `finishDeletion()`;
    - иначе — ошибка.
  - `finishDeletion()`: `cleaner.clearChatData()` → `tokens.clear()` → `sessionManager.onLoggedOut()`.
- `POST /auth/logout` не вызывается: сервер уже отозвал refresh/device токены при удалении.
- `tokens.clear()` сбрасывает и Ktor-кэш (координатор), поэтому старый access не используется.

### 2. Навигация

- В Home добавляется `Config.DeleteAccount` и `Child.DeleteAccount(component)`.
- `DefaultHomeComponent` передаёт профилю `onDeleteAccount = { navigation.pushNew(Config.DeleteAccount) }`.
- `DefaultDeleteAccountComponent` — дочерний компонент Home; back возвращает в профиль.
- После успеха Root видит `Unauthorized` и заменяет стек на `Auth`; Home и экран удаления уничтожаются.

### 3. Экран и состояние

`DeleteAccountVmState` (`@Serializable`): `codeDigits`, `isLoading`, `resendSecondsLeft`, `error`.
`DeleteAccountUiState`: телефон, код, `resendButton: ButtonUiState`, `isDeleteEnabled`, `error`.

- При открытии экрана код запрашивается автоматически; телефон берётся из `SessionManager.currentUser`.
- Таймер повторной отправки — 60 секунд, как в auth.
- Ввод только цифр, до 6; кнопка «Удалить аккаунт» активна при 6 цифрах и не в загрузке. Автоотправки нет: действие необратимое.
- `401` при удалении трактуется как **неверный код** (сессия к этому моменту уже прошла refresh; иначе Root увёл бы на Auth): показываем ошибку, очищаем код.
- `409 already_deleted` — успех: очистка и выход.
- Прочие ошибки — текст из `problem+json` (`detail`) или общий текст.

### 4. Тексты

- Заголовок: «Удаление аккаунта».
- Пояснение: аккаунт будет удалён, переписка и файлы удаляются; в течение 30 дней вход тем же номером восстановит аккаунт; после — данные удаляются окончательно.
- Подпись кода: «Отправили код на %s».
- Кнопки: «Отправить код ещё раз», «Удалить аккаунт».

### 5. Тестовый режим

`TestAccountApi`: `requestDeletionCode` и `deleteAccount` возвращают успех без сети. Тестовый режим очищает БД на старте, поэтому удаление не ломает сид.

## Risks / Trade-offs

- **`401` как неверный код** → если сессия действительно истекла в момент удаления, пользователь увидит «Неверный код», но Root всё равно уведёт на Auth по состоянию сессии.
- **Физические файлы** остаются на диске после очистки БД — уже зафиксировано в `DEBT.md`.
- **Мягкое удаление**: в течение 30 дней вход тем же номером восстановит аккаунт; локальная БД к тому моменту очищена, история подтянется с сервера.
- **`lastUserId`** не сбрасывается: при восстановлении тем же id локальные данные пустые, при другом аккаунте изолятор очистит их снова.

## Migration Plan

1. API/DTO/интерактор + тесты.
2. Навигация Home и проброс колбэка из профиля.
3. Экран удаления, строки, таймер.
4. Сборки, тесты, ручная проверка: запрос кода, неверный код, успешное удаление, возврат на Auth, восстановление входа.

Откат — revert; контракт уже готов.

## Open Questions

Нет.
