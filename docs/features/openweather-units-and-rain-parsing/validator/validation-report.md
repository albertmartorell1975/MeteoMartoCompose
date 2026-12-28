# Validation Report: openweather-units-and-rain-parsing

> 🟢 **Validator**: `[VALIDATOR · workflow-validator]`
> **Verdict**: `accept`
> **Origin Validated SHA**: `e02e917` (`e02e9178d790f5c8d4cf2ee7e078b23f126eb4c4`)
> **Published Code SHA**: `d61a1f0` *(exact code-tree parity verified against `e02e917`; supersedes initial `ad35118` / `bd94970`)*
> **Mode**: `Full 4-Level` (Hardened Two-Pass Blind-First Audit — PR `#46` Review Round `#1` + Full PR vs `feature/MM-02-design-system`)
> **Spec Contract**: `docs/features/openweather-units-and-rain-parsing/spec.md` + `docs/features/openweather-units-and-rain-parsing/validator/pr-review.md` (`Round #1`)
> **Iteration**: 2 (`review-fix` Round `#1`)

---

## 1. 4-Level Validation Matrix

| Validation Level | Status (`PASS` / `FAIL` / `SKIPPED` / `FAST-PATH`) | Summary & Evidence |
| :--- | :---: | :--- |
| **1. Spec Contract, Behavior & Anti-Slop** | `PASS` | All 4 `Given/When/Then` Acceptance Scenarios from `spec.md` and all 3 approved `pr-review.md` Round `#1` items verified with real production logic: `units=metric` on `CityWeatherServerDataSource`, 8 OpenWeather DTOs split into 8 separate default-free files under `data/.../data/city/response/` (`Coord` -> `Coordinates` with `@SerializedName("coord")`, camelCase `Main` with explicit `@SerializedName`, `Rain` with `@SerializedName("1h")`/`"3h"`), pure `:domain` `RainWindow` (`LAST_HOUR`/`LAST_3_HOURS`), dead `Double.openWeatherConverter()` & dead `CityWeatherDomain.toRoom()` deleted, `MIGRATION_3_4` appends nullable `rainWindowHours` and converts legacy v3 `Kelvin/10` (`18.0..35.0`) to real Celsius, `CityDao.updateFavoriteStatus` replaces full-row `@Insert(REPLACE)` in `CityRoomDataSource.updateFavorite`, exhaustive `MmWeatherInfo` rain copy (`city_rain_last_hour`, `city_rain_last_3_hours`, `city_rain_none`), and concise accurate KDoc with zero forbidden-zone bloat. |
| **2. Security & Scope Discipline** | `PASS` | Strict `WIP=1` scope matching `spec.md` §3 + `pr-review.md` Round `#1` (`15` files in Round `#1` delta; `52` files full PR vs `feature/MM-02-design-system`, excluding generated `4.json` and `7/67` `MmWeatherInfoKt.*.png` snapshots; historical `3.json`, `60/67` unrelated PNGs, ViewModels, UseCases, Navigation, and `Fnd*` tokens untouched). Zero secrets, zero `android.*`/Gson/Retrofit imports in `:domain`, zero `.fallbackToDestructiveMigration`, zero Manifest/Intent changes, zero lingering removed symbols (`openWeatherConverter`, `domain.cityweather.response`, `R.string.city_rain`, `CityWeatherDomain.toRoom`). |
| **3. `static-audit`, Compiler/Tests, Architecture, Perf & Memory** | `PASS` | Hardened `static-audit.mjs` exited `0` (`BLOCKERS=0`, `WARNINGS=3` actively audited & resolved, `PRE_EXISTING_INFO=3` outside hunks) on both `--base feature/MM-02-design-system` and `--base feature/openweather-units-and-rain-parsing`. Mandatory scoped PITest (`:domain:pitest` & `:data:pitest`) executed with `0` `SURVIVED` mutants (`5/5` killed in `RainWindow.kt`; `11/11` covered DTO getters killed in `:data`; all `NO_COVERAGE` entries are synthetic `data class` getters per Zero Trivial Tests Mandate). All `7/7` changed Roborazzi PNGs visually inspected via `read_file` + `:app:verifyRoborazziPreDebug --no-daemon` passed `67/67`. All JDK 21 `@compiler` gates (`testPreDebugUnitTest lintPreDebug`, uncached `--rerun-tasks` `:domain:test :usecases:test :data:test`, uncached `--rerun-tasks` `:app:testPreDebugUnitTest` on all 3 modified `:app` test classes) passed. Architecture/SOLID/Process Death (`#18`), Compose Perf, and Memory Leak lenses clean. |
| **4. Runtime, Activity Recreation & Process Death** | `PASS` | Executed live on `emulator-5554` (API 37) with Round `#1` APK (`e02e917`) pre-installed and fresh developer-authorized test account (`validator-pr46@meteomarto.test`) + Girona GPS fix (`2.8214, 41.9794`). Verified live `CityWeatherScreen` displaying real Celsius (`Temperature: 12.0`, `Max: 12.5`, `Min: 11.5`) + `"Rain last hour: 4.5"`, toggled favorite via `CityDao.updateFavoriteStatus` without clobbering `rain`/`rainWindowHours` (verified live in SQLite `MeteoMartoDatabase`: `PRAGMA user_version == 4`, nullable `rainWindowHours INTEGER`, row `('Girona', favorite=1, temp=12.01, tempMin=11.5, tempMax=12.54, rain=4.52, rainWindowHours=1, conditionId=502, isNight=1)`), and verified Probes 4A & 4B (`PID_AFTER != PID_BEFORE`, `0` crashes in `logcat`) across both `CityWeatherScreen` and `FavoritesDetailScreen`. Final `--reset-only` hygiene confirmed `always_finish_activities=0` and `Night mode: no`; `emulator-5554` left open. |

