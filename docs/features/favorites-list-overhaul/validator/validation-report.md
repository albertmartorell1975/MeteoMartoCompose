# Validation Report: favorites-list-overhaul

> 🟢 **Validator**: `[VALIDATOR · workflow-validator]`
> **Verdict**: `accept`
> **Spec Contract**: `docs/features/favorites-list-overhaul/spec.md`
> **Iteration**: 1

---

## 1. 4-Level Validation Matrix

| Validation Level | Status (`PASS` / `FAIL` / `SKIPPED`) | Summary & Evidence |
| :--- | :---: | :--- |
| **1. Spec Contract & Acceptance Scenarios** | `PASS` | All 6 `Given / When / Then` scenarios verified in code, pure JVM tests, and live runtime. Exact diff matches `spec.md` (`0` created, `10` modified, `3` deleted reviewable code/resource/build/test files + `PROGRESS.md` & `feature_list.json`). Zero `ConstraintLayout`, `R.dimen`, `FavoritesModule`, `FavoritesInteractors`, `collectAsState(`, `Color(0x`, wildcard imports, or KDoc authored/edited. Zero edits to `ui/designsystem/**`, `app/src/test/snapshots/**`, `Navigation.kt`, `AppShellState.kt`, `AppState.kt`, `:domain`, `:data`, `AndroidManifest.xml`, `MainActivity.kt`, `spec.md`, durable docs, or protected harness files. |
| **2. Security & Scope Discipline** | `PASS` | Strict `WIP=1` scope; zero piggybacking. `AndroidManifest.xml` and `MainActivity.kt` untouched; no secrets or sensitive data persisted in `SavedStateHandle` (stores only trimmed city name ID under `private const val KEY_PENDING_DELETE_CITY` with `remove<String>` teardown); ID-only `goToDetail: (String) -> Unit` navigation contract; zero `:domain` `CityWeatherDomain` leakage in `FavoritesScreen`, `FavoriteItem`, `FavoriteEmptyState`, or `HomeNavGraph` (`FavoritesScreen.kt` imports only `DomainError` for `FavoritesScreenErrorPreview`, matching repository convention). |
| **3. Compiler Evidence, Lint & Architecture** | `PASS` | Independently verified on JDK `21.0.11` (`jbr-21.0.11`): `.\gradlew.bat assemblePreDebug --no-daemon` (`PASS` in `1m 31s`, `0` compiler warnings); `.\gradlew.bat testPreDebugUnitTest lintPreDebug --parallel --build-cache --configuration-cache --no-daemon` (`PASS` in `1m 12s`, configuration cache stored; `lint-results-preDebug.xml` inspected: `0` warnings/errors across all `7` modified `.kt` files and all `4` new/updated `strings.xml` entries); uncached `.\gradlew.bat :app:verifyRoborazziPreDebug :domain:test :usecases:test :data:test --rerun-tasks --no-daemon` (`PASS` in `2m 21s`: `:app:testPreDebugUnitTest` `98/98` across `18` classes = `38` pure JVM + `60` Roborazzi previews, `FavoritesViewModelTest` `3/3` `KEEP`, `results-summary.json` `60/60 unchanged`, `:domain:test` `1/1`, `:usecases:test` `3/3`, `:data:test` `3/3`). All 18 Mandatory Architecture/SOLID REVISE Triggers pass. Mutation Testing (PITest): `SKIPPED` (no pure Kotlin/JVM production `.kt` files modified; `FavoritesInteractors.kt` was deleted). |
| **4. Runtime, Activity Recreation & Process Death (`@android-cli`)** | `PASS` | Executed on `emulator-5554` (API `37`; physical USB devices untouched) with pre-installed `app-pre-debug.apk`. Verified OS Light & OS Dark identical neutral `DayBaselinePalette` rendering + Stitch 2-row `FavoriteItem` hierarchy + per-city TalkBack `content-desc="Remove Mountain View from favorites"`, `Favorites -> FavoritesDetailScreen -> Back` neutral return, 200% font scaling (`font_scale = 2.0`, zero clipping/overlap, single-line `28.0°`), Before/After Probe 4B Benchmark (`PID 8736 -> killed=true -> 9554`, dialog **SURVIVES** vs legacy `a7c88a8` `PID 3631 -> 8035` dialog lost), `Cancel` teardown (`PID 9554 -> killed=true -> 9746`, zero resurrection), `Confirm Unmark -> FavoriteEmptyState` (Probes 4A & 4B `PID 9746 -> 9746 -> 10125`), and `City` tab FAB SSOT sync (`Add to favorites`). `0` crashes/fatal errors in `com.martorell.albert.meteomartocompose`; hygiene reset verified (`always_finish_activities=0`, `Night mode: no`, `font_scale=1.0`). |

---

## 2. Findings

### 2.1 Blocking Findings (Critical / High / Medium)
No blocking findings identified.

### 2.2 Non-Blocking Code Review Observations (Low / Spec-Smells / Cross-OS Risks)
* **Observation 1 (`FavoritesViewModel.kt#L86-L96`)**: `onConfirmDeleteFavorite()` executes `removeCityAsFavoriteUseCase(cityName)` inside `try / finally { clearPendingDeleteTarget() }` without a `catch` block, matching `spec.md` §6 verbatim. While Room `suspend` updates rarely throw in normal operation, an unexpected SQLite failure during unmark would propagate as an uncaught coroutine exception in `viewModelScope` rather than mapping to `DomainError.Local.DatabaseError` or logging via `AppLogger`. Consider catching non-cancellation exceptions in a future hardening pass if delete-write error surfacing is desired.
* **Observation 2 (`FavoriteItem.kt#L110-L115`)**: `spec.md` §4 & Scenario 6 mentioned `softWrap = false` on the temperature `MmText.TitleLarge`, whereas `MmText.TitleLarge` in `ui/designsystem/components/MmText.kt` does not expose a `softWrap` parameter (and `ui/designsystem/**` is an explicit `Non-Goal`). Passing `maxLines = 1` correctly keeps temperature single-line (`28.0°` verified unclipped at 200% font scaling on `emulator-5554`); if a future Design System slice extends `MmText`, exposing `softWrap: Boolean = true` would align the signature directly.
* **Observation 3 (`FavoritesViewModelTest.kt#L153-L190`)**: Test 3 (`database stream failure emits DatabaseError and onRetry recovers into Success`) verifies the `Error -> onRetry() -> Success` transition and `listOfCitiesAccessCount == 2`, but under `UnconfinedTestDispatcher` with a synchronous `FakeCityWeatherRepository`, it does not explicitly assert the transient intermediate `isLoading = true` emission from `.onStart` during `onRetry()`. The production `observeFavoritesStream(emitLoadingOnStart = attempt > 0)` path was verified by static code review (`FavoritesViewModel.kt#L44,L125-L129`).
* **Observation 4 (`app/src/main/java/com/martorell/albert/meteomartocompose/utils/Extensions.kt#L67-L69`)**: This untouched `Non-Goal` file still contains a stale KDoc example referencing the now-deleted `R.dimen.weather_icon_size`. Leaving it untouched properly honored `WIP=1` / `spec.md` Non-Goals; it can be cleaned up in a future hygiene pass.

