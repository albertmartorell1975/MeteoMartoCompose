# Validation Report: city-startup-cache-first-loading

> 🟢 **Validator**: `[VALIDATOR · workflow-validator]`
> **Verdict**: `accept`
> **Reviewed SHA**: `e8667c3` (`e8667c3178b269b6109c433146f9e43fe0ab7000`)
> **Published Code SHA**: `b829edb` *(code-tree parity verified against `e8667c3`)*
> **Mode**: `Full 4-Level`
> **Spec Contract**: `docs/features/city-startup-cache-first-loading/spec.md`
> **Iteration**: 1 *(after Phase 3A fail-fast Repair #1 on `MainActivity.kt`)*

---

## 1. 4-Level Validation Matrix

| Validation Level | Status (`PASS` / `FAIL` / `SKIPPED` / `FAST-PATH`) | Summary & Evidence |
| :--- | :---: | :--- |
| **1. Spec Contract, Behavior & Anti-Slop** | `PASS` | All 6 `Given / When / Then` Acceptance Scenarios verified with real logic (cache-first SWR with Option A `LinearProgressIndicator` & active Favorite FAB, empty-DB blocking `MmLoadingOverlay`, manual `onRefresh()` blocking overlay preserved, permissions/GPS/offline/timeout/non-connectivity/mid-refresh logout invariants, `KEY_IS_NIGHT` Process Death `NightPalette` continuity, deferred `ExtremeAlert`, and 200 ms `MainActivity` Splash fade-out). Proportionate 5-file diff (`+499 / -33`); zero speculative abstractions; concise accurate KDoc on `CityWeatherViewModel`, `UiState`, and `onStart()` with zero forbidden-zone KDoc. |
| **2. Security & Scope Discipline** | `PASS` | Strict `WIP=1` scope matching `spec.md` (`MainActivity.kt`, `CityWeatherViewModel.kt`, `CityWeatherScreen.kt`, `CityWeatherStartupCacheTest.kt`, `CityWeatherViewModelTest.kt`); `:domain`, `:data`, `:usecases`, `AppShellState.kt`, `Navigation.kt`, `values-night/`, `ui/designsystem/**`, `strings.xml`, and `snapshots/**` untouched. `MainActivity` deep-link sanitization (`AlertDeepLinkValidator`), `android:exported`, and `SavedStateHandle` keys (`KEY_IS_NIGHT`, `KEY_LOGOUT_DIALOG_VISIBLE`) are secure with zero secrets/PII. |
| **3. `static-audit`, Compiler/Tests, Architecture, Perf & Memory** | `PASS` | `static-audit.mjs` `PASS` (`0` blockers, `4` benign warnings verified by inspection, `ADDED_TESTS=3`, `PITEST_REQUIRED=false`, `SNAPSHOT_VISUAL_AUDIT_REQUIRED=0`, `ROOM_MIGRATION_CHANGED=false`). JDK 21 (`jbr-21.0.11`) verified `testPreDebugUnitTest lintPreDebug` (`BUILD SUCCESSFUL`, `0` Lint issues on touched files), targeted `--rerun` on `CityWeatherStartupCacheTest` (`3/3`) & `CityWeatherViewModelTest` (`3/3`), and `:app:verifyRoborazziPreDebug --rerun` (`72/72` snapshots, `0` PNG diffs). Passive Initialization, main-safe Room read, `CancellationException` rethrow, Process Death (#18), Compose Perf, and Memory/Lifecycle checks all pass. |
| **4. Runtime, Activity Recreation & Process Death** | `PASS` | Executed on active `emulator-5554` (API 37) with `e8667c3` APK. Verified live `NightPalette` cold start (`Horinouchi`, non-blocking `ProgressBar` `"Carregant"` at `[0,231][1080,268]` with `0px` vertical shift, `"Actualitza la previsió"` disabled during `isRefreshing`, Favorite FAB active), live manual refresh (`1,8°C -> 1,5°C`), and full Probes 4A & 4B (`PID_AFTER != PID_BEFORE`) across all 4 destinations/states (§3.3) with `0` crashes, `0` new ANRs, and final `--reset-only` hygiene verified (`always_finish_activities=0 \| Night mode: no`). |

---

## 2. Findings

### 2.1 Blocking Findings (Critical / High / Medium)
No blocking findings identified. *(Phase 3A `bug-hunt` caught 1 `Medium` defect on `af9fe06` — unconditional `setOnExitAnimationListener` replaying compat splash on API 30 config changes + untracked animator in `onDestroy()` — repaired cleanly in `e8667c3` and re-verified `CLEAN`.)*

### 2.2 Code & Abstractions To Remove (Anti-Slop)
None — diff is minimal and proportionate.

### 2.3 Follow-ups, Spec-Smell Advisories & Non-Blocking Observations (Low / Out-of-Scope)
None.

### 2.4 ⚠️ Runtime Anomalies (Pre-Existing / Out-of-Scope ANRs & Crashes)
`0` crashes and `0` new ANRs occurred during Level 4 validation of `e8667c3` (`2026-12-27`, across all cold starts and Probes 4A/4B). However, `run-probe.mjs` surfaced **5 pre-existing `data_app_anr` DropBox entries from `2026-12-24`** (3 days prior to `e8667c3`, zero stack frames in any file touched by this feature):
1. **Timestamp**: `2026-12-24 10:36:08` | **PID**: `18589` | **Subject**: `Process ProcessRecord{bd7d5ee 18589:com.martorell.albert.meteomartocompose/u0a235} failed to complete startup` | **Key Main-Thread Frames**: `CoroutineScopeKt.CoroutineScope(CoroutineScope.kt:1092)` <- `FirebaseSessionsComponent$MainModule$Companion.sessionConfigsDataStore(FirebaseSessionsComponent.kt:148)`.
2. **Timestamp**: `2026-12-24 10:36:32` | **PID**: `18699` | **Subject**: `Process ProcessRecord{a9ff589 18699:com.martorell.albert.meteomartocompose/u0a235} failed to complete startup` | **Key Main-Thread Frames**: `LockFreeTaskQueue.<init>(LockFreeTaskQueue.kt:29)` <- `CoroutineScheduler.<init>(CoroutineScheduler.kt:114)` <- `SchedulerCoroutineDispatcher.createScheduler(Dispatcher.kt:112)`.
3. **Timestamp**: `2026-12-24 10:37:37` | **PID**: `18846` | **Subject**: `Process ProcessRecord{a6f720a 18846:com.martorell.albert.meteomartocompose/u0a235} failed to complete startup` | **Key Main-Thread Frames**: `DisplayEventReceiver$VsyncEventData$FrameTimeline.<init>(DisplayEventReceiver.java:161)` <- `Choreographer.<init>(Choreographer.java:368)`.
4. **Timestamp**: `2026-12-24 10:48:47` | **PID**: `0` | **Activity**: `com.martorell.albert.meteomartocompose/.MainActivity` | **Subject**: `Input dispatching timed out (Application does not have a focused window).` | **Key Main-Thread Frames**: `SaversKt.<clinit>(Savers.kt:379)` <- `AnnotatedString.<clinit>(AnnotatedString.kt:1049)` <- `TextFieldValue.<init>(TextFieldValue.kt:79)`.
5. **Timestamp**: `2026-12-24 10:50:15` | **PID**: `20502` | **Activity**: `com.martorell.albert.meteomartocompose/.MainActivity` | **Subject**: `Input dispatching timed out (Application does not have a focused window).`

* **Scope Justification**: All 5 entries predate `e8667c3` by 3 days (`2026-12-24` vs `2026-12-27`), contain zero stack frames in `MainActivity.kt`, `CityWeatherViewModel.kt`, or `CityWeatherScreen.kt`, and did not recur across 4 cold starts and 8 Probe 4A/4B cycles on `e8667c3`.
* **Recommended Follow-up**: Monitor cold-start Firebase Sessions / Compose class-initialization latency on CPU-constrained debug emulators in a future startup-profiling task if startup ANRs recur in fresh sessions.

---

## 3. Security Assessment Summary
* **Status**: `No issues found`
* **Details**: Audited `MainActivity.kt`, `AndroidManifest.xml`, `CityWeatherViewModel.kt`, and `CityWeatherScreen.kt`. `MainActivity` retains `AlertDeepLinkValidator.sanitizeIncomingIntent(...)`, `AlertDeepLinkValidator.neutralIntent(...)`, and `shouldDispatchAlert = savedInstanceState == null` (zero Intent Redirection or replay risks); `android:exported="true"` is strictly limited to launcher/`meteomarto://alert` deep-link entry; `SavedStateHandle` stores only non-sensitive booleans (`city_forecast_is_night`, `city_forecast_logout_dialog_visible`); zero hardcoded secrets, tokens, or PII logging added.

---

## 3.1 Per-Test Value & Falsifiability Audit

| `@Test` | Subject & Real Complexity | Production Line That Breaks If Inverted | Verdict (`KEEP` / `CONSOLIDATE` / `DELETE`) |
| :--- | :--- | :--- | :---: |
| `CityWeatherStartupCacheTest.onStart renders cached nocturnal city immediately with non-blocking refresh defers extreme alert and updates on fresh fetch` | `SavedStateHandle(mapOf(KEY_IS_NIGHT to true))` cold-restore -> `NightPalette` on `Initial`, SWR cached night seed (`isRefreshing == true`, `isLoading == false`), deferred `ExtremeAlert` on stale 38°C city, active `onFavoriteClicked()` during `isRefreshing`, and live fresh-fetch monitoring activation | `CityWeatherViewModel.kt#L81-L88`, `#L134`, `#L365-L367`, `#L516-L539` | `KEEP` |
| `CityWeatherStartupCacheTest.onStart with empty cache shows blocking loading overlay and mid-refresh logout cancels in-flight jobs cleanly` | Empty-DB cold-start branch (`isLoading == true`, `isRefreshing == false`, `DayBaselinePalette`) + mid-refresh `onLogOutClicked()` cancellation of `loadJob`/observations preventing post-logout state overwrite | `CityWeatherViewModel.kt#L160-L179`, `#L534-L541` | `KEEP` |
| `CityWeatherStartupCacheTest.onStart cached startup falls back to offline staleness on timeout and clears cache on non-connectivity error` | Cache-seeded `DomainError.Network.Timeout` -> offline fallback preserving `NightPalette` & `isOffline == true` vs. `Unauthorized` -> clearing cache/observation to `CityContent.Error` (`DayBaselinePalette`) | `CityWeatherViewModel.kt#L465-L485`, `#L543-L579` | `KEEP` |
| `CityWeatherViewModelTest.current location mode is passive preserves loading across Room emissions recovers from GPS and persists logout dialog` *(modified assertions)* | Aligned cached `onStart()` mid-flight assertions (`isRefreshing == true`, `isLoading == false`, cached `Success`) alongside manual `onRefresh()` blocking `isLoading == true` and GPS/error recovery | `CityWeatherViewModel.kt#L313-L329`, `#L516-L533` | `KEEP` |
| `CityWeatherViewModelTest.startMonitoring activates after load defers notified until delivery drains stale events and resets` *(modified assertion)* | Aligned `recreatedNightAlert` `SavedStateHandle` restoration (`NightPalette` on `Initial` when `persistedIsNight == true`) and post-logout re-start continuity | `CityWeatherViewModel.kt#L84`, `#L160-L179` | `KEEP` |

*(Budget check: `3` new `@Test` methods in `CityWeatherStartupCacheTest.kt`, `0` new in `CityWeatherViewModelTest.kt` -> `3` total, within `<= 3/class` and `0–6` feature budget; pure JVM Manual Fakes + `MainDispatcherRule`, zero MockK, zero Robolectric UI tests.)*

---

## 3.2 Verification & Edge-Case Audit (SHA `e8667c3`, Parity `b829edb`)

| Check / Mechanical Trace Probed | Verification Type (`Executed` / `Inspected` / `N/A` / `Inferred` / `Pending`) | Result | Concise Evidence |
| :--- | :---: | :---: | :--- |
| `static-audit.mjs --base feature/city-startup-cache-first-loading` | `Executed` | `PASS` | `0 blockers, 4 warnings (benign: MODEL_DEFAULT_PARAM on job/named-arg assignments & BROAD_CATCH_IN_SUSPEND rethrowing CancellationException), ADDED_TESTS=3, PITEST_REQUIRED=false, SNAPSHOT_VISUAL_AUDIT_REQUIRED=0, ROOM_MIGRATION_CHANGED=false @ e8667c3` |
| `[Phase 3A · Trace 1 — Untouched-Caller Ripple Trace]` | `Inspected` | `PASS` | Audited `Navigation.kt`, `AppShellState.kt`, `HomeNavGraph.kt`, `AppState.kt`, `MmNavigation.kt`, `ShellFavoriteFab.kt`, `MainViewModel.kt`, `ForecastSuccessBody.kt`, `CityWeatherOfflineFallbackTest.kt` @ `e8667c3`: `isShellLoading` stays `false` during `isRefreshing`; `AppShellState.resolveShellPalette` honors `NightPalette` on `CityContent.Initial && persistedIsNight`; `dashboardContentType` avoids scroll/top-bar yank on `Success(cached) -> Success(fresh)`; `LinearProgressIndicator` sits below `TopAppBarCustom`; navigating to `Favorites` mid-refresh preserves dashboard ViewModel idempotently. |
| `[Phase 3A · Trace 2 — SDK Callback & Failure-Path Trace]` | `Inspected` | `PASS` | Audited `MainActivity.kt:23-92` & `CityWeatherViewModel.kt:116-588` @ `e8667c3`: `Build.VERSION.SDK_INT >= Build.VERSION_CODES.S \|\| savedInstanceState == null` prevents API 30 compat splash replay on config changes; `splashExitAnimator` assigned before `start()`, cleared in single-fire `removeSplashOnce()`, and cancelled in `onDestroy()` safely under `animator_duration_scale = 0`; `readCachedCurrentCity()` / `readCurrentConnectivity()` rethrow `CancellationException`; `onLogOutClicked()` cancels all jobs and resets all flags with idempotent `finally`; offline/timeout/non-connectivity/GPS/permission/deferred `ExtremeAlert` paths clean. |
| `[Phase 3A · Trace 3 — State/Data Continuity & Preview Trace]` | `Inspected` | `PASS` | Audited `CityWeatherViewModel.kt`, `CityRoomDataSource.kt`, `CityDao.kt`, `CityWeatherScreen.kt`, `MmPreview.kt` @ `e8667c3`: `ROOM_MIGRATION_CHANGED=false`; mid-refresh favorite toggle uses `updateFavoriteStatus` without colliding with `db.withTransaction` `CityDao.update`; `KEY_IS_NIGHT` & `KEY_LOGOUT_DIALOG_VISIBLE` restore cleanly across Process Death; `CityWeatherNightRefreshingPreview` renders via `@MmPreview` with localized TalkBack description. |
| Canonical `@compiler` gate (`testPreDebugUnitTest lintPreDebug`) | `Executed` | `PASS` | `BUILD SUCCESSFUL` on JDK 21 (`jbr-21.0.11`); all `:app` unit test suites `0` failures (`CityWeatherStartupCacheTest` 3/3, `CityWeatherViewModelTest` 3/3, `CityWeatherOfflineFallbackTest` 2/2); Lint XML `0` warnings/errors across all 5 touched files @ `e8667c3`. |
| Targeted unit-test `--rerun` (`CityWeatherStartupCacheTest`, `CityWeatherViewModelTest`) | `Executed` | `PASS` | `:app:testPreDebugUnitTest --rerun --tests ...` executed cleanly (`BUILD SUCCESSFUL`, 6/6 tests PASS) @ `e8667c3`. |
| Roborazzi golden snapshot verification (`:app:verifyRoborazziPreDebug --rerun`) | `Executed` | `PASS` | `BUILD SUCCESSFUL` on JDK 21; `RoborazziPreviewParameterizedTests`: `72/72` passed, `0` failures, `0` PNG diffs @ `e8667c3`. |
| Scoped PITest (`PITEST_REQUIRED=false`) | `N/A` | `N/A` | `static-audit.mjs` confirmed `PITEST_REQUIRED=false` (`0` pure Kotlin/JVM module production files modified). |
| Changed Roborazzi PNG visual audit (`SNAPSHOT_VISUAL_AUDIT_REQUIRED=0`) | `N/A` | `N/A` | `static-audit.mjs` confirmed `0` snapshot PNGs added/modified. |
| Architecture, SOLID, Process Death (#18), Compose Perf & Memory Lenses | `Inspected` | `PASS` | Passive init preserved; atomic `_state.update`; zero redundant `Dispatchers.IO`; `AnimatedVisibility` + `LinearProgressIndicator` (`0.dp` layout shift, zero heavy work in composition); `MainActivity` `splashExitAnimator` lifecycle-cancelled in `onDestroy()`; strict weather-only palettes (zero `values-night` / `isSystemInDarkTheme`). |
| Live Cold-Start SWR & Manual Refresh Visual Check (`emulator-5554`, API 37) | `Executed` | `PASS` | Cold start rendered `Horinouchi` in `NightPalette` (`#0E1419`) with `ProgressBar` `"Carregant"` at `[0,231][1080,268]` (`0px` vertical shift vs loaded `[179,557][901,733]`), `"Actualitza la previsió"` `disabled=true` during `isRefreshing`, Favorite FAB clickable; manual refresh updated live telemetry (`1,8°C -> 1,5°C`); `0` logcat errors. |
| Level 4 Probes 4A & 4B + Hygiene Cleanup (`run-probe.mjs`) | `Executed` | `PASS` | All 4 probed screens/states passed Probe 4A & Probe 4B (`PID_AFTER != PID_BEFORE`, `0` crashes, `0` new ANRs); `--reset-only` confirmed `always_finish_activities=0 \| Night mode: no`. |
| Read-Only Worktree Integrity Check & Consolidation Parity | `Executed` | `PASS` | `git status --porcelain` empty; `HEAD == e8667c3178b269b6109c433146f9e43fe0ab7000`; `git diff --quiet e8667c3 b829edb` verified exact code-tree parity. |

---

## 3.3 Level 4 Process Death & Recreation Matrix

| Screen / Destination & Active State | Probe 4A (Activity Recreation) | Probe 4B (LMK `am kill` + Recents) | Logcat & Restored UI Evidence |
| :--- | :---: | :---: | :--- |
| `CityWeatherScreen` (`DashboardScreens.CityForecast(null)` — cached nocturnal `Horinouchi`, `NightPalette`, `KEY_IS_NIGHT`) | `PASS` | `PASS` | `0` crashes, `0` new ANRs; `PID 17719 -> 17719` (4A) and `PID 17719 -> killed=true -> 18054` (4B); `UI_AFTER` restored `"Horinouchi"` in `NightPalette` with non-blocking `"Carregant"` indicator, `"Actualitza la previsió"`, `"Meteo Marto"`, and active `"Elimina de favorites"` FAB. |
| `CityWeatherScreen` with Logout Confirmation Dialog open (`KEY_LOGOUT_DIALOG_VISIBLE`) | `PASS` | `PASS` | `0` crashes, `0` new ANRs; `PID 18054 -> 18054` (4A) and `PID 18054 -> killed=true -> 18401` (4B); `UI_AFTER` preserved exact dialog hierarchy (`"Tanca la sessió"`, `"Segur que vols tancar la sessió?"`, `"Cancel·la"`, `"Continua"`). |
| `FavoritesScreen` (`DashboardScreens.Favorites` — structural backstack & nocturnal shell continuity canary) | `PASS` | `PASS` | `0` crashes, `0` new ANRs; `PID 18401 -> 18401` (4A) and `PID 18401 -> killed=true -> 18718` (4B); `UI_AFTER` restored `"Ciutats Favorites"` with `"Tokyo"` (`6,1°C`) and `"Horinouchi"` (`1,5°C`). |
| `FavoritesDetailScreen` (`DashboardScreens.CityForecast(cityName = "Tokyo")` — structural backstack & `SavedStateHandle("cityName")` canary) | `PASS` | `PASS` | `0` crashes, `0` new ANRs; `PID 18718 -> 18718` (4A) and `PID 18718 -> killed=true -> 19030` (4B); `UI_AFTER` restored `"Tokyo"`, `"Temps de la ciutat"`, `"pluja intensa"`, `"Temperatura: 6,1°C"`, `"Pluja última hora: 5,6 mm"`, and `"Enrere"`. |

---

# PR Review Round #1 Validation Addendum (PR #59 · Fast Path)

> 🟢 **Validator**: `[VALIDATOR · workflow-validator]`
> **Verdict**: `accept`
> **Reviewed SHA**: `ee73ad2` (`ee73ad25284c16fcf053c0165e95e14ce05a9000`)
> **Published Code SHA**: `cae4164` *(code-tree parity verified against `ee73ad2`)*
> **Prior Validated SHA**: `e8667c3` *(published code-tree parity `b829edb`)*
> **Mode**: `Fast Path` (`bounded review-fix` — PR #59 Review Round #1)
> **Spec Contract**: `docs/features/city-startup-cache-first-loading/spec.md` & `docs/features/city-startup-cache-first-loading/validator/pr-review.md` (`Round #1`)

## Round #1 4-Level Validation Matrix

| Validation Level | Status | Summary & Evidence |
| :--- | :---: | :--- |
| **1. Spec Contract, Behavior & Anti-Slop** | `PASS` | Resolves `pr-review.md` Round #1 Finding #1 (`+1` line in `CityWeatherViewModel.kt#L536` calling `observeCurrentCity()` inside `seedCachedCurrentCityIfInitial()`, plus `+10` lines strengthening test #1 in `CityWeatherStartupCacheTest.kt#L138-L147`, `0` new `@Test` methods). External Room favorite mutations during SWR `isRefreshing` propagate immediately while keeping `startMonitoring()` strictly deferred (`isHighTempAlertActive == false`). Finding #2 (out-of-scope multi-account Room isolation) and `spec.md` remain untouched. |
| **2. Security & Scope Discipline** | `PASS` | Strictly 2 files (`CityWeatherViewModel.kt`, `CityWeatherStartupCacheTest.kt`, `+11 / -0`). Zero changes to `:domain`, `:data`, `:usecases`, `AndroidManifest.xml`, `MainActivity.kt`, `CityWeatherScreen.kt`, `Navigation.kt`, `AppShellState.kt`, Room schema/migrations, `values-night/`, or `ui/designsystem/**`. |
| **3. `static-audit`, Compiler/Tests, Architecture, Perf & Memory** | `PASS` | `static-audit.mjs` `PASS` (`0` blockers, `0` warnings, `ADDED_TESTS=0`, `PITEST_REQUIRED=false`, `SNAPSHOT_VISUAL_AUDIT_REQUIRED=0`, `ROOM_MIGRATION_CHANGED=false` @ `ee73ad2`). JDK 21 targeted `--rerun` passed `8/8` pure JVM tests (`CityWeatherStartupCacheTest` 3/3, `CityWeatherViewModelTest` 3/3, `CityWeatherOfflineFallbackTest` 2/2) and `:app:lintPreDebug` (`0` issues on touched files). Roborazzi (`72/72`) carried forward from `e8667c3` (`b829edb`). |
| **4. Runtime, Activity Recreation & Process Death** | `FAST-PATH` | `Carried forward from e8667c3 (parity b829edb)` — Round #1 delta touches zero navigation/routes, zero persistable state (`SavedStateHandle`/`rememberSaveable`/Room schema/migrations), and zero visual UI layouts. Prior Level 4 (`4/4` Probes 4A/4B on API 37 `emulator-5554` + live SWR visual check) was `Executed` and `PASS` on `e8667c3`. |

## Round #1 Verification & Mechanical Trace Table (SHA `ee73ad2`, Parity `cae4164`)

| Check / Mechanical Trace Probed | Verification Type | Result | Concise Evidence |
| :--- | :---: | :---: | :--- |
| `static-audit.mjs --base feature/city-startup-cache-first-loading` | `Executed` | `PASS` | `0` blockers, `0` warnings, `ADDED_TESTS=0`, `PITEST_REQUIRED=false`, `SNAPSHOT_VISUAL_AUDIT_REQUIRED=0`, `ROOM_MIGRATION_CHANGED=false` @ `ee73ad2`. |
| `[Phase 3A · Trace 1 — Untouched-Caller Ripple Trace]` | `Inspected` | `PASS` | `loadCityWeather` active-job guard avoids duplicate collectors; non-connectivity errors cancel cleanly via `clearCurrentCityObservation`; `startMonitoring` stays deferred; `FavoritesViewModel` `removeCityAsFavorite` immediately updates `ShellFavoriteFab`; untouched test suites clean @ `ee73ad2`. |
| `[Phase 3A · Trace 2 — SDK Callback & Failure-Path Trace]` | `Inspected` | `PASS` | Room `Flow.catch` during `isRefreshing` leaves no stuck spinner and cleanly re-subscribes on recovery; `Timeout`/`NoInternet`/`Unauthorized`/location errors cancel cleanly; `CityRoomDataSource.refreshCity` `withTransaction` avoids intermediate `justAdded = 0` @ `ee73ad2`. |
| `[Phase 3A · Trace 3 — State/Data Continuity & Preview Trace]` | `Inspected` | `PASS` | `observeCurrentCity()` preserves `isLoading == false`, `isRefreshing == true`, `isOffline == false`, `isHighTempAlertActive == false`; `KEY_IS_NIGHT` stays in lockstep with `persistedIsNight`; UI/preview layer untouched @ `ee73ad2`. |
| Targeted unit-test `--rerun` (`CityWeatherStartupCacheTest`, `CityWeatherViewModelTest`, `CityWeatherOfflineFallbackTest`) | `Executed` | `PASS` | JDK 21 (`jbr-21.0.11`): `8/8` passed, `0` failures, `0` skipped @ `ee73ad2`. |
| Android Lint (`:app:lintPreDebug` + `lint-results-preDebug.xml`) | `Executed` | `PASS` | `BUILD SUCCESSFUL`; `0` issues in `CityWeatherViewModel.kt` or `CityWeatherStartupCacheTest.kt` @ `ee73ad2`. |
| Roborazzi & Level 4 Probes 4A/4B | `Inspected` | `FAST-PATH` | `Carried forward from e8667c3 (parity b829edb)` (`72/72` Roborazzi, `4/4` Probes 4A/4B API 37, `0` new ANRs; 5 historical `2026-12-24` DropBox entries remain out-of-scope). |
| Read-Only Integrity & Consolidation Parity | `Executed` | `PASS` | `HEAD == ee73ad2` clean; `git diff --quiet ee73ad2 cae4164` verified exact code-tree parity. |
