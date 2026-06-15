# 📱 StudentMobile — Мобильное приложение студента для образовательной платформы

StudentMobile — это Android-приложение для студентов образовательной платформы, разработанное на Kotlin с использованием Jetpack Compose. Приложение предоставляет удобный интерфейс для доступа к учебным материалам, прохождения курсов, выполнения заданий и общения с преподавателями.

## ✨ Возможности

### Авторизация
- Вход в систему по email и паролю
- Сохранение сессии пользователя
- Обработка ошибок аутентификации

### Дашборд
- Статистика обучения: количество курсов, прогресс уроков, выполненные задания
- Общий процент завершения обучения
- Навигация по всем разделам приложения

### Учебные материалы
- Просмотр курсов, сгруппированных по модулям
- Детальный просмотр уроков с поддержкой текстового и видео контента
- Отслеживание прогресса прохождения уроков
- Отметка уроков как пройденных
- Фильтрация по курсам и поиск по названию

### Задания и тесты
- Список всех заданий с отображением статуса
- Фильтрация по статусу: новые, отправленные, проверенные
- Статистика по заданиям: общее количество, средний балл
- Детальный просмотр задания с вопросами
- Поддержка разных типов вопросов:
  - Одиночный выбор
  - Множественный выбор
  - Открытый ответ
- Отправка ответов на сервер
- Восстановление ранее введённых ответов

### Сообщения
- Список диалогов с преподавателями
- Отображение непрочитанных сообщений
- Чат в реальном времени с автоматическим опросом
- Отметка сообщений как прочитанных
- Отображение времени последнего сообщения

### Уведомления
- Список системных уведомлений
- Счётчик непрочитанных уведомлений

## 🛠 Технологический стек

- **Язык**: Kotlin
- **UI Framework**: Jetpack Compose
- **Архитектура**: MVVM (Model-View-ViewModel)
- **Сетевой слой**:
  - Retrofit2 + OkHttp3
  - Gson для сериализации JSON
  - Логирование HTTP запросов
- **Асинхронность**: Kotlin Coroutines + Flow
- **Навигация**: Jetpack Compose Navigation
- **Управление состоянием**: StateFlow + ViewModel
- **Хранение сессии**: SharedPreferences (SessionManager)
- **SSL**: Поддержка самоподписанных сертификатов для разработки
- **Бэкенд**: ServerTeacher API (ASP.NET Core)

## 📁 Структура проекта

```
com.example.studentmobile/
├── Data/
│   ├── API/
│   │   ├── ApiService.kt              — Интерфейс Retrofit с эндпоинтами
│   │   ├── RetrofitClient.kt          — Конфигурация HTTP клиента
│   │   ├── AssignmentRepository.kt    — Репозиторий заданий
│   │   ├── AuthRepository.kt          — Репозиторий аутентификации
│   │   ├── CourseRepository.kt        — Репозиторий курсов
│   │   ├── LessonRepository.kt        — Репозиторий уроков
│   │   ├── LessonProgressRepository.kt — Репозиторий прогресса
│   │   ├── MessageRepository.kt       — Репозиторий сообщений
│   │   ├── NotificationRepository.kt  — Репозиторий уведомлений
│   │   └── SubmissionRepository.kt    — Репозиторий отправленных работ
│   ├── Model/
│   │   ├── Assignment.kt              — Модель задания
│   │   ├── Course.kt                  — Модель курса
│   │   ├── Lesson.kt                  — Модель урока
│   │   ├── LessonProgress.kt          — Модель прогресса
│   │   ├── LoginRequest.kt            — Модель запроса входа
│   │   ├── Message.kt                 — Модель сообщения
│   │   ├── Module.kt                  — Модель модуля
│   │   ├── Notification.kt            — Модель уведомления
│   │   ├── Question.kt                — Модель вопроса
│   │   ├── Submission.kt              — Модель отправленной работы
│   │   └── User.kt                    — Модель пользователя
│   ├── Repository/
│   │   └── Result.kt                  — Обёртка для результатов
│   └── SessionManager.kt              — Управление сессией
├── Domain/
│   └── State/
│       └── AuthState.kt               — Состояния аутентификации
├── Navigation/
│   ├── AppNavHost.kt                  — Навигационный граф
│   └── NavigationRoutes.kt            — Маршруты навигации
└── Presentation/
    ├── Screen/
    │   ├── SplashScreen.kt            — Заставка
    │   ├── AuthScreen.kt              — Экран входа
    │   ├── MainScreen.kt              — Главный экран (дашборд)
    │   ├── LessonsScreen.kt           — Экран уроков
    │   ├── LessonDetailScreen.kt      — Детальный просмотр урока
    │   ├── AssignmentsScreen.kt       — Экран заданий
    │   ├── AssignmentDetailScreen.kt  — Выполнение задания
    │   └── MessagesScreen.kt          — Экран сообщений
    └── ViewModel/
        ├── AuthViewModel.kt           — Авторизация
        ├── MainViewModel.kt           — Дашборд
        ├── LessonsViewModel.kt        — Уроки
        ├── LessonDetailViewModel.kt   — Детали урока
        ├── AssignmentsViewModel.kt    — Задания
        ├── AssignmentDetailViewModel.kt — Выполнение задания
        └── MessagesViewModel.kt       — Сообщения
```

