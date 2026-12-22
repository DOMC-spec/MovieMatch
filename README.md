# MovieMatch

Android-клиент для выбора фильма одному или с друзьями. Можно откладывать фильмы в личную очередь или создать комнату, раздать пятизначный код и посмотреть, какие фильмы понравились участникам.

<p align="center">
  <img src="docs/start.png" width="225" alt="Стартовый экран MovieMatch с пустой формой регистрации">
</p>

*Стартовый экран отладочной сборки на чистом эмуляторе Android. Профиль не создавался.*

## Как пользоваться

Для сценариев ниже нужен доступный сервер Supabase с совместимой схемой и данными о фильмах.

- **Первый запуск.** Выберите регистрацию и введите тестовый никнейм длиной от трёх символов. Для существующего профиля есть вкладка «Уже есть ID». Клиент ищет профиль по никнейму.
- **Личный выбор.** Откройте карточки фильмов. Смахните вправо, чтобы добавить фильм в очередь, или влево, чтобы пропустить. Кнопка информации открывает описание, год и рейтинг. Списки доступны из профиля.
- **Выбор вместе.** На вкладке «Друзья» нажмите «Создать комнату». Передайте пятизначный код второму участнику. Он вводит его на той же вкладке и нажимает «Войти». В комнате выберите «Начать поиск» и оценивайте карточки. Экран совпадений запрашивает результаты для этой комнаты.

## Технологии и границы проекта

- **Интерфейс** — Java, XML, Material Components, CardStackView для свайпов и Glide для постеров.
- **Запросы** — Retrofit и Gson. [SupabaseApi.java](app/src/main/java/com/example/moviematch/SupabaseApi.java) описывает операции с фильмами, профилями, библиотекой, комнатами и голосами.
- **Результаты** — [SwipeActivity.java](app/src/main/java/com/example/moviematch/SwipeActivity.java) отправляет оценки, а [MatchesActivity.java](app/src/main/java/com/example/moviematch/MatchesActivity.java) запрашивает готовые совпадения. Серверный расчёт совпадений не входит в Android-проект.

Для самостоятельного развёртывания потребуется совместимый REST API с ресурсами `movies`, `users`, `user_library`, `rooms`, `room_swipes` и `room_matches`. SQL-миграций в репозитории нет. Сборка APK сама по себе не создаёт сервер и не наполняет каталог.

## Сборка и установка

Готового APK в GitHub Releases нет. [Скачайте архив с исходниками](https://github.com/DOMC-spec/MovieMatch/archive/refs/heads/master.zip) или получите код через Git

```powershell
git clone https://github.com/DOMC-spec/MovieMatch.git
Set-Location MovieMatch
```

Для проверенной сборки на Windows использовались JDK 21, Android SDK Platform 36 и Gradle Wrapper 8.13. Версия Android Gradle Plugin в проекте — 8.13.2. В Android Studio откройте каталог с `settings.gradle.kts`, синхронизируйте Gradle и запустите модуль `app` на устройстве или эмуляторе с Android 7.0 или новее (API 24+).

Для сборки из PowerShell укажите пути к JDK и Android SDK в `JAVA_HOME` и `ANDROID_HOME`. Из корня проекта выполните

```powershell
.\gradlew.bat :app:assembleDebug --no-daemon --max-workers=2
```

Установите отладочный APK на один подключённый тестовый эмулятор. Для этого нужны Android SDK Platform-Tools.

```powershell
& "$env:ANDROID_HOME\platform-tools\adb.exe" -e install -t .\app\build\outputs\apk\debug\app-debug.apk
```

Проверены сборка APK, установка, запуск и переключение между регистрацией и входом на эмуляторе Android 16. Проверка выполнялась без сети. Регистрация, загрузка фильмов и совместный подбор с сервером не тестировались.
