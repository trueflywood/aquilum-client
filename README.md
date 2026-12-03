# Aquilum Client

Минимальное Android-приложение на Kotlin для проверки [Aquilum External API](https://github.com/trueflywood/Aquilum/blob/cursor/api-for-external-apps-8a03/docs/EXTERNAL_API.md).

## Что умеет

- находит Aquilum по `com.dmitriy.aquilum.action.EXTERNAL_API`
- вызывает `list_tools`, `search_notes`, `sync_status` через `content://com.dmitriy.aquilum.api`

## Требования

1. Установлен Aquilum **0.3.39+** с External API
2. На этом же устройстве установлен Aquilum Client

## Сборка

```bash
gradle :app:assembleRelease
```

APK: `app/build/outputs/apk/release/app-release.apk`