---

## 2. Findings

### 2.1 Blocking Findings (Critical / High / Medium)
No blocking findings identified.

### 2.2 Code & Abstractions To Remove (Anti-Slop)
None — diff is minimal and proportionate (dead `Double.openWeatherConverter()` and dead `CityWeatherDomain.toRoom()` were cleanly deleted in-branch).

### 2.3 Follow-ups, Spec-Smell Advisories & Non-Blocking Observations (Low / Out-of-Scope)
- **`Spec-Smell Advisory` — Missing `"mm"` unit suffix on rain-window UI copy (`app/src/main/res/values/strings.xml#L35-L36`)**: `"Rain last hour: %s"` and `"Rain last 3 hours: %s"` display numeric volume without `"mm"` (intentional per `spec.md` §1.6 matching unit-free `Temperature: %s` / `Pressure: %s`). Worth reviewing during `catalan-i18n-localization` or future telemetry UX polish so users unambiguously know the rainfall unit is millimeters.
- **`Low / Non-Blocking` — `DTO_NON_NULL_GSON_RISK` on OpenWeather wire DTOs (`CityWeatherResponse.kt`, `Weather.kt`, `Sys.kt`)**: Gson writes `null` via reflection into non-nullable Kotlin reference fields when JSON omits a key. Audited field-by-field: unused/optional fields (`sys.country`, `base`, `clouds`, `wind`, `weather.main`) are never read by `CityMapper.toRoom()`, `primaryWeather?.description.orEmpty()` and `primaryWeather?.icon?.takeIf` compile with null-safe checks, and any malformed payload omitting required OpenWeather 200 fields (`weather`, `main`, `sys`, `coord`, `name`) is caught by `safeCall(mapper = errorMapper::map)` in `CityWeatherRepositoryImpl.loadCityCurrentWeather` (`Result.Error(DomainError.Unknown)`, zero app crash). Making top-level DTO references nullable could be considered in a future defensive-parsing task if partial persistence on malformed payloads is ever desired.
- **`Low / Non-Blocking` — Unused `CityWeatherLocalDataSource.updateCity(...)` contract**: Pre-existing method kept in parameter parity with `CityDao.update(...)` (`rainWindowHours: Int?`), currently with zero production callers outside `CityRoomDataSource`. Candidate for deletion in the upcoming `codebase-simplification-anti-overengineering` feature.
- **`Low / Non-Blocking` — Probe 4B cold-start timing on `CityWeatherScreen`**: Immediately after `am kill` + Recents restore (`PID 7144 -> 8041`, `0` crashes), `run-probe.mjs` sampled `UI_AFTER` while `CityWeatherScreen` transiently rendered `"Loading"` during its live GPS/OpenWeather refresh; `android layout` confirmed seconds later that `Girona` (`Temperature: 12.0`, `Rain last hour: 4.5`) settled cleanly with `0` crashes.

---

