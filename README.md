# ChatShop

Kotlin Multiplatform (Android + iOS) клиент для chat-commerce: переписка с оператором,
заказ как лента событий.

- Инструкции для агентов: [AGENTS.md](AGENTS.md)
- Документация проекта: [docs/README.md](docs/README.md)
- Спеки (OpenSpec): [openspec/specs](openspec/specs)
- Контракт API (лежит в репозитории бэкенда): [openapi.yaml](../../back/ChatShop/src/main/resources/openapi/documentation.yaml),
  семантика — [CLIENT_GUIDE.md](../../back/ChatShop/CLIENT_GUIDE.md),
  изменения — [API_CHANGELOG.md](../../back/ChatShop/API_CHANGELOG.md)

```bash
./gradlew :androidApp:assembleDebug
./gradlew :shared:testAndroidHostTest
```

### Операторское приложение (Android)

Отдельная сборка на общем `:shared`: `:operatorApp`, applicationId
`com.al4apps.chatshop.operator`. Раздаётся напрямую APK, без Google Play; iOS-сборки
оператора нет. В операторском приложении `AppConfig.appRole = OPERATOR`, тестовый режим
выключен.

```bash
./gradlew :operatorApp:assembleDebug
./gradlew :operatorApp:assembleRelease   # нужен OPERATOR_API_BASE_URL_RELEASE или API_BASE_URL_RELEASE
```

Обновления проверяются публичным `GET /api/v1/app/version` до входа в аккаунт.

Релизный APK подписывается отдельным keystore (не клиентским):

```bash
keytool -genkeypair -keystore operator-release.jks -alias operator \
  -keyalg RSA -validity 10000 -storepass <pass> -keypass <pass>
OPERATOR_KEYSTORE_FILE=operator-release.jks \
OPERATOR_KEYSTORE_PASSWORD=<pass> \
OPERATOR_KEY_ALIAS=operator \
OPERATOR_KEY_PASSWORD=<pass> \
OPERATOR_API_BASE_URL_RELEASE=https://<host>/api/v1 \
./gradlew :operatorApp:assembleRelease
```

APK: `operatorApp/build/outputs/apk/release/operatorApp-release.apk`. Keystore и пароли
хранить вне репозитория. Для обновления поднимать `versionCode`/`versionName` в
`operatorApp/build.gradle.kts` и выкладывать APK по `apkUrl` из `/app/version`.

### iOS

```bash
make ios          # собрать, установить и запустить на симуляторе
make ios-build    # только сборка
make ios-run      # установить и запустить без пересборки
make ios-devices  # список доступных симуляторов
```

Конкретный симулятор:

```bash
make ios SIM_UDID=<udid>
make ios SIM_NAME="iPhone 17 Pro"
```