## 🔄 Архитектура

Приложение построено по паттерну **MVVM** с однонаправленным потоком данных:

1. **UI (Compose)** отправляет события во **ViewModel**
2. **ViewModel** вызывает методы репозиториев
3. **Repository** выполняет HTTP-запросы через **Retrofit**
4. Результат оборачивается в `Result<T>` (Loading, Success, Error)
5. **ViewModel** обновляет **StateFlow**
6. **UI** реагирует на изменения и перерисовывается

### Слои абстракции

- **Data** — работа с сетью через Retrofit, модели данных, репозитории
- **Domain** — бизнес-логика (состояния аутентификации)
- **Presentation** — UI компоненты (Compose экраны) и ViewModel

## 🚀 Начало работы

### Предварительные требования

- Android Studio Ladybug (2024.2.1) или новее
- JDK 17 или новее
- Min SDK 24 (Android 7.0)
- Target SDK 34 (Android 14)
- ServerTeacher API должен быть запущен

### Установка

1. Клонируйте репозиторий

```
git clone https://github.com/Mamblz/StudentMobile.git
cd StudentMobile
```

2. Откройте проект в Android Studio

Дождитесь завершения синхронизации Gradle и загрузки зависимостей.

3. Настройте URL API

Отредактируйте базовый URL в файле `Data/API/RetrofitClient.kt`:

```kotlin
private const val BASE_URL = "https://10.0.2.2:7113/"
```

- `10.0.2.2` — специальный адрес для доступа к localhost с Android эмулятора
- Для физического устройства используйте IP-адрес компьютера в локальной сети

4. Запустите приложение

Нажмите **Run** (Shift + F10) в Android Studio и выберите эмулятор или физическое устройство.

## 📡 API Эндпоинты

Приложение взаимодействует со следующими эндпоинтами ServerTeacher API:

### Аутентификация

| Метод | Эндпоинт | Описание |
|-------|----------|----------|
| POST | /login | Вход в систему |

### Курсы

| Метод | Эндпоинт | Описание |
|-------|----------|----------|
| GET | /courses | Все курсы |
| GET | /courses/group/{groupId} | Курсы группы |
| GET | /courses/student/{studentId} | Курсы студента |

### Модули и уроки

| Метод | Эндпоинт | Описание |
|-------|----------|----------|
| GET | /courses/{courseId}/modules | Модули курса |
| GET | /modules/{moduleId}/lessons | Уроки модуля |

### Задания

| Метод | Эндпоинт | Описание |
|-------|----------|----------|
| GET | /courses/{courseId}/assignments | Задания курса |
| GET | /assignments/{assignmentId}/questions | Вопросы задания |
| GET | /students/{studentId}/submissions | Ответы студента |
| POST | /submissions | Отправить ответ |
| PUT | /submissions | Обновить ответ |

### Прогресс

| Метод | Эндпоинт | Описание |
|-------|----------|----------|
| GET | /students/{studentId}/lesson-progress | Прогресс студента |
| POST | /progress | Обновить прогресс |

### Сообщения

| Метод | Эндпоинт | Описание |
|-------|----------|----------|
| GET | /users/{userId}/conversations | Список диалогов |
| GET | /messages/conversation/{user1Id}/{user2Id} | Переписка |
| POST | /messages | Отправить сообщение |
| PUT | /messages/conversation/{userId}/{otherUserId}/read | Отметить прочитанными |

### Уведомления

| Метод | Эндпоинт | Описание |
|-------|----------|----------|
| GET | /users/{userId}/notifications | Уведомления пользователя |

## 📊 Дашборд

Главный экран отображает сводную статистику:

