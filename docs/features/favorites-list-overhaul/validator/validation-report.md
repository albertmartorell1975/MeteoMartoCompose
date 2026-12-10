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
