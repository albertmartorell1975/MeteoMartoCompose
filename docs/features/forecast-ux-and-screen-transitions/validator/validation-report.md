# Validation Report: forecast-ux-and-screen-transitions

> 🟢 **Validator**: `[VALIDATOR · workflow-validator]`
> **Verdict**: `accept`
> **Origin `VALIDATED_SHA`**: `6f462b6` (`6f462b6c8172d834e9225a4d7b44b889c09249bb`)
> **Consolidated `PUBLISHED_CODE_SHA`**: `50d0fa5` (code-tree parity verified: `git diff --quiet 6f462b6 HEAD -- ':!PROGRESS.md' ':!feature_list.json' ':!docs/'` -> `exit 0`)
> **Mode**: `Full 4-Level` (`complexity: medium`, `UI Involved: yes`)
> **Spec Contract**: `docs/features/forecast-ux-and-screen-transitions/spec.md`
> **Iteration**: 1 (after Phase 3A fail-fast repair passes `47a0e4b -> cf9956a -> 6f462b6`)

---

## 1. 4-Level Validation Matrix

| Validation Level | Status | Summary & Evidence |
| :--- | :---: | :--- |
| **1. Spec Contract, Behavior & Anti-Slop** | `PASS` | All 5 Acceptance Scenarios and `spec.md` §6 items satisfied with real logic (`13` files: `12` `:app` UI/navigation files + `1` pure JVM test file, `+545 / -118` lines). Zero speculative abstractions, zero dead code, accurate concise English KDoc on `FndMotion`, `MmNavigation`, `AppShellState`, `NavTransitions`, `CityWeatherContent`, and `FavoritesDetailContent` with zero forbidden-zone KDoc. |
| **2. Security & Scope Discipline** | `PASS` | Strict `WIP=1` scope: `0` edits to `:domain`, `:usecases`, `:data`, `AndroidManifest.xml`, `MmWeatherInfo.kt`, `MmLoadingOverlay.kt`, `strings.xml`, or `app/src/test/snapshots/**`. Zero hardcoded secrets, zero PII logging, zero Intent/component export changes. |
| **3. `static-audit`, Compiler/Tests, Architecture, Perf & Memory** | `PASS` | `static-audit.mjs` exited `0` (`BLOCKERS=0`, `WARNINGS=0`, `PRE_EXISTING_INFO=0`, `PITEST_REQUIRED=false`, `SNAPSHOT_VISUAL_AUDIT_REQUIRED=0`, `ROOM_MIGRATION_CHANGED=false`). `testPreDebugUnitTest lintPreDebug` passed (`122/122` `:app` tests passing, `0` lint issues on touched/new files out of `43` pre-existing project warnings), `AppShellStateTest` forced `--rerun-tasks` passed (`3/3`, `+1` net test within budget), `:app:verifyRoborazziPreDebug` passed (`72/72` `unchanged`, `0` `changed`), `:app:compilePreDebugKotlin` exited with `0` warnings. Architecture/SOLID, Trigger #18 Process Death, Compose Perf (Draw-phase `.drawBehind` color read, `derivedStateOf` scroll gating, stable `{ isTopBarCollapsedState.value }` lambda), and Memory/Lifecycle lenses all pass. |
| **4. Runtime, Activity Recreation & Process Death** | `PASS` | Verified live on `emulator-5554` (API 37, pre-installed `app-pre-debug.apk`): zero scroll displacement & zero `TopAppBar` collapse on vertical drags at `1.0f` on `CityWeatherScreen` & `FavoritesDetailScreen`; automatic scroll activation & zero-overlap FAB clearance under `2.0f` overflow; edge-to-edge `MmLoadingOverlay` (`[0,0][1080,2400]`) visibly dimming `TopAppBarCustom` and blocking top-bar Logout taps during refresh; smooth transitions across `Login <-> SignUp`, `Auth <-> Dashboard`, `City <-> Favorites`, and `Favorites <-> FavoritesDetail` with `0` crashes; Probes 4A & 4B (`PID_AFTER != PID_BEFORE`) passed across all 4 stateful screens (§3.3). Emulator cleanly reset (`always_finish_activities=0`, `font_scale=1.0`, `wm size=1080x2400`, `Night mode: no`). |

---

## 2. Findings

### 2.1 Blocking Findings (Critical / High / Medium)
No blocking findings identified.

### 2.2 Code & Abstractions To Remove (Anti-Slop)
None — diff is minimal and proportionate.

