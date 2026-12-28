# Validation Report: offline-cached-forecast-staleness

> 🟢 **Validator**: `[VALIDATOR · workflow-validator]`
> **Verdict**: `accept`
> **Origin Validated SHA (`wt/impl-offline-cached-forecast-staleness`)**: `07e6a31` (`07e6a31261870ef696287dd1245d0baaa7afcdd0`)
> **Published Consolidated Code SHA (`feature/offline-cached-forecast-staleness`)**: `1f22ee4` *(verified byte-for-byte code-tree parity via `git diff --quiet 07e6a31261870ef696287dd1245d0baaa7afcdd0 1f22ee4 -- ':!PROGRESS.md' ':!feature_list.json' ':!docs/'`)*
> **Mode**: `Full 4-Level` (`complexity: medium`, `UI Involved: yes`, Room `v4 -> v5`, new `MmOfflineBanner` — NOT Fast Path)
> **Spec Contract**: `docs/features/offline-cached-forecast-staleness/spec.md`
> **Iteration**: 1

---

## 1. 4-Level Validation Matrix

| Validation Level | Status (`PASS` / `FAIL` / `SKIPPED` / `FAST-PATH`) | Summary & Evidence |
| :--- | :---: | :--- |
| **1. Spec Contract, Behavior & Anti-Slop** | `PASS` | All 5 Acceptance Scenarios (`MIGRATION_4_5` + `5.json` + `dt -> lastUpdatedEpochMillis`, `CityWeatherScreen` offline fallback + empty-cache error + online recovery, `FavoritesDetailScreen` passive connectivity staleness + Process Death restoration, and `MmOfflineBanner` 72/72 Roborazzi parity) verified with real production logic. Diff is proportionate (`40` files matching `spec.md` §3 verbatim: `34` code/test/resource files + `5.json` + `5` new `MmOfflineBannerKt.*.png`), zero dead code, accurate concise English KDoc on all touched public contracts, and zero KDoc in forbidden zones (`@Preview`, `*Test.kt`, `private`, DTOs, Entities, DAOs). |
| **2. Security & Scope Discipline** | `PASS` | Strict `WIP=1` scope matching `spec.md` §3 (`3.json`/`4.json`, `Fnd*` tokens, `MmWeatherInfo` layout, `Navigation.kt`, and all `67` existing Roborazzi PNGs untouched). `AndroidManifest.xml` adds only normal permission `ACCESS_NETWORK_STATE`; zero exported component changes, zero secrets, zero PII logs, parameterized Room `@Query` bindings, and zero new Gradle dependencies. |
| **3. `static-audit`, Compiler/Tests, Architecture, Perf & Memory** | `PASS` | `static-audit.mjs --base 2b24f8a` exits `0` (`0` blockers, `7` benign context warnings audited, `3` pre-existing unused-resource info outside hunks). Fresh JDK 21 `@compiler` run (`:app:testPreDebugUnitTest --rerun`, `:domain:test --rerun`, `:usecases:test --rerun`, `:data:test --rerun`, `:app:lintPreDebug`) and uncached `:app:verifyRoborazziPreDebug --rerun` (`72/72`) PASS. All 3 PITest targets (`:domain`, `:data`, `:usecases`) executed with `0 SURVIVED` and `0` genuine behavioral gaps. All 5 new Roborazzi PNGs visually inspected via `read_file` with zero clipping/contrast issues. Clean Architecture, Passive ViewModel, Atomic UDF, Coroutine Cancellation, Room non-destructive migration, Compose Performance, and Memory Leak (`@ApplicationContext` + `callbackFlow` `awaitClose` cleanup) lenses all PASS. Pure JVM test budget respected (`5` added `@Test` total <= `6`, every class <= `3 @Test`). |
| **4. Runtime, Activity Recreation & Process Death** | `PASS` | Executed on `emulator-5554` (API 37, pre-installed `app-pre-debug.apk`). Live SQLite `MeteoMartoDatabase` confirmed `PRAGMA user_version == 5` with `lastUpdatedEpochMillis INTEGER NOT NULL DEFAULT 0` and real timestamp row `('Girona', 1, 1, 1797588596000)`. Both `FavoritesDetailScreen` (`PID 16098 -> 16818`) and `CityWeatherScreen` (`PID 16818 -> 17299`) passed Probes 4A & 4B while offline, live Airplane Mode toggling showed `"Offline · Last updated: ..."` cleanly on both screens, `FavoritesDetailScreen` hid the banner automatically on reconnect, and `CityWeatherScreen` retained the stale banner until tapping `"Update forecast"` cleared it with refreshed weather (`0` `AndroidRuntime:E` / `JavaBinder:E` / `SQLiteLog:E` crashes). |