## 3. Security Assessment Summary
* **Status**: `No issues found`
* **Details**: No `AndroidManifest.xml`, `Intent`, `PendingIntent`, `BuildConfig`, or `APIKeyInterceptor` changes. `API_KEY_VALUE` remains injected via `APIKeyInterceptor`; zero hardcoded secrets or PII logging. `CityDao.updateFavoriteStatus` and `CityDao.update` use strictly parameterized `@Query` bindings (`:name`, `:favorite`, `:rainWindowHours`). Room `v3 -> v4` migration is non-destructive (`exportSchema = true`, zero `.fallbackToDestructiveMigration`), and `:domain` remains 100% pure Kotlin/JVM.

---

## 3.1 Per-Test Value & Falsifiability Audit

| `@Test` | Subject & Real Complexity | Production Line That Breaks If Inverted | Verdict (`KEEP` / `CONSOLIDATE` / `DELETE`) |
| :--- | :--- | :--- | :---: |
| `RainWindowTest.fromHours maps 1 and 3 hour windows and returns null for unknown or null values` | Branch & boundary lookup (`1`, `3`, `null`, `0`, `2`, `-1`); `5/5` PITest mutants killed | `RainWindow.kt#L29-L34` | `KEEP` |
| `CityWeatherServerDataSourceTest.getWeather sends units metric with coordinates and deserializes Celsius temperatures and rain 1h` | Real Retrofit + Gson URL/query contract (`units=metric`, `lat`, `lon`) + `@SerializedName` camelCase DTO deserialization (`coord`, `temp_min`, `temp_max`, `feels_like`, `grnd_level`, `sea_level`, `1h`) | `CityWeatherServerDataSource.kt#L12`, `CityWeatherResponse.kt#L9-L10`, `Main.kt#L6-L18`, `Rain.kt#L6-L7` | `KEEP` |
| `CityWeatherServerDataSourceTest.getWeather deserializes rain 3h both windows empty object and missing rain safely` | Gson deserialization edge cases (`3h`, `1h: 0.0` + `3h: 3.6`, `{}`, omitted `rain`) | `CityWeatherResponse.kt#L15`, `Rain.kt#L6-L9` | `KEEP` |
| `CityMapperTest.toRoom preserves metric Celsius temperatures without scaling and resolves rain 1h 3h none windows` | Verbatim Celsius preservation (neg/zero/pos) + presence-based `1h -> 3h -> null` precedence (including explicit `0.0` `1h` edge case) | `CityMapper.kt#L59-L85`, `CityMapper.kt#L111` | `KEEP` |
| `MeteoMartoDatabaseMigrationTest.migration 3 to 4 adds nullable rainWindowHours column and converts legacy temperatures matching v4 schema` | Non-destructive Room v3->v4 SQL migration (`ALTER TABLE` + legacy `Kelvin/10` -> Celsius `UPDATE`) + exported `4.json` schema parity (`version == 4`, nullable `INTEGER`) | `MeteoMartoDatabaseMigrations.kt#L30-L42`, `MeteoMartoDatabase.kt#L18`, `CityWeather.kt#L23` | `KEEP` |
| `CityForecastUiMapperTest.map formats unit-free localized telemetry and normalizes null or blank fields` *(strengthened existing `@Test`, `+0` budget)* | Locale-aware unit-free formatting + `rainWindow` propagation (`LAST_HOUR`, `null`, `LAST_3_HOURS`) | `CityForecastUiMapper.kt#L33` | `KEEP` |

*(Strict test budget verified: `5` new `@Test` total `<= 6` feature cap; max `3/3` per class; `0` MockK, `0` Robolectric functional tests, `0` KDoc in `*Test.kt`.)*

---

## 3.2 Verification & Edge-Case Audit (Origin SHA `e02e917` -> Published SHA `d61a1f0`)

