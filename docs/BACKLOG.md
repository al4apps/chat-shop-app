# ChatShop — backlog

> Известные дефекты, исследования и будущие задачи. В отличие от [`DEBT.md`](DEBT.md),
> здесь фиксируются **что нужно сделать**, а не осознанно принятый компромисс.
>
> Формат записи: ID, статус, приоритет, контекст, факт/гипотеза, acceptance criteria,
> следующий шаг. Перед началом работы запись превращается в OpenSpec change.

## Открыто

## [OPERATOR-REALTIME-1] Оператор: realtime и фоновые уведомления

- **Статус:** backlog
- **Приоритет:** высокий после MVP
- **Контекст:** операторский MVP работает только на переднем плане; push в бэкенде — dev-заглушка.
- **Что нужно:** FCM data-only и/или SSE, pull по сигналу, обработка фона.
- **Acceptance criteria:** новый диалог и сообщение приходят без 5-секундного поллинга; потеря push компенсируется pull.

## [OPERATOR-TRANSFER-1] Передача и переназначение диалога

- **Статус:** backlog
- **Приоритет:** средний
- **Контекст:** при потере телефона диалоги остаются назначенными; админского reassign нет.
- **Что нужно:** transfer оператором и/или reassign админом, аудит.
- **Acceptance criteria:** диалог можно передать без демоута оператора; история сохраняется.

## [OPERATOR-READ-1] Серверные read/unread

- **Статус:** backlog
- **Приоритет:** средний
- **Контекст:** непрочитанные хранятся только локально (`lastReadSeq`).
- **Что нужно:** серверный курсор прочтения и `unreadCount` в списках.
- **Acceptance criteria:** переустановка/смена устройства не теряют непрочитанные.

## [OPERATOR-COMMAND-1] Идемпотентность и версия команд

- **Статус:** backlog
- **Приоритет:** средний
- **Контекст:** `clientCommandId`/`expectedVersion`/`allowedActions` не реализованы.
- **Что нужно:** идемпотентность команд и optimistic concurrency.
- **Acceptance criteria:** повтор после потери ответа не создаёт дубль; конфликт двух устройств предсказуем.

## [OPERATOR-PREVIEW-1] Preview очереди

- **Статус:** backlog
- **Приоритет:** низкий/средний
- **Контекст:** текст сообщений в очереди недоступен по продуктовому решению; берём вслепую.
- **Что нужно:** превью первого/последнего сообщения или read-only доступ до assign.
- **Acceptance criteria:** оператор понимает тему диалога до взятия; приватность согласована.

## [OPERATOR-OFFLINE-1] Офлайн-списки оператора

- **Статус:** backlog
- **Приоритет:** низкий
- **Контекст:** списки серверные (см. `DEBT.md`); офлайн показывает только кэш деталей.
- **Что нужно:** кэш страниц или полный sync с локальными фильтрами.
- **Acceptance criteria:** очередь/«Мои» доступны без сети в разумных пределах.

## [CHAT-OUTBOX-2] Outbox: сетевые ретраи одного диалога задерживают другие

- **Статус:** backlog
- **Приоритет:** средний
- **Контекст:** `OutboxService` обрабатывает глобальную голову `selectPending`, поэтому
  PENDING-сообщения всех диалогов сериализуются. При сетевой ошибке первого диалога
  второй ждёт до исчерпания трёх попыток с backoff.
- **Факт:** тест `OutboxServiceRoutingTest.networkExhaustionFailsFirstDialogAndStillSendsSecond`
  подтверждает, что второй диалог не блокируется навсегда, но отправляется только после
  трёх неудачных попыток первого. С production-политикой это задержка около 6 секунд.
- **Acceptance criteria:**
  - принять решение: оставить глобальную очередь как осознанный компромисс или
    перейти на очередь/воркер на диалог;
  - порядок сообщений внутри одного диалога сохраняется;
  - есть тест на два диалога, где ретраи первого не задерживают отправку второго.
- **Следующий шаг:** design decision и отдельный change; в `audit-outbox-routing`
  поведение намеренно не менялось.

## Закрыто

## [IOS-VOICE-1] iOS: запись голосовых сообщений