---

## 2. Findings

### 2.1 Blocking Findings (Critical / High / Medium)
No blocking findings identified.

### 2.2 Code & Abstractions To Remove (Anti-Slop)
None — diff is minimal and proportionate.

### 2.3 Follow-ups, Spec-Smell Advisories & Non-Blocking Observations (Low / Out-of-Scope)
* **Pre-existing unused `CityWeatherLocalDataSource.updateCity(...)` (`Low`, out-of-scope):** `CityWeatherLocalDataSource.updateCity(...)` and its `CityRoomDataSource` override have no production callers (`CityRoomDataSource.refreshCity` calls `cityDao.update(...)` directly); this feature only updated the signature to pass `lastUpdatedEpochMillis` so compilation stayed consistent. Optional future cleanup outside this feature scope.
* **Spec-Smell Advisory — `CityWeatherResponse.dt: Int` (`Low`, out-of-scope):** OpenWeather Unix timestamps are currently deserialized as `Int` in pre-existing `CityWeatherResponse.dt` (safely promoted via `dt.toLong() * 1_000L` in `CityMapper.kt#L93` so there is zero 32-bit overflow today). Long-term, migrating `dt` / `sunrise` / `sunset` to `Long` avoids the 2038 32-bit Unix epoch limit.
* **`static-audit.mjs` benign warnings audited (`Low`):** The 4 `MODEL_DEFAULT_PARAM` warnings on `CityWeatherViewModel.kt` (`L55`, `L433`, `L525`) and `FavoritesDetailViewModel.kt` (`L42`) are regex heuristic false positives on private ViewModel `Job? = null` properties / `UiState` defaults (not Model/Entity/DTO constructors). Both `BROAD_CATCH_IN_SUSPEND` warnings (`CityWeatherViewModel.kt#L420,L429`) explicitly rethrow `CancellationException` on the preceding catch clause.

---

## 3. Security Assessment Summary
* **Status**: `No issues found`
* **Details**: Diff adds only normal permission `<uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />` to `AndroidManifest.xml` (no exported components, deep links, or PendingIntents modified). `AndroidNetworkMonitor` injects `@ApplicationContext`, guards `registerDefaultNetworkCallback` against `RuntimeException`/`SecurityException`, rethrows `CancellationException`, and unregisters in `awaitClose` (zero leak). Room `MIGRATION_4_5` uses static DDL (`ALTER TABLE CityWeather ADD COLUMN lastUpdatedEpochMillis INTEGER NOT NULL DEFAULT 0`), and `CityDao.update(...)` uses parameterized `:lastUpdatedEpochMillis` bindings. Zero hardcoded secrets, zero PII logged, and zero secrets stored in `SavedStateHandle` or Bundles.

---

## 3.1 Per-Test Value & Falsifiability Audit