| Check / Adversarial Hypothesis Probed | Verification Type (`Executed` / `Inspected` / `Inferred` / `Pending`) | Result | Concise Evidence |
| :--- | :---: | :---: | :--- |
| `static-audit.mjs --base feature/MM-02-design-system` & `--base feature/openweather-units-and-rain-parsing` | `Executed` | `PASS` | Full PR: `BLOCKERS=0`, `WARNINGS=3`, `PRE_EXISTING_INFO=3`, `ADDED_TESTS=5`, `PITEST_REQUIRED=true`, `SNAPSHOT_VISUAL_AUDIT_REQUIRED=7`, `ROOM_MIGRATION_CHANGED=true` @ `e02e917`; Round `#1` delta: `BLOCKERS=0`, `WARNINGS=3`, `ADDED_TESTS=0`, `PITEST_REQUIRED=true` @ `e02e917`. |
| `[Pass-1 Hypothesis 1] MIGRATION_3_4 SQL legacy Kelvin/10 -> Celsius band (18.0..35.0), rounding, EMPTY sentinel & Room TableInfo DEFAULT NULL parity` | `Executed` | `PASS` | Executed exact `MIGRATION_3_4` SQL on real SQLite 3 in-memory across extreme terrestrial bounds: `Barcelona (29.3/28.5/30.1 -> 19.9/11.9/27.9)`, `Oslo (26.8/26.3/27.3 -> -5.1/-10.1/-0.1)`, `Seville (31.5/29.8/32.5 -> 41.9/24.9/51.9)`, `Yakutsk (21.3/20.8/22.0 -> -60.1/-65.1/-53.1)`, `EmptyRow (0.0 -> 0.0 untouched)`. Inspected generated `MeteoMartoDatabase_Impl.kt#L126-L127`: `TableInfo.Column("rainWindowHours", "INTEGER", false, 0, null, CREATED_FROM_ENTITY)` accepts `DEFAULT NULL` without schema validation error. |
| `[Pass-1 Hypothesis 2] DTO_NON_NULL_GSON_RISK runtime nullability on omitted optional OpenWeather JSON keys (ocean coords, missing rain/weather/sys)` | `Inspected` | `PASS` | Traced every field in `CityMapper.kt#L57-L91`: unused fields (`sys.country`, `base`, `clouds`, `wind`, `weather.main`) are never read; `primaryWeather?.description.orEmpty()` and `primaryWeather?.icon?.takeIf` are null-safe; `rain`/`oneHour`/`threeHours` are nullable (proven via real Retrofit+Gson in `CityWeatherServerDataSourceTest`); omitted required OpenWeather keys throw inside `CityWeatherRepositoryImpl.kt#L26-L33` `safeCall` -> `Result.Error(DomainError.Unknown)` (zero crash). |
| `[Pass-1 Hypothesis 3] Concurrent partial-row overwrite race on favorite toggle (CityDao.updateFavoriteStatus vs @Insert(REPLACE)) & non-existent row safety` | `Executed` | `PASS` | Verified in-memory SQLite 3 and live on `emulator-5554`: toggling favorite executes `UPDATE CityWeather SET favorite = :favorite WHERE name = :name`, flipping `favorite` `0 -> 1` while preserving `rain=4.52`, `rainWindowHours=1`, `temperature=12.01`. Inspected `CityWeatherViewModel.kt#L100-L125`: `onFavoriteClicked()` only reads `currentCityDomain` observed from Room SSOT, so target row always exists. |
| `[Pass-1 Hypothesis 4] Roborazzi 7/7 visual snapshot parity, RTL mirroring & Font 2.0x text clipping on MmWeatherInfo` | `Inspected` | `PASS` | Visually inspected all `7/7` changed `MmWeatherInfoKt.*.png` snapshots via `read_file` (`Light_Mode`, `Dark_Mode`, `RTL_Layout_ar`, `Large_Font_Accessibility_FONT_2_0f`, `Dynamic_Palettes`, `Phone`, `Tablet`): `"No recent rain"` renders cleanly with crisp contrast across Light/Dark/Sunny/Rain/ExtremeAlert palettes, RTL mirrors the alert icon cleanly, and Font 2.0x fits with zero clipping/overlap. Also executed `:app:verifyRoborazziPreDebug --no-daemon` (`67/67` pass). |
| Mandatory Scoped PITest (`:domain:pitest` & `:data:pitest` on JDK 21) | `Executed` | `PASS` | `:domain:pitest` (`CityWeatherDomain*,RainWindow*`): `5/5` killed in `RainWindow.kt`, `0` `SURVIVED`, `20` `NO_COVERAGE` strictly synthetic `CityWeatherDomain` `data class` getters (Step 3 Zero Trivial Tests). `:data:pitest` (`CityWeatherServerDataSource*,response/*,CityWeatherLocalDataSource*`): `11/11` covered DTO getters killed (`100%` test strength), `0` `SURVIVED`, `23` `NO_COVERAGE` strictly synthetic DTO `data class` getters (Step 3 Zero Trivial Tests). |
| JDK 21 `@compiler`: `testPreDebugUnitTest lintPreDebug --parallel --build-cache --configuration-cache` | `Executed` | `PASS` | `BUILD SUCCESSFUL in 2s` (`lintPreDebug` executed; `0` lint warnings/errors on modified hunks). |
| JDK 21 uncached `:domain:test :usecases:test :data:test --rerun-tasks --no-daemon` | `Executed` | `PASS` | `BUILD SUCCESSFUL in 29s` (`16 actionable tasks: 16 executed`). |
| JDK 21 uncached `:app:testPreDebugUnitTest` (`CityMapperTest`, `MeteoMartoDatabaseMigrationTest`, `CityForecastUiMapperTest`) `--rerun-tasks --no-daemon` | `Executed` | `PASS` | `BUILD SUCCESSFUL in 1m 5s` (`50 actionable tasks: 50 executed`). |
| JDK 21 `:app:verifyRoborazziPreDebug --no-daemon` | `Executed` | `PASS` | `BUILD SUCCESSFUL in 1m 2s` (`67/67` golden PNGs verified). |
| Live SQLite `MeteoMartoDatabase` inspection on `emulator-5554` (APK @ `e02e917`) | `Executed` | `PASS` | `PRAGMA user_version == (4,)`; `rainWindowHours` column `(11, 'rainWindowHours', 'INTEGER', 0, None, 0)`; post-favorite-toggle row: `('Girona', 1, 12.01, 11.5, 12.54, 4.52, 1, 502, 1)` confirming metric Celsius, live `1h` rain window, and non-clobbering favorite update. |
| Read-only worktree integrity & consolidation code-tree parity | `Executed` | `PASS` | Worktree clean @ `e02e917`; `git diff --quiet e02e917 d61a1f0 -- ':!PROGRESS.md' ':!feature_list.json' ':!docs/' ':!.agents/'` exited `0`; zero lingering references to `openWeatherConverter`, `domain.cityweather.response`, `R.string.city_rain`, `fallbackToDestructiveMigration`, or `CityWeatherDomain.toRoom`. |