### 2.3 Follow-ups, Spec-Smell Advisories & Non-Blocking Observations (Low / Out-of-Scope)
- **Top-bar collapse recovery guard (beneficial hardening)**: `Navigation.kt`, `HomeNavGraph.kt`, `CityWeatherScreen.kt`, `FavoritesDetailScreen.kt`, `ForecastSuccessBody.kt`, and `ForecastErrorContent.kt` thread a stable `isTopBarCollapsed: () -> Boolean` lambda (`derivedStateOf { scrollState.heightOffset < 0f }`) into `canScroll` and reset `scrollState.heightOffset`/`contentOffset` on content-type transitions. This prevents a real edge-case lockout if a scrolled forecast shrinks after refresh while keeping `NavHost` recomposition stable.
- **`HighTemperatureAlert` runtime modal observation**: Live weather in Girona (`7.6°C`) was below Firebase Remote Config's extreme-heat threshold during the emulator run, so `HighTemperatureAlertScreen`'s `MutableTransitionState(LocalInspectionMode.current)` fade+scale entrance was verified via code inspection (`HighTemperatureAlertScreen.kt#L43-L74`) and unit/build checks rather than triggered via live high-temp alert.
- **Standard 1080×2400 viewport at `font_scale = 2.0f`**: Because the Pixel-class `1080×2400` emulator viewport is tall enough to fit all forecast telemetry even at `font_scale = 2.0f` (`Actualitza la previsió` bottom `y=1769` vs FAB top `y=1938`), Scenario 2 overflow scrolling was additionally verified on `emulator-5554` at `font_scale = 2.0f` + compact viewport `1080×1400` (and reset immediately via `wm size reset` + `font_scale = 1.0`), confirming `ScrollView [SCROLLABLE]` activates automatically and *"Actualitza la previsió"* scrolls clear above `ShellFavoriteFab` (`button bottom = 938 <= FAB top = 938`).

---

## 3. Security Assessment Summary
* **Status**: `No issues found`
* **Details**: Diff is strictly confined to `:app` Compose UI & Navigation (`13` files). Zero changes to `AndroidManifest.xml`, exported components, Intents, `PendingIntent`s, authentication/token storage, Room queries, deep link URI handling, `BuildConfig`, or Gradle dependencies. Zero hardcoded secrets or PII logging introduced.

---

## 3.1 Per-Test Value & Falsifiability Audit

| `@Test` | Subject & Real Complexity | Production Line That Breaks If Inverted | Verdict |
| :--- | :--- | :--- | :---: |
| `AppShellStateTest.shell loading and dashboard transition kind isolate active route loading and distinguish detail push pop from tab fade` | Multi-branch `when` routing isolation (`isShellLoading` across all 4 `ShellPaletteSource` enum values, ensuring background loading flags never leak across routes) and directional transition classification (`resolveDashboardTransitionKind` across push, pop, peer tabs, auth handoff, and detail-to-root transitions). | `AppShellState.kt#L125-L135` (`isShellLoading` branch mapping) and `AppShellState.kt#L138-L149` (`resolveDashboardTransitionKind` push/pop/fade branches). | `KEEP` |

*Test Budget check*: `AppShellStateTest` has `3 @Test` total (`+1` net new `@Test` across the entire feature slice; pure JVM, zero MockK, zero Robolectric) — strictly within `spec.md` §6 and `testing-setup` budgets (`<= 3/class`, `<= 6 total`).

---

## 3.2 Verification & Edge-Case Audit (Origin SHA `6f462b6` / Published SHA `50d0fa5`)

