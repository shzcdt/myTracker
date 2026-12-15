# AGENTS.md — Guide for AI Assistants

Quick orientation for any AI model (or human) working in this repo.

## What this is

**Daygrid** (`com.daygrid.app`, version **0.2.0**) — an Android habit tracker where
progress is rendered as a GitHub-contribution-graph-style **year grid**, both in-app
(Compose) and on home-screen **widgets** (RemoteViews with a custom Canvas→Bitmap renderer).

Stack: Kotlin 2.0 (JDK 17), Jetpack Compose + Material 3, Room 2.6.1 (KSP), Hilt 2.52,
Coroutines/Flow, DataStore Preferences, WorkManager. `minSdk 26`, `compileSdk/targetSdk 36`.
Architecture: **MVVM + Repository, deliberately no use-case layer**.

All design docs are in **Russian**; code and comments are in English.

## Commands

```bash
./gradlew :app:assembleDebug        # build debug APK
./gradlew :app:testDebugUnitTest    # unit tests (JUnit4 + Robolectric; no instrumented tests)
./gradlew :app:installDebug         # install to connected device/emulator
```

- No `local.properties`? Create it with `sdk.dir=/path/to/Android/Sdk` (Android Studio does this automatically). It is gitignored.
- Dependency versions live in `gradle/libs.versions.toml` (version catalog).
- Room schema exports go to `app/schemas/` — kept in git intentionally.

## Documentation map

| File | Contents |
|---|---|
| `SPEC.md` | Approved full spec (RU): data model, business rules, widget lifecycle, acceptance criteria. **Source of truth for behavior.** |
| `UX.md` | UX walkthrough per screen/state (RU). Written at **v0.1.5** — v0.2 added bottom nav (Today/Habits), Today screen, Month calendar, habit icons, Today widget; those are not in UX.md yet. |
| `README.md` | Overview, screenshots, architecture, build instructions (RU). |
| `design/mockups/` | HTML mockups per screen + rendered PNGs (`screens/`). `ui-variants.html` holds future ideas (period selector, widget stats). |

## Package map (`app/src/main/java/com/daygrid/app/`)

| Package | Role |
|---|---|
| `core/` | `Format` (numbering/date formatting), `TimeProvider` (injectable clock — `SystemTimeProvider` in prod) |
| `data.db/` | Room: `HabitEntity`/`EntryEntity`, `HabitDao`/`EntryDao`, `AppDatabase` (schema v2; migration v1→v2 exists) |
| `data.model/` | Domain models: `Habit` (`type`, `colorSchemeId`, `dailyGoal`, `iconId`, `quickStep`), `HabitType` |
| `data.repo/` | `HabitRepository` — single source of truth; all writes go through it; emits change events via SharedFlow. `WidgetBindings` — widgetId→habitId in DataStore |
| `domain/` | Pure Kotlin (unit-tested, no Android): `GridCalculator` (rolling window/columns/cells), `CellLevel` + `levelFor` (5 levels from value/goal), `Palettes` (fixed ARGB color lists), `HabitStatsCalculator` (streaks), `MonthSections` (staggered month blocks) |
| `di/` | Hilt modules (Room, TimeProvider) |
| `system/` | `DateChangedReceiver`, `BootReceiver` — widget refresh on midnight/reboot |
| `ui/` | Compose: `AppNavHost` (routes `today`, `habits`, `detail/{id}`, `edit?habitId={id}`), screens in `today/ habits/ detail/ edit/ configure/`, shared `components/` (MiniSquareGrid, HabitCards, Dialogs, IconCatalog, BottomBar) |
| `widget/` | `HabitWidgetProvider` (year grid widget), `TodayWidgetProvider` (day summary with toggle/quick-add buttons → `TodayToggleReceiver`/`TodayQuickAddReceiver`), `WidgetUpdater` (builds RemoteViews), `GridBitmapRenderer` (Canvas→Bitmap), `BroadcastExt` (goAsync helpers) |
| `work/` | `WidgetRefreshWorker` — periodic safety net in case `DATE_CHANGED` is delayed by Doze/OEM |

## Data flow

```
UI action ──► HabitRepository ──► Room ──► Flow ──► ViewModel ──► Compose
                     │
                     └─ change event ──► WidgetUpdater ──► GridBitmapRenderer
                                          (Canvas→Bitmap) ──► RemoteViews (one ImageView)
```

Widget↔habit binding is stored in DataStore (`WidgetBindings`), set by
`HabitConfigureActivity` (system widget picker). Tapping the grid widget deep-links
to `daygrid://habit/{id}`.

## Key invariants — do not break

1. **Future dates are rejected at the repository level**, not just in UI. Any new code path that writes entries must go through `HabitRepository`.
2. **Grid widget is read-only**; only the **Today widget** has actions (toggle / quick-add via its receivers). Marking from the Today widget must still go through the repository so widgets stay consistent.
3. **Quantitative entry with empty or 0 value deletes** that day's entry (no data ≠ zero goal).
4. **Palettes are fixed ARGB int lists** `[EMPTY, L1..L4]` (light/dark variants) shared between Compose UI and the bitmap renderer. Do not replace with Compose `Color` objects.
5. **Room `exportSchema = true`.** Any entity change requires a `Migration` + a new exported schema JSON in `app/schemas/` (v1→v2 added `iconId`, `quickStep`).
6. **All user-visible strings** go to `values/strings.xml` + `values-ru/strings.xml` (app is RU/EN localized; RU is the primary audience).
7. **Time comes only from injected `TimeProvider`** so tests are deterministic.
8. Deliberately **not used**: Glance, exact alarms, desugaring, RemoteViews lists (see SPEC §2). Don't introduce them without updating the spec.
9. `tokenFigma.txt` is gitignored and **must never be committed** (contains a token).

## Conventions

- Kotlin code, comments, and git commit messages in English; commit style: `feat:`, `fix:`, `docs:`, `chore:` (see `git log`).
- Version of record: `versionName` in `app/build.gradle.kts` (currently 0.2.0).
- Widgets render translucent bitmaps (ARGB_8888 + theme scrim); initial/preview layouts live in `app/src/main/res/layout/widget_*.xml`.
- `.project`, `.classpath`, `.settings/` are Eclipse/Buildship leftovers — gitignored, don't re-add.
