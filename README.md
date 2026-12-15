<div align="center">

# 📅 Daygrid

**Трекер привычек с годовой сеткой в стиле GitHub-графа — в приложении и на виджетах главного экрана**

![Platform](https://img.shields.io/badge/platform-Android%208.0%2B-3DDC84?logo=android&logoColor=white)
![Language](https://img.shields.io/badge/Kotlin-2.0-7F52FF?logo=kotlin&logoColor=white)
![UI](https://img.shields.io/badge/UI-Jetpack%20Compose%20%C2%B7%20Material%203-4285F4)
![Stack](https://img.shields.io/badge/stack-Room%20%C2%B7%20Hilt%20%C2%B7%20WorkManager-orange)
![Version](https://img.shields.io/badge/version-0.2.0-green)

</div>

---

**Daygrid** — Android-приложение для отслеживания привычек, где прогресс выглядит как
классическая «таблица коммитов» GitHub: годовая сетка клеток, где каждая клетка — день,
а насыщенность цвета — уровень выполнения. Сетка живёт не только в приложении,
но и в **виджетах на главном экране**.

| Список привычек | Детали: годовая сетка | Создание привычки | Виджеты |
|:---:|:---:|:---:|:---:|
| <img src="design/mockups/screens/screen-01.png" width="200"/> | <img src="design/mockups/screens/screen-03.png" width="200"/> | <img src="design/mockups/screens/screen-06.png" width="200"/> | <img src="design/mockups/screens/screen-09.png" width="200"/> |

> Скриншоты — дизайн-макеты из [`design/mockups/`](design/mockups/), по которым строился реальный UI.

---

## ✨ Возможности (v0.2)

- **Два типа привычек** — «да/нет» (boolean) и «количество» (quantitative) с целью на день.
- **Отметка за 1 тап** — прямо из списка или виджета «Сегодня»; для количественных —
  быстрое добавление фиксированным шагом (quick step, по умолчанию ⅛ от цели).
- **Отметка задним числом** — любой прошлый день можно отметить/разотметить/заполнить;
  будущие дни заблокированы на уровне репозитория, а не только в UI.
- **Годовая сетка** — скользящее окно на год, колонки-недели, месяца-секции со
  «ступенчатыми» краями (как на LeetCode), 5 уровней цвета из палитры привычки.
- **Экран деталей** — статистика в стиле LeetCode (активные дни, макс. и текущая серия),
  переключатель «Месяц/Год», календарь месяца с полосой выбранного дня.
- **Экран «Сегодня»** — прогресс дня и карточки привычек (нижняя навигация Today/Habits).
- **Архив** — привычку можно archived-ить без удаления истории; секция архива сворачивается.
- **Иконки привычек** — каталог из 21 встроенной vector-иконки, выбор при создании/редактировании.
- **5 цветовых палитр** (светлая и тёмная версии каждой), полная поддержка тёмной темы.
- **Локализация** — русский и английский (`values/` + `values-ru/`).
- **Deep links** — `daygrid://habit/{id}` открывает детали привычки (используется виджетами).

### Виджеты (read-only сетка + активный виджет «Сегодня»)

| Виджет | Что показывает | Действия |
|---|---|---|
| **Сетка привычки** (`HabitWidgetProvider`) | Годовая сетка одной привычки, отрисованная в Bitmap | Тап → детали привычки. Состояния: норма / архив / удалена / не настроена |
| **Сегодня** (`TodayWidgetProvider`) | Сводка дня: сколько привычек отмечено + список | Тап по ✓ — отметить, «+» — быстрое добавление, тап по заголовку — открыть приложение |

Виджеты **полупрозрачные** (рендер с альфа-каналом + скрим темы), обновляются моментально
(< 1 с) после отметки, сами сдвигаются после смены суток (`DATE_CHANGED` + `BOOT_COMPLETED`
+ периодический `WidgetRefreshWorker` как подстраховка от Doze/OEM).

---

## 🛠 Технологии

| Слой | Выбор |
|---|---|
| Язык | Kotlin 2.0, JDK 17 |
| UI | Jetpack Compose + Material 3, Navigation Compose |
| DI | Hilt 2.52 (включая `@AndroidEntryPoint` для ресиверов и `@HiltWorker`) |
| БД | Room 2.6.1 (KSP, `exportSchema = true`, схемы в [`app/schemas/`](app/schemas/)) |
| Асинхронность | Coroutines + Flow |
| Привязки виджетов | DataStore Preferences (`widgetId → habitId`) |
| Фон | WorkManager (периодическая подстраховка обновления виджета) |
| Виджеты | RemoteViews + **собственный Bitmap-рендер на Canvas** (без Glance — осознанное решение, см. [SPEC.md](SPEC.md) §2) |
| Тесты | JUnit4 + Robolectric + Room Testing |
| Сборка | AGP 8.13, version catalog (`gradle/libs.versions.toml`) |

`minSdk 26` (Android 8.0 — `java.time` без desugaring), `compileSdk/targetSdk 36`.

---

## 🏛 Архитектура

MVVM + Repository, **без** отдельного use-case слоя (осознанное решение для MVP).
Пакет `domain/` — чистый Kotlin без Android-зависимостей, покрыт юнит-тестами.

```
UI (Compose + ViewModels, StateFlow)
   │ отметки / правки                     ▲ Flow (реактивные запросы)
   ▼                                      │
HabitRepository ──► Room (AppDatabase) ───┘
   │
   │ событие «данные изменились» (SharedFlow)
   ▼
WidgetUpdater ──► GridBitmapRenderer ──► RemoteViews
                  (Canvas → Bitmap,        (виджет = один ImageView)
                   уровень цвета, скрим)
```

Ключевые решения:

- **Виджет — это одна картинка.** Всё содержимое виджета (сетка года, подписи месяцев)
  рисуется `GridBitmapRenderer` на `Canvas` в `Bitmap` и кладётся в один `ImageView`.
  Это обходит ограничения RemoteViews и даёт полный контроль над отступами и месяца-секциями.
- **Палитры — фиксированные ARGB-числа** (`domain/Palettes.kt`), а не Compose `Color`:
  одни и те же значения используются и в Compose UI, и в bitmap-рендере виджета.
- **Единая точка изменений.** Отметка дня идёт только через `HabitRepository`;
  он пишет в Room и публикует событие, по которому `WidgetUpdater` перерисовывает
  все затронутые виджеты.
- **Часы инъектируются** (`core/TimeProvider`) — тесты не зависят от реальной даты.

### Структура проекта

```
app/src/main/java/com/daygrid/app/
├── DaygridApp.kt         # Application: Hilt + Configuration.Provider для WorkManager
├── MainActivity.kt       # единственная Activity (singleTask), deep link daygrid://habit/{id}
├── core/                 # Format (форматирование), TimeProvider (инъекция «часов»)
├── data/
│   ├── db/               # Room: Entities, Daos, AppDatabase (миграции v1→v2 уже в истории)
│   ├── model/            # доменные модели: Habit (type, palette, goal, iconId, quickStep)
│   └── repo/             # HabitRepository (источник истины + события),
│                         # WidgetBindings (widgetId → habitId, DataStore)
├── domain/               # чистая логика: GridCalculator, CellLevel/levelFor,
│                         # Palettes, HabitStatsCalculator (стрики), MonthSections
├── di/                   # Hilt-модули (Room, TimeProvider, репозитории)
├── system/               # DateChangedReceiver, BootReceiver
├── ui/
│   ├── AppNavHost.kt     # маршруты: today, habits, detail/{id}, edit?habitId={id}
│   ├── today/            # экран «Сегодня» (прогресс дня, карточки)
│   ├── habits/           # список + архив
│   ├── detail/           # годовая сетка, Month/Year, MonthCalendar, статистика
│   ├── edit/             # создание/редактирование (тип, палитра, иконка, цель, шаг)
│   ├── configure/        # HabitConfigureActivity — привязка виджета к привычке
│   ├── components/       # MiniSquareGrid, HabitCards, Dialogs, IconCatalog, BottomBar
│   └── theme/
├── widget/               # HabitWidgetProvider, TodayWidgetProvider,
│                         # TodayToggleReceiver, TodayQuickAddReceiver,
│                         # WidgetUpdater, GridBitmapRenderer
└── work/                 # WidgetRefreshWorker (периодическая подстраховка)
```

---

## 🚀 Сборка и запуск

Требования: **Android Studio** (с AGP 8.13 / JDK 17 — встроены) или любой Gradle 8.x + SDK 36.

```bash
git clone https://github.com/shzcdt/myTracker.git
cd myTracker

./gradlew :app:assembleDebug        # собрать APK (app/build/outputs/apk/debug/)
./gradlew :app:testDebugUnitTest    # прогнать юнит-тесты
./gradlew :app:installDebug         # установить на подключённое устройство/эмулятор
```

Либо просто открыть папку в Android Studio и нажать ▶️.
`local.properties` (путь к SDK) генерируется студией автоматически и не коммитится.

## ✅ Тесты

Юнит-тесты (`app/src/test/`, JUnit4 + Robolectric):

| Что | Файлы |
|---|---|
| Расчёт окна сетки, колонок, клеток | `domain/GridCalculatorTest`, `domain/CellLevelTest` |
| Уровни цвета (цель, доли) | `domain/CellLevelTest` |
| Стрики и активные дни | `domain/HabitStatsTest` |
| Месяца-секции | `domain/MonthSectionsTest` |
| DAO и миграции | `data/HabitDaoTest` (Room in-memory) |
| Привязки виджетов | `data/WidgetBindingsTest` |
| Bitmap-рендер виджета | `widget/GridBitmapRendererTest` |
| Каталог иконок | `ui/components/IconCatalogTest` |

---

## 📚 Документация

| Документ | Содержание |
|---|---|
| [SPEC.md](SPEC.md) | Полное утверждённое ТЗ (RU): модель данных, бизнес-правила, жизненный цикл виджетов, критерии приёмки |
| [UX.md](UX.md) | Описание пользовательского опыта по экранам и состояниям (написано на v0.1.5; v0.2 добавил нижнюю навигацию, экран «Сегодня», месяц-календарь и иконки — эти разделы ещё не описаны) |
| [AGENTS.md](AGENTS.md) | Карта проекта для ИИ-ассистентов: команды сборки, архитектура, инварианты и «грабли» |
| [design/mockups/](design/mockups/) | HTML-макеты всех экранов и состояний + PNG-рендеры |

## 🗺 Статус и планы

- ✅ **v0.1 (MVP)** — список, детали с интерактивной годовой сеткой, редактирование,
  виджет-сетка (configure, жизненный цикл), тёмная тема, полировка.
- ✅ **v0.2** — нижняя навигация, экран «Сегодня», месяца-секции и месяц-календарь,
  иконки привычек, quick-add шаг, второй виджет «Сегодня».
- 💡 **Идеи** — селектор периодов, статистика в виджете, годовые итоги
  (варианты B/C в [`design/mockups/ui-variants.html`](design/mockups/ui-variants.html)).

---

<div align="center">

🤖 Если ты ИИ-ассистент и читаешь этот репозиторий — начни с
[**AGENTS.md**](AGENTS.md): там команды сборки, карта модулей и инварианты,
которые нельзя нарушать.

</div>