| Check / Mechanical Trace Probed | Verification Type | Result | Concise Evidence |
| :--- | :---: | :---: | :--- |
| `static-audit.mjs --base feature/forecast-ux-and-screen-transitions` | `Executed` | `PASS` | `STATIC_AUDIT_STATUS=PASS`, `FILES_AUDITED=13`, `ADDED_LINES=545`, `ADDED_TESTS=1`, `BLOCKERS=0`, `WARNINGS=0`, `PRE_EXISTING_INFO=0`, `PITEST_REQUIRED=false`, `SNAPSHOT_VISUAL_AUDIT_REQUIRED=0`, `ROOM_MIGRATION_CHANGED=false` @ `6f462b6`. |
| `[Phase 3A · Trace 1 — Untouched-Caller Ripple Trace]` | `Inspected` | `PASS` | Carried from Phase 3A (`CLEAN` @ `6f462b6`) and independently verified: `isTopBarCollapsedState` + stable `{ isTopBarCollapsedState.value }` lambda keeps `NavigationShell` & `NavHost` builder stable on scroll; all callers of `MmNavigation`, `dashboardGraph`, `CityWeatherScreen`/`Content`, `FavoritesDetailScreen`/`Content`, `ForecastSuccessBody`, `ForecastErrorContent`, `FndMotion`, `AppShellState`, `HighTemperatureAlertScreen`, and `authSubGraph` remain consistent; `showLoadingOverlay = false` on hosted forecast screens avoids double scrim while preserving `@Preview` defaults and keeping `FavoritesScreen`/`AuthFormSupport` isolated under `STATIC_DAY_BASELINE`. |
| `[Phase 3A · Trace 2 — SDK Callback & Failure-Path Trace]` | `Inspected` | `PASS` | Carried from Phase 3A (`CLEAN` @ `6f462b6`) and independently verified: `NavigationSuiteScaffold` with `NavigationSuiteType.None` preserves `NavHost` continuity and window insets; RTL-aware `NavTransitions` (`SlideDirection.Start`/`End`) + `HomeNavGraph` + `authSubGraph` route pairings are symmetric; `ScrollState.maxValue in 1 until Int.MAX_VALUE` + `isTopBarCollapsed()` + `LaunchedEffect` `heightOffset` reset prevents collapsed top-bar lockout; `.drawBehind { drawRect(animatedShellBackground.value) }` defers color read to Draw phase; `AnimatedVisibility` `MmLoadingOverlay` & `HighTemperatureAlertScreen` `MutableTransitionState(LocalInspectionMode.current)` handle failure/preview paths cleanly. |
| `[Phase 3A · Trace 3 — State/Data Continuity & Preview Trace]` | `Inspected` | `PASS` | Carried from Phase 3A (`CLEAN` @ `6f462b6`) and independently verified: zero RAM-only state or Room changes; `"cityName"` `SavedStateHandle` key & `HighTemperatureAlert(temperature)` route arg preserved; `TopAppBarState` resets cleanly on recreation; `MmNavigationPreview` Roborazzi parity preserved; `CityWeatherLoadingPreview` / `FavoritesDetailLoadingPreview` stay intact; `56.dp` spacer + `16.dp` bottom padding preserves `72.dp` FAB clearance. |
| `@compiler` gate (`.\gradlew.bat testPreDebugUnitTest lintPreDebug --parallel --build-cache --configuration-cache`, JDK 21) | `Executed` | `PASS` | `BUILD SUCCESSFUL in 11s` (`122/122` `:app` tests in `22` XML suites, `0` failures, `0` errors). `app/build/reports/lint-results-preDebug.xml` inspected: `0` issues on any of the `13` touched/new files (`43` pre-existing warnings confined to `AppConstants.kt`, `libs.versions.toml`, and `ic_*.webp`). |
| Uncached modified test run (`.\gradlew.bat :app:testPreDebugUnitTest --tests "...AppShellStateTest" --rerun-tasks --no-daemon`, JDK 21) | `Executed` | `PASS` | `BUILD SUCCESSFUL in 1m 53s` (`50/50` tasks executed, `AppShellStateTest` `3/3` passed, `:app:compilePreDebugKotlin` `0` warnings). |
| Roborazzi Design System parity (`.\gradlew.bat :app:verifyRoborazziPreDebug --no-daemon`, JDK 21) | `Executed` | `PASS` | `BUILD SUCCESSFUL in 1m 5s`; `app/build/test-results/roborazzi/preDebug/results-summary.json` confirmed `total: 72, unchanged: 72, changed: 0, added: 0`. |
| Scoped PITest (`PITEST_REQUIRED=false`) | `N/A` | `N/A` | `SKIPPED` — `static-audit.mjs` manifest reported `PITEST_REQUIRED=false` (`0` pure JVM `:domain`/`:usecases`/`:data` files modified). |
| Level 4 Scenario 1 — No spurious scroll / TopAppBar collapse (`font_scale = 1.0f`) | `Executed` | `PASS` | On `emulator-5554`, vertical swipes UP (`540,1600 -> 540,400`) & DOWN (`540,600 -> 540,1800`) produced `0 px` displacement and `0 px` TopAppBar movement on `CityWeatherScreen` (`Meteo Marto` `[43,113][368,181]`, `Girona` `[323,557][757,733]` identical before/after) and `FavoritesDetailScreen` (`Temps de la ciutat` `[148,113][610,181]`, `Girona` `[310,809][771,985]` identical before/after). Screenshots visually inspected via `read_file`. |
| Level 4 Scenario 2 — Overflow scroll & FAB clearance (`font_scale = 2.0f`) | `Executed` | `PASS` | Verified on `emulator-5554` at `font_scale = 2.0f` and under compact overflow (`1080×1400`): `ScrollView [SCROLLABLE]` activated automatically on both `CityWeatherScreen` and `FavoritesDetailScreen`, telemetry scrolled cleanly without clipping, and *"Actualitza la previsió"* (`[154,812][927,938]`) cleared cleanly above `ShellFavoriteFab` (`[891,938][1038,1085]`). Reset verified (`font_scale=1.0`, `wm size=1080x2400`). |
| Level 4 Scenario 3 — Edge-to-edge `MmLoadingOverlay` covers TopAppBar & blocks taps | `Executed` | `PASS` | Tapped *"Actualitza la previsió"* on `CityWeatherScreen`, immediately tapped TopAppBar Logout (`1007,148`), and visually verified screenshot: single translucent scrim uniformly dimmed full `[0,0][1080,2400]` edge-to-edge area including `Meteo Marto` top bar, Logout icon, FAB, and bottom nav bar with centered spinner; Logout dialog did NOT open while loading (`Carregant` overlay intercepted input). |
| Level 4 Scenario 4 — Screen transitions (`Login <-> SignUp`, `Auth <-> Dashboard`, `City <-> Favorites`, `Favorites <-> FavoritesDetail`) | `Executed` | `PASS` | Exercised full live navigation loop on `emulator-5554`: `Login -> SignUp -> Login -> SignUp -> Dashboard (CityWeather) -> Favorites -> FavoritesDetail -> Favorites -> CityWeather -> LogoutDialog -> Login`. Zero crashes (`adb logcat -d AndroidRuntime:E JavaBinder:E *:S` empty), zero `NavHost` remount errors, smooth chrome & palette transitions. |
| Read-only worktree & emulator hygiene verification | `Executed` | `PASS` | `git rev-parse HEAD` = `6f462b6c8172d834e9225a4d7b44b889c09249bb`, `git status --porcelain` empty; `run-probe.mjs --reset-only --device=emulator-5554` confirmed `always_finish_activities=0 | Night mode: no`, `font_scale=1.0`, `Physical size: 1080x2400`. |

