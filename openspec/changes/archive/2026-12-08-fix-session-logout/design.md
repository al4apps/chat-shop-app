# Design

## Context

См. `proposal.md` — Why. Что важно из кода:

- `KSafeTokenStorage` хранит пару; `HttpClientFactory` устанавливает `Auth { bearer { loadTokens { tokenStorage.read() } } }` и держит токены в памяти до 401 или `clearToken()`.
- `DefaultAuthInteractor.logout()` сейчас читает refresh, вызывает `POST /auth/logout`, затем `tokenStorage.clear()`.
- `SessionManager.onSessionExpired()` сам очищает хранилище; `HttpClientFactory.refreshTokens` вызывает его при любом не-2xx и при отсутствии токенов, но не при сетевом исключении.
- `SessionManager(TokenStorage)` используется в тестах и `AppGraph`.
- Клиентская БД (`dialogs`/`messages`/`files`) при logout не чистится; `upsertFromServer` не удаляет отсутствующие записи; `OperatorSessionCleaner` есть только у оператора.

Ограничения: KMP commonMain, Ktor 3.5.1 (`BearerAuthProvider.clearToken()`), KSafe, SQLDelight; контракт API не меняется.

## Goals / Non-Goals

**Goals:**

- Один владелец токенов, сериализующий save/clear/refresh/logout.
- Кэш Bearer-токена инвалидируется при любом изменении токенов.
- Logout и refresh не оставляют токены после выхода и не гоняют друг друга.
- Данные клиента изолированы по id пользователя: разные аккаунты не видят чужую историю.
- Ошибки refresh классифицируются: `401`/`403` завершают сессию, `5xx` и сеть — нет.

**Non-Goals:**

- Серверный logout всех устройств.
- Denylist access-токенов и немедленный отзыв JWT.
- Отзыв refresh при истечении сессии.
- Автоматический повтор refresh после `5xx` сверх обычного следующего запроса.
- Удаление физического файлового кэша (байты на диске вне БД).

## Decisions

### 1. SessionTokenCoordinator — единственный владелец токенов

```kotlin
class SessionTokenCoordinator(
    private val storage: TokenStorage,
    private val onTokensChanged: () -> Unit,
) {
    private val mutex = Mutex()
    private var generation: Long = 0

    fun readInitial(): AuthTokens?            // для SessionManager на старте
    suspend fun read(): AuthTokens?
    suspend fun save(tokens: AuthTokens)
    suspend fun clear()
    suspend fun refresh(oldAccess: String?, exchange: ...): RefreshOutcome
    suspend fun logout(revoke: suspend (refreshToken: String) -> Unit)
}
```

- `save`/`clear` под мьютексом, после изменения вызывают `onTokensChanged` (сброс Ktor-кэша).
- `clear` увеличивает `generation`.
- Сетевые вызовы не держат мьютекс: под ним только чтение/запись хранилища.

### 2. Refresh и logout не пересекаются

`refresh(oldAccess, exchange)`:

```
lock: stored = read()
      if stored == null -> Expired
      if oldAccess != stored.access -> Current(stored)   // уже обновил другой запрос
      gen = generation
unlock
outcome = exchange(stored.refreshToken)                  // сеть вне мьютекса
lock: if generation != gen -> Outdated (logout уже случился, ничего не сохраняем)
      Success                -> save(newTokens)
      Unauthorized (401/403) -> clear() (generation++)
      ServerError (5xx)      -> ничего не меняем
      Network                -> ничего не меняем
unlock
```

`logout(revoke)`:

```
lock: tokens = read(); generation++; clear(); unlock
if (tokens != null) revoke(tokens.refreshToken)          // best effort, вне мьютекса
```

Так logout сначала дожидается уже начавшийся refresh на входе в мьютекс, забирает актуальную пару, очищает её, а запоздавший ответ refresh отбрасывает по generation. Токены не могут «воскреснуть» после `clear()`.

`RefreshOutcome`: `Success`, `Expired`, `Outdated`, `ServerError`, `NetworkFailure`, `Current`.

### 3. Кэш Ktor инвалидируется на любое изменение токенов

`AppGraph` создаёт координатор с колбэком-держателем, а после создания клиента подставляет:

```kotlin
onTokensChanged = { client.authProvider<BearerAuthProvider>()?.clearToken() }
```

Это закрывает наблюдаемый баг: после logout и нового входа `/me` получает новый токен и показывает нового пользователя. Вызов безопасен при ещё не созданном клиенте (no-op).

