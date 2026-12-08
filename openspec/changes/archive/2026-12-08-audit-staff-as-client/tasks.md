# Tasks

## 1. Маппинг ошибки

- [x] 1.1 Добавить `OperatorErrorKind.OwnDialog` и маппинг `cannot_assign_own_dialog` в `OperatorError`.
- [x] 1.2 Добавить строку `operator_dialog_own` и использовать её в `DefaultOperatorQueueComponent.toQueueMessage`.
- [x] 1.3 Покрыть тестом `OperatorError.classify` для нового кода; проверить, что остальные коды не изменились.

## 2. Аудит поведения

- [x] 2.1 Проверить вручную: сотрудник входит в клиентское приложение, создаёт диалог, переписывается, подтверждает получение — без ролевых блокировок.
- [x] 2.2 Проверить, что свой диалог отсутствует в очереди оператора; при `409` показывается сообщение и диалог не открывается.
- [x] 2.3 Зафиксировать результаты аудита в отчёте; при обнаружении расхождений — добавить запись в `docs/BACKLOG.md`.

## 3. Проверка

- [x] 3.1 `./gradlew :shared:testAndroidHostTest :androidApp:assembleDebug :operatorApp:assembleDebug :shared:compileKotlinIosSimulatorArm64` — зелёное.
- [x] 3.2 `openspec validate --specs --changes` — без ошибок.

## Workflow follow-up

- Ревью, архив и отдельный коммит — последний в цепочке.