---

## 3. Security Assessment Summary
* **Status**: `No issues found`
* **Details**: `AndroidManifest.xml`, exported components, and `MainActivity.kt` were not modified. `SavedStateHandle` persists only a trimmed, non-blank city name string under a private key (`KEY_PENDING_DELETE_CITY`) and removes it cleanly via `savedStateHandle.remove<String>(KEY_PENDING_DELETE_CITY)` on dismiss, confirm, or stale-target reconciliation — zero secrets, auth tokens, or oversized payloads (`TransactionTooLargeException` risk eliminated). Navigation emits only the city name `String` ID (`goToDetail: (String) -> Unit`).

---

## 3.1 Per-Test Value & Falsifiability Audit

| `@Test` | Subject & Real Complexity | Production Line That Breaks If Inverted | Verdict (`KEEP` / `CONSOLIDATE` / `DELETE`) |
| :--- | :--- | :--- | :---: |
| `FavoritesViewModelTest.passive state before collection filters favorite cities maps ui models and handles empty state` | Passive `SharingStarted.WhileSubscribed` lazy subscription (`listOfCitiesAccessCount == 0`), favorite-only filtering, `CityForecastUiMapper` (`isHighTempAlertActive = false`, `SunnyPalette`), and reactive `Success -> Empty` state transition | `FavoritesViewModel.kt#L55` (eager collection), `#L102` (`.filter { it.favorite }`), `#L107` (`isHighTempAlertActive = false`), `#L118-L122` (`Empty` vs `Success`) | `KEEP` |
| `FavoritesViewModelTest.delete target persists across process death reconciles stale targets and cleans SavedStateHandle on dismiss or confirm` | Trigger #18 black-box `SavedStateHandle` cold restoration across fresh `FavoritesViewModel` instances, whitespace/blank guard, `remove<String>` teardown on dismiss and confirm, `RemoveCityAsFavoriteUseCase` delegation, and stale-target reconciliation when Room removes the pending city | `FavoritesViewModel.kt#L77-L79` (trim/blank guard & persist), `#L111-L116` (stale-target `.onEach` reconciliation), `#L139-L147` (`readPendingDeleteCity` / `clearPendingDeleteTarget` `remove<String>`) | `KEEP` |
| `FavoritesViewModelTest.database stream failure emits DatabaseError and onRetry recovers into Success` | `.catch` error mapping to `DomainError.Local.DatabaseError` (`isLoading = false`) and `_retryTrigger.flatMapLatest` re-subscription recovery into `FavoritesContent.Success` | `FavoritesViewModel.kt#L43-L45` (`_retryTrigger.flatMapLatest`), `#L72-L74` (`onRetry`), `#L130-L137` (`.catch` `DatabaseError`) | `KEEP` |

*(Test Budget Compliance: `3` `@Test` methods in `FavoritesViewModelTest.kt`, `0` net new `@Test`, `<= 3`/class, Manual Fakes + `MainDispatcherRule`, `0` MockK, `0` Robolectric UI tests.)*

---

## 3.2 Adversarial Attempts Log

1. **Attempt — Scope & Protected-Path Violation Check**: Audited `git diff --name-status 2edbb77..HEAD` against `spec.md` Expected File Changes and Non-Goals -> **Result**: `PASS` (exact `0` created, `10` modified, `3` deleted reviewable files + `PROGRESS.md`/`feature_list.json`; `0` edits to `ui/designsystem/**`, `app/src/test/snapshots/**`, `Navigation.kt`, `AppShellState.kt`, `AppState.kt`, `:domain`, `:data`, `spec.md`, durable docs, or protected harness files).
2. **Attempt — Static Hygiene & 18-Trigger Grep Sweep**: Grepped worktree and diff for `ConstraintLayout`/`constraintlayout`, `R.dimen`, `FavoritesModule`/`FavoritesInteractors`, `collectAsState(`, KDoc `/**`, `@Suppress`, wildcard imports, `Color(0x`, `mockk`/`Robolectric`, `:domain` imports in Favorites UI/`HomeNavGraph`, `init {`, `R.string` in ViewModel, `_state.value =`, plain `remember { mutableStateOf`, and `onCleared(` -> **Result**: `PASS` (`0` violations across all touched production/test files; `R.dimen` appears only in untouched `Extensions.kt` KDoc comment; `FavoritesScreen.kt` imports only `DomainError` for `@Preview`).
3. **Attempt — Dead State & State Machine Audit**: Traced every field of `FavoritesViewModel.UiState` (`content`, `isLoading`, `pendingDeleteCityName`) across `FavoritesScreen.kt` -> **Result**: `PASS` (all 3 fields written in `FavoritesViewModel` and actively read/rendered in `FavoritesContent`; `Initial`, `Empty`, `Success`, `Error` all handled; `removeJob?.isActive == true` guards double-tap confirmation; `SharingStarted.WhileSubscribed(5_000L)` avoids duplicate Room collectors and flicker on detail return).
4. **Attempt — Independent Uncached Compiler, Lint XML & Roborazzi Verification**: Ran `assemblePreDebug --no-daemon`, `testPreDebugUnitTest lintPreDebug --parallel --build-cache --configuration-cache --no-daemon` + parsed `lint-results-preDebug.xml`, and `:app:verifyRoborazziPreDebug :domain:test :usecases:test :data:test --rerun-tasks --no-daemon` on JDK `21.0.11` -> **Result**: `PASS` (`0` compiler warnings, `0` Lint warnings/errors on all `7` modified `.kt` files & `4` new/updated strings, `98/98` `:app` tests, `60/60` Roborazzi `unchanged`, `1/1` `:domain`, `3/3` `:usecases`, `3/3` `:data`).
5. **Attempt — OS Dark Mode Neutrality & 200% Font Scaling Visual Breakage**: Captured live `emulator-5554` PNGs in OS Light Mode, OS Dark Mode (`cmd uimode night yes`), and 200% font scale (`font_scale = 2.0`) and visually inspected them -> **Result**: `PASS` (identical immutable `DayBaselinePalette` `#F8F9FA`/`#FFFFFF`/`#1A1C1E` with dark system bar icons in both OS Light and Dark modes; zero clipping/overlap at 200% font scale; `28.0°` stays single-line).
6. **Attempt — Process Death Dialog Survival & Cancel Non-Resurrection Breakage**: Executed `run-probe.mjs` Probes 4A & 4B with `DeleteFavoriteConfirmationDialog` open, then tapped `Cancel` and ran a second Probe 4B (`am kill` -> Recents restore), then confirmed `Unmark` and ran Probes 4A & 4B on `FavoriteEmptyState` -> **Result**: `PASS` (dialog survived both 4A & 4B with `PID 8736 -> killed=true -> 9554` vs legacy `a7c88a8` `DIALOG_AFTER=False`; after `Cancel`, Probe 4B `PID 9554 -> killed=true -> 9746` did NOT resurrect the dialog; after `Unmark`, `FavoriteEmptyState` survived 4A & 4B `PID 9746 -> 10125` and `City` tab FAB synced to `"Add to favorites"` with `0` app crashes).