---

## 3.3 Level 4 Process Death & Recreation Matrix

| Screen / Destination & Active State | Probe 4A (Activity Recreation) | Probe 4B (LMK `am kill` + Recents) | Logcat & Restored UI Evidence |
| :--- | :---: | :---: | :--- |
| `SignUpScreen` (`SubGraphs.Auth`) with email draft `"validator.probe@meteomarto.test"` | `PASS` (`PID 354 -> 354`) | `PASS` (`PID 354 -> killed=true -> 1118`) | `0` crashes (`AndroidRuntime:E`/`JavaBinder:E`). Restored `"Crea un compte nou"` and exact email draft `"validator.probe@meteomarto.test"` via `SavedStateAuthEmailDraftStore` with full-bleed `NavigationSuiteType.None`. |
| `CityWeatherScreen` (`DashboardScreens.CityForecast(null)`) displaying `"Girona"` (`NightPalette`) | `PASS` (`PID 1118 -> 1118`) | `PASS` (`PID 3287 -> killed=true -> 3515`, `--restore-wait-ms=9000`) | `0` crashes. Restored `"Girona"`, `"cel net"`, `"Temperatura: 7,6°C"`, `"Actualitza la previsió"`, `"Meteo Marto"` TopAppBar, Logout action, FAB, and bottom nav bar; shell `MmLoadingOverlay` cleared cleanly after cold-start refresh. |
| `FavoritesScreen` (`DashboardScreens.Favorites`) listing `"Girona"` | `PASS` (`PID 3515 -> 3515`) | `PASS` (`PID 3515 -> killed=true -> 3826`, `--restore-wait-ms=5000`) | `0` crashes. Restored `"Ciutats Favorites"`, `"Girona"` card (`"cel net"`, `"7,6°C"`), neutral `DayBaselinePalette`, and bottom nav bar (`Favorites` selected). |
| `FavoritesDetailScreen` (`DashboardScreens.CityForecast("Girona")`) non-root detail | `PASS` (`PID 3826 -> 3826`) | `PASS` (`PID 3826 -> killed=true -> 4314`, `--restore-wait-ms=5000`) | `0` crashes. Restored non-root route via `"cityName"` `SavedStateHandle`, `"Temps de la ciutat"` TopAppBar with `"Enrere"` back button, `"Girona"` telemetry under `NightPalette`, and `NavigationSuiteType.None`; back navigation popped cleanly to `FavoritesScreen`. |