| `@Test` | Subject & Real Complexity | Production Line That Breaks If Inverted | Verdict (`KEEP` / `CONSOLIDATE` / `DELETE`) |
| :--- | :--- | :--- | :---: |
| `MeteoMartoDatabaseMigrationTest.migration 4 to 5 adds non-null lastUpdatedEpochMillis column with default 0 matching v5 schema` | Non-destructive Room `v4 -> v5` DDL verification + exported `5.json` schema parity (`INTEGER NOT NULL DEFAULT 0`) | `MeteoMartoDatabaseMigrations.kt#L51-L55`, `CityWeather.kt#L28-L29`, `MeteoMartoDatabase.kt#L18` | `KEEP` |
| `CityMapperTest.toRoom and toDomain preserve weatherConditionId isNight rainWindow coordinates and handle fallbacks` *(strengthened, +0 new `@Test`)* | Unit conversion `dt` seconds -> `lastUpdatedEpochMillis` (`Int` promoted to `Long` before `* 1_000L`), `<= 0 -> 0L` boundary, and `null.toDomain()` fallback | `CityMapper.kt#L93`, `CityMapper.kt#L121` | `KEEP` |
| `CityForecastUiMapperTest.map formats positive lastUpdatedEpochMillis with locale and timezone and returns null for non-positive timestamps` | Locale & timezone `DateTimeFormatter` transformation (`Locale.US`/UTC vs `es-ES`/Europe/Madrid) + `<= 0L -> null` guard preventing Epoch 0 (`1970`) rendering | `CityForecastUiMapper.kt#L56-L60` | `KEEP` |
| `CityWeatherOfflineFallbackTest.offline startup and connectivity errors fall back to cached Room city with offline state and recover on online refresh` | ViewModel state-machine transitions: passive init (`observeAccessCount == 0`), offline cached startup without GPS call, `hasOfflineFallback` persistence across reconnect until refresh, `NoInternet`/`Timeout` fallback, live offline toggle, and online recovery clearing `isOffline` | `CityWeatherViewModel.kt#L290-L295`, `#L388-L413`, `#L424-L477` | `KEEP` |
| `CityWeatherOfflineFallbackTest.offline startup and network error show error state when cache is empty and do not mask non-connectivity errors` | Boundary & error-isolation guard: empty Room cache offline / `Timeout` -> `CityContent.Error` (`showFab = false`, `isOffline = false`), and non-connectivity `Unauthorized` never masked as offline even when cache is populated | `CityWeatherViewModel.kt#L389-L403`, `#L454-L464` | `KEEP` |
| `FavoritesDetailViewModelTest.favorites detail observes connectivity passively toggles offline staleness state and restores across recreation` | Passive connectivity observation (`observeAccessCount == 0` in `init`), live `isOffline` toggle, `lastUpdatedTimestamp` propagation, and `SavedStateHandle("cityName")` cold restoration while offline | `FavoritesDetailViewModel.kt#L62-L82`, `#L100-L108` | `KEEP` |

*(Strict Test Budget: `5` added `@Test` methods total (`<= 6`), every touched class `<= 3 @Test`: `MeteoMartoDatabaseMigrationTest` `3/3`, `CityMapperTest` `3/3`, `CityForecastUiMapperTest` `3/3`, `CityWeatherViewModelTest` `3/3`, `CityWeatherOfflineFallbackTest` `2/3`, `FavoritesDetailViewModelTest` `3/3`. Zero MockK, zero Robolectric functional tests, zero trivial 1:1 UseCase tests.)*

---

## 3.2 Verification & Edge-Case Audit (Origin SHA `07e6a31` -> Published Code SHA `1f22ee4`)

