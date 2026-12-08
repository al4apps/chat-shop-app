# Tasks

## 1. Данные профиля

- [x] 1.1 Добавить `LegalLinksDto` и поля `ordersCount`, `canDeleteAccount`, `legal` в `MeDto`; проверить десериализацию ответа `/me` тестом.
- [x] 1.2 Добавить `LegalLinks` и поля профиля в `SessionUser`; маппить их в `DefaultAuthInteractor.toSessionUser()`; обновить `SessionUserTest`.
- [x] 1.3 Проверить, что `/auth/verify` и `refreshProfile` сохраняют новые поля в сессии (тест маппинга или ручная проверка).

## 2. Экран профиля

- [x] 2.1 Перевести `ProfileAssembler` на данные `SessionUser`: заказы, документы, флаг удаления; удалить `ProfileExtras`.
- [x] 2.2 Убрать `extras` из `DefaultProfileComponent`, вычислять доступность удаления как `canDeleteAccount && onDeleteAccount != null`; проверить, что кнопка удаления пока скрыта.
- [x] 2.3 Обновить `ProfileAssemblerTest`: без данных секции скрыты, с `legal` появляются документы, `ordersCount` отображается, удаление скрыто без экшена.
- [x] 2.4 Проверить, что `ProfileScreen` не требует правок для документов (использует существующий `documents`/`urlOpener`).

## 3. Обновление `/me`

- [x] 3.1 В `DefaultRootComponent` при resume с авторизованной сессией вызывать `authInteractor.refreshProfile()`; ошибку не показывать и не блокировать UI.
- [x] 3.2 Проверить, что роль/имя/документы обновляются после возврата из фона без открытия профиля (смена роли в БД на стенде).

## 4. Проверка

- [x] 4.1 `./gradlew :shared:testAndroidHostTest :androidApp:assembleDebug :operatorApp:assembleDebug :shared:compileKotlinIosSimulatorArm64` — зелёное.
- [x] 4.2 Ручная проверка на стенде: профиль показывает документы из `/me`, заказы скрыты при `ordersCount=null`, кнопка удаления скрыта, роль обновляется после возврата из фона.
- [x] 4.3 `openspec validate --specs --changes` — без ошибок.

## Workflow follow-up

- Ревью, архив и отдельный коммит.
- Следующий change цепочки — `add-account-deletion`.