- **Статус:** закрыто (2026-10-28)
- **Проверено:** change `ios-media-parity`
- **Что сделано:** `IosAudioRecorder` на `AVAudioRecorder` (AAC/M4A, 1–120 секунд),
  `AVAudioSession` для записи/воспроизведения, `NSMicrophoneUsageDescription`; одновременно
  реализован `IosImagePicker` на `PHPickerViewController`.
- **Проверка:** iOS Simulator — запись, воспроизведение, отмена записи, отказ в микрофоне;
  фото — выбор, отмена и повторный выбор. Android-регрессия — `testAndroidHostTest` и
  `assembleDebug`. Детали native fallback — в `DEBT.md`.
- **Результат:** iOS-медиа паритет с Android на уровне сервисов; outbox отправляет
  `VOICE`/`IMAGE`.

## [CHAT-OUTBOX-1] Аудит маршрутизации и отправки сообщений

- **Статус:** закрыто (2026-10-28)
- **Проверено:** change `audit-outbox-routing`
- **Что сделано:** добавлены `OutboxServiceRoutingTest` (9 сценариев) и фейки
  `ChatsApi`/`MessagesRepository`/`FilesRepository`/`OutboxFileStore`/`TokenStorage`;
  production-поведение не менялось, добавлены только test seam `OutboxFileStore` и
  `RetryPolicy`.
- **Покрытие:** маршрутизация `dialogId`, порядок в диалоге, автоматический повтор с тем же
  `clientMessageId`, ручной повтор `FAILED`, ошибка одного диалога, исчерпание трёх сетевых
  попыток, восстановление `SENDING` после старта, привязка IMAGE к серверному `file.id`,
  отсутствие `clientMessageId` → `FAILED`. `senderRole = CLIENT` для тестового store
  проверяется `TestChatsStoreTest`; production-запросы outbox сторону не подменяют.
- **Проверка:**
  `./gradlew :shared:testAndroidHostTest --tests "com.al4apps.chatshop.services.outbox.OutboxServiceRoutingTest"`
  — passed (9/9). Полный прогон `:shared:testAndroidHostTest` — passed.
- **Результат:** acceptance criteria аудита закрыты на уровне сервиса. SQL-транзакции и
  реальный backend в этот change не входили. Наблюдение о задержке других диалогов
  вынесено в `CHAT-OUTBOX-2`.

## [CHAT-TESTSEQ-1] Тестовый режим: коллизия `seq` между диалогами

- **Статус:** закрыто (2026-10-27)
- **Исправлено:** change `fix-test-chat-seq`
- **Что сделано:** глобальный `nextSeq` в `TestChatsStore`, seed `seq = 1..6`,
  UUID для dialog/file ID, идемпотентность по `clientMessageId`.
- **Проверка:** `TestChatsStoreTest` — уникальность `seq`, изоляция диалогов,
  `senderRole`/`dialogId`, UUID, повтор без дубля; `:shared:testAndroidHostTest` — passed.
- **Результат:** сообщения разных диалогов больше не конкурируют за один `seq` в тестовом режиме.

## [CHAT-IME-1] Android: клавиатура и IME-отступы

- **Статус:** закрыто (2026-10-27; Android; iOS — только сборка)
- **Исправлено:** change `fix-chat-ime-insets`
- **Что сделано:** IME-padding перенесён с корневого `Column` в `DialogScreen` на
  `MessageInputBar` (Dialog и FirstOrder); Auth оставлен только на `safeContentPadding`;
  в `MainActivity` добавлен `windowSoftInputMode="adjustResize"`.
- **Проверка:** Android API 37.2 (Pixel 10 Pro), API 36.1 и API 30 (Medium Tablet):
  Auth phone/code, Dialog и FirstOrder — при открытой клавиатуре нет ложного верхнего
  отступа, поле ввода видно, TopBar на месте; отправка сообщения работает; Back сначала
  закрывает клавиатуру, затем экран. iOS: `linkDebugFrameworkIosSimulatorArm64` и сборка
  приложения — passed; визуальная проверка клавиатуры на iOS в этой итерации не выполнялась.
- **Результат:** общий UI-фикс, не только test-mode.