---

# PR Review Round #1 Re-Validation (`2026-12-22`)

> 🟢 **Validator**: `[VALIDATOR · workflow-validator]`
> **Verdict**: `accept`
> **Origin `VALIDATED_SHA`**: `dfe4eb2` (`dfe4eb2875599f0f654585ac8bf3c82506e08cba`)
> **Consolidated `PUBLISHED_CODE_SHA`**: `17ee7a2` (code-tree parity verified: `git diff --quiet dfe4eb2 HEAD -- ':!PROGRESS.md' ':!feature_list.json' ':!docs/'` -> `exit 0`)
> **Mode**: `Full 4-Level` (`review-fix` Round #1 — `5` files, `+118 / -42`)
> **Review Brief**: `docs/features/forecast-ux-and-screen-transitions/validator/pr-review.md` (`## PR Review Round #1`)

## Round #1 Verification & Edge-Case Audit (`dfe4eb2` -> `17ee7a2`)

| Check / Mechanical Trace Probed | Verification Type | Result | Concise Evidence |
| :--- | :---: | :---: | :--- |
| `static-audit.mjs --base feature/forecast-ux-and-screen-transitions` | `Executed` | `PASS` | `STATIC_AUDIT_STATUS=PASS`, `FILES_AUDITED=5`, `ADDED_LINES=118`, `ADDED_TESTS=0`, `BLOCKERS=0`, `WARNINGS=0`, `PITEST_REQUIRED=false`, `SNAPSHOT_VISUAL_AUDIT_REQUIRED=0`. |
| `[Phase 3A · Trace 1 — Untouched-Caller Ripple Trace]` | `Inspected` | `PASS` | `0` leftover `SpringNavigation*` references; `MmButton` (`SpringExpressiveInt`) untouched; `NavTransitions` callers & shell callbacks observe fresh `!isShellLoading` / `!state.isLoading`. |
| `[Phase 3A · Trace 2 — SDK Callback & Failure-Path Trace]` | `Inspected` | `PASS` | Valid `CubicBezierEasing(0.25f, 1f, 0.5f, 1f)` & `DurationBasedAnimationSpec` predictive-back compatibility; sequential `fadeThrough` (`110ms` out, `90ms` delay + `260ms` in + `2%` vertical rise) & RTL `SlideDirection.Start`/`End` (`12%`/`6%`, `340ms`); `clearFocus(force = true)` + `!isShellLoading` guards; `rememberSaveable` `hasEntered` on `HighTemperatureAlertScreen`; `LogoutConfirmationDialog` `!state.isLoading` guard. |
| `[Phase 3A · Trace 3 — State/Data Continuity & Preview Trace]` | `Inspected` | `PASS` | Primitive `Boolean` `hasEntered` is Bundle-safe; `LocalInspectionMode` settles at `targetState = true`; Roborazzi unaffected; focus/insets resume after loading. |
| `@compiler` (`testPreDebugUnitTest lintPreDebug`, JDK 21) | `Executed` | `PASS` | `122/122` tests passing (`AppShellStateTest` `3/3`), `0` lint issues on the `5` touched files (`43` pre-existing project warnings). |
| Roborazzi (`:app:verifyRoborazziPreDebug`, JDK 21) | `Executed` | `PASS` | `72/72` `unchanged`, `0` `changed`. |
| Level 4 — Live "Brisa i Boira" transitions, keyboard/pointer overlay lock, `HighTemperatureAlert` deep link (`42.5°C`) & Probes 4A/4B (`emulator-5554`, API 37) | `Executed` | `PASS` | `0` crashes across full route loop; loading overlay blocked Logout/Favorites taps + `KEYCODE_TAB`/`ENTER`/`DPAD_CENTER`; `HighTemperatureAlert` deep link Probe 4A `PASS` (`PID 7869 -> 7869`); `FavoritesDetailScreen` Probe 4A/4B `PASS` (`PID 6514 -> 7869`); `CityWeatherScreen` Probe 4A/4B `PASS` (`PID 8607 -> 8821`); emulator hygiene reset verified. |
