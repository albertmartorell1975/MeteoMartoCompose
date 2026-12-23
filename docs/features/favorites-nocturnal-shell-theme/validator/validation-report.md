# Validation Report: favorites-nocturnal-shell-theme

> 🟢 **Validator**: `[VALIDATOR · workflow-validator]`
> **Verdict**: `accept`
> **Reviewed SHA (`VALIDATED_SHA`)**: `9d58fc7` (`9d58fc794a374f3784fa433a91e89a6757f14458`)
> **Published Code SHA (`PUBLISHED_CODE_SHA`)**: `f3059e8` *(verified byte-for-byte code-tree parity with `9d58fc7` via `git diff --quiet`)*
> **Mode**: `Full 4-Level` (`complexity: medium`, `UI Involved: yes`, Fast Path = `false`)
> **Spec Contract**: `docs/features/favorites-nocturnal-shell-theme/spec.md`
> **Iteration**: 1 *(after Phase 3A Repair Attempt #1 for `KEY_IS_NIGHT` Process Death restoration)*

---

## 1. 4-Level Validation Matrix

| Validation Level | Status | Summary & Evidence |
| :--- | :---: | :--- |
| **1. Spec Contract, Behavior & Anti-Slop** | `PASS` | All 5 Acceptance Scenarios and `spec.md` §6 items satisfied with real logic (`15` `:app` files, `+615 / -233` lines): `FavoritesScreen` shell driven strictly by current location `isNight` (`AMBIENT_DAY_NIGHT` -> `NightPalette` `#0E1419` without `MmAtmosphericBackdrop`, even under nighttime `ExtremeAlert`), elevated nighttime `FavoriteItem` cards (`surfaceContainerHigh` `#242B30` -> `primaryContainer` `#332B66` + `1.dp` `outlineVariant`), nocturnal inheritance on Empty/Error/Loading/Delete Dialog, and exact "Brisa i Boira" v2 `FastOutSlowInEasing` motion tokens in `FndMotion.kt` & `NavTransitions.kt`. Concise, accurate English KDoc on all modified public/internal contracts; zero dead code, zero speculative wrappers, zero forbidden-zone KDoc. |
| **2. Security & Scope Discipline** | `PASS` | Strict `WIP=1` scope: all `15` changed files match `spec.md` §3 `Expected File Changes` 1:1. `MmNavigation.kt`, `:domain`, `:usecases`, `:data`, `AndroidManifest.xml`, Room schemas, Gradle build scripts, and `72/72` Roborazzi snapshots are untouched. Approved `.jpg` screen mockups were not converted to drawables (`CONSTRAINTS.md` #17). `SavedStateHandle` stores only primitive `Boolean` (`KEY_IS_NIGHT`) — zero secrets, zero PII, zero `TransactionTooLargeException` risk, zero Intent/component export changes. |
| **3. `static-audit`, Compiler/Tests, Architecture, Perf & Memory** | `PASS` | `static-audit.mjs --base feature/favorites-nocturnal-shell-theme` exited `0` (`BLOCKERS=0`, `WARNINGS=2` heuristic false positives on local vars at `CityWeatherViewModel.kt:235,237`, `PITEST_REQUIRED=false`, `SNAPSHOT_VISUAL_AUDIT_REQUIRED=0`). Forced `--rerun-tasks` on all 3 modified test classes (`AppShellStateTest`, `CityForecastUiMapperTest`, `CityWeatherViewModelTest`) passed (`50/50` tasks executed, `0` warnings). Canonical `@compiler` gate (`testPreDebugUnitTest lintPreDebug`) passed (`122/122` `:app` unit tests across `22` suites, `0` failures, `0` Lint issues on the `15` touched files out of `43` pre-existing warnings). `:app:verifyRoborazziPreDebug --no-daemon` passed (`72/72` `unchanged`, `0` `changed`). Architecture/SOLID, Trigger #18 Process Death (`KEY_IS_NIGHT` cold-restore + pure JVM test), Compose Perf (`.drawBehind` draw-phase color read, stable `LazyColumn` key, `drawOwnBackdrop = false`), and Memory/Lifecycle lenses all pass. |
| **4. Runtime, Activity Recreation & Process Death** | `PASS` | Verified live on `emulator-5554` (API 37, pre-installed `app-pre-debug.apk` @ `9d58fc7`): daytime `City (Sunny, Girona)` -> `Favorites` (`DayBaselinePalette` `#F8F9FA`), nighttime `City (Night, Tokyo)` -> `Favorites` (`NightPalette` `#0E1419`, flat canvas, `#1A2025` dark bottom bar, light status/nav bar icons, elevated `Tokyo` dark card + preserved `Girona` sunny card) -> `FavoritesDetail (Night, Tokyo)` -> Back, `Favorites (Night)` -> `FavoritesDetail (Day, Girona)` (`SunnyPalette` + `MmAtmosphericBackdrop` + dark status bar icons) -> Back (`#0E1419` restored), nocturnal `DeleteFavoriteConfirmationDialog` & `FavoriteEmptyState` WCAG AA contrast, static `DayBaselinePalette` `LoginScreen`/`SignUpScreen`, and Probes 4A & 4B (`PID_AFTER != PID_BEFORE`) across `CityWeatherScreen`, `FavoritesScreen` (visually confirming `KEY_IS_NIGHT` dark restoration on frame 1 without composing `CityWeatherScreen`), and `FavoritesDetailScreen` + Back (§3.3). Emulator hygiene & GPS cleanly reset. |

---

## 2. Findings

### 2.1 Blocking Findings (Critical / High / Medium)
No blocking findings identified.

### 2.2 Code & Abstractions To Remove (Anti-Slop)
None — diff is minimal and proportionate (`NavigationEasing`, `CubicBezierEasing`, and `LinearEasing` were cleanly removed with `0` leftover references; `FavoritesScreen` reuses `NavigationShell`'s `animatedShellBackground` via `drawOwnBackdrop = false`).

### 2.3 Follow-ups, Spec-Smell Advisories & Non-Blocking Observations (Low / Out-of-Scope)
- **Class-level KDoc completeness (Phase 3A `Low` note)**: `CityWeatherViewModel.kt#L33` class-level KDoc mentions logout dialog visibility persistence in `SavedStateHandle` without explicitly mentioning `KEY_IS_NIGHT` (property-level KDoc on `CityWeatherViewModel.UiState` at lines `62-66` does document `persistedIsNight` / `SavedStateHandle` accurately).
- **Preview coverage (Phase 3A `Low` note)**: `FavoritesScreenLoadingPreview` (`FavoritesScreen.kt#L357`) covers `DayBaselinePalette` only (while `FavoritesScreenNightSuccessPreview`, `FavoritesScreenNightEmptyPreview`, `FavoritesScreenNightErrorPreview`, and `FavoriteItemNightPreview` cover the nocturnal states).
- **Pre-existing cold-start Firebase Auth main-thread initialization (Out-of-Scope `Low` runtime observation)**: During Probe 4B cold process restarts on the CPU-throttled API 37 emulator, `dumpsys dropbox --print data_app_anr` captured `AccountServiceImpl$authState$1.invokeSuspend(AccountServiceImpl.kt:24)` calling `FirebaseAuth.getInstance()` on the main thread during Splash (`BindApp` + Firebase Auth crypto `<clinit>` took ~20–25s under emulator CPU load, causing an input-dispatch ANR when back input arrived before the first frame drew; zero frames belonged to `favorites-nocturnal-shell-theme`). Offloading `AccountServiceImpl.authState` collection onto `Dispatchers.IO` via `.flowOn(...)` is recommended as a separate out-of-scope follow-up.

---

## 3. Security Assessment Summary
* **Status**: `No issues found`
* **Details**: Diff is strictly confined to `:app` presentation & navigation (`15` files). Zero changes to `AndroidManifest.xml`, exported components, Intents, `PendingIntent`s, authentication/token storage, Room queries, deep link URI parsing, `BuildConfig`, or Gradle dependencies. `CityWeatherViewModel` stores only a primitive `Boolean` (`KEY_IS_NIGHT = "city_forecast_is_night"`) in `SavedStateHandle` and removes it on daytime `Success`, `NeedsLocation`, `Error`, and `onLogOutClicked()` — zero secrets, zero PII, zero `TransactionTooLargeException` exposure.

---

## 3.1 Per-Test Value & Falsifiability Audit

*Test Budget check*: **`0` net new `@Test` methods** (`ADDED_TESTS=0`); 3 existing pure JVM test classes strengthened in-place, each strictly within the `<= 3/class` cap (zero MockK, zero Robolectric).

| `@Test` | Subject & Real Complexity | Production Line That Breaks If Inverted | Verdict |
| :--- | :--- | :--- | :---: |
| `AppShellStateTest.resolveConfig and tab selection map current forecast favorite detail favorites list and other routes` | Multi-branch `ShellPaletteSource` resolution (`AMBIENT_DAY_NIGHT` for `FavoritesList`), `showAtmosphericBackdrop` across all 5 destinations, and `resolveShellPalette(...)` across all 5 sources (proving nighttime `ExtremeAlert` maps `Favorites` to `NightPalette`, daytime maps to `DayBaselinePalette`, and `STATIC_DAY_BASELINE` ignores `isCurrentLocationNight = true`). | `AppShellState.kt#L46-L56` (`showAtmosphericBackdrop`), `#L95` (`AMBIENT_DAY_NIGHT`), and `#L142-L152` (`resolveShellPalette`). | `KEEP` |
| `AppShellStateTest.shell loading and dashboard transition kind isolate active route loading and distinguish detail push pop from tab fade` | Multi-branch loading overlay isolation verifying `isShellLoading(AMBIENT_DAY_NIGHT, true, true) == false` so current-location or detail loads never block `FavoritesScreen`. | `AppShellState.kt#L155-L166` (`isShellLoading` `AMBIENT_DAY_NIGHT` branch). | `KEEP` |
| `CityForecastUiMapperTest.map enforces palette precedence and restricts ExtremeAlert strictly to current location` | Precedence decoupling: proves `CityForecastUiModel.isNight` preserves raw `city.isNight` independently of `ExtremeAlert` palette override across 9 day/night/alert/favorite combinations. | `CityForecastUiMapper.kt#L40` (`isNight = city.isNight`). | `KEEP` |
| `CityWeatherViewModelTest.current location mode is passive preserves loading across Room emissions recovers from GPS and persists logout dialog` | State-machine transitions & `SavedStateHandle` cold-restore invariants confirming `UiState.isNight == false` on fresh `Initial`, daytime `Success`, `NeedsLocation`, `Error`, and recreated ViewModel. | `CityWeatherViewModel.kt#L81-L87` (`UiState.isNight`) and `#L279-L290` (`createInitialState` / `persistIsNight`). | `KEEP` |
| `CityWeatherViewModelTest.startMonitoring activates after load defers notified until delivery drains stale events and resets` | Nighttime `ExtremeAlert` decoupling (`palette == ExtremeAlertPalette` while `isNight == true`), Trigger #18 `SavedStateHandle` Process Death restoration (`content == Initial`, `palette == DayBaselinePalette`, `isNight == true`), and `KEY_IS_NIGHT` removal on daytime recovery, `onLogOutClicked()`, and `NeedsLocation`. | `CityWeatherViewModel.kt#L81-L87`, `#L151-L159` (`onLogOutClicked`), `#L235-L253` (`startMonitoring`), `#L540-L561` (`observeCurrentCity`), `#L576` (`clearCurrentCityObservation`). | `KEEP` |

---

## 3.2 Verification & Edge-Case Audit (SHA `9d58fc7` -> `f3059e8`)

| Check / Mechanical Trace Probed | Verification Type | Result | Concise Evidence |
| :--- | :---: | :---: | :--- |
| `static-audit.mjs --base feature/favorites-nocturnal-shell-theme` | `Executed` | `PASS` | `STATIC_AUDIT_STATUS=PASS`, `HEAD_SHA=9d58fc7`, `FILES_AUDITED=15`, `ADDED_LINES=615`, `ADDED_TESTS=0`, `BLOCKERS=0`, `WARNINGS=2` (verified false positives on local vars at `CityWeatherViewModel.kt:235,237`), `PRE_EXISTING_INFO=0`, `PITEST_REQUIRED=false`, `SNAPSHOT_VISUAL_AUDIT_REQUIRED=0`, `ROOM_MIGRATION_CHANGED=false`. |
| `[Phase 3A · Trace 1 — Untouched-Caller Ripple Trace]` | `Inspected` | `PASS` | Carried from Phase 3A (`CLEAN` @ `9d58fc7`) & independently verified: all 6 `CityForecastUiModel` call sites updated (`CityForecastUiMapper`, `MmWeatherInfo`, `CityWeatherScreen`, `FavoritesDetailScreen`, `FavoritesScreen`, `FavoriteItem`); all `ShellPaletteSource` `when` switches exhaustive; `Navigation.kt:112,126-131,173-177,201` aligned; every `CityWeatherViewModel.UiState` & `KEY_IS_NIGHT` write/removal path synchronized; `FavoritesContent` drops hardcoded `DayBaselinePalette` and receives `drawOwnBackdrop = false` from `FavoritesScreen`; `FavoriteItem` elevates `NightPalette` cards (`surfaceContainerHigh` `#242B30` -> `primaryContainer` `#332B66`); `0` remaining references to `FndMotion.NavigationEasing`; `MmNavigation.kt` untouched. |
| `[Phase 3A · Trace 2 — SDK Callback & Failure-Path Trace]` | `Inspected` | `PASS` | Carried from Phase 3A (`CLEAN` @ `9d58fc7`) & independently verified: `Navigation.kt:95-198` guards `dashboardEntry`/`favoriteDetailEntry` against `Lifecycle.State.DESTROYED`; `SystemBarAppearanceEffect(isLight = MeteoMartoTheme.colors.isLight)` updates status & nav bar icons; `HighTemperatureAlert` deep link (`AppState.kt:122-133`) keeps `EXTREME_ALERT` while nighttime `ExtremeAlert` still resolves `Favorites` to `NightPalette` via `isNight == true`; `readCurrentConnectivity`/`fallbackToCachedCity` rethrow `CancellationException`; offline/GPS/permission/DB error/logout paths cleanly clear `KEY_IS_NIGHT`. |
| `[Phase 3A · Trace 3 — State/Data Continuity & Preview Trace]` | `Inspected` | `PASS` | Carried from Phase 3A (`CLEAN` @ `9d58fc7`) & independently verified: Probe 4A retains `SubGraphs.Dashboard`-scoped `CityWeatherViewModel`; Probe 4B restores `KEY_IS_NIGHT` into `persistedIsNight` on `CityContent.Initial` (keeping `Favorites` dark immediately on frame 1 and across `FavoritesDetail -> Back`, with zero eager coroutines in `init`, and `DayBaselinePalette` on fresh cold start/day/error/logout); `animatedShellBackground.value` read strictly inside `.drawBehind`; all 7 `FavoritesScreen` previews and both `FavoriteItem` previews wrap explicitly in `MeteoMartoTheme` with Coil preview handlers. |
| Uncached modified unit tests (`.\gradlew.bat :app:testPreDebugUnitTest --tests "...AppShellStateTest" --tests "...CityForecastUiMapperTest" --tests "...CityWeatherViewModelTest" --rerun-tasks`, JDK 21) | `Executed` | `PASS` | `BUILD SUCCESSFUL in 1m 6s` (`50/50` actionable tasks executed, `0` compilation warnings). |
| Canonical `@compiler` gate (`.\gradlew.bat testPreDebugUnitTest lintPreDebug --parallel --build-cache --configuration-cache`, JDK 21) | `Executed` | `PASS` | `BUILD SUCCESSFUL in 56s`; `122/122` `:app` unit tests across `22` XML suites (`0` failures, `0` errors); `lint-results-preDebug.xml` inspected: `0` issues on any of the `15` touched files (`43` pre-existing project warnings). |
| Roborazzi Design System parity (`.\gradlew.bat :app:verifyRoborazziPreDebug --no-daemon`, JDK 21) | `Executed` | `PASS` | `BUILD SUCCESSFUL in 1m 20s`; `app/build/test-results/roborazzi/preDebug/results-summary.json` confirmed `total: 72, recorded: 0, added: 0, changed: 0, unchanged: 72`. |
| Scoped PITest (`PITEST_REQUIRED=false`) | `N/A` | `N/A` | `SKIPPED` — `static-audit.mjs` manifest reported `PITEST_REQUIRED=false` (`0` pure-JVM `:domain`/`:usecases`/`:data` files modified). |
| Level 4 Scenario 3 — Daytime `City (Sunny, Girona)` -> `Favorites` (`DayBaselinePalette`) | `Executed` | `PASS` | Visually verified on `emulator-5554`: flat `#F8F9FA` shell canvas, dark `#1A1C1E` `"Ciutats Favorites"` title & dark status bar icons, `#ECEFF3` light bottom bar, warm `SunnyPalette` `Girona` card preserved. |
| Level 4 Scenario 1 & 5 — Nighttime `City (Night, Tokyo)` -> `Favorites (Night)` -> `FavoritesDetail (Night & Day)` -> Back & Static Auth | `Executed` | `PASS` | Switched emulator GPS to Tokyo (`139.6917 35.6895`, live nighttime `6.6°C`, `pluja intensa`). Visually verified `City (Night)` -> `Favorites (Night)` (flat `#0E1419` canvas without atmospheric glow, light status/nav bar icons, `#1A2025` bottom bar, elevated `Tokyo` dark card + preserved `Girona` sunny card) -> `FavoritesDetail (Night, Tokyo)` (`NightPalette` + `MmAtmosphericBackdrop`) -> Back -> `FavoritesDetail (Day, Girona)` (`SunnyPalette` + `MmAtmosphericBackdrop` + dark status bar icons) -> Back (`#0E1419` restored); verified static `DayBaselinePalette` on `LoginScreen`. |
| Level 4 Scenario 4 — Nocturnal `DeleteFavoriteConfirmationDialog` & `FavoriteEmptyState` | `Executed` | `PASS` | Visually verified on `emulator-5554`: `DeleteFavoriteConfirmationDialog` inherits dark `NightPalette` surface, crisp white text, `#9D8DF1` cancel, `#26303A` pill confirm; `FavoriteEmptyState` inherits `#0E1419` canvas, `#332B66` heart circle, high-contrast light text. |
| Read-only worktree & emulator hygiene verification | `Executed` | `PASS` | `git rev-parse HEAD` = `9d58fc794a374f3784fa433a91e89a6757f14458`, `git status --porcelain` empty; `run-probe.mjs --reset-only --device=emulator-5554` confirmed `HYGIENE_RESET: always_finish_activities=0 | Night mode: no`; emulator GPS restored to Girona (`2.8214 41.9794`). |

---

## 3.3 Level 4 Process Death & Recreation Matrix

| Screen / Destination & Active State | Probe 4A (Activity Recreation) | Probe 4B (LMK `am kill` + Recents) | Logcat & Restored UI Evidence |
| :--- | :---: | :---: | :--- |
| `CityWeatherScreen` (`DashboardScreens.CityForecast(null)`) displaying nocturnal `"Tokyo"` (`NightPalette`) | `PASS` (`PID 6889 -> 6889`) | `PASS` (`PID 8173 -> killed=true -> 8464`; also `6889 -> 7800`) | `0` crashes (`AndroidRuntime:E` / `JavaBinder:E` clean on `MeteoMartoCompose`). Restored `"Tokyo"`, `"pluja intensa"`, `"Temperatura: 6,5°C"`, `"Meteo Marto"` TopAppBar, `"Elimina de favorites"` FAB, bottom nav bar, and `NightPalette` once fresh one-shot `emu geo fix` arrived after cold start. |
| `FavoritesScreen` (`DashboardScreens.Favorites`) nocturnal shell listing `"Tokyo"` | `PASS` (`PID 8464 -> 8464`) | `PASS` (`PID 8464 -> killed=true -> 8829`; also `8829 -> 9111`) | `0` crashes. Restored `"Ciutats Favorites"`, `"Tokyo"` (`"pluja intensa"`, `"6,5°C"`), bottom nav bar (`Favorites` selected), AND visually verified full `NightPalette` (`#0E1419`) + light status bar icons + `#1A2025` bottom nav bar preserved on frame 1 via `KEY_IS_NIGHT` without ever composing `CityWeatherScreen`. |
| `FavoritesDetailScreen` (`DashboardScreens.CityForecast("Tokyo")`) non-root nocturnal detail + Back to `FavoritesScreen` | `PASS` (`PID 9111 -> 9111`) | `PASS` (`PID 9111 -> killed=true -> 9488`) | `0` crashes. Restored non-root route via `"cityName"` `SavedStateHandle` (`"Temps de la ciutat"`, `"Enrere"`, `"Tokyo"`, `"pluja intensa"`, `"Temperatura: 6,5°C"`, `NightPalette`), and tapping `"Enrere"` popped cleanly back to nocturnal `FavoritesScreen` retaining `#0E1419` via `KEY_IS_NIGHT`. |

---

**VERDICT: ACCEPT**


---

# PR Review Round #1 Validation (`review-fix` on PR #55)

> 🟢 **Validator**: `[VALIDATOR · workflow-validator]`
> **Verdict**: `accept`
> **Reviewed SHA (`VALIDATED_SHA`)**: `6492271` (`649227117840d7765f850bc15ea209af9ded2bbf`)
> **Published Code SHA (`PUBLISHED_CODE_SHA`)**: `1b3ba7c` *(verified byte-for-byte code-tree parity with `6492271` via `git diff --quiet`)*
> **Mode**: `Full 4-Level` (`review-fix` Round #1; Fast Path = `false`)
> **Review Brief**: `docs/features/favorites-nocturnal-shell-theme/validator/pr-review.md` (`## PR Review Round #1`)

## Round #1 Verification & Edge-Case Audit (`6492271` -> `1b3ba7c`)

| Check / Mechanical Trace Probed | Verification Type | Result | Concise Evidence |
| :--- | :---: | :---: | :--- |
| `static-audit.mjs --base feature/favorites-nocturnal-shell-theme` | `Executed` | `PASS` | `FILES_AUDITED=5`, `ADDED_LINES=28`, `ADDED_TESTS=0`, `BLOCKERS=0`, `WARNINGS=0`, `PRE_EXISTING_INFO=0`, `PITEST_REQUIRED=false`, `SNAPSHOT_VISUAL_AUDIT_REQUIRED=0`, `ROOM_MIGRATION_CHANGED=false`. |
| Forced `--rerun-tasks` (`AppShellStateTest`, `CityWeatherViewModelTest`) + `@compiler` gate (JDK 21) | `Executed` | `PASS` | `--rerun-tasks` `BUILD SUCCESSFUL` (`50 executed`); canonical `testPreDebugUnitTest lintPreDebug` `BUILD SUCCESSFUL` (`122/122` tests, `0` lint issues on touched files, `72/72` Roborazzi parity unchanged). |
| `[Phase 3A · Trace 1 — Untouched-Caller Ripple Trace]` | `Inspected` | `PASS` | Verified all callers of `AppShellState.resolveShellPalette` & `CityWeatherViewModel.onLogOutClicked()`; `DetailContent.Initial` preserves ambient `NightPalette`/`DayBaselinePalette` over transparent scaffold while `Success`/`Error` resolve detail/day palette; `ShellFavoriteFab` hides immediately on logout. |
| `[Phase 3A · Trace 2 — SDK Callback & Failure-Path Trace]` | `Inspected` | `PASS` | `AccountServiceImpl.signOut()` triggers `WorkScheduler.cancelAllWork()` with no Room writes; `content = CityContent.Initial` guards `startMonitoring()` & `onFavoriteClicked()`; `FavoritesDetailViewModel.loadCityWeather()` transitions cleanly to `Error` on failure. |
| `[Phase 3A · Trace 3 — State/Data Continuity & Preview Trace]` | `Inspected` | `PASS` | Cold restore on `FavoritesDetail` at night preserves `NightPalette` during `DetailContent.Initial` via `KEY_IS_NIGHT`; logout clears `KEY_LOGOUT_DIALOG_VISIBLE`, `KEY_IS_NIGHT`, and live `isNight`; all previews untouched. |
| Level 4 Live Verification (`emulator-5554`, API 37, Round #1 APK) | `Executed` | `PASS` | Mid-transition screenshot confirmed pure `#0E1419` `NightPalette` during `DetailContent.Initial` (zero white flash); Probe 4A & 4B `PASS` on `FavoritesDetailScreen` (`PID 11383 -> 12022`) + Back to nocturnal `FavoritesScreen` on frame 1 and on `FavoritesScreen` (`PID 12022 -> 12442`); nocturnal `Logout` -> `LoginScreen` (`DayBaselinePalette`) verified; `0` crashes, `0` new DropBox ANRs during Round #1 testing. |

## Round #1 Findings Resolved
- **Finding #1 (`Navigation.kt:131` + `AppShellState.kt:155`)**: Ambient `NightPalette`/`DayBaselinePalette` preserved while `FavoritesDetailViewModel` is `DetailContent.Initial` (`AppShellStateTest` strengthened).
- **Finding #2 (`CityWeatherViewModel.kt:153`)**: `onLogOutClicked()` resets live `content = CityContent.Initial` (`CityWeatherViewModelTest` strengthened to assert `isNight == false` on the live instance).
- **Finding #3 (`docs/navigation-shell.md:118`)**: Documented `forwardSlide` (`30%` enter / `15%` exit) vs. inverted `popSlide` (`15%` enter / `30%` exit) slide fractions in Stage 4 consolidation.

**ROUND #1 VERDICT: ACCEPT**