| Check / Adversarial Hypothesis Probed | Verification Type (`Executed` / `Inspected` / `Inferred` / `Pending`) | Result | Concise Evidence |
| :--- | :---: | :---: | :--- |
| `static-audit.mjs --base 2b24f8a` | `Executed` | `PASS` | `STATIC_AUDIT_STATUS=PASS`, `HEAD_SHA=07e6a31`, `FILES_AUDITED=40`, `ADDED_LINES=1036`, `ADDED_TESTS=5`, `BLOCKERS=0`, `WARNINGS=7` (all audited benign), `PRE_EXISTING_INFO=3`, `PITEST_REQUIRED=true`, `SNAPSHOT_VISUAL_AUDIT_REQUIRED=5`, `ROOM_MIGRATION_CHANGED=true` |
| `[Pass-1 Hypothesis 1] Legacy Room v4 -> v5 migrated rows (lastUpdatedEpochMillis = 0L) & 32-bit Int->Long seconds-to-millis overflow` | `Executed` | `PASS` | Verified `MIGRATION_4_5` (`DEFAULT 0`) matches `CityWeather.kt` `@ColumnInfo(defaultValue = "0")` and `5.json`; `3.json`/`4.json` untouched; `CityMapper.kt#L93` promotes `dt.toLong() * 1_000L` (no 32-bit overflow; `dt <= 0 -> 0L`); `CityForecastUiMapper.kt#L56` maps `<= 0L` -> `null` (no `1970` date); `ForecastSuccessBody.kt#L50-L52` falls back to `R.string.offline_cached_banner`. Live SQLite on `emulator-5554` confirmed `PRAGMA user_version == 5` and `lastUpdatedEpochMillis INTEGER NOT NULL DEFAULT 0`. |
| `[Pass-1 Hypothesis 2] Offline-to-online recovery race, hasOfflineFallback vs isNetworkOffline invariant, & AndroidNetworkMonitor callbackFlow lifecycle/handoff` | `Executed` | `PASS` | Inspected `AndroidNetworkMonitor.kt#L19-L97` (`@ApplicationContext`, Wi-Fi<->Cellular `onLost` checks `activeNetwork != network`, catches `RuntimeException`, rethrows `CancellationException`, unregisters in `awaitClose` even on `.firstOrNull()`). Verified `CityWeatherViewModel` keeps `isOffline = isNetworkOffline || hasOfflineFallback` (`true` on reconnect after offline startup until `onRefresh()` succeeds), confirmed in `CityWeatherOfflineFallbackTest` and live on `emulator-5554`. |
| `[Pass-1 Hypothesis 3] Partial-vs-full Room row overwrite race (favorite/alert toggles clobbering timestamp) & Process Death restoration on both forecast screens` | `Executed` | `PASS` | Inspected `CityRoomDataSource.kt#L32-L60` and `CityDao.kt#L34-L66`: `refreshCity` updates `lastUpdatedEpochMillis` via `cityDao.update(...)` preserving `favorite`/`isAlertNotified`, while `updateFavoriteStatus`/`updateAlertStatus` target only their respective columns. Confirmed Process Death restoration via `FavoritesDetailViewModelTest` and live Probe 4B on `emulator-5554` (`PID 16098 -> 16818` and `16818 -> 17299`). |
| `[Pass-1 Hypothesis 4] Non-connectivity errors & empty-cache offline behavior + dead-code / test-budget proportionality` | `Executed` | `PASS` | Verified `CityWeatherViewModel.kt#L388-L403` only falls back on `NoInternet`/`Timeout`, never masking `Unauthorized`/`ServerError`/`Location.*`, and shows `CityContent.Error` (`showFab = false`, `isOffline = false`) when Room cache is empty (`CityWeatherOfflineFallbackTest` @ `07e6a31`). Confirmed `ADDED_TESTS=5` (`<= 6`), every class `<= 3 @Test`, zero dead code added. |
| `PITest :domain` (`CityWeatherDomain*`) | `Executed` | `PASS` | `./gradlew :domain:pitest "-PpitestTargetClasses=com.martorell.albert.meteomartocompose.domain.cityweather.CityWeatherDomain*" --rerun-tasks --no-daemon` -> `EXIT=0`, `0 SURVIVED`, `21 NO_COVERAGE` (100% synthetic `data class` property getters excluded per Zero Trivial Tests). |
| `PITest :data` (`CityWeatherLocalDataSource*,NetworkMonitor*`) | `Executed` | `PASS` | `./gradlew :data:pitest "-PpitestTargetClasses=com.martorell.albert.meteomartocompose.data.city.sources.CityWeatherLocalDataSource*,com.martorell.albert.meteomartocompose.data.city.sources.NetworkMonitor*" --no-daemon` -> `EXIT=0`, `0` mutation units (pure Kotlin interfaces only). |
| `PITest :usecases` (`CityWeatherInteractors*,ObserveNetworkConnectivityUseCase*`) | `Executed` | `PASS` | `./gradlew :usecases:pitest "-PpitestTargetClasses=com.martorell.albert.meteomartocompose.usecases.cityweather.CityWeatherInteractors*,com.martorell.albert.meteomartocompose.usecases.cityweather.ObserveNetworkConnectivityUseCase*" --no-daemon` -> `EXIT=0`, `2` pre-scan units, `0` mutations generated, `0 SURVIVED`, `0 NO_COVERAGE`. |
| `@compiler` JVM Unit Tests & Lint (`JDK 21`) | `Executed` | `PASS` | `./gradlew :app:testPreDebugUnitTest --rerun :domain:test --rerun :usecases:test --rerun :data:test --rerun :app:lintPreDebug --parallel --build-cache --configuration-cache --no-daemon` -> `BUILD SUCCESSFUL` (`EXIT=0`), `0` Lint errors/warnings on new/modified hunks. |
| Roborazzi Golden Verification (`72/72`, uncached) | `Executed` | `PASS` | `./gradlew :app:verifyRoborazziPreDebug --rerun --no-daemon` -> `BUILD SUCCESSFUL` (`EXIT=0`); all `67` existing PNGs untouched, `5` new `MmOfflineBannerKt.*.png` verified. |
| Snapshot Visual Audit (1/5): `MmOfflineBannerPalettesPreview.Dynamic_Palettes_Palettes_WITH_BACKGROUND.png` | `Inspected` | `PASS` | Sunny, Rain, and ExtremeAlert palettes render crisply with strong contrast, consistent border stroke, clean `CloudOff` icon alignment, and zero clipping. |
| Snapshot Visual Audit (2/5): `MmOfflineBannerPreview.Dark_Mode_Themes_WITH_BACKGROUND_NIGHT.png` | `Inspected` | `PASS` | Night dark slate pill on near-black background with high-contrast silver `CloudOff` icon and `"Offline · Last updated: 11/14/23, 10:13 AM"`, zero clipping. |
| Snapshot Visual Audit (3/5): `MmOfflineBannerPreview.Large_Font_Accessibility_FONT_2_0f_WITH_BACKGROUND.png` | `Inspected` | `PASS` | At `2.0x` font scale, pill expands vertically and wraps cleanly onto 2 lines with vertically centered `CloudOff` icon; zero truncation or clipping. |
| Snapshot Visual Audit (4/5): `MmOfflineBannerPreview.Light_Mode_Themes_WITH_BACKGROUND.png` | `Inspected` | `PASS` | DayBaseline light neutral-cool pill with dark slate icon/text and subtle border, balanced padding, zero clipping. |
| Snapshot Visual Audit (5/5): `MmOfflineBannerPreview.RTL_Layout_ar_WITH_BACKGROUND.png` | `Inspected` | `PASS` | RTL (`ar`) mirrors `CloudOff` icon to the right end of the pill with text to its left; zero overlap or clipping. |
| Live Room v5 SQLite Schema & Data Integrity (`emulator-5554`) | `Executed` | `PASS` | Live `MeteoMartoDatabase` pulled via `run-as`: `PRAGMA user_version == [(5,)]`, `CityWeather` column `('lastUpdatedEpochMillis', 'INTEGER', 1, '0')`, persisted row `('Girona', 1, 1, 1797588596000)`. |
| Worktree Read-Only Integrity & Code-Tree Parity Check | `Executed` | `PASS` | Post-Validator `HEAD == 07e6a31261870ef696287dd1245d0baaa7afcdd0` & clean tree; post-Consolidation code-tree parity `07e6a31 == 1f22ee4` (`EXIT=0`). |

