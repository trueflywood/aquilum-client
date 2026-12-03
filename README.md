# Aquilum Client

Минимальное Android-приложение на Kotlin для проверки [Aquilum External API](https://github.com/trueflywood/Aquilum/blob/cursor/api-for-external-apps-8a03/docs/EXTERNAL_API.md).

## Что умеет

- находит Aquilum через `resolveContentProvider("com.dmitriy.aquilum.api")`
- запрашивает dangerous-permission `ACCESS_API`
- вызывает `list_tools`, `search_notes`, `sync_status` через `content://com.dmitriy.aquilum.api` (ответ в поле `json`)

## Требования

1. Aquilum с External API (ветка PR / сборка после правок Freaction)
2. В Aquilum включён **«Доступ для приложений»**
3. На устройстве выдан `ACCESS_API` этому клиенту
4. Android **8.0+** (API 26)

## Готовый APK

[Release v0.1.2](https://github.com/trueflywood/aquilum-client/releases/tag/v0.1.2) — `AquilumClient_0.1.2.apk` (debug-подпись).

## Сборка

```bash
./gradlew :app:assembleRelease
```

APK: `app/build/outputs/apk/release/app-release.apk`