---

## 3.3 Level 4 Process Death & Recreation Matrix (`emulator-5554`, API 37, APK @ `e02e917`)

| Screen / Destination & Active State | Probe 4A (Activity Recreation) | Probe 4B (LMK `am kill` + Recents) | Logcat & Restored UI Evidence |
| :--- | :---: | :---: | :--- |
| `CityWeatherScreen` (`DashboardScreens.CityForecast(cityName = null)` — `Girona`, live `"heavy intensity rain"`, `Temperature: 12.0`, `Rain last hour: 4.5`) | `PASS` | `PASS` | `0` crashes (`AndroidRuntime:E`/`JavaBinder:E`/`SQLiteLog:E`). Probe 4A: `PID 7144 -> 7144`, exact restore (`Girona`, `Temperature: 12.0`, `Rain last hour: 4.5`). Probe 4B: `PID 7144 -> killed=true -> 8041` (`PID_AFTER != PID_BEFORE`), restored from Recents through transient `"Loading"` refresh and settled via `android layout` to `Girona`, `Temperature: 12.0`, `Max: 12.5`, `Min: 11.5`, `Pressure: 1009`, `Rain last hour: 4.5` (favorite toggle subsequently verified live -> `"Remove from favorites"` + SQLite `favorite=1, rain=4.52, rainWindowHours=1`). |
| `FavoritesDetailScreen` (`DashboardScreens.CityForecast(cityName = "Girona")` — saved favorite with `rainWindowHours = 1`) | `PASS` | `PASS` | `0` crashes. Probe 4A: `PID 8041 -> 8041`, exact restore (`Girona`, `Temperature: 12.0`, `Rain last hour: 4.5`). Probe 4B: `PID 8041 -> killed=true -> 8387` (`PID_AFTER != PID_BEFORE`), exact immediate restore via `SavedStateHandle("cityName")` + Room v4 SSOT (`Girona`, `Temperature: 12.0`, `Max: 12.5`, `Min: 11.5`, `Pressure: 1009`, `Rain last hour: 4.5`). |

*(Hygiene cleanup executed: `HYGIENE_RESET: always_finish_activities=0 | Night mode: no`; `emulator-5554` left running cleanly.)*
