# Холодный след

[![Android CI](https://github.com/rerazin-off/ColdTrail/actions/workflows/android.yml/badge.svg?branch=testing)](https://github.com/rerazin-off/ColdTrail/actions/workflows/android.yml)
[![Domain — покрытие строк](https://img.shields.io/badge/Domain-87.7%25-brightgreen)](<Documentation/отчет kover по domain/index.html>)
[![ViewModel — покрытие строк](https://img.shields.io/badge/ViewModel-62.9%25-green)](<Documentation/отчет kover по presentation viewmodels/index.html>)

«Холодный след» — мобильная детективная игра для Android. Выбери дело, допроси подозреваемых, собери улики и реши, кого обвинить.

## Скачать и запустить

**[Скачать подписанный APK версии 1.0.3](https://github.com/rerazin-off/ColdTrail/releases/download/v1.0.3/ColdTrail-v1.0.3.apk)** · [Страница релиза](https://github.com/rerazin-off/ColdTrail/releases/tag/v1.0.3) · [Что изменилось](CHANGELOG.md)

<a href="https://github.com/rerazin-off/ColdTrail/releases/download/v1.0.3/ColdTrail-v1.0.3.apk"><img src="Documentation/qr.png" width="180" alt="QR-код прямого скачивания APK «Холодный след» 1.0.3"></a>

1. Открой ссылку на телефоне или отсканируй QR-код. Приложение поддерживает **Android 8.0 и выше**.
2. Открой скачанный APK и подтверди установку. Если Android запросит разрешение на установку для браузера или файлового менеджера, разреши её в открывшихся настройках.
3. Запусти «Холодный след», зарегистрируйся или войди по почте и паролю, затем выбери дело. Для первого входа и загрузки дел нужен интернет.

## Что можно делать в игре

- **Расследовать дела.** Найти дело через поиск, изучить описание и персонажей, следить за статусом и счётчиком найденных улик.
- **Допрашивать подозреваемых.** Задавать вопросы своими словами и предъявлять улики из инвентаря. Реплики генерирует языковая модель с учётом роли персонажа и истории разговора.
- **Добывать улики.** Расшифровать сигнал Морзе по вибрации или по записи на экране, подобрать четырёхзначный код по подсказке или поймать улику в кадр камеры. Если камера недоступна, предмет можно найти на картинке склада.
- **Вести заметки и выдвигать обвинение.** Заметки сохраняются на телефоне. В финале игра показывает настоящего виновника и объясняет, что произошло.
- **Продолжать с кешем.** Ранее загруженные материалы доступны без сети. Синхронизация заметок и ожидающих действий возобновляется после подключения.
- **Настраивать игру под себя.** В профиле отображаются никнейм и статистика. Там же можно переключить режимы камеры и вибрации. Интерфейс поддерживает светлую и тёмную темы, русский и английский языки, крупный шрифт и адаптивную раскладку.

## Скриншоты

**Телефон в альбомной ориентации**

<img src="Documentation/альбомная ориентация телефона скрин с делами.png" width="750" alt="Список дел на телефоне в альбомной ориентации с боковой навигацией">

**Планшет в портретной и альбомной ориентации**

<table>
  <tr>
    <td>
      <img src="Documentation/планшет скрин с делать вертикальная ориентация.png" width="240" alt="Список дел на планшете в вертикальной ориентации">
    </td>
    <td>
      <img src="Documentation/планшет скрин с делами в альбомной ориентации.png" width="490" alt="Сетка дел на планшете в альбомной ориентации">
    </td>
  </tr>
</table>

## Запустить из Android Studio

1. Склонируй репозиторий и открой папку `Game` в Android Studio.
2. Установи Android SDK Platform **37.0** и используй **JDK 25** для Gradle.
3. В файле `Game/local.properties` сохрани существующую строку `sdk.dir` и добавь URL своего проекта Supabase и его публичный ключ с именами: SUPABASE_URL и SUPABASE_ANON_KEY

4. Выполни синхронизацию проекта и запускай приложение `app`.

Приложение написано на Kotlin и Jetpack Compose. Слои разделены на `core:domain`, `core:data` и `feature:presentation`. В проекте используются Hilt, Room, DataStore, WorkManager, Retrofit, OkHttp и CameraX. Серверная часть работает на Supabase с Auth, PostgreSQL, Storage и Edge Functions.

## Тестирование и сборка

- Юнит-тесты проверяют use case, ViewModel, валидацию и преобразование сетевых данных.
- Compose UI-тесты находятся в [`feature/presentation/src/androidTest`](Game/feature/presentation/src/androidTest/). В [Android CI](https://github.com/rerazin-off/ColdTrail/actions/workflows/android.yml) они запускаются на эмуляторе.
- По сохранённым отчётам Kover покрытие **по строкам** составляет **87,7% в `domain`** и **62,9% для ViewModel**. [Отчёт domain](<Documentation/отчет kover по domain/index.html>) · [Отчёт ViewModel](<Documentation/отчет kover по presentation viewmodels/index.html>)
- [Релизный workflow](.github/workflows/release.yml) запускается по тегу версии, собирает APK с R8, подписывает его и добавляет в GitHub Release. [Успешная сборка v1.0.3](https://github.com/rerazin-off/ColdTrail/actions/runs/49355291100)

## Документация

- [Основной документ](<Documentation/Основной документ.docx>) — сводный отчёт по проекту.
- [01-idea.docx](Documentation/01-idea.docx) — идея игры, целевая аудитория и сравнение с конкурентами.
- [02-tz.docx](Documentation/02-tz.docx) — цели, требования и пользовательские сценарии.
- [03-stack.docx](Documentation/03-stack.docx) и [04-architecture.docx](Documentation/04-architecture.docx) — выбор технологий, архитектура и структура приложения.
- [05-design-system.docx](Documentation/05-design-system.docx) — дизайн-система, цвета, типографика и компоненты. [Макет в Figma](https://www.figma.com/design/G4p5PalgXFhdN4fEIbo5ie/ColdTrail?node-id=0-1)
- [08-backend.docx](Documentation/08-backend.docx) — модель данных, авторизация и спецификация API. [ER-диаграмма](<Documentation/er-диаграмма для бд.drawio>) · [OpenAPI](Documentation/openapi.yaml)
- [11-server-testing.docx](Documentation/11-server-testing.docx) — документация по тестированию сервера. [Коллекция Postman](Documentation/ColdTrailApi.postman_collection.json)
- [25-app-testing.docx](Documentation/25-app-testing.docx) — тест-план Android-приложения, тестовые наборы, тест-кейсы, матрица трассировки и баг-репорты.
- [Backend](Backend/) — схема базы данных, функции Supabase и SQL-скрипты. [Синхронизация заметок](Backend/supabase/enable_note_sync.sql)
- [CHANGELOG.md](CHANGELOG.md) — история версий приложения.