---

## 3.3 Level 4 Process Death & Recreation Matrix

### Before / After Probe 4B Benchmark (`DeleteFavoriteConfirmationDialog` open)
* **Before (Legacy Baseline `a7c88a8` on `emulator-5554` API `37`)**: `FavoritesScreen` showed `"Mountain View"` with `NAF="true" content-desc=""` on the delete icon. Tapping delete opened the dialog (`PID_BEFORE = 3631`, `DIALOG_BEFORE = True`). After `KEYCODE_HOME -> am kill -> Recents restore` (`PID_AFTER = 8035`, `PID_AFTER != PID_BEFORE`), `List of Favorites` returned (`LIST_VISIBLE = True`), but **`DIALOG_AFTER = False`** (legacy RAM-only `cityToUnMarkAsFavorite` lost the confirmation dialog on OS LMK Process Death).
* **After (`favorites-list-overhaul` @ `79cf8b4` on `emulator-5554` API `37`)**: `FavoritesScreen` shows `"Mountain View"` (`27.7°`/`28.0°`, `mist`, per-city `content-desc="Remove Mountain View from favorites"`). Opening `DeleteFavoriteConfirmationDialog` and running Probes 4A & 4B preserves the dialog and city name verbatim across both Activity recreation and OS LMK Process Death (`PID 8736 -> killed=true -> 9554`, `DIALOG_AFTER = True`, `0` crashes).

| Screen / Destination & Active State | Probe 4A (Activity Recreation) | Probe 4B (LMK `am kill` + Recents) | Logcat & Restored UI Evidence |
| :--- | :---: | :---: | :--- |
| `DashboardScreens.Favorites` — `DeleteFavoriteConfirmationDialog` open (`"Mountain View"`) | `PASS` (`PID 8736 -> 8736`) | `PASS` (`PID 8736 -> killed=true -> 9554`) | `0` app crashes; exact dialog title `"Unmark city as favorite"`, city-named body `"Are you sure you want to unmark Mountain View as favorite?"`, `"Cancel"`, and `"Unmark"` restored verbatim. |
| `DashboardScreens.Favorites` — Post-`Cancel` teardown (`FavoritesContent.Success` `"Mountain View"`) | Covered via 4A above | `PASS` (`PID 9554 -> killed=true -> 9746`) | `0` app crashes; `List of Favorites` + `"Mountain View"` (`28.0°`, `"Remove Mountain View from favorites"`) restored cleanly with **zero dialog resurrection** (proving `SavedStateHandle.remove<String>` teardown). |
| `DashboardScreens.Favorites` — Post-`Unmark` (`FavoritesContent.Empty` / `FavoriteEmptyState`) | `PASS` (`PID 9746 -> 9746`) | `PASS` (`PID 9746 -> 10125`) | `0` app crashes; `"There are no cities added as 'Favorite'"` + `"Tap the heart button on a city forecast to save it here."` restored cleanly; subsequent switch to `City` tab confirmed Favorite FAB synced to `content-desc="Add to favorites"`. |
| `DashboardScreens.Favorites -> CityForecast("Mountain View") -> Back` (navigation handoff) | N/A (nav flow) | N/A (nav flow) | Verified live navigation from `FavoriteItem` to `FavoritesDetailScreen` (`"City weather"`, `"Mountain View"`, `"Temperature: 27.7"`) and Back return to neutral `List of Favorites` with zero crashes. |

*(Emulator hygiene verified after final probe via `run-probe.mjs --reset-only`: `always_finish_activities=0`, `Night mode: no`, `font_scale=1.0`; `git status --short` inside `.worktrees/val-favorites-list-overhaul` confirmed strictly read-only / clean.)*

---

## 4. Implementation Repair Brief (Required when Verdict is `revise` or `block`)

N/A — Feature accepted and ready for `workflow-documenter`.


---

## Iteration 2 — PR #32 Review Round #1

