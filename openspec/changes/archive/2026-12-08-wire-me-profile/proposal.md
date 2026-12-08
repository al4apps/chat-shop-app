# Proposal

## Why

`GET /me` с 2026-12-01 возвращает `ordersCount`, `canDeleteAccount` и `legal.privacyUrl/termsUrl/deleteAccountUrl`, а клиент читает только `userId/phone/displayName/role`. Из-за этого секция «Документы» никогда не появляется, количество заказов и удаление аккаунта недоступны, а роль и профиль обновляются только при открытии экрана профиля — не на старте и не при возврате из фона.

`ProfileExtras` существует, но Home всегда передаёт дефолт: это мёртвая проводка.

## What Changes

- `MeDto` дополняется `ordersCount`, `canDeleteAccount` и `legal`; маппинг в `SessionUser` сохраняет эти поля.
- `SessionUser` получает `ordersCount`, `canDeleteAccount`, `legal`; `ProfileAssembler` строит «Заказы» и «Документы» из данных пользователя, а `ProfileExtras` удаляется как мёртвая абстракция.
- Клиентский Root обновляет `/me` при старте, возврате из фона (когда сессия авторизована); роль и профиль не ждут открытия экрана «Профиль».
- Пункт «Удалить аккаунт» в этом change остаётся скрытым: сам флоу удаления появится в следующем change, чтобы не показывать неработающую кнопку. `canDeleteAccount` уже сохраняется в `SessionUser` и будет включён вместе с экшеном.
- Документы (`privacyUrl`, `termsUrl`) открываются внешним браузером через существующий `ProfileScreen`; `deleteAccountUrl` сохраняется для Google Play и следующих изменений.
- Спека `client-profile` дополняется требованием об обновлении профиля с сервера.

Вне области изменения: сам флоу удаления аккаунта, запрос кода и `DELETE /me`, кнопка удаления, обработка `401 account_deleted`.

## Capabilities

### New Capabilities

Нет.

### Modified Capabilities

- `client-profile`: данные секций профиля приходят из `/me` и обновляются на старте/возврате из фона.

## Impact

- `features/auth/data/dto/MeDto.kt` — новые поля и `LegalLinksDto`.
- `core/session/SessionUser.kt` — данные профиля.
- `features/auth/data/DefaultAuthInteractor.kt` — маппинг `/me`.
- `features/profile/**` — `ProfileAssembler`, `DefaultProfileComponent`, удаление `ProfileExtras`.
- `root/DefaultRootComponent.kt` — `refreshProfile()` на resume.
- `shared/src/commonTest`/`androidHostTest` — тесты маппинга и профиля.
- `openspec/specs/client-profile/spec.md` — дельта-спека.
