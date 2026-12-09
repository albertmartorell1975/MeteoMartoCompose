# Validation Report: city-forecast-state-and-palette

> 🟢 **Validator**: `[VALIDATOR · workflow-validator]`
> **Verdict**: `accept`
> **Spec Contract**: `docs/features/city-forecast-state-and-palette/spec.md`
> **Iteration**: 1 (`2026-12-09`, worktree `.worktrees/val-city-forecast-state-and-palette`, branch `wt/val-city-forecast-state-and-palette`, diff `bb66384..14af90b`)

---

## 1. 4-Level Validation Matrix

| Validation Level | Status (`PASS` / `FAIL` / `SKIPPED`) | Summary & Evidence |
| :--- | :---: | :--- |
| **1. Spec Contract & Acceptance Scenarios** | `PASS` | All 4 Acceptance Scenarios (`Given/When/Then`) and every implementation checklist item in `spec.md` §6 verified against `git diff bb66384..14af90b`. `CityForecastUiModel` (`@Immutable`, default-free, non-nullable), pure unit-free `CityForecastUiMapper` (`ExtremeAlert > Night > Sunny > Rain > DayBaseline`, current-location-only `ExtremeAlert`), passive `SavedStateHandle`-backed `CityWeatherViewModel` (`Job`/UDF guards replacing `Mutex`, Room infinite-`collect` deadlock eliminated), domain-decoupled `MmWeatherInfo(forecast: CityForecastUiModel)`, unified `CityWeatherScreen` + `HomeNavGraph.kt` (`parentEntry` vs `backStackEntry` scoping), and full retirement of all 5 legacy `FavoritesDetail*` files match `spec.md` verbatim. |
| **2. Security & Scope Discipline** | `PASS` | Exact scoped diff (`bb66384..14af90b`): `3` created, `7` modified, `5` deleted reviewable code/test files + `feature_list.json` + `PROGRESS.md`. Zero unauthorized edits to `Navigation.kt`, `FabState.kt`, `FabCustom.kt`, `strings.xml`, `AndroidManifest.xml`, `MainActivity.kt`, `:domain`, `:data`, `app/src/test/snapshots/**` (`60/60` PNGs untouched), `spec.md`, durable docs, or protected harness files. Zero KDoc authored/edited (Stage 4 `workflow-documenter` boundary preserved). `SavedStateHandle` keys are `private const val`, carry primitive ID/boolean only (zero domain objects / secrets), and `KEY_LOGOUT_DIALOG_VISIBLE` is removed via `remove<Boolean>` on dismiss and logout confirmation. |
| **3. Compiler Evidence, Lint & Architecture** | `PASS` | Independently re-executed on JDK `21.0.11` inside `.worktrees/val-city-forecast-state-and-palette`: `assemblePreDebug --no-daemon` (`BUILD SUCCESSFUL in 1m 35s`, `0` compiler warnings); `testPreDebugUnitTest lintPreDebug --parallel --build-cache --configuration-cache` (`BUILD SUCCESSFUL in 1m 6s`, config cache stored; `lint-results-preDebug.xml` `0` warnings across all `10` touched/new `.kt` files out of `62` pre-existing project items); uncached `:app:verifyRoborazziPreDebug :domain:test :usecases:test :data:test --rerun-tasks --no-daemon` (`BUILD SUCCESSFUL in 2m 5s`, `55/55` executed; `results-summary.json`: `60/60 unchanged`; `:app` `96/96` across `17` classes = `36` pure JVM + `60` Roborazzi, `:domain` `1/1`, `:usecases` `3/3`, `:data` `3/3`, `0` failed/skipped); `:app:dokkaGenerateHtml -PgenerateDocs -PdesignSystemDocs --no-daemon` (`BUILD SUCCESSFUL in 1m 43s`, only expected stale `[city]`/`[isHighTempAlertActive]` KDoc links in `MmWeatherInfo.kt` deferred to Stage 4). All **18 Mandatory REVISE Triggers** (incl. Trigger #18 Process Death) pass. `CityForecastUiMapperTest` (`2/2 KEEP`) & `CityWeatherViewModelTest` (`3/3 KEEP`), `-1` net `@Test`, `0` MockK, `0` Robolectric unit tests. Mutation Testing (PITest): `SKIPPED` (only pure-JVM change is `@Inject` data-class DI container `CityWeatherInteractors.kt` with zero branches; all logic changes are in Android module `:app`). |
| **4. Runtime, Activity Recreation & Process Death (`@android-cli`)** | `PASS` | Executed exclusively on `-s emulator-5554` (API `37`, pre-installed `com.martorell.albert.meteomartocompose` `preDebug` APK; zero physical devices touched). Verified live Accompanist permission grant -> `viewModel.onRefresh()` -> high-temp alert (`28.1°C`) -> `ExtremeAlertPalette` on Current Location (`"Mountain View"`, warning icon, `"Update forecast"` non-deadlocking refresh, Favorite FAB) vs. **`NightPalette`** (non-`ExtremeAlert`) on Favorite City Detail (`"Mountain View"`, bold title, zero warning icon, zero Refresh button, zero FAB, `"City weather"` + Back). Passed **Probe 4A** & **Probe 4B** (`PID_AFTER != PID_BEFORE`) on Current Location Logout dialog (`5999 -> 6580`), Logout dismiss teardown (`6580 -> 6759`, dialog did NOT reappear), and non-root Favorite City Detail (`6759 -> 7074`) + Back -> `Favorites` + `City` tab FAB preservation. `0` `AndroidRuntime:E` / `JavaBinder:E` errors in `logcat`; `--reset-only` verified `always_finish_activities=0 | Night mode: no`. |

---

## 2. Findings

### 2.1 Blocking Findings (Critical / High / Medium)
No blocking findings identified.

### 2.2 Non-Blocking Code Review Observations (Low / Spec-Smells / Cross-OS Risks)

* **Observation 1 (`CityWeatherViewModel.kt#L71`, `#L74`, `#L181`, `#L340`)**: `UiState.coordinates` is a pre-existing legacy field written in `CityWeatherViewModel` (`gpsDialogHid()` and `performCurrentLocationLoad()`) but never read by `CityWeatherScreen.kt`. Likewise, `UiState.isHighTempAlertActive` is now mirrored inside `CityContent.Success.forecast.isHighTempAlertActive` for UI rendering and is read only internally by `CityWeatherViewModel` (and tests) to re-map `currentCityDomain`. Both are faithful to `spec.md` §4 and `Non-Goals`; consider removing `coordinates` (and evaluating whether `isHighTempAlertActive` can become a private ViewModel property) during the downstream `city-forecast-screen-and-error-ui` UI polish slice.
* **Observation 2 (`CityForecastUiMapper.kt#L36-L47`)**: `formatDecimal(value: Double)` writes `val normalized = if (value == 0.0) DEFAULT_RAIN_VALUE else value`, which mixes a literal `0.0` beside `DEFAULT_RAIN_VALUE` and reuses a rain-named constant for temperature normalization. In addition, line 39 (`if (formatted == NEGATIVE_ZERO_TEXT) ZERO_TEXT else formatted`) already handles `-0.0` cleanly, so renaming `DEFAULT_RAIN_VALUE` / using a dedicated `ZERO_VALUE = 0.0` (or simplifying line 37) would improve readability without changing behavior.
* **Observation 3 (`CityWeatherViewModel.kt#L124-L145`, `#L458-L462`)**: In `onFavoriteClicked()`, if `onRefresh()` fails and invokes `clearCurrentCityObservation()` (`currentCityDomain = null`, `content = Error`) while `switchFavoriteUseCase(city)` is suspended, the resumed coroutine still guards `_state.update` with `if (current.content is CityContent.Success)` (preventing `Error` clobbering), yet unconditionally assigns `currentCityDomain = updatedCity` on line 131. Cancelling `favoriteToggleJob` inside `clearCurrentCityObservation()` (or checking `_state.value.content is CityContent.Success` before updating `currentCityDomain`) would close that theoretical race completely.
* **Observation 4 (`CityWeatherViewModel.kt#L410-L417`)**: Preserved legacy `else` branch in `observeCurrentCity()` sets `showFab = listOfCities.isNotEmpty()` when no city has `justAdded == true`. If Room holds saved favorites without a `justAdded` current-location row, the FAB could briefly appear while `currentCityDomain == null` (clicking is safely a no-op via `currentCityDomain ?: return`). Setting `showFab = false` in that `else` branch would tighten the invariant.
* **Observation 5 (`MmWeatherInfo.kt#L43-L44`)**: `:app:dokkaGenerateHtml -PgenerateDocs -PdesignSystemDocs` reports the 2 expected unresolved KDoc links (`[city]`, `[isHighTempAlertActive]`) because existing KDoc was preserved verbatim per `spec.md` §5 & §6; Stage 4 `workflow-documenter` should replace those `@param` tags with `@param forecast` so post-KDoc Dokka returns `0` warnings.

---

## 3. Security Assessment Summary
* **Status**: `No issues found`
* **Details**:
  * **Android Component & Intent Security (`android-intent-security`)**: Zero edits to `AndroidManifest.xml`, `MainActivity.kt`, deep links, or `Intent` handling.
  * **Bundle & `SavedStateHandle` Hygiene (OWASP MASVS-STORAGE / Trigger #18)**: Only primitive `"cityName"` (`String?`) and `"city_forecast_logout_dialog_visible"` (`Boolean`) are stored in `SavedStateHandle` via `private const val` keys; zero secrets, auth tokens, or large domain payloads (`CityWeatherDomain`) enter the saved-state Bundle; `KEY_LOGOUT_DIALOG_VISIBLE` is explicitly removed via `savedStateHandle.remove<Boolean>(...)` on both `hideLogOutDialog()` and `onLogOutClicked()`.
  * **Logging & Privacy**: `appLogger.debug(TEMP_ALERT_TAG, ...)` logs only current temperature and threshold (`°C`) — zero PII, credentials, or tokens.
  * **Secrets & Dependencies**: Zero secrets, API keys, or Gradle dependency changes.

---

## 3.1 Per-Test Value & Falsifiability Audit

| `@Test` | Subject & Real Complexity | Production Line That Breaks If Inverted | Verdict (`KEEP` / `CONSOLIDATE` / `DELETE`) |
| :--- | :--- | :--- | :---: |
| `CityForecastUiMapperTest.map formats unit-free telemetry and normalizes null or blank fields` | Non-trivial formatting & boundary normalization (`Locale.US` `"%.1f"`, `-0.0` & `-0.01` -> `"0.0"`, `null` rain -> `"0.0"`, `.trim()`, `null`/blank string normalization, `pressure.toString()`, unit-free invariant). | `CityForecastUiMapper.kt#L18-L25`, `#L36-L40` (dropping `.trim()`, `NEGATIVE_ZERO_TEXT` check, `?: DEFAULT_RAIN_VALUE`, or appending `"°C"`). | `KEEP` |
| `CityForecastUiMapperTest.map enforces palette precedence and restricts ExtremeAlert strictly to current location` | 5-tier palette precedence (`ExtremeAlert > Night > Sunny > Rain > DayBaseline`) and current-location-only `ExtremeAlert` suppression across all 4 fallback palettes. | `CityForecastUiMapper.kt#L16`, `#L27-L32` (removing `isCurrentLocation &&` or swapping precedence order). | `KEEP` |
| `CityWeatherViewModelTest.current location mode is passive loads idempotently guards in-flight refresh toggles favorite and persists logout dialog across recreation` | Passive init (`0` repo calls), intermediate `isLoading == true` transition + mid-flight `loadJob` idempotency (`CompletableDeferred`), favorite toggle, GPS-disabled -> `NeedsLocation` recovery, and black-box `SavedStateHandle` cold restoration + `remove<Boolean>` teardown (`keys().isEmpty()`). | `CityWeatherViewModel.kt#L89-L173`, `#L267-L313`, `#L379-L419` (breaking `loadJob` guard, `isFavorite` toggle, or `savedStateHandle.remove`). | `KEEP` |
| `CityWeatherViewModelTest.favorite detail mode restores cityName from SavedStateHandle loads dynamic palette without ExtremeAlert and surfaces errors` | `SavedStateHandle("cityName")` trimming & cold restoration, `isFavoriteDetail` isolation (zero location/monitoring/logout-dialog side effects), non-`ExtremeAlert` dynamic `SunnyPalette` on hot favorite (`40.0 > 30.0`), `onStart()` idempotency, and `DomainError.Local.NotFound` -> `DayBaselinePalette` error state. | `CityWeatherViewModel.kt#L46-L49`, `#L92-L96`, `#L157`, `#L219`, `#L422-L456` (leaking `ExtremeAlert` or location/monitoring into Favorite Detail). | `KEEP` |
| `CityWeatherViewModelTest.startMonitoring updates ExtremeAlert palette atomically on current location marks city notified and logs threshold` | Continuous Room stream + `CheckTemperatureThresholdUseCase` one-shot `events` emission, atomic `forecast.palette` -> `ExtremeAlertPalette` switch, `markCityAlertNotifiedUseCase(true)`, `"TempAlert"` logging, duplicate `startMonitoring()` guard, and temperature recovery (`<= threshold`) restoring `SunnyPalette` + `notified = false`. | `CityWeatherViewModel.kt#L218-L261` (failing to re-map `currentCityDomain`, breaking `monitoringJob?.isActive` guard, or failing to reset `notified = false`). | `KEEP` |

*Test Budget Check*: `2` new (`CityForecastUiMapperTest`) + `3` refactored (`CityWeatherViewModelTest`) - `3` retired (`FavoritesDetailViewModelTest.kt`) = **`-1` net `@Test`**, strictly `<= 3`/class, pure JVM with Manual Fakes + `MainDispatcherRule`, `0` MockK, `0` Robolectric unit tests.

---

## 3.2 Adversarial Attempts Log

1. **Attempt — Scope & Non-Goal Boundary Diff Check (`git diff --name-status bb66384..14af90b`)**: Verified every added, modified, and deleted path against `spec.md` §3 Expected File Changes and §2 Non-Goals. -> **Result**: `PASS` (exact `3` created, `7` modified, `5` deleted code/test files + `PROGRESS.md` + `feature_list.json`; `0` edits to `Navigation.kt`, `FabState.kt`, `FabCustom.kt`, `strings.xml`, `:domain`, `:data`, `app/src/test/snapshots/**`, `spec.md`, durable docs, or protected harness files; `0` KDoc lines added/modified).
2. **Attempt — 18-Trigger & Hygiene Static Grep Sweep**: Grepped across `.worktrees/val-city-forecast-state-and-palette` for `init {`, `import.*\.R$`, `_state.value =`, `Mutex` in `CityWeatherViewModel.kt`, legacy `FavoritesDetail`/`FavoriteDetail`, `domain.` in `MmWeatherInfo.kt`, `@Suppress`/`@SuppressLint`, `io.mockk`, `RobolectricTestRunner`, defaults/nullables (`=`/`?`) in `CityForecastUiModel.kt`, `withContext`, `remember { mutableStateOf`, and `onCleared`. -> **Result**: `PASS` (`0` violations across all patterns; exact `60` PNGs in `app/src/test/snapshots/`).
3. **Attempt — Concurrency, Interleaving & Deadlock Refutation (`CityWeatherViewModel.kt`)**: Traced both emission orders between `startMonitoring()` and `observeCurrentCity()`, concurrent `onRefresh()` while `loadJob` is suspended, `onFavoriteClicked()` during `observeCurrentCity()`, and `CityWeatherScreen` Accompanist permission grant (`!uiState.permissionsGranted` -> `viewModel.onRefresh()`). -> **Result**: `PASS` (`observeCurrentCity()` reads `_state.value.isHighTempAlertActive`, `startMonitoring()` re-maps `currentCityDomain` atomically, `loadJob` finishes cleanly without suspending on Room's infinite `Flow`, and permission grant flips `permissionsGranted = true` with zero recomposition loop; minor theoretical `currentCityDomain` window in `onFavoriteClicked()` recorded in §2.2 Observation 3).
4. **Attempt — `FndDensityProvider` Double-Scaling Check (`CityWeatherScreen.kt` -> `DesignSystem.kt` -> `FndDensityProvider.kt`)**: Audited nested `MeteoMartoTheme(palette = state.palette)` inside root `MeteoMartoComposeLayout(fontScale = fontScale)`. -> **Result**: `PASS` (default `fontScale = UserPreferences.DEFAULT_FONT_SCALE = 1.0f` multiplies density and fontScale by `1.0f`, preserving root scaling with zero double-scaling).
5. **Attempt — Independent Uncached JDK `21.0.11` Build, Lint XML, Roborazzi & Dokka Re-Execution**: Re-ran `assemblePreDebug --no-daemon` (`1m 35s`), `testPreDebugUnitTest lintPreDebug --parallel --build-cache --configuration-cache` (`1m 6s`, parsed `lint-results-preDebug.xml`), uncached `:app:verifyRoborazziPreDebug :domain:test :usecases:test :data:test --rerun-tasks --no-daemon` (`2m 5s`, parsed all `TEST-*.xml` & `results-summary.json`), and `:app:dokkaGenerateHtml -PgenerateDocs -PdesignSystemDocs --no-daemon` (`1m 43s`). -> **Result**: `PASS` (`0` compiler warnings, `0` lint warnings on all `10` touched/new `.kt` files, `60/60` Roborazzi `unchanged`, `:app` `96/96`, `:domain` `1/1`, `:usecases` `3/3`, `:data` `3/3`, Dokka passed with only expected deferred `MmWeatherInfo.kt` KDoc warnings).
6. **Attempt — Live Permission Grant, Non-Deadlocking Refresh, Palette Divergence & Process Death Probes on `emulator-5554`**: Signed in via documented `README.md` Demo Access (`meteomarto@gmail.com`), granted location permission live -> verified automatic `viewModel.onRefresh()` + `"High Temperature Alert!"` (`28.1°C`), visually inspected `current_location.png` (`ExtremeAlertPalette`, warning icon, normal title, `"Update forecast"`, FAB) vs `favorite_detail.png` (`NightPalette` non-`ExtremeAlert`, bold title, zero warning icon/Refresh/FAB), verified `"Update forecast"` does not deadlock, ran `run-probe.mjs` Probe 4A & 4B across Logout dialog open, Logout dialog dismissed teardown, and Favorite City Detail, verified Back -> `Favorites` and `City` tab FAB preservation, checked `logcat`, and ran `--reset-only`. -> **Result**: `PASS` (`0` crashes, `0` Binder errors, worktree `git status` clean).

---

## 3.3 Level 4 Process Death & Recreation Matrix

*(Executed exclusively on `-s emulator-5554`, API `37`, pre-installed `com.martorell.albert.meteomartocompose` `preDebug` APK; zero physical devices touched; `always_finish_activities` reset to `0` and `Night mode: no` verified via `--reset-only`.)*

| Screen / Destination & Active State | Probe 4A (Activity Recreation) | Probe 4B (LMK `am kill` + Recents) | Logcat & Restored UI Evidence |
| :--- | :---: | :---: | :--- |
| `DashboardScreens.CityForecast(cityName = null)` — Current Location (`"Mountain View"`, `28.1°C`, `ExtremeAlertPalette`) with **Logout confirmation dialog open** (`isLogoutDialogVisible == true`) | `PASS` (`PID 5999 -> 5999`) | `PASS` (`PID 5999 -> killed=true -> 6580`) | Restored directly onto `"Log out"` / `"Are you sure to want to log out?"` / `"Cancel"` / `"Continue"` across both recreation and LMK kill. `0` `AndroidRuntime:E` / `JavaBinder:E` errors. |
| `DashboardScreens.CityForecast(cityName = null)` — Current Location after **Logout dialog dismissed** (`Cancel` -> `hideLogOutDialog()` -> `savedStateHandle.remove<Boolean>`) | Covered by 4A above & JVM | `PASS` (`PID 6580 -> killed=true -> 6759`) | Restored directly onto `"Mountain View"` (`"Temperature: 28.1"`, `"High temperature warning icon"`, `"Update forecast"`, `"Favorite"` FAB) with **zero** Logout dialog reappearing. `0` logcat errors. |
| `DashboardScreens.CityForecast(cityName = "Mountain View")` — Non-root **Favorite City Detail** via `SavedStateHandle["cityName"]` (`NightPalette`, bold title, zero warning icon / Refresh / FAB, `"City weather"` + `"Back"`) | `PASS` (`PID 6759 -> 6759`) | `PASS` (`PID 6759 -> killed=true -> 7074`) | Restored directly onto Favorite City Detail reloading `"Mountain View"` (`"Temperature: 28.1"`, `"City weather"`, `"Back"`, zero warning icon/Refresh/FAB); tapping `"Back"` returned cleanly to `"List of Favorites"`, and tapping `"City"` tab restored Current Location with `"Favorite"` FAB intact. `0` logcat errors. |

---

## 4. Implementation Repair Brief (Required when Verdict is `revise` or `block`)

N/A — Feature accepted and ready for `workflow-documenter`.


---

# Validation Report: city-forecast-state-and-palette (Iteration 2 — PR #28 Review Round #1)

> 🟢 **Validator**: `[VALIDATOR · workflow-validator]`
> **Verdict**: `accept`
> **Spec Contract**: `docs/features/city-forecast-state-and-palette/spec.md` & `docs/features/city-forecast-state-and-palette/validator/pr-review.md` (`## PR Review Round #1` — Camí 1 SRP Amendment)
> **Iteration**: `2` (`2026-12-09`, commit `f545d6e`, Round `#1` delta `dfde1d4..f545d6e`, cumulative diff `3cae076..f545d6e`)

---

## 1. 4-Level Validation Matrix

| Validation Level | Status (`PASS` / `FAIL` / `SKIPPED`) | Summary & Evidence |
| :--- | :--- | :--- |
| **1. Spec Contract & Acceptance Scenarios** | `PASS` | All 5 Findings from `pr-review.md` (`## PR Review Round #1`) verified 100% against `dfde1d4..f545d6e` and cumulative `3cae076..f545d6e`: (1) SRP split cleanly removes `LoadCityWeatherByNameUseCase` from `CityWeatherInteractors.kt` (keeping `FavoriteDetailInteractors.kt` & `FavoriteDetailModule.kt` deleted), removes all `isFavoriteDetail` branching from `CityWeatherViewModel.kt` & `CityWeatherScreen.kt`, recreates lean `FavoritesDetailViewModel.kt` (direct `SavedStateHandle` + `LoadCityWeatherByNameUseCase` + `CityForecastUiMapper`, `0` DI module) & thin `FavoritesDetailScreen.kt` sharing `CityForecastUiModel`/`CityForecastUiMapper`/`SimpleWeatherPalette`/`MmWeatherInfo`, and routes `route.isFavoriteDetail` in `HomeNavGraph.kt` with `0` `Navigation.kt` edits; (2) `CityForecastUiMapper.map(..., locale: Locale = Locale.getDefault())` with locale-safe negative-zero normalization (`"-0.0"` -> `"0.0"`, `"-0,0"` -> `"0,0"`); (3) `onFavoriteClicked()` guarded by `favoriteToggleJob?.isActive == true \|\| loadJob?.isActive == true`, cancelled in `clearCurrentCityObservation()`, and updates only `favorite`/`isFavorite` on matching `currentCityDomain` & `CityContent.Success`; (4) zero `isLoading = false` writes inside `observeCurrentCity()` + `showFab = false` in `else`; (5) `startMonitoring()` removed from `onStart()`/`onRefresh()` and invoked exclusively inside `loadCityWeather()` `Result.Success`. |
| **2. Security & Scope Discipline** | `PASS` | Round `#1` delta (`dfde1d4..f545d6e`) touches strictly the 13 authorized files (`CityWeatherInteractors.kt`, `CityForecastUiMapper.kt`, `CityWeatherViewModel.kt`, `CityWeatherScreen.kt`, `HomeNavGraph.kt`, `FavoritesDetailViewModel.kt`, `FavoritesDetailScreen.kt`, `FakeCityWeatherDependencies.kt`, `CityForecastUiMapperTest.kt`, `CityWeatherViewModelTest.kt`, `FavoritesDetailViewModelTest.kt`, `PROGRESS.md`, `feature_list.json`). Zero edits to `spec.md`, `pr-review.md`, `docs/*.md`, `Navigation.kt`, `MmWeatherInfo.kt`, `strings.xml`, `app/src/test/snapshots/**`, `:domain`, `:data`, `AndroidManifest.xml`, or protected harness files. Zero KDoc authored/edited in Round `#1`. Zero security issues (`No issues found`). |
| **3. Compiler Evidence, Lint & Architecture** | `PASS` | Independently re-executed on JDK `21.0.11` inside `.worktrees/val-city-forecast-state-and-palette-r1`: `assemblePreDebug --no-daemon` (`1m 44s`, `0` warnings); `testPreDebugUnitTest lintPreDebug --parallel --build-cache --configuration-cache` (`1m 19s`, config cache stored; `lint-results-preDebug.xml`: `0` issues across all 13 touched/new `.kt` files); uncached `:app:verifyRoborazziPreDebug :domain:test :usecases:test :data:test --rerun-tasks --no-daemon` (`2m 18s`, 55/55 executed: `:app` `98/98` = `38` pure JVM + `60` Roborazzi previews, `results-summary.json` `60/60` `unchanged`, `:domain` `1/1`, `:usecases` `3/3`, `:data` `3/3`, total `105/105` passing); `:app:dokkaGenerateHtml -PgenerateDocs -PdesignSystemDocs --no-daemon` (`1m 39s`, `0` warnings). All 18 Mandatory REVISE Triggers pass (incl. Trigger #18 Process Death). All `7/7` audited `@Test` methods across the 3 touched/new test classes are `KEEP` (`<= 3`/class, `0` MockK, `0` Robolectric unit tests). Mutation Testing (PITest): `SKIPPED` (only pure JVM file touched in Round `#1` is `CityWeatherInteractors.kt`, a parameter-holder `data class` with zero executable logic). |
| **4. Runtime, Activity Recreation & Process Death (`@android-cli`)** | `PASS` | Verified live on `emulator-5554` (API `37`, `com.martorell.albert.meteomartocompose`): Current Location (`CityWeatherScreen` + `CityWeatherViewModel`) confirmed `ExtremeAlertPalette`, non-deadlocking `"Update forecast"`, Logout dialog Probe 4A & Probe 4B (`PID 10239 -> 10964`), and dismiss teardown Probe 4A & Probe 4B (`PID 10964 -> 11217`, dialog stayed dismissed); Favorite City Detail (`FavoritesDetailScreen` + `FavoritesDetailViewModel`, `"Mountain View"`) confirmed bold title, dynamic non-`ExtremeAlert` `NightPalette`, zero warning icon, zero `"Update forecast"`, zero FAB, Probe 4A & Probe 4B (`PID 11217 -> 11495`) restoring from Room SSOT, Back returning cleanly to `Favorites`, and `City` tab preserving Current Location FAB; `0` `AndroidRuntime:E` / `JavaBinder:E` logcat errors; final `--reset-only` hygiene verified (`always_finish_activities=0 \| Night mode: no`). |

---

## 2. Findings

### 2.1 Blocking Findings (Critical / High / Medium)
No blocking findings identified.

### 2.2 Non-Blocking Code Review Observations (Low / Spec-Smells / Cross-OS Risks)

* **Observation 1 (`CityWeatherViewModel.kt#L393-L399` — `monitoringJob` lifecycle on refresh failure)**: `clearCurrentCityObservation()` cancels `favoriteToggleJob` and `citiesObservationJob` and clears `currentCityDomain = null`, but does not cancel `monitoringJob`. Pre-existing behavior outside Round `#1` Finding 5's requested scope; consider cancelling `monitoringJob` inside `clearCurrentCityObservation()` in a future pass.
* **Observation 2 (`CityWeatherViewModel.kt#L382-L388` — `currentCityDomain` retained when `justAdded` disappears)**: In `observeCurrentCity()`'s `else` branch (no city with `justAdded`), `showFab` is correctly reset to `false`, while `currentCityDomain` and `CityContent.Success` keep the prior city. Clearing `currentCityDomain = null` in `else` would keep VM RAM state strictly aligned with `showFab = false`.
* **Observation 3 (`CityWeatherViewModel.kt#L62` — pre-existing unread `coordinates` field in `UiState`)**: Pre-existing legacy field untouched by Round `#1`; candidate for removal in downstream `city-forecast-screen-and-error-ui`.
* **Observation 4 (`FavoritesDetailScreen.kt#L36-L51` & `HomeNavGraph.kt#L33` — `nestedScrollConnection` not forwarded)**: Matches pre-feature `FavoritesDetailScreen` and `pr-review.md` Finding 1.5/1.6 verbatim (`FavoritesDetailScreen(modifier = modifier)`).
* **Observation 5 (Stage 4 Documenter KDoc sync targets)**: Sync KDoc in `CityForecastUiMapper.kt`, `CityWeatherViewModel.kt`, and `CityWeatherScreen.kt`, and add concise English KDoc to recreated `FavoritesDetailViewModel.kt` and `FavoritesDetailScreen.kt` during Stage 4 `workflow-documenter`.

---

## 3. Security Assessment Summary
* **Status**: `No issues found`
* **Details**: Zero changes to `AndroidManifest.xml`, deep links, intents, permissions, Room queries, or secrets/BuildConfig. `FavoritesDetailViewModel` reads only primitive `"cityName"` from `SavedStateHandle`, validates non-blank, and returns `DomainError.Local.NotFound` on blank/missing. `CityWeatherViewModel` persists only `KEY_LOGOUT_DIALOG_VISIBLE` (`Boolean`) and removes it cleanly via `savedStateHandle.remove<Boolean>(...)` on dismiss and logout confirmation.

---

## 3.1 Per-Test Value & Falsifiability Audit

| `@Test` | Subject & Real Complexity | Production Line That Breaks If Inverted | Verdict (`KEEP` / `CONSOLIDATE` / `DELETE`) |
| :--- | :--- | :--- | :---: |
| `CityForecastUiMapperTest.map formats unit-free localized telemetry and normalizes null or blank fields` | Locale-aware `String.format(locale, "%.1f")` (`Locale.US` + `es-ES`), locale-safe `-0.0`/`-0.01` negative-zero normalization, `null` rain default, trimming/blank normalization, unit-free guarantee | `CityForecastUiMapper.kt#L24-L31,#L42-L47` | `KEEP` |
| `CityForecastUiMapperTest.map enforces palette precedence and restricts ExtremeAlert strictly to current location` | 5-palette precedence (`ExtremeAlert > Night > Sunny > Rain > DayBaseline`) and `isCurrentLocation && isHighTempAlertActive` guard across `Locale.US` and `es-ES` | `CityForecastUiMapper.kt#L22,#L33-L38` | `KEEP` |
| `CityWeatherViewModelTest.current location mode is passive preserves loading across Room emissions recovers from GPS and persists logout dialog` | Passive init, `onStart()`/`onRefresh()` `loadJob` idempotency (`CompletableDeferred`), `observeCurrentCity()` NOT clearing `isLoading` during suspended refresh, `showFab = false` when `justAdded = false`, GPS `NeedsLocation` recovery, black-box `SavedStateHandle` cold restoration + `remove<Boolean>` teardown | `CityWeatherViewModel.kt#L83,#L92,#L130,#L136,#L145,#L243,#L324,#L368-L388` | `KEEP` |
| `CityWeatherViewModelTest.onFavoriteClicked preserves newer Room telemetry across suspension and is ignored while loadJob is active` | Suspended `switchFavoriteUseCase` interleaved with fresher Room temperature (`29.0`) preserving telemetry while toggling `isFavorite`, plus `loadJob?.isActive == true` guard ignoring clicks during active refresh | `CityWeatherViewModel.kt#L100,#L105-L122` | `KEEP` |
| `CityWeatherViewModelTest.startMonitoring activates only after current location load succeeds updates ExtremeAlert palette atomically and resets` | Delayed `startMonitoring()` (zero alert/DB reads on GPS error or suspended `loadJob`), one-shot `_events` emission, atomic `ExtremeAlertPalette` switch, notified flag + `"TempAlert"` log, duplicate `monitoringJob` guard, and `<= threshold` reset to `SunnyPalette` | `CityWeatherViewModel.kt#L194,#L199-L233,#L347-L348` | `KEEP` |
| `FavoritesDetailViewModelTest.favorites detail is passive trims SavedStateHandle cityName resolves dynamic palette without ExtremeAlert and restores cold` | Passive init, `SavedStateHandle("cityName")` trimming & cold restoration across fresh VM instance, hot sunny favorite (`40.0`) resolving `SunnyPalette` with `isHighTempAlertActive == false`, `onStart()` idempotency, and `onRefresh()` reload | `FavoritesDetailViewModel.kt#L28-L29,#L40-L41,#L51,#L56,#L77-L84` | `KEEP` |
| `FavoritesDetailViewModelTest.favorites detail emits Error under DayBaselinePalette for blank cityName or NotFound` | Blank `SavedStateHandle("cityName")` short-circuit to `DomainError.Local.NotFound` (zero repo call) and repository `Result.Error(NotFound)` surfacing `DetailContent.Error` under neutral `DayBaselinePalette` | `FavoritesDetailViewModel.kt#L61-L70,#L87-L91` | `KEEP` |

---

## 3.2 Adversarial Attempts Log

1. **Attempt — Round `#1` Scope & Prohibited-File Diff Guard**: Ran `git diff --name-status dfde1d4..f545d6e`, `git diff --name-status 3cae076..f545d6e`, verified deleted `FavoriteDetailInteractors.kt` & `FavoriteDetailModule.kt`, and verified `0` KDoc lines added/edited. -> **Result**: `PASS`.
2. **Attempt — 18-Trigger Static Hygiene Sweep**: Grepped worktree for `init {`, `import.*\.R$`, `_state.value =`, `Mutex`, `isFavoriteDetail` in `*CityWeather*.kt`, `domain.` in `MmWeatherInfo.kt`, `@Suppress`/`@SuppressLint`, `mockk`/`RobolectricTestRunner`, and `FavoriteDetailInteractors`/`FavoriteDetailModule`. -> **Result**: `PASS` (`0` violations).
3. **Attempt — Red-Teaming `CityForecastUiMapper.formatDecimal` Negative-Zero & Locale Edge Cases**: Traced `-0.0`, `-0.01`, `-0.05`, `0.0`, `null` rain under `Locale.US`, `es-ES`, and non-ASCII zero-digit locales. -> **Result**: `PASS`.
4. **Attempt — Red-Teaming `onFavoriteClicked()` Interleaved Room Emission & Test Falsifiability**: Verified fresher temperature preservation across suspension, different-city guard, `loadJob` guard, and `clearCurrentCityObservation()` cancellation. -> **Result**: `PASS`.
5. **Attempt — Red-Teaming `observeCurrentCity()` `isLoading` Ownership & `startMonitoring()` Ordering**: Verified zero `isLoading` writes in `observeCurrentCity()` and `loadCityWeather()` `Result.Success`-gated `startMonitoring()`. -> **Result**: `PASS`.
6. **Attempt — Independent Uncached Compiler, Lint XML, Roborazzi & Dokka Re-Execution (JDK `21.0.11`)**: `assemblePreDebug` (`1m 44s`, `0` warnings), `testPreDebugUnitTest lintPreDebug` (`1m 19s`, `0` warnings on all 13 touched/new `.kt` files), uncached `:app:verifyRoborazziPreDebug :domain:test :usecases:test :data:test --rerun-tasks` (`2m 18s`, `60/60` Roborazzi `unchanged`, `105/105` total tests passing), `:app:dokkaGenerateHtml -PgenerateDocs -PdesignSystemDocs` (`1m 39s`, `0` warnings). -> **Result**: `PASS`.
7. **Attempt — Live Emulator Runtime Visual, Non-Deadlocking Refresh & Process Death Probes (`emulator-5554`, API `37`)**: Verified `ExtremeAlertPalette` on Current Location vs bold-title `NightPalette` (non-`ExtremeAlert`) on Favorite Detail, non-deadlocking `"Update forecast"`, Probes 4A & 4B across Logout dialog open, Logout dialog dismiss teardown, and Favorite City Detail + Backstack return (`PID 10239 -> 10964 -> 11217 -> 11495`, `0` logcat errors, `--reset-only` verified). -> **Result**: `PASS`.

---

## 3.3 Level 4 Process Death & Recreation Matrix

| Screen / Destination & Active State | Probe 4A (Activity Recreation) | Probe 4B (LMK `am kill` + Recents) | Logcat & Restored UI Evidence |
| :--- | :---: | :---: | :--- |
| `DashboardScreens.CityForecast(cityName = null)` — Current Location (`CityWeatherScreen` + `CityWeatherViewModel`) with Logout confirmation dialog open | `PASS` | `PASS` | `PID 10239 -> 10239` (4A), `10239 -> killed=true -> 10964` (4B); `0` crashes; restored Logout dialog via `SavedStateHandle`. |
| `DashboardScreens.CityForecast(cityName = null)` — Current Location (`CityWeatherScreen` + `CityWeatherViewModel`) after Logout dialog Cancel teardown | `PASS` | `PASS` | `PID 10964 -> 10964` (4A), `10964 -> killed=true -> 11217` (4B); `0` crashes; restored `Mountain View` (`ExtremeAlertPalette`) with Logout dialog NOT reappearing (`savedStateHandle.remove` verified). |
| `DashboardScreens.CityForecast(cityName = "Mountain View")` — Non-root Favorite City Detail (`FavoritesDetailScreen` + `FavoritesDetailViewModel`) + Backstack return | `PASS` | `PASS` | `PID 11217 -> 11217` (4A), `11217 -> killed=true -> 11495` (4B); `0` crashes; restored bold `"Mountain View"` under `NightPalette` (non-`ExtremeAlert`, `0` warning icon, `0` Refresh button, `0` FAB) from Room SSOT; Back returned cleanly to `"List of Favorites"`; `City` tab preserved Current Location FAB & `"Update forecast"`. |

---

## 4. Implementation Repair Brief

N/A — Feature accepted and ready for `workflow-documenter`.