---

## 3.3 Level 4 Process Death & Recreation Matrix

| Screen / Destination & Active State | Probe 4A (Activity Recreation) | Probe 4B (LMK `am kill` + Recents) | Logcat & Restored UI Evidence |
| :--- | :---: | :---: | :--- |
| `FavoritesDetailScreen` (`DashboardScreens.CityForecast(cityName = "Girona")`, Airplane Mode ON — cached favorite + offline staleness banner) | `PASS` | `PASS` | `0` crashes (`AndroidRuntime:E`/`JavaBinder:E`/`SQLiteLog:E`). Probe 4A restored exact UI (`"Offline · Last updated: 12/18/26, 10:09 AM"`, `"Girona"`, `"few clouds"`, `"Temperature: 11.6"`, `"Pressure: 1008"`). Probe 4B killed & recreated process (`PID 16098 -> killed=true -> 16818`), restoring non-root detail route and offline banner cleanly. Live Airplane Mode OFF automatically hid banner. |
| `CityWeatherScreen` (`DashboardScreens.CityForecast(cityName = null)`, Airplane Mode ON — cached current location + offline staleness banner + `"Update forecast"` + Favorite FAB) | `PASS` | `PASS` | `0` crashes (`AndroidRuntime:E`/`JavaBinder:E`/`SQLiteLog:E`). Probe 4A restored exact UI (`"Offline · Last updated: 12/18/26, 10:20 AM"`, `"Girona"`, `"few clouds"`, `"Temperature: 11.3"`, `"Update forecast"`, `"Remove from favorites"`). Probe 4B killed & recreated process (`PID 16818 -> killed=true -> 17299`), immediately restoring cached forecast + offline banner while offline. Live Airplane Mode OFF preserved stale banner until tapping `"Update forecast"` refreshed weather and cleared the banner. |

