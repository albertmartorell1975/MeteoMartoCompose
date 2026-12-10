# Validation Report: city-forecast-screen-and-error-ui

> 🟢 **Validator**: `[VALIDATOR · workflow-validator]`
> **Verdict**: `accept`
> **Spec Contract**: `docs/features/city-forecast-screen-and-error-ui/spec.md`
> **Iteration**: 1

---

## 1. 4-Level Validation Matrix

| Validation Level | Status (`PASS` / `FAIL` / `SKIPPED`) | Summary & Evidence |
| :--- | :---: | :--- |
| **1. Spec Contract & Acceptance Scenarios** | `PASS` | Audited `git diff ec6363c..9b799fd` against all 6 `Given / When / Then` Acceptance Scenarios in `spec.md`. Exact 1:1 scope match (`1` created: `CityForecastSupport.kt`; `10` modified: `AppShellState.kt`, `AppState.kt`, `HomeNavGraph.kt`, `Navigation.kt`, `CityWeatherViewModel.kt`, `CityWeatherScreen.kt`, `FavoritesDetailScreen.kt`, `strings.xml`, `AppShellStateTest.kt`, `CityWeatherViewModelTest.kt`; `2` deleted: `FabState.kt`, `FabCustom.kt`; plus `PROGRESS.md` & `feature_list.json`). Zero edits to `ui/designsystem/**`, `app/src/test/snapshots/**`, `:domain`, `:data`, `:usecases`, `FavoritesScreen.kt`, `HighTemperatureAlertScreen.kt`, `MainActivity.kt`, `AndroidManifest.xml`, `spec.md`, or protected harness files. Zero KDoc authored/edited (`0` `/**` in `CityForecastSupport.kt`; only deleted file `FabState.kt`'s KDoc removed). Visual parity confirmed against all 3 Stitch `screen.png` references (`meteomarto_previsi_ciutat_atmospheric`, `meteomarto_error_previsi_ciutat`, `meteomarto_di_leg_log_out`) and `ic_error_forecast.webp` intact. |
| **2. Security & Scope Discipline** | `PASS` | `AndroidManifest.xml`, `MainActivity.kt`, `di/**`, and deep links untouched (`0` new exported components or Intent/PendingIntent regressions). Zero hardcoded secrets/API keys or sensitive state persisted in `SavedStateHandle`. Strict `WIP=1` scope with zero piggybacked cleanups. |
| **3. Compiler Evidence, Lint & Architecture** | `PASS` | Independently executed on JDK `21.0.11` inside `.worktrees/val-city-forecast-screen-and-error-ui`:<br>• `.\gradlew.bat assemblePreDebug --no-daemon`: **PASS** (`BUILD SUCCESSFUL in 1m 33s`, 52/52 tasks executed, `0` compiler warnings).<br>• `.\gradlew.bat testPreDebugUnitTest lintPreDebug --parallel --build-cache --configuration-cache --no-daemon`: **PASS** (`BUILD SUCCESSFUL in 1m 17s`, configuration cache stored; `:app:testPreDebugUnitTest` `98/98` across `18` classes = `38` pure JVM unit tests + `60` Roborazzi previews, `0` failed, `0` skipped; `lint-results-preDebug.xml` inspected: `0` warnings/errors on all `10` modified/created `.kt` files and all `3` added `strings.xml` entries; `3` pre-existing `UnusedResources` warnings in `strings.xml` predating `ec6363c`).<br>• Uncached `.\gradlew.bat :app:verifyRoborazziPreDebug :domain:test :usecases:test :data:test --rerun-tasks --no-daemon`: **PASS** (`BUILD SUCCESSFUL in 1m 52s`, 55/55 tasks executed; `results-summary.json`: `total=60, recorded=0, added=0, changed=0, unchanged=60`; `:domain:test` `1/1`, `:usecases:test` `3/3`, `:data:test` `3/3` = `7/7`, `0` failed/skipped).<br>• All **18 Mandatory REVISE Triggers** verified (`0` violations). Strict test budget respected (`0` net new `@Test`; `AppShellStateTest` `2/2 KEEP`, `CityWeatherViewModelTest` `3/3 KEEP`; `0` MockK, `0` Robolectric unit tests).<br>• **Mutation Testing (PITest)**: `SKIPPED` (`0` production `.kt` files modified in pure Kotlin/JVM modules `:domain`, `:usecases`, `:data`). |
| **4. Runtime, Activity Recreation & Process Death (`@android-cli`)** | `PASS` | Executed live on `emulator-5554` (API `37`) against pre-installed `com.martorell.albert.meteomartocompose` (`9b799fd`):<br>• Verified `CityWeatherScreen` under live `ExtremeAlertPalette` (`Mountain View`, `28.2°C`, warning icon) in BOTH OS Light Mode and OS Dark Mode: seamless dynamic TopAppBar, atmospheric radial backdrop, `MmWeatherInfo`, `Update forecast` pill CTA, bottom-end heart FAB (`primaryContainer`/`onPrimaryContainer`), bottom nav bar, and **light** status/gesture bar icons.<br>• Verified `FavoritesDetailScreen` (`Mountain View`) in BOTH OS Light Mode and OS Dark Mode: `DayBaselinePalette` (no `ExtremeAlert` leak), bold city title, crisp dark TopAppBar (`← City weather`), **dark** status/gesture bar icons, zero FAB/bottom bar, and clean Back -> `Favorites` (`DayBaselinePalette`) handoff.<br>• Verified cross-tab reactive Favorite FAB sync (`Remove from favorites` -> unmark in `Favorites` -> return to `City` -> immediately `Add to favorites` -> tap FAB -> immediately `Remove from favorites`).<br>• Verified offline `ErrorForecast` (`svc wifi/data disable` -> tap `Update forecast`) in BOTH OS Light Mode and OS Dark Mode: neutral `DayBaselinePalette`, `ic_error_forecast`, `"Failed to find out the city forecast"`, localized `"Connectivity error"`, zero FAB, dark system bar icons, and full recovery to `Mountain View` + `ExtremeAlertPalette` on reconnect.<br>• Verified `LogoutConfirmationDialog` inheriting `ExtremeAlertPalette` (`28.dp` corners, bold `HeadlineSmall`, flat `Cancel`, tonal pill `Continue`).<br>• Executed Probes 4A & 4B via `run-probe.mjs` across `FavoritesDetailScreen` (`PID 16120 -> 16469`), `CityWeatherScreen` with `LogoutDialog` open (`PID 16469 -> 16955`), and `CityWeatherScreen` after `Cancel` teardown (`PID 16955 -> 17203`) with `0` `AndroidRuntime:E`/`JavaBinder:E` crashes.<br>• Verified `200%` `font_scale` vertical scrolling, `nestedScrollConnection` TopAppBar collapse, and bottom FAB clearance (`0` clipping), then reset `font_scale=1.0`, `always_finish_activities=0`, and `Night mode: no`. |

---

## 2. Findings

### 2.1 Blocking Findings (Critical / High / Medium)
No blocking findings identified.

### 2.2 Non-Blocking Code Review Observations (Low / Spec-Smells / Cross-OS Risks)

* **Observation 1 (`app/src/main/java/com/martorell/albert/meteomartocompose/ui/screens/city/CityWeatherScreen.kt#L450`)**: In `LogoutDialogPalettesPreview`, the outer `Column(verticalArrangement = Arrangement.spacedBy(MeteoMartoTheme.spacing.medium))` reads `MeteoMartoTheme.spacing.medium` outside a `MeteoMartoTheme` wrapper (it works via `LocalFndSpacing`'s default `FndSpacing()`, but wrapping the outer `Column` in `MeteoMartoTheme` would make preview token scoping uniform with the rest of the file).
* **Observation 2 (`app/src/main/java/com/martorell/albert/meteomartocompose/ui/screens/city/CityForecastSupport.kt#L152-L156`)**: Inside `ForecastErrorContent`, the root `Box(modifier = modifier.background(...))` correctly lets callers own root sizing, while its children (`ForecastAtmosphericBackdrop` and scrollable `Column`) apply `Modifier.fillMaxSize()`. This is safe for its current full-screen callers (`CityWeatherScreen` and `FavoritesDetailScreen`, which both pass `Modifier.fillMaxSize()`), though using `Modifier.matchParentSize()` on `ForecastAtmosphericBackdrop` would avoid expanding the `Box` if `ForecastErrorContent` were ever reused in a bounded container.
* **Observation 3 (`app/src/main/res/values/strings.xml#L16, #L29, #L46`)**: `lint-results-preDebug.xml` reports 3 pre-existing `UnusedResources` warnings (`weather_warnings_tab`, `location_rationale_action`, `train_again`) that already existed at `ec6363c` before this feature. The only resource orphaned by this feature (`R.string.favorite`) was cleanly removed, and all 3 newly added strings are actively referenced with `0` warnings. Consider pruning those 3 legacy strings in a dedicated cleanup pass.
* **Observation 4 (Live `Continue` Logout Flow Preservation)**: During Level 4 emulator verification, `LogoutConfirmationDialog` open persistence and `Cancel` teardown were probed live via Probes 4A & 4B, while `Continue` (`onLogOutClicked()` -> `SavedStateHandle` key removal -> `logOutUseCase()` -> `AuthScreens.Login` under `DayBaselinePalette`) was verified via pure JVM unit tests (`CityWeatherViewModelTest` `@Test` #1) and static `NavigationShell` inspection (`ShellDestination.Other -> STATIC_DAY_BASELINE`) to preserve the emulator's authenticated Firebase session for downstream backlog slices.

---

## 3. Security Assessment Summary
* **Status**: `No issues found`
* **Details**: Zero changes to `AndroidManifest.xml`, `MainActivity.kt`, exported components, Intent/deep-link handling, or `PendingIntent`s. Zero hardcoded API keys, credentials, or secrets in the diff. `SavedStateHandle` stores only boolean dialog visibility (`KEY_LOGOUT_DIALOG_VISIBLE`, explicitly removed via `remove<Boolean>` on dismiss/confirm) and primitive route arg `"cityName"` (`FavoritesDetailViewModel`), complying with OWASP MASVS-STORAGE and Trigger #18.

---

## 3.1 Per-Test Value & Falsifiability Audit

| `@Test` | Subject & Real Complexity | Production Line That Breaks If Inverted | Verdict (`KEEP` / `CONSOLIDATE` / `DELETE`) |
| :--- | :--- | :--- | :---: |
| `AppShellStateTest.resolveChrome and tab selection map current forecast favorite detail favorites list and other routes` | Exhaustive `ShellDestination` -> `AppShellChrome` (incl. `ShellPaletteSource`) & top-level tab selection matrix across all 4 destination branches. | `AppShellState.kt#L44-L76` (`paletteSource` mapping for `CurrentLocationForecast`, `FavoriteCityDetail`, `FavoritesList`, `Other`) and `#L81-L89` | `KEEP` |
| `AppShellStateTest.cityForecast route contract normalizes cityName and preserves SavedStateHandle key` | Route normalization (`null`/empty/blank/trimmed `cityName`), `NAV_OPTIONS` uniqueness, and `@Serializable` `"cityName"` key contract for `SavedStateHandle`. | `Destinations.kt` (`CityForecast.fromCityName` / serializer descriptor) & `AppShellState.kt#L109-L120` | `KEEP` |
| `CityWeatherViewModelTest.current location mode is passive preserves loading across Room emissions recovers from GPS and persists logout dialog` | Passive init, single-flight `loadJob`, Room mid-flight `isLoading` isolation, `showFab` transitions, GPS error/recovery, and `SavedStateHandle` cold-restoration + teardown (`hideLogOutDialog` / `onLogOutClicked`). | `CityWeatherViewModel.kt#L83-L98`, `#L127-L149`, `#L240-L324`, `#L365-L387` | `KEEP` |
| `CityWeatherViewModelTest.onFavoriteClicked preserves newer Room telemetry across suspension and is ignored while loadJob is active` | Concurrency guard (`loadJob` / `favoriteToggleJob`), preserving newer Room telemetry across toggle suspension, and direct `CityContent.Success.forecast.isFavorite` state verification after retiring dead `isCityFavorite()`. | `CityWeatherViewModel.kt#L100-L125` | `KEEP` |
| `CityWeatherViewModelTest.startMonitoring activates only after current location load succeeds updates ExtremeAlert palette atomically and resets` | Alert monitoring gating, `ExtremeAlertPalette` atomic transition & reset to `SunnyPalette`, `AppLogger` `"TempAlert"` logging, and one-shot `events` channel emission. | `CityWeatherViewModel.kt#L191-L234` | `KEEP` |

*(Strict Test Budget: `0` net new `@Test` methods; `AppShellStateTest` = `2 @Test`, `CityWeatherViewModelTest` = `3 @Test`, all `<= 3`/class; `0` MockK, `0` Robolectric unit tests.)*

---

## 3.2 Adversarial Attempts Log

1. **Attempt — Scope, Protected-Path & KDoc Boundary Audit**: Checked `git diff --stat ec6363c..9b799fd` and `git diff ec6363c..9b799fd -- "*.kt"` for KDoc additions/edits, `ui/designsystem/**` changes, snapshot mutations, or protected harness edits -> **Result**: `PASS` (exact 13 code/test/resource files + `PROGRESS.md`/`feature_list.json`; `0` KDoc authored/edited; `0` Design System or snapshot edits).
2. **Attempt — Dead Code & Hygiene Grep Sweep (Triggers #5, #14, #15, #16)**: Grepped `app/src/` for `FabState`, `FabCustom`, `isFabVisible`, `updateIsFabVisible`, `setFabVisibility`, `fabIcon`, `onFabClick`, `isCityFavorite`, `R.string.favorite\b`, `Color(0x`, `@Suppress`, `collectAsState(`, wildcard imports, `init {`, `R` in ViewModels, `_state.value =`, `remember { mutableStateOf`, `onCleared(`, `left=`/`right=` -> **Result**: `PASS` (`0` violations across all touched/new files; all atmospheric glow ratios in `CityForecastSupport.kt` extracted to `private const val`).
3. **Attempt — `Navigation.kt` `favoriteDetailViewModel` Lifecycle & `ContextWrapper` Audit**: Inspected `Navigation.kt#L84-L116` & `#L219-L236` for `ViewModelStoreOwner` crashes on popping `FavoriteCityDetail` and `Activity` cast crashes under Hilt `ViewComponentManager.FragmentContextWrapper` -> **Result**: `PASS` (`favoriteDetailEntry` guarded by `currentEntryLifecycleState != null && currentEntryLifecycleState != Lifecycle.State.DESTROYED` via `currentStateAsState()`; `tailrec fun Context.findActivity()` safely unwraps `ContextWrapper`; `SideEffect` guarded by `!view.isInEditMode`; `CityWeatherScreen` `events` collected inside `repeatOnLifecycle(Lifecycle.State.STARTED)`).
4. **Attempt — Lint XML Deep Inspection (Refuting "0 warnings" claim)**: Parsed `app/build/reports/lint-results-preDebug.xml` across all 11 modified/created code/test/resource files -> **Result**: `PASS` (`0` warnings on all `10` `.kt` files and all `3` new strings; `3` `UnusedResources` warnings in `strings.xml` confirmed via `git grep` at `ec6363c` to be pre-existing legacy strings).
5. **Attempt — Uncached Roborazzi & Pure JVM Module Execution**: Ran `.\gradlew.bat :app:verifyRoborazziPreDebug :domain:test :usecases:test :data:test --rerun-tasks --no-daemon` on JDK `21.0.11` -> **Result**: `PASS` (`BUILD SUCCESSFUL in 1m 52s`, `60/60` Roborazzi `unchanged`, `:domain` `1/1`, `:usecases` `3/3`, `:data` `3/3`, `:app` `98/98`).
6. **Attempt — Dynamic Shell & System Bar Polarity Clash (OS Light vs. OS Dark Mode)**: Captured live `emulator-5554` screenshots of `CityWeatherScreen` (`ExtremeAlertPalette`), `FavoritesDetailScreen` (`DayBaselinePalette`), and offline `ErrorForecast` (`DayBaselinePalette`) in BOTH `Night mode: no` and `Night mode: yes` -> **Result**: `PASS` (white system bar icons on dark `ExtremeAlertPalette` even in OS Light Mode; dark system bar icons on light `DayBaselinePalette` even in OS Dark Mode; pixel-consistent deterministic palettes across OS themes).
7. **Attempt — Cross-Tab Stale Favorite FAB Bug**: Unmarked `Mountain View` from `Favorites` tab (confirming `"Unmark"` dialog) and returned immediately to `City` tab without tapping anything on `City` -> **Result**: `PASS` (FAB immediately updated from `"Remove from favorites"` to `"Add to favorites"` outline heart via reactive `StateFlow`; tapping FAB immediately restored `"Remove from favorites"`).
8. **Attempt — Offline Network Failure & Recovery**: Disabled `wifi` & `data` via `adb`, tapped `"Update forecast"`, inspected rendered `ErrorForecast` against Stitch `meteomarto_error_previsi_ciutat/screen.png`, then re-enabled connectivity and tapped `"Update forecast"` -> **Result**: `PASS` (neutral `DayBaselinePalette`, `ic_error_forecast`, `"Failed to find out the city forecast"`, `"Connectivity error"`, zero FAB, full recovery to `Mountain View` + `ExtremeAlertPalette`).
9. **Attempt — 200% `font_scale` Overflow & FAB Overlap**: Set `font_scale = 2.0`, scrolled `CityWeatherScreen` to the bottom, and inspected screenshot -> **Result**: `PASS` (TopAppBar collapsed smoothly via `nestedScrollConnection`, zero text clipping, `"Update forecast"` cleared the bottom-end Favorite FAB cleanly; reset `font_scale = 1.0`).
10. **Attempt — Activity Recreation (Probe 4A) & True LMK Process Death (Probe 4B)**: Ran `run-probe.mjs --mode=both` across `FavoritesDetailScreen`, `CityWeatherScreen` (`LogoutDialog` open), and `CityWeatherScreen` (`LogoutDialog` dismissed) + final `logcat` & `git status` check -> **Result**: `PASS` (`PID 16120 -> 16469 -> 16955 -> 17203`, `0` crashes, exact UI & `SavedStateHandle` persistence/teardown verified, worktree 100% clean).

---

## 3.3 Level 4 Process Death & Recreation Matrix

| Screen / Destination & Active State | Probe 4A (Activity Recreation) | Probe 4B (LMK `am kill` + Recents) | Logcat & Restored UI Evidence |
| :--- | :---: | :---: | :--- |
| `DashboardScreens.CityForecast(cityName = "Mountain View")` (`FavoritesDetailScreen`, `DayBaselinePalette`, bold title, TopAppBar Back) | `PASS` (`PID 16120 -> 16120`) | `PASS` (`PID 16120 -> 16469`) | `0` `AndroidRuntime:E`/`JavaBinder:E` crashes; `"City weather"` + `"Mountain View"` + telemetry (`28.2`, `mist`, `1031`, `0.0`) restored directly from `SavedStateHandle("cityName")` + Room SSOT; Back returned cleanly to `List of Favorites`. |
| `DashboardScreens.CityForecast(cityName = null)` (`CityWeatherScreen` + `LogoutConfirmationDialog` OPEN over `ExtremeAlertPalette`) | `PASS` (`PID 16469 -> 16469`) | `PASS` (`PID 16469 -> 16955`) | `0` crashes; `LogoutConfirmationDialog` (`"Log out"`, `"Are you sure to want to log out?"`, `"Cancel"`, `"Continue"`) restored via `SavedStateHandle` (`KEY_LOGOUT_DIALOG_VISIBLE`) inheriting `ExtremeAlertPalette`. |
| `DashboardScreens.CityForecast(cityName = null)` (`CityWeatherScreen` after `LogoutConfirmationDialog` `Cancel` teardown + `ExtremeAlertPalette` + reactive FAB) | `PASS` (`PID 16955 -> 16955`) | `PASS` (`PID 16955 -> 17203`) | `0` crashes; dialog did NOT resurrect (`SavedStateHandle` key removed); `"Mountain View"`, `"Update forecast"`, `"High temperature warning icon"`, `"Remove from favorites"` FAB, and `ExtremeAlertPalette` shell chrome restored cleanly. |

---

## 4. Implementation Repair Brief (Required when Verdict is `revise` or `block`)

N/A — Feature accepted and ready for `workflow-documenter`.


---

# Validation Report: city-forecast-screen-and-error-ui (Iteration 2 — PR #30 Review Round #1)

> 🟢 **Validator**: `[VALIDATOR · workflow-validator]`
> **Verdict**: `accept`
> **Spec Contract**: `docs/features/city-forecast-screen-and-error-ui/spec.md` & `docs/features/city-forecast-screen-and-error-ui/validator/pr-review.md` (`## PR Review Round #1`)
> **Iteration**: 2 — PR #30 Review Round #1 (`review-fix` Mode)

---

## 1. 4-Level Validation Matrix

| Validation Level | Status (`PASS` / `FAIL` / `SKIPPED`) | Summary & Evidence |
| :--- | :---: | :--- |
| **1. Spec Contract & Acceptance Scenarios** | `PASS` | Audited Round #1 delta (`git diff 6c3e5bd..0234c77`, HEAD `0234c77`) and cumulative feature diff (`ec6363c..0234c77`) against all 5 Findings in `pr-review.md` and all 6 `Given / When / Then` Acceptance Scenarios in `spec.md`: `AppShellConfig` rename (`0` code leftovers), `Navigation.kt` decomposition (`41` -> `31` imports) + `LocalInspectionMode.current`, `CityForecastSupport.kt` split into 4 dedicated files, CodeRabbit `Channel(Channel.CONFLATED)` + deferred `onHighTempAlertDelivered`, and Option B seamless shell backdrop + squircle `16dp` FAB + borderless `MmWeatherInfo` + dark-palette icon halo + strictly `7` `MmWeatherInfo*` PNGs updated (`53` others untouched; `60` total). `0` edits to `spec.md`, `pr-review.md`, durable docs, `:domain`, `:data`, `:usecases`, or protected harness files; `0` KDoc in all `6` new files; existing KDoc preserved verbatim. |
| **2. Security & Scope Discipline** | `PASS` | Zero changes to `AndroidManifest.xml`, `MainActivity.kt`, `di/**`, exported components, Intent/deep-link handling, or `PendingIntent`s. Zero hardcoded secrets/API keys. `SavedStateHandle` stores only boolean dialog visibility (`KEY_LOGOUT_DIALOG_VISIBLE`, explicitly removed on dismiss/confirm) and primitive `"cityName"`. |
| **3. Compiler Evidence, Lint & Architecture** | `PASS` | Independently executed on JDK `21.0.11` inside `.worktrees/val-city-forecast-screen-and-error-ui`:<br>• `.\gradlew.bat assemblePreDebug --no-daemon`: **PASS** (`1m 34s`, `0` compiler warnings).<br>• `.\gradlew.bat testPreDebugUnitTest lintPreDebug --parallel --build-cache --configuration-cache --no-daemon`: **PASS** (`1m 27s`, configuration cache stored; `0` Lint warnings/errors on all `16` touched/new `.kt` files & `3` new strings).<br>• Uncached `.\gradlew.bat :app:verifyRoborazziPreDebug :domain:test :usecases:test :data:test --rerun-tasks --no-daemon`: **PASS** (`2m 6s`; `results-summary.json`: `total=60, unchanged=60`; `:app` `98/98`, `:domain` `1/1`, `:usecases` `3/3`, `:data` `3/3`; `5/5 KEEP` audited tests, `0` net new `@Test`, `0` MockK/Robolectric unit tests).<br>• `.\gradlew.bat :app:dokkaGenerateHtml -PgenerateDocs -PdesignSystemDocs --no-daemon`: **PASS** (`1m 35s`, `0` Design System Dokka warnings; only expected stale `[AppShellChrome]` KDoc link in `AppShellState.kt` deferred to Stage 4).<br>• Visually inspected all `7` updated `MmWeatherInfo*` PNGs via `read_file`. |
| **4. Runtime, Activity Recreation & Process Death (`@android-cli`)** | `PASS` | Executed live on `emulator-5554` (API `37`) against pre-installed Round `#1` APK (`0234c77`): visually confirmed ZERO horizontal seam below `TopAppBarCustom` on `ErrorForecast` (`DayBaselinePalette`), `CityWeatherScreen` (`ExtremeAlertPalette`), and `FavoritesDetailScreen` (`SunnyPalette`); squircle `16dp` Favorite FAB + cross-tab reactive sync; borderless Stitch `MmWeatherInfo` + dark-palette radial icon halo; and Probes 4A & 4B across `FavoritesDetailScreen` (`PID 21701 -> 21701`, `22406 -> 22597`), `CityWeatherScreen` `LogoutConfirmationDialog` open (`PID 22597 -> 22985`), and post-`Cancel` dismiss (`PID 22985 -> 23264`) with `0` app crashes. |

## 2. Non-Blocking Observations (Stage 4 & Stage 5 Sync Targets)
- Sync KDoc in `AppShellState.kt` (`[AppShellChrome]` -> `[AppShellConfig]`), `AppState.kt`, `MmNavigation.kt` (`@param containerColor`), `MmWeatherInfo.kt` (borderless atmospheric layout + dark-palette icon halo), `CityWeatherViewModel.kt`, `CityWeatherScreen.kt`, `FavoritesDetailScreen.kt`, and non-trivial `internal` helpers; sync `docs/navigation-shell.md` and `docs/design-system.md` in Stage 5.

## 3. Verdict
**`VERDICT: accept`** — Ready for Stage 4 `workflow-documenter`, Stage 5 incremental consolidation, and push to PR `#30`.