- **Курсы**: Количество доступных курсов
- **Уроки**: Пройдено уроков из общего количества
- **Прогресс**: Общий процент завершения обучения
- **Задания**: Выполнено заданий из общего количества

## 📝 Типы вопросов в заданиях

| Тип | Описание | Интерфейс |
|-----|----------|-----------|
| single | Одиночный выбор | RadioButton |
| multiple | Множественный выбор | CheckBox |
| open | Открытый ответ | TextField |

Ответы сохраняются в формате JSON:

```json
{
  "answers": [
    {
      "questionId": 1,
      "type": "single",
      "selectedOption": 2
    },
    {
      "questionId": 2,
      "type": "multiple",
      "selectedOptions": [1, 3]
    },
    {
      "questionId": 3,
      "type": "open",
      "answer": "Текст ответа"
    }
  ]
}
```

## 🔐 Безопасность

### SSL сертификаты

Для разработки используется небезопасное доверие ко всем сертификатам:

```kotlin
.hostnameVerifier { _, _ -> true }
.sslSocketFactory(sslContext.socketFactory, trustAllCerts[0] as X509TrustManager)
```

> **Внимание!** Для production-сборки необходимо использовать валидный SSL сертификат и удалить небезопасные настройки.

## 📦 Зависимости

Основные зависимости из `build.gradle.kts`:

```kotlin
// Jetpack Compose
implementation("androidx.compose.ui:ui")
implementation("androidx.compose.material3:material3")
implementation("androidx.compose.ui:ui-tooling-preview")
implementation("androidx.navigation:navigation-compose")

// Retrofit
implementation("com.squareup.retrofit2:retrofit:2.9.0")
implementation("com.squareup.retrofit2:converter-gson:2.9.0")
implementation("com.squareup.okhttp3:okhttp:4.12.0")
implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")

// Coroutines
implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")

// Lifecycle
implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.7.0")
implementation("androidx.lifecycle:lifecycle-runtime-compose:2.7.0")
```

## 🧪 Тестирование

Для тестирования на эмуляторе:

1. Убедитесь, что ServerTeacher API запущен на `https://localhost:7113`
2. Эмулятор автоматически перенаправляет `10.0.2.2` на `localhost` хоста
3. При использовании HTTP вместо HTTPS измените `BASE_URL` на `http://10.0.2.2:5000`

Для тестирования на физическом устройстве:

1. Подключите устройство к той же Wi-Fi сети, что и компьютер с API
2. Узнайте IP-адрес компьютера (например, `192.168.1.100`)
3. Измените `BASE_URL` на `https://192.168.1.100:7113`

## 🗺️ Навигация

| Экран | Маршрут | Описание |
|-------|---------|----------|
| SplashScreen | splash | Заставка при запуске |
| AuthScreen | auth | Экран входа |
| MainScreen | main | Главный дашборд |
| LessonsScreen | courses | Список уроков |
| LessonDetailScreen | lesson_detail/{lessonId} | Детальный урок |
| AssignmentsScreen | assignments | Список заданий |
| AssignmentDetailScreen | assignment_detail/{assignmentId} | Выполнение задания |
| MessagesScreen | messages | Сообщения и чаты |

## ⚠️ Важные замечания

- **Polling сообщений**: Используется опрос каждые 5 секунд для чата и 30 секунд для списка диалогов
- **Сохранение ответов**: Ответы на задания сохраняются локально в StateFlow и отправляются на сервер при нажатии кнопки "Отправить"
- **Восстановление ответов**: При повторном открытии задания ранее введённые ответы восстанавливаются из JSON
- **Оффлайн-режим**: При недоступности сервера прогресс уроков и ответы сохраняются локально

## 🔗 Связанные проекты

- [ServerTeacher API](https://github.com/Mamblz/ServerTeacher) — Бэкенд API на ASP.NET Core
- [ClientTeacher](https://github.com/Mamblz/ClientTeacher) — Десктопное приложение для преподавателей

## 🤝 Участие в разработке

Мы приветствуем ваш вклад в проект!

1. Сделайте форк репозитория
2. Создайте ветку для вашей функции (`git checkout -b feature/новая-фича`)
3. Зафиксируйте изменения (`git commit -m 'Добавил новую фичу'`)
4. Отправьте изменения в ветку (`git push origin feature/новая-фича`)
5. Откройте Pull Request

## 🙏 Благодарности

- JetBrains за Kotlin
- Google за Jetpack Compose и Android
- Square за Retrofit и OkHttp
