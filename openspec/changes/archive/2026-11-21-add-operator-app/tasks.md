# Tasks

## 1. Foundation: second app module and permissions

- [x] 1.1 Add `:operatorApp` to `settings.gradle.kts` with its own `applicationId`, manifest, app name/icon, `BuildConfig.API_BASE_URL`; verify `./gradlew :operatorApp:assembleDebug` succeeds.
- [x] 1.2 Add `AppConfig.appRole` and `operatorModules()` in `:shared`; select the graph in `initKoin` by role; verify both `:operatorApp:assembleDebug` and `:androidApp:assembleDebug` succeed.
- [x] 1.3 Add `Permission` and `RolePermissions` mapping exactly per `CLIENT_GUIDE §16` (`ADMIN` includes operator permissions); verify unit tests cover CLIENT/OPERATOR/ADMIN sets.
- [x] 1.4 Extend session/profile: store `userId`, `phone`, `displayName`, `role`; call `/me` on start, resume and after `403`; add `PATCH /me` for `displayName`; verify unit tests for role routing and name fallback `displayName ?: phone`.
- [x] 1.5 Add `OperatorRootComponent` with `Auth`, `Denied`, operator home and admin entry placeholders; verify manual login as CLIENT (denied), OPERATOR (home), ADMIN (home + admin entry).
- [x] 1.6 Document the operator build in `README.md`/`docs/PROJECT.md` (module, applicationId, build command, direct APK); verify the documented command runs as written.

## 2. Data layer, API and synchronization

- [x] 2.1 Extend `Dialog` DTO/domain/mappers with `queuedAt`, `assignedAt`, `closedAt`, `clientId`, `clientPhone`, `clientName`, `clientBlocked`, `clientBlockReason`, `assignedOperatorId/Name`, and `senderName` on messages; verify mapper tests cover nullable contacts and blocked reason.
- [x] 2.2 Add the new SQLDelight columns and queries: queue by `queuedAt`, active assigned, history by `status`, `lastReadSeq`, `senderName`; verify repository tests and that iOS shared compilation still succeeds.
- [x] 2.3 Add operator API: `getDialogs(scope, status, blocked, query, limit, offset)`, `assign`, `release`, `releaseAll`, `blockClient`, `unblockClient`; verify contract tests cover query serialization and error codes.
- [x] 2.4 Add `AdminApi` (operators, users, block/unblock, maintenance) and public `AppVersionApi`; verify contract tests cover `total`, `offset`, `released` and `AppVersion` fields.
- [x] 2.5 Implement `OperatorDialogsStore` (server pages, filters, `offset`, `total`/`hasMore`, dedupe by `id`, reset on filter change); verify unit tests for pagination, dedupe and search debounce.
- [x] 2.6 Implement `OperatorSyncService`: queue every 5 s, assigned every 10 s, foreground-only, immediate refresh on resume, messages polling by `afterSeq`; verify unit tests for start/stop and cursor behavior.
- [x] 2.7 Add initial message loading (last 50) and backward pagination (`beforeSeq`/`prevBeforeSeq`); verify repository tests and manual opening of a long dialog.
- [x] 2.8 Add error mapping by `code`/`action` (`dialog.queue`, `dialog.assigned`, `dialog.assign`, `dialog.release`, `dialog.closed`, `invalid_command_state`, `limit_reached`, `query_too_short`, `reason_required`); verify unit tests for each branch.

## 3. Operator workflow UI