### 4. Политика refresh: 401/403 завершают сессию

- `401`/`403` — `Rejected`: координатор очищает токены и кэш, `HttpClientFactory` вызывает `sessionManager.onSessionExpired()`.
- `5xx` и другие не-401/403 ответы — `ServerError`: токены не трогаем, запрос завершается ошибкой, сессия остаётся `Authorized`; следующий запрос снова вызовет refresh.
- Сетевое исключение — `NetworkFailure`: ведём себя как при `ServerError`.
- При истечении сессии серверный logout не вызывается: refresh-токен уже недействителен, отзывать нечего.

### 5. SessionManager больше не чистит хранилище

- Конструктор принимает `hasTokens: () -> Boolean` (в `AppGraph` — `{ tokenCoordinator.readInitial() != null }`), чтобы не было второго владельца `TokenStorage`.
- `onSessionExpired()` становится синхронным и меняет только состояние; очистку выполняет координатор до вызова.
- Тесты, создающие `SessionManager(InMemoryTokenStorage())`, переводятся на лямбду.

### 6. Logout

`DefaultAuthInteractor.logout()`:

```kotlin
tokenCoordinator.logout { refreshToken ->
    authApi.logout(LogoutRequest(refreshToken))   // ответ игнорируется
}
sessionManager.onLoggedOut()
```

Локальные токены очищаются до сетевого вызова, UI уходит на Auth сразу; `POST /auth/logout` — best effort с захваченным refresh.

### 7. Изоляция аккаунтов клиента

- `AppPreferences` получает `lastUserId(): String?` и `suspend fun setLastUserId(id: String?)` (KSafe `prefs`, Plain).
- Новый `LocalChatDataCleaner` (`core/db` или `features/chats/data`) очищает `messages`, `files`, `dialogs` одной транзакцией; операторский `OperatorSessionCleaner` может делегировать ему.
- `AccountDataIsolator` (`core/session`) с `AppPreferences` + cleaner:

```
suspend fun onProfile(userId: String) {
    val previous = prefs.lastUserId()
    if (previous != null && previous != userId) cleaner.clearChatData()
    prefs.setLastUserId(userId)
}
```

- Вызывается из `DefaultAuthInteractor` после успешного `/me` в `verify()` и `refreshProfile()`. В `verify` очистка происходит до возврата результата, поэтому Home открывается уже с чистой БД.
- Первый вход (`previous == null`) не чистит; данные, оставшиеся от старой версии приложения, сохраняются.
- Оператор использует тот же interactor; для него поведение не меняется: при logout БД и так очищается `OperatorSessionCleaner`, а смена id без logout не происходит.

### 8. Порядок logout оператора

`releaseAll()` → `authInteractor.logout()` (координатор) → `sessionCleaner.clear()` → `replaceAll(Auth)`. Порядок сохраняется.

## Risks / Trade-offs

- **Сброс Ktor-кэша на каждом save** (включая refresh) может вызвать повторный `loadTokens`; это дешёвая операция из KSafe, зато гарантирует отсутствие устаревшего токена.
- **Logout без сети**: локально вышли, refresh-токен на сервере живёт до 30 дней — принято, зафиксировать в `DEBT.md`.
- **5xx/сеть при refresh**: запрос пользователя падает, но сессия и токены сохраняются; повтор произойдёт следующим запросом — пользователь увидит ошибку, но не потеряет вход.
- **Очистка БД при `refreshProfile` с другим id**: если такое случится при живом Home, синхронизация может работать параллельно; сценарий маловероятен (id меняется только при другом логине), очистка идёт в транзакции, следующий Bootstrap перезагрузит данные.
- **Физические файлы** остаются на диске после очистки БД; нужен отдельный этап с `FileStore.deleteAll`.
- **Первый вход после обновления** не очищает старую БД (id ещё не сохранён) — осознанно, чтобы не терять кэш существующего пользователя.

## Migration Plan

1. Координатор + `SessionManager` без очистки; тесты.
2. Ktor-клиент и refresh через координатор; классификация 401/403 vs 5xx; инвалидация кэша.
3. Logout через координатор; проверка повторного входа другим номером.
4. `lastUserId` + cleaner + изоляция в `verify`/`refreshProfile`.
5. Сборки, тесты, ручная матрица (клиент и оператор), запись компромиссов в `DEBT.md`.

Откат — revert; данные и API не меняются.

## Open Questions

Нет.