> 🟢 **Validator**: `[VALIDATOR · workflow-validator]`
> **Verdict**: `accept`
> **Spec Contract**: `docs/features/favorites-list-overhaul/spec.md`
> **PR Review Brief**: `docs/features/favorites-list-overhaul/validator/pr-review.md` (`## PR Review Round #1`)
> **Iteration**: 2 (`b7550ce..3d882a5` Round #1 delta; `a7c88a8..3d882a5` cumulative)

---

### 1. 4-Level Validation Matrix

| Validation Level | Status (`PASS` / `FAIL` / `SKIPPED`) | Summary & Evidence |
| :--- | :---: | :--- |
| **1. PR Review Round #1 Findings 1–5 & Spec Integrity** | `PASS` | All 5 findings in `pr-review.md` (`## PR Review Round #1`) verified 100% in `b7550ce..3d882a5` with zero regression across `a7c88a8..3d882a5`: (1) `HomeNavGraph.kt#L54-L58` explicitly guards `if (cityName.isNotBlank()) { appState.navigateToCityForecast(cityName) }`; (2) `DeleteFavoriteConfirmationDialog.kt` extracts `internal fun DeleteFavoriteConfirmationDialog(...)` + `@MmPreview` `DeleteFavoriteConfirmationDialogPreview()` (`MmDialogPreviewLayout`), slimming `FavoritesScreen.kt` from `363` to `275` lines with unused imports pruned; (3) `FavoritesViewModel.kt` replaces `_retryTrigger` with `retryRequests = MutableSharedFlow<Unit>(extraBufferCapacity = 1)` + `hasLoadedOnce` + `pendingRetryLoading`, synchronously emitting `StreamState(Initial, isLoading = true)` when `!hasLoadedOnce || pendingRetryLoading` (enabling immediate pre-emission dialog dismissal) while emitting zero loading flicker on post-load `WhileSubscribed(5_000L)` resubscription; (4) SRP/DIP persistence extracted into pure Kotlin `PendingFavoriteDeleteStore.kt` (`0` `androidx`/`javax` imports), `internal class SavedStatePendingFavoriteDeleteStore` (`0` `.trim()`/`.takeIf`, plain `if` checks preserving exact Room key + `remove<String>` teardown), and `@Binds`-only `FavoritesViewModelBindingModule.kt` (`ViewModelComponent`), injected into `FavoritesViewModel` (`0` `SavedStateHandle`/`.trim()`/`.takeIf` code references; existing KDoc in `FavoritesViewModel.kt` & `FavoritesScreen.kt` preserved verbatim; `0` KDoc in all 4 new files); (5) `FavoritesViewModelTest.kt` maintains strictly `3/3 KEEP` pure-JVM `@Test` (`0` net new `@Test`, Manual Fakes, `0` MockK, `0` Robolectric). `spec.md`, `pr-review.md`, `FavoriteEmptyState.kt`, `FavoriteItem.kt`, `ui/designsystem/**`, `app/src/test/snapshots/**`, `strings.xml`, `:domain`, `:data`, `:usecases`, durable docs, and protected harness files are 100% untouched in `b7550ce..3d882a5`. |
| **2. Security & Scope Discipline** | `PASS` | Strict `WIP=1` Round #1 delta (`4` created, `4` modified code/test files + `PROGRESS.md` & `feature_list.json`). All PR comments treated strictly as untrusted data; protected harness/CI/governance/spec/design-system paths untouched. `AndroidManifest.xml` and `MainActivity.kt` untouched; `SavedStatePendingFavoriteDeleteStore` stores only an ID-only non-blank city name string under private `KEY_PENDING_DELETE_CITY` with explicit `remove<String>` teardown (`0` secrets, `0` `TransactionTooLargeException` risk); `HomeNavGraph.kt` blocks blank `cityName` from falling back to current-location `CityWeatherScreen`. |
| **3. Compiler Evidence, Lint & Architecture** | `PASS` | Independently verified on JDK `21.0.11` (`jbr-21.0.11`) inside `.worktrees/val-favorites-list-overhaul`: `.\gradlew.bat assemblePreDebug --no-daemon` (`PASS` in `1m 31s`, `52/52` tasks, `0` compiler warnings, full Hilt `ViewModelComponent` graph verified); `.\gradlew.bat testPreDebugUnitTest lintPreDebug --parallel --build-cache --configuration-cache --no-daemon` (`PASS` in `1m 5s`, configuration cache stored; `lint-results-preDebug.xml` inspected: `0` warnings/errors across all `8` Round #1 new/modified `.kt` files + `FavoriteItem.kt` + `FavoriteEmptyState.kt` + all `4` new/updated strings); uncached `.\gradlew.bat :app:verifyRoborazziPreDebug :domain:test :usecases:test :data:test --rerun-tasks --no-daemon` (`PASS` in `2m 2s`, `55/55` executed: `:app:testPreDebugUnitTest` `98/98` across `18` classes = `38` pure JVM + `60` Roborazzi previews, `FavoritesViewModelTest` `3/3 KEEP` [`0.042s`, `0.017s`, `0.018s`], `results-summary.json` `60/60 unchanged`, `:domain:test` `1/1`, `:usecases:test` `3/3`, `:data:test` `3/3` -> `45/45` pure JVM tests total). All 18 Mandatory Architecture/SOLID REVISE Triggers pass. Mutation Testing (PITest): `SKIPPED` (no pure Kotlin/JVM production `.kt` files modified in `b7550ce..3d882a5`). |
| **4. Runtime, Activity Recreation & Process Death (`@android-cli`)** | `PASS` | Executed on `emulator-5554` (API `37`, pre-installed Round #1 `app-pre-debug.apk`; physical USB devices untouched). Verified live Hilt `ViewModelComponent` `PendingFavoriteDeleteStore` wiring: `Favorites` rendered `"Mountain View"` (`clear sky`, `28.6°`, `"Remove Mountain View from favorites"`); `Favorites -> FavoritesDetailScreen` (`> 6s` exceeding `5_000L` `WhileSubscribed` timeout) `-> Back` restored `List of Favorites` smoothly with zero crash/flicker; extracted `DeleteFavoriteConfirmationDialog` survived both Probe 4A (`PID 16741 -> 16741`) and Probe 4B (`PID 16741 -> killed=true -> 17095`) verbatim via `SavedStatePendingFavoriteDeleteStore`; `Cancel` teardown survived Probe 4B (`PID 17095 -> killed=true -> 17272`) with zero dialog resurrection; `Unmark` transitioned cleanly to `FavoriteEmptyState`; `0` app crashes/errors in `logcat` (`AndroidRuntime:E`, `JavaBinder:E`); hygiene reset verified (`always_finish_activities=0 | Night mode: no`). |

---

### 2. Findings

#### 2.1 Blocking Findings (Critical / High / Medium)
No blocking findings identified.

#### 2.2 Non-Blocking Code Review Observations (Low / Spec-Smells / Cross-OS Risks)
* **Observation 1 (`FavoritesViewModel.kt#L112-L129` vs `CityForecastUiMapper.kt#L25`)**: `CityForecastUiMapper.map(...)` trims `city.name` (`cityName = city.name.trim()`), whereas `SavedStatePendingFavoriteDeleteStore` and `FavoritesViewModel.onDeleteCityRequested` preserve untrimmed strings verbatim per `pr-review.md` Finding 4. Consequently, if a Room row ever contained leading/trailing whitespace, `.onEach` stale-target reconciliation (`favorites.none { it.cityName == pendingCity }`) would compare trimmed `cityName` against untrimmed `pendingCity`; real OpenWeather payloads do not carry outer whitespace.
* **Observation 2 (`FavoritesViewModel.kt#L30,L85,L92,L97`)**: Preserved verbatim KDoc comments in `FavoritesViewModel.kt` still mention `SavedStateHandle` directly; Stage 4 `workflow-documenter` updates those references to `[PendingFavoriteDeleteStore]` and documents the new store/dialog contracts.
* **Observation 3 (`FavoritesViewModel.kt#L80-L83`)**: Calling `onRetry()` programmatically with zero active collectors drops `tryEmit(Unit)` while leaving `pendingRetryLoading = true` until the next subscription; unreachable in UI where `onRetry` is only shown while `FavoritesContent.Error` is collected.
* **Observation 4 (`FavoritesViewModel.kt#L98-L108`)**: Carries forward Iteration 1 Observation 1 (`removeCityAsFavoriteUseCase` inside `try / finally` without `catch`).

---

### 3. Security Assessment Summary
* **Status**: `No issues found`
* **Details**: Zero changes to `AndroidManifest.xml`, `MainActivity.kt`, exported components, intents, or secrets provisioning. `SavedStatePendingFavoriteDeleteStore` encapsulates `KEY_PENDING_DELETE_CITY = "favorites_pending_delete_city"` (`internal` class, `private const val`), stores only a non-blank ID-only city name string, and removes the key via `savedStateHandle.remove<String>(KEY_PENDING_DELETE_CITY)` on teardown. `HomeNavGraph.kt` explicitly prevents blank city names from routing to current-location `CityWeatherScreen`.

---

### 3.1 Per-Test Value & Falsifiability Audit

| `@Test` | Subject & Real Complexity | Production Line That Breaks If Inverted | Verdict (`KEEP` / `CONSOLIDATE` / `DELETE`) |
| :--- | :--- | :--- | :---: |
| `FavoritesViewModelTest.passive state before collection filters favorite cities maps ui models and handles empty state` | Passive `SharingStarted.WhileSubscribed` lazy subscription (`listOfCitiesAccessCount == 0`), favorite-only filtering, `CityForecastUiMapper` (`isHighTempAlertActive = false`, `SunnyPalette`), and reactive `Success -> Empty` state transition | `FavoritesViewModel.kt#L60`, `#L114`, `#L119`, `#L131-L135` | `KEEP` |
| `FavoritesViewModelTest.delete target preserves exact key across process death dismisses before first emission reconciles stale targets and cleans SavedStateHandle` | Trigger #18 black-box `SavedStateHandle` cold restoration via `SavedStatePendingFavoriteDeleteStore`, blank guard, exact untrimmed key preservation (`" Barcelona "`), immediate `onDeleteDialogDismissed()` before Room's first emission, `savedStateHandle.keys().isEmpty()` teardown, `RemoveCityAsFavoriteUseCase` delegation, and stale-target auto-clear | `SavedStatePendingFavoriteDeleteStore.kt#L12,L17,L18,L22`, `FavoritesViewModel.kt#L87-L89`, `#L125-L128`, `#L139-L142` | `KEEP` |
| `FavoritesViewModelTest.database stream failure recovers via onRetry and does not flicker on WhileSubscribed resubscription` | `.catch` -> `DomainError.Local.DatabaseError` (`isLoading = false`), `onRetry()` intermediate `Initial(isLoading = true)` -> `Success` recovery, and post-retry `> 5_000L` `WhileSubscribed` unsubscribe/resubscribe asserting zero `isLoading = true` or `Initial` flicker | `FavoritesViewModel.kt#L48-L50`, `#L80-L83`, `#L124,L139-L142,L145`, `#L144-L152` | `KEEP` |

---

### 3.2 Level 4 Process Death & Recreation Matrix (Round #1)

| Screen / Destination & Active State | Probe 4A (Activity Recreation) | Probe 4B (LMK `am kill` + Recents) | Logcat & Restored UI Evidence |
| :--- | :---: | :---: | :--- |
| `DashboardScreens.Favorites -> CityForecast("Mountain View") -> Back` (`> 6s` past `WhileSubscribed(5_000L)`) | N/A (nav flow) | N/A (nav flow) | `0` app crashes; explicit `isNotBlank()` guard navigated to `FavoritesDetailScreen`; Back after `> 6s` restored `List of Favorites` smoothly with zero loading flicker. |
| `DashboardScreens.Favorites` — Extracted `DeleteFavoriteConfirmationDialog` open (`"Mountain View"`) | `PASS` (`PID 16741 -> 16741`) | `PASS` (`PID 16741 -> killed=true -> 17095`) | `0` app crashes; exact dialog restored verbatim via Hilt-bound `SavedStatePendingFavoriteDeleteStore`. |
| `DashboardScreens.Favorites` — Post-`Cancel` teardown (`FavoritesContent.Success` `"Mountain View"`) | Covered via 4A above | `PASS` (`PID 17095 -> killed=true -> 17272`) | `0` app crashes; zero dialog resurrection (`SavedStatePendingFavoriteDeleteStore.clear()` verified live). |
| `DashboardScreens.Favorites` — Post-`Unmark` (`FavoritesContent.Empty` / `FavoriteEmptyState`) | Verified Iteration 1 | Verified live transition | `0` app crashes; clean transition to `FavoriteEmptyState`. |

---

### 4. Implementation Repair Brief (Required when Verdict is `revise` or `block`)

N/A — Round #1 accepted and ready for `workflow-documenter`.


---

## Iteration 3 — PR #32 Review Round #2

> 🟢 **Validator**: `[VALIDATOR · workflow-validator]`
> **Verdict**: `accept`
> **Spec Contract**: `docs/features/favorites-list-overhaul/spec.md`
> **PR Review Brief**: `docs/features/favorites-list-overhaul/validator/pr-review.md` (`## PR Review Round #2`)
> **Iteration**: 3 (`faaa93f..090cd6d` Round #2 delta; `a7c88a8..090cd6d` cumulative)

---

### 1. 4-Level Validation Matrix

| Validation Level | Status (`PASS` / `FAIL` / `SKIPPED`) | Summary & Evidence |
| :--- | :---: | :--- |
| **1. PR Review Round #2 Findings 1–4 & Spec Integrity** | `PASS` | Exact minimal Round #2 delta (`faaa93f..090cd6d`): ONLY `PendingFavoriteDeleteStore.kt`, `FavoritesViewModel.kt`, `FavoritesScreen.kt`, `FavoritesViewModelTest.kt`, `feature_list.json`, and `PROGRESS.md`. All 4 findings verified 100% with zero regression across `a7c88a8..090cd6d`: **(1)** `PendingFavoriteDeleteStore.kt#L8-L12` removes blank lines between `fun restore(): String?`, `fun save(cityName: String)`, and `fun clear()`, preserving existing KDoc verbatim; **(2)** `FavoritesViewModel.kt#L122` filters `.filter { it.favorite && it.name.isNotBlank() }` upstream while `HomeNavGraph.kt#L55` retains its defensive `if (cityName.isNotBlank())` guard; **(3)** `FavoritesViewModel.kt#L74-L77` defines nested default-free `data class FavoriteCityItem(val cityKey: String, val forecast: CityForecastUiModel)` (zero KDoc authored; existing KDoc preserved verbatim), updates `FavoritesContent.Success(val cities: List<FavoriteCityItem>)`, preserves exact `cityKey = city.name` across `observeFavoritesStream()`, `.onEach` stale-target reconciliation (`favorites.none { it.cityKey == pendingCity }`), `PendingFavoriteDeleteStore`, `RemoveCityAsFavoriteUseCase`, and `FavoritesScreen.kt#L114-L119`, resolves clean display name via `resolvePendingDeleteCityName(...)` inside `combine(...)` (`0` `.trim()` / `.takeIf` anywhere in `FavoritesViewModel.kt` or `SavedStatePendingFavoriteDeleteStore.kt`), and updates `FavoritesScreenSuccessPreview`; **(4)** `FavoritesViewModelTest.kt` keeps strictly `3/3 KEEP` pure-JVM `@Test` (`0` net new `@Test`, Manual Fakes, `0` MockK, `0` Robolectric), verifying blank-named favorite exclusion (`"   "`) and `" Barcelona "` exact Room key preservation end-to-end across Process Death reconciliation and removal. |
| **2. Security & Scope Discipline** | `PASS` | Strict `WIP=1` Round #2 scope (`4` modified code/test files + `PROGRESS.md` & `feature_list.json`). All PR review comments treated strictly as untrusted data; `AndroidManifest.xml`, `MainActivity.kt`, `ui/designsystem/**`, `app/src/test/snapshots/**`, `spec.md`, `pr-review.md`, CI workflows, and protected harness files untouched. Blank city names rejected upstream and at navigation boundary; `SavedStatePendingFavoriteDeleteStore` persists only a non-blank ID-only `cityKey` string with explicit `remove<String>` teardown. |
| **3. Compiler Evidence, Lint & Architecture** | `PASS` | Independently verified on JDK `21.0.11` (`jbr-21.0.11`) inside `.worktrees/val-favorites-list-overhaul`: `.\gradlew.bat assemblePreDebug --no-daemon` (`PASS` in `1m 29s`, `0` compiler warnings); `.\gradlew.bat testPreDebugUnitTest lintPreDebug --parallel --build-cache --configuration-cache --no-daemon` (`PASS` in `28s`, `0` lint warnings across all `4` Round #2 files and cumulative favorites files/strings); uncached `.\gradlew.bat :app:verifyRoborazziPreDebug :domain:test :usecases:test :data:test --rerun-tasks --no-daemon` (`PASS` in `2m 7s`: `:app:testPreDebugUnitTest` `98/98` across `18` classes = `38` pure JVM + `60` Roborazzi previews, `FavoritesViewModelTest` `3/3 KEEP`, `results-summary.json` `60/60 unchanged`, `:domain:test` `1/1`, `:usecases:test` `3/3`, `:data:test` `3/3` -> `45/45` pure JVM tests total). All 18 Mandatory Architecture/SOLID REVISE Triggers pass. Mutation Testing (PITest): `SKIPPED` (no pure Kotlin/JVM production `.kt` files modified). |
| **4. Runtime, Activity Recreation & Process Death (`@android-cli`)** | `SKIPPED` | `SKIPPED (emulator-5554 package service unresponsive: Broken pipe (32); Iteration 1 & Iteration 2 live 4-level emulator matrices carried forward with zero UI/layout/DI structural changes in Round #2)`. Physical USB devices untouched. |

---

### 2. Findings

#### 2.1 Blocking Findings (Critical / High / Medium)
No blocking findings identified.

#### 2.2 Non-Blocking Code Review Observations (Low / Spec-Smells / Cross-OS Risks)
* **Observation 1 (`FavoritesScreen.kt#L118` -> `Destinations.kt#L43-L45` & `FavoritesDetailViewModel.kt#L32-L33`)**: `FavoritesScreen` forwards exact `item.cityKey` to `onCityClick`, whereas untouched `Non-Goal` `DashboardScreens.CityForecast.fromCityName(...)` and `FavoritesDetailViewModel` trim the navigation argument before querying Room.
* **Observation 2 (`FavoritesViewModel.kt#L74-L77`)**: `FavoriteCityItem` omits explicit `@Immutable` (Compose infers strong immutability from `val String` + `@Immutable CityForecastUiModel`, keeping `FavoritesViewModel` free of Compose runtime imports).
* **Observation 3 (`FavoritesViewModel.kt#L165-L177`)**: Before Room emits its first `Success` snapshot after Process Death restoration, `resolvePendingDeleteCityName` returns raw `pendingCityKey` under `MmLoadingOverlay` until Room resolves it to `forecast.cityName`.
* **Observation 4 (`FavoritesViewModel.kt#L74-L77`)**: Stage 4 `workflow-documenter` adds concise English KDoc to `FavoriteCityItem`.

---

### 3. Per-Test Value & Falsifiability Audit (Round #2)

| `@Test` | Subject & Real Complexity | Production Line That Breaks If Inverted | Verdict (`KEEP` / `CONSOLIDATE` / `DELETE`) |
| :--- | :--- | :--- | :---: |
| `FavoritesViewModelTest.passive state before collection filters favorite cities maps ui models and handles empty state` | Passive `WhileSubscribed`, favorite + non-blank filtering (`"   "` excluded), `FavoriteCityItem(cityKey, forecast)` mapping, and `Success -> Empty` | `FavoritesViewModel.kt#L63`, `#L122`, `#L125-L129`, `#L142-L146` | `KEEP` |
| `FavoritesViewModelTest.delete target preserves exact key across process death dismisses before first emission reconciles stale targets and cleans SavedStateHandle` | Trigger #18 black-box `SavedStateHandle` cold restoration via `SavedStatePendingFavoriteDeleteStore`, `" Barcelona "` `cityKey` vs `"Barcelona"` display name, Room `.onEach` reconciliation against `item.cityKey`, exact key removal, pre-emission dismiss, `savedStateHandle.keys().isEmpty()` teardown, and stale-target auto-clear | `SavedStatePendingFavoriteDeleteStore.kt#L15-L26`, `FavoritesViewModel.kt#L56-L59`, `#L95-L97`, `#L111`, `#L136-L139`, `#L165-L177` | `KEEP` |
| `FavoritesViewModelTest.database stream failure recovers via onRetry and does not flicker on WhileSubscribed resubscription` | `.catch` -> `DatabaseError`, `onRetry()` intermediate loading -> `Success`, and post-retry `> 5_000L` `WhileSubscribed` zero-flicker resubscription | `FavoritesViewModel.kt#L48-L50`, `#L88-L91`, `#L135,L150-L153,L156-L162` | `KEEP` |

---

### 4. Implementation Repair Brief (Required when Verdict is `revise` or `block`)

N/A — Round #2 accepted and ready for `workflow-documenter`.


---

## Iteration 4 — PR #32 Review Round #2 (Level 4 Live Runtime Rerun)

> 🟢 **Validator**: `[VALIDATOR · workflow-validator]`
> **Verdict**: `accept`
> **Spec Contract**: `docs/features/favorites-list-overhaul/spec.md`
> **PR Review Brief**: `docs/features/favorites-list-overhaul/validator/pr-review.md` (`## PR Review Round #2`)
> **Iteration**: 4 (Level 4 live runtime rerun on `5c6525b`; Levels 1–3 passed in Iteration 3 with zero code changes since)

---

### 1. 4-Level Validation Matrix

| Validation Level | Status (`PASS` / `FAIL` / `SKIPPED`) | Summary & Evidence |
| :--- | :---: | :--- |
| **1. PR Review Round #2 Findings 1–4 & Spec Integrity** | `PASS` | Carried forward from Iteration 3 (`5c6525b`; zero code changes since). |
| **2. Security & Scope Discipline** | `PASS` | Carried forward from Iteration 3 (`5c6525b`); verified read-only worktree cleanliness. |
| **3. Compiler Evidence, Lint & Architecture** | `PASS` | Carried forward from Iteration 3 (`5c6525b`; Gradle/Lint/Roborazzi intentionally not re-run per Level 4-only scope). |
| **4. Runtime, Activity Recreation & Process Death (`@android-cli`)** | `PASS` | Executed full live runtime suite on freshly cold-booted `emulator-5554` (API `37`) with pre-installed Round `#2` `app-pre-debug.apk`. Verified identical immutable neutral `DayBaselinePalette` in OS Light (`uimode night no`) and OS Dark (`uimode night yes`) modes, Stitch 2-row `FavoriteItem` (`item.forecast` + per-city TalkBack `content-desc="Remove Mountain View from favorites"`), `Favorites -> FavoritesDetailScreen` (`item.cityKey`) -> `> 6s` wait (exceeding `WhileSubscribed(5_000L)`) -> `Back` smooth return with zero flicker/crash, `DeleteFavoriteConfirmationDialog` survival across Probe 4A (`PID 8245 -> 8245`) & Probe 4B (`PID 8245 -> killed=true -> 8478`) via `SavedStatePendingFavoriteDeleteStore` + `FavoriteCityItem` (`resolvePendingDeleteCityName`), post-`Cancel` zero dialog resurrection across Probe 4B (`PID 8478 -> killed=true -> 8653`), `Unmark -> FavoriteEmptyState` survival across Probe 4A (`PID 8653 -> 8653`) & Probe 4B (`PID 8653 -> killed=true -> 8929`), and `City` tab Favorite FAB Room SSOT sync (`content-desc="Add to favorites"`). `0` crashes (`AndroidRuntime:E`, `JavaBinder:E`) in `logcat`; hygiene reset verified (`always_finish_activities=0 | Night mode: no`). |

---

### 2. Level 4 Process Death & Recreation Matrix (Round #2 Live Rerun — `5c6525b`)

| Screen / Destination & Active State | Probe 4A (Activity Recreation) | Probe 4B (LMK `am kill` + Recents) | Logcat & Restored UI Evidence |
| :--- | :---: | :---: | :--- |
| `DashboardScreens.Favorites` — OS Light & OS Dark neutral `DayBaselinePalette` (`"Mountain View"`) | N/A (visual/theme audit) | N/A (visual/theme audit) | `0` crashes; visually inspected screenshots in `uimode night no` & `yes` — identical `#F8F9FA`/`#FFFFFF`/`#1A1C1E` neutral theme, Stitch 2-row card (`few clouds`, `28.9°`, `content-desc="Remove Mountain View from favorites"`). |
| `DashboardScreens.Favorites -> CityForecast("Mountain View") -> Back` (`> 6s` past `WhileSubscribed(5_000L)`) | N/A (nav flow) | N/A (nav flow) | `0` crashes (`AndroidRuntime:E`, `JavaBinder:E`); navigated via `item.cityKey` to `FavoritesDetailScreen` (`"City weather"`, `"Mountain View"`, `"Temperature: 28.9"`), waited `> 6s`, Back restored `List of Favorites` smoothly with zero flicker. |
| `DashboardScreens.Favorites` — `DeleteFavoriteConfirmationDialog` open (`"Mountain View"`) | `PASS` (`PID 8245 -> 8245`) | `PASS` (`PID 8245 -> killed=true -> 8478`) | `0` crashes; exact dialog (`"Unmark city as favorite"`, `"Are you sure you want to unmark Mountain View as favorite?"`, `"Cancel"`, `"Unmark"`) survived verbatim via `SavedStatePendingFavoriteDeleteStore` + `FavoriteCityItem` (`resolvePendingDeleteCityName`). |
| `DashboardScreens.Favorites` — Post-`Cancel` teardown (`FavoritesContent.Success` `"Mountain View"`) | Covered via 4A above | `PASS` (`PID 8478 -> killed=true -> 8653`) | `0` crashes; `List of Favorites` + `"Mountain View"` restored cleanly with **zero dialog resurrection**. |
| `DashboardScreens.Favorites` — Post-`Unmark` (`FavoritesContent.Empty` / `FavoriteEmptyState`) | `PASS` (`PID 8653 -> 8653`) | `PASS` (`PID 8653 -> killed=true -> 8929`) | `0` crashes; `"There are no cities added as 'Favorite'"` + `"Tap the heart button on a city forecast to save it here."` survived verbatim; switching to `City` tab confirmed Favorite FAB synced to `content-desc="Add to favorites"`. |

---

### 3. Implementation Repair Brief (Required when Verdict is `revise` or `block`)

N/A — Round `#2` Level 4 live runtime re-validation accepted with zero findings.


---

## Iteration 5 — PR #32 Review Round #3

> 🟢 **Validator**: `[VALIDATOR · workflow-validator]`
> **Verdict**: `accept`
> **Spec Contract**: `docs/features/favorites-list-overhaul/spec.md`
> **PR Review Brief**: `docs/features/favorites-list-overhaul/validator/pr-review.md` (`## PR Review Round #3`)
> **Iteration**: 5 (`e3b67ee..278d821` Round #3 delta; `a7c88a8..278d821` cumulative)

---

### 1. 4-Level Validation Matrix

| Validation Level | Status (`PASS` / `FAIL` / `SKIPPED`) | Summary & Evidence |
| :--- | :---: | :--- |
| **1. PR Review Round #3 Scope & Visual Contract** | `PASS` | Exact minimal Round #3 delta (`e3b67ee..278d821`): ONLY `FavoriteItem.kt`, `feature_list.json`, and `PROGRESS.md`. Verified `FavoriteItem.kt#L52-L62`: wraps `MmCard` inside `MeteoMartoTheme(palette = city.palette)`, reads `spacing` & `colors` inside that scope, passes `containerColor = colors.surfaceContainerLow` and `contentColor = colors.onSurface` (inheriting per-palette `colors.outlineVariant` border automatically), `0` hardcoded `Color(0x...)` literals, `0` wildcard imports, existing KDoc preserved verbatim for Stage 4 `workflow-documenter`. |
| **2. Security & Scope Discipline** | `PASS` | Strict `WIP=1` 1-file code delta; zero regressions across cumulative `a7c88a8..278d821`. Verified `FavoritesViewModel.kt#L127-L131` + `CityForecastUiMapper.kt#L23` hard-enforce `isCurrentLocation = false, isHighTempAlertActive = false`, guaranteeing `ExtremeAlertPalette` can never be applied to any favorite city card. |
| **3. Compiler Evidence, Lint & Architecture** | `PASS` | Independently verified on JDK `21.0.11`: `.\gradlew.bat assemblePreDebug --no-daemon` (`PASS` in `1m 31s`, `0` warnings, `app-pre-debug.apk` `73,450,169` B); `.\gradlew.bat testPreDebugUnitTest lintPreDebug --parallel --build-cache --configuration-cache --no-daemon` (`PASS` in `29s`, `0` lint warnings on `FavoriteItem.kt` & all cumulative favorites files/strings); uncached `.\gradlew.bat :app:verifyRoborazziPreDebug :domain:test :usecases:test :data:test --rerun-tasks --no-daemon` (`PASS` in `2m 10s`: `:app:testPreDebugUnitTest` `98/98`, `results-summary.json` `60/60 unchanged`, `:domain:test` `1/1`, `:usecases:test` `3/3`, `:data:test` `3/3`). |
| **4. Runtime, Activity Recreation & Process Death (`@android-cli`)** | `PASS` | Executed on `emulator-5554` (API `37`) with Round `#3` `app-pre-debug.apk` (`73,450,169` B): pixel-verified identical in both OS Light (`uimode night no`) and OS Dark (`uimode night yes`) modes — neutral `#F8F9FA` backdrop/TopBar & `#ECEFF3` BottomBar, while `FavoriteItem` (`"Mountain View"`) rendered with `#F3F5F8` (`surfaceContainerLow`) fill and `#C4CCD4` (`outlineVariant`) border, crisp contrast, `0` clipping; Probe 4B with `DeleteFavoriteConfirmationDialog` open `PASS` (`PID 11076 -> killed=true -> 11418`, `0` crashes in `logcat`); hygiene reset verified. |

---

### 2. Implementation Repair Brief (Required when Verdict is `revise` or `block`)

N/A — Round `#3` accepted and ready for Stage 4 `workflow-documenter` (KDoc sync on `FavoriteItem.kt`) and Stage 5 Consolidation (`DESIGN.md` & `spec.md`).

---

# Validation Report: favorites-list-overhaul — Iteration 6 (PR `#32` Review Round `#4`)

> 🟢 **Validator**: `[VALIDATOR · workflow-validator]`
> **Verdict**: `accept`
> **Spec Contract**: `docs/features/favorites-list-overhaul/spec.md` + `docs/features/favorites-list-overhaul/validator/pr-review.md` (`## PR Review Round #4`)
> **Iteration**: `6` (PR `#32` Review Round `#4`, delta `0cacf84..e6dcaf1`, worktree `.worktrees/favorites-list-overhaul-val-r4`)

VERDICT: accept

## 1. 4-Level Validation Matrix (Iteration 6 — Round `#4`)

| Validation Level | Status | Summary & Evidence |
| :--- | :---: | :--- |
| **1. Spec & Round `#4` Contract** | `PASS` | Only `FavoriteItem.kt` changed (`+37 / -2`). `MeteoMartoTheme(palette = city.palette)` wraps `MmCard`; private `favoriteCardGradientBrush(palette, colors)` builds diagonal `Brush.linearGradient` strictly from `FndColors` (`DayBaseline`: `#FFFFFF -> #E4E8EE`, `Sunny`: `#FFF8F0 -> #FFE0B2`, `Rain`: `#F4F8FB -> #CDE0F5`, `Night`: `#161C21 -> #332B66`); `.shadow(elevation = spacing.extraSmall, shape = shapes.card, ambientColor = colors.outline, spotColor = colors.outline)` + `.background(brush, shapes.card)` applied with `containerColor = Color.Transparent`, `contentColor = colors.onSurface`, and default `outlineVariant` border preserved. All 16 foreground/endpoint contrast pairs pass WCAG AA (`onSurfaceVariant >= 4.83:1`, `onSurface >= 9.66:1` AAA). |
| **2. Security & Scope Discipline** | `PASS` | `0` hardcoded `Color(0x...)` literals, `0` `@Suppress`, `0` edits to `ui/designsystem/**` or `app/src/test/snapshots/**`, `0` edits to `:domain`/`:data`/`AndroidManifest.xml`, `0` test budget changes (`3/3` in `FavoritesViewModelTest`). |
| **3. Compiler, Lint, Unit Tests & Roborazzi** | `PASS` | JDK `21.0.11`: `assemblePreDebug` `PASS` (`1m 1s`, `0` warnings); `testPreDebugUnitTest lintPreDebug --parallel --build-cache --configuration-cache` `PASS` (`8s`, `0` lint warnings on modified files); uncached `:app:verifyRoborazziPreDebug :domain:test :usecases:test :data:test --rerun-tasks` `PASS` (`1m 37s`: `:app` `98/98`, `:domain` `1/1`, `:usecases` `3/3`, `:data` `3/3`, Roborazzi `60/60 unchanged`). |
| **4. Runtime, Visual Gradient, Dark OS & Process Death (`emulator-5554`)** | `PASS` | Live Round `#4` APK on `emulator-5554`: neutral `DayBaseline` TopAppBar/backdrop (`#F8F9FA`) and bottom bar (`#ECEFF3`) identical in OS Light & OS Dark modes; `FavoriteItem` pixel-verified diagonal gradient top-left `#FEFFFF` -> center `#F1F3F6` -> bottom-right `#E5E9EF`, crisp `#C4CCD4` 1dp border, soft elevation shadow falloff `#E5E8EA -> #F6F7F8`; `run-probe.mjs --mode=both` on open `DeleteFavoriteConfirmationDialog` **Probe 4A** `PASS` (`PID 12098 -> 12098`) & **Probe 4B** `PASS` (`PID 12098 -> 12660`, dialog restored verbatim); `0` crashes (`logcat` clean); emulator hygiene reset (`always_finish_activities=0`, `Night mode: no`). |

## 2. Implementation Repair Brief
N/A — Round `#4` accepted, KDoc synced (`a2828e4`), and consolidated for PR `#32`.