*(Hygiene cleanup executed: `node .agents/skills/workflow-validator/scripts/run-probe.mjs --reset-only --device=emulator-5554` -> `always_finish_activities=0 | Night mode: no`; Airplane Mode disabled; `emulator-5554` left running.)*

---

## 4. Implementation Repair Brief
N/A — Verdict is `accept` (zero blocking findings).


---

## PR Review Round #1 Validation (`review-fix` — Fast Path)

> 🟢 **Validator**: `[VALIDATOR · workflow-validator]`
> **Verdict**: `ACCEPT`
> **Origin Validated SHA (`wt/impl-offline-cached-forecast-staleness`)**: `cb5df65` (`cb5df65a5c7a9114cc68eca2a4d9a4610ac45573`)
> **Published Consolidated Code SHA (`feature/offline-cached-forecast-staleness`)**: `5567a88` *(verified byte-for-byte code-tree parity against `cb5df65`)*
> **Delta Base**: `f153528`
> **Mode**: `Fast Path` (`3` files, `+15/-6` lines, `+0` new `@Test` — Roborazzi `72/72` & Level 4 emulator Probes 4A/4B carried forward from `1f22ee4` / origin `07e6a31`)

| Check / Pass-1 Adversarial Hypothesis | Verification Type | Result | Concise Evidence |
| :--- | :---: | :---: | :--- |
| `static-audit.mjs --base feature/offline-cached-forecast-staleness` | `Executed` | `PASS` | `FILES_AUDITED=3`, `ADDED_LINES=15`, `ADDED_TESTS=0`, `BLOCKERS=0`, `WARNINGS=0`, `PITEST_REQUIRED=false`, `SNAPSHOT_VISUAL_AUDIT_REQUIRED=0`, `ROOM_MIGRATION_CHANGED=false` @ `cb5df65`. |
| Scoped unit tests (`City*` + `Favorites*` `--rerun`) | `Executed` | `PASS` | `11/11` passing (`CityWeatherOfflineFallbackTest` `2/2`, `CityWeatherViewModelTest` `3/3`, `FavoritesDetailViewModelTest` `3/3`, `FavoritesViewModelTest` `3/3`); `lint-results-preDebug.xml` `0` warnings/errors on touched files. |
| `[Pass-1 Hypothesis 1]` `AndroidNetworkMonitor` `onAvailable` removal & `close(); return@callbackFlow` on `RuntimeException` | `Inspected` | `PASS` | Initial snapshot emitted before registration; `close()` closes send channel before returning (zero `IllegalStateException`, zero sticky `isOffline = true`); `onCapabilitiesChanged` guaranteed on `minSdk = 30`. |
| `[Pass-1 Hypothesis 2]` `CityWeatherViewModel` `permissionsGranted = true` on empty-cache offline fallback | `Inspected` | `PASS` | Unreachable unless `allPermissionsGranted == true`; prevents `CityWeatherScreen` `LaunchedEffect` redundant `onRefresh()` loop; revocation re-enters `performCurrentLocationLoad()` and resets flag. |
| `[Pass-1 Hypothesis 3]` Falsifiability of strengthened `CityWeatherOfflineFallbackTest` `@Test` #2 | `Executed` | `PASS` | Fails immediately if `permissionsGranted = true` or error filter is removed; asserts exact `listOfCitiesAccessCount` (`1 -> 2 -> 2`) and `loadCurrentWeatherCalls` (`0 -> 1 -> 2`) with `+0` new `@Test`. |
| Roborazzi (`72/72`) & Level 4 Probes 4A/4B | `Inspected` | `FAST-PATH` | Carried forward from `1f22ee4` (origin `07e6a31`) — zero UI, navigation, Room, or `SavedStateHandle` changes in delta. |
