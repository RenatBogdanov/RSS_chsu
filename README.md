# RSS Reader CHSU

Android-приложение для чтения RSS-лент. Проект объединяет подписки на источники, ленту публикаций, поиск источников и сохранённые статьи.

## Технологии

- **Kotlin**
- **Jetpack Compose** и Material 3
- **AndroidX Navigation**
- **Ktor Client** для сетевых запросов
- **Kotlinx Serialization** для обработки данных
- **Room** для локального хранения
- **Paging 3** для постраничной загрузки
- **Coil** для загрузки изображений
- **KSP** для генерации кода Room

## Основные экраны

- Лента публикаций и экран «Сегодня».
- Чтение статьи.
- Управление подписками и поиск RSS-источников.
- Сохранённые статьи.
- Онбординг и настройки приложения.

В ленте предусмотрены фильтрация статей, сортировка, обновление источников и отображение статуса прочтения.

## Структура проекта

| Путь | Назначение |
| --- | --- |
| `app/src/main/java/.../data` | Слой данных |
| `app/src/main/java/.../ui/screens` | Экраны приложения |
| `app/src/main/java/.../ui/components` | Переиспользуемые UI-компоненты |
| `app/src/main/java/.../ui/model` | UI-модели |
| `app/src/main/res` | Android-ресурсы |
| `gradle/libs.versions.toml` | Каталог версий зависимостей |

## Сборка

Откройте проект в Android Studio с установленными Android SDK и JDK, подходящими для Gradle Wrapper.

Сборка debug-варианта из корня репозитория:

```bash
./gradlew :app:assembleDebug
```

Для Windows:

```powershell
.\gradlew.bat :app:assembleDebug
```

Минимальная версия Android, указанная в конфигурации приложения: **API 24**.

## Примечания

- Локальные настройки Android Studio, Gradle build outputs и JVM crash dumps не входят в исходники проекта.
- В репозитории хранится исходный код приложения; локальные файлы сборки и диагностические дампы игнорируются Git.


## Release signing

Release builds are intentionally not signed with the debug keystore. Configure a private release keystore locally or through your CI secret store when producing a distributable build. Never commit keystore files or passwords to this repository.