- [x] 3.1 Build the queue screen: FIFO order from server, client contacts, `clientBlocked` + reason, order projection, `queuedAt`, `lastMessageAt`, no message text; verify manually with seeded queue.
- [x] 3.2 Add queue filters/search/pagination (`query`, `blocked`, `offset`, `total`/`hasMore`, "show more"); verify manual and unit tests for reset on filter change.
- [x] 3.3 Build "Мои" and "История": `scope=assigned`, active default, `status=CLOSED` history, filters and pagination; verify manually on seeded active and closed dialogs.
- [x] 3.4 Build the operator dialog header with client name/phone, blocked banner and order summary; verify manual on normal and blocked clients.
- [x] 3.5 Build the operator feed: open with last 50, load older via `beforeSeq`, poll new via `afterSeq`, show `senderName`, reuse text/image/voice/outbox; verify manual on a long dialog and on media sending.
- [x] 3.6 Build the order action panel from `status` + `orderStatus` (create/edit, paid, processing, complete, cancel, close); verify unit tests for the action matrix and manual transitions.
- [x] 3.7 Implement command reconciliation: on network error re-read the dialog before retry, on `409` refresh snapshot and actions; verify unit tests for lost response and invalid transition.
- [x] 3.8 Implement assign/release/release-all flows with the full snapshot response, queue removal, local wipe on logout; verify manual shift-end scenario and unit tests for `409 dialog_already_assigned`/`limit_reached`.
- [x] 3.9 Implement client block/unblock with required reason and banner; verify manual block → banner → unblock and unit tests for `reason_required`.
- [x] 3.10 Implement local unread cursor (`lastReadSeq`) and badges in "Мои"/"История"; verify unit tests and manual new-message badge reset on open.
- [x] 3.11 Run client regression after shared changes: `./gradlew :shared:testAndroidHostTest` and `./gradlew :androidApp:assembleDebug`; verify both pass.

## 4. Admin panel

- [x] 4.1 Build the admin entry and access gate by `ADMIN_*`; verify OPERATOR cannot open it and ADMIN can.
- [x] 4.2 Build operators list with `displayName`, `assignedCount`, `lastSeenAt`, `isBlocked`; verify manual with seeded operators and unit tests for null `lastSeenAt`.
- [x] 4.3 Implement operator creation by phone and demotion with `{released}` confirmation; verify manual and unit tests for `409 cannot_change_admin`.
- [x] 4.4 Build user search (min 2 chars, debounce, `limit`/`offset`) and user card (`role`, `isBlocked`, `blockReason`, `blockedAt`, `dialogsCount`); verify manual and unit tests for short query.
- [x] 4.5 Implement user block/unblock with required reason and admin-only constraints; verify manual and unit tests for `reason_required`.
- [x] 4.6 Build maintenance cleanup with `{cleaned}` result; verify manual.
- [x] 4.7 Add admin UI tests/checks for hidden sections (roles, audit, statistics, foreign dialogs); verify no such entry points exist in the built screen.

## 5. Distribution and documentation

- [x] 5.1 Implement public `GET /app/version` check before login, compare `latestVersionCode` with `versionCode`, mandatory blocking screen and optional banner; verify manual with forced versions.
- [x] 5.2 Configure operator signing and versioning, document direct APK release steps; verify `./gradlew :operatorApp:assembleRelease` with a test keystore.
- [x] 5.3 Update `docs/PROJECT.md`, `docs/PLAN.md`, `docs/BACKLOG.md`, `docs/DEBT.md`: operator module, server-driven list exception, deferred realtime/transfer/read state, direct APK; verify links point to the backend contract paths.
- [x] 5.4 Run `openspec validate --changes` and `openspec validate --specs`; verify both pass.

## 6. Integration verification

- [x] 6.1 With backend seed (`cd ../../back/ChatShop && ./gradlew seed`), run the full manual matrix: client creates dialog → operator sees queue → takes → replies → creates/paid/processing/completes order → closes; verify each state in the feed and client app.
- [x] 6.2 Verify admin flow end-to-end: create operator, see load, search user, block/unblock with reason, demote operator and see `{released}`; verify operator app and client app behavior.
- [x] 6.3 Verify foreground-only behavior and role changes: background stops polling, resume refreshes, role change is picked up via `/me`; verify no background notifications are expected.
- [x] 6.4 Verify the client app is behaviorally unchanged after shared changes; run the existing client smoke matrix and `:shared:testAndroidHostTest`.

## Workflow follow-up

- Archive the change after the project's review requirements are satisfied.
- Verify the archived result and update the main specs with the operator capabilities.
