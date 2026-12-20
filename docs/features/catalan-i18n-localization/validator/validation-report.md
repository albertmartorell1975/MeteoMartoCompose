# Validation Report: catalan-i18n-localization

> 🟢 **Validator**: `[VALIDATOR · workflow-validator]`
> **Verdict**: `accept`
> **Reviewed SHA**: `d07ecdb` (consolidated code tree parity verified @ `bd0bcce`)
> **Mode**: `Full 4-Level`
> **Spec Contract**: `docs/features/catalan-i18n-localization/spec.md`
> **Iteration**: 1

---

## 1. 4-Level Validation Matrix

| Validation Level | Status (`PASS` / `FAIL` / `SKIPPED` / `FAST-PATH`) | Summary & Evidence |
| :--- | :--- | :--- |
| **1. Spec Contract, Behavior & Anti-Slop** | `PASS` | All 4 Acceptance Scenarios satisfied: 87/87 translatable keys localized into natural Catalan in `app/src/main/res/values-ca/strings.xml` (including `"Ciutats Favorites"`), `app_name` & `city_top_bar_title` & 5 `config.xml` numeric constants marked `translatable="false"`, Android 13+ `locales_config.xml` (`en`, `ca`) wired in `AndroidManifest.xml`, zero Kotlin/state/snapshot churn. |
| **2. Security & Scope Discipline** | `PASS` | `WIP=1` strictly scoped to the 5 planned XML/manifest files (`app/src/main/AndroidManifest.xml`, `app/src/main/res/values-ca/strings.xml`, `app/src/main/res/values/config.xml`, `app/src/main/res/values/strings.xml`, `app/src/main/res/xml/locales_config.xml`). No secrets, no new exported components, no Intent/storage changes. |
| **3. `static-audit`, Compiler/Tests, Architecture, Perf & Memory** | `PASS` | `static-audit.mjs` exited `0` (`0` blockers, `0` warnings, `3` pre-existing info); `testPreDebugUnitTest lintPreDebug` passed on `jbr-21.0.11` with `0` `MissingTranslation`/`ExtraTranslation`/`StringFormat*`/`UnusedAttribute` issues in `lint-results-preDebug.xml`; `:app:verifyRoborazziPreDebug --no-daemon` passed (`BUILD SUCCESSFUL`). `PITEST_REQUIRED=false`. |
| **4. Runtime, Activity Recreation & Process Death** | `PASS` | Executed on `emulator-5554` (`API 37`) with `cmd locale set-app-locales ... --locales ca`: `CityWeatherScreen`, `FavoritesScreen`, and `FavoritesDetailScreen` all rendered Catalan copy without clipping/truncation, survived Probe 4A & Probe 4B (`PID 25662 -> 26120 -> 26324 -> 26704 -> 26983`, `0` crashes), and restored English fallback cleanly on `--locales ""`. |

---

## 2. Findings

### 2.1 Blocking Findings (Critical / High / Medium)
No blocking findings identified.

### 2.2 Code & Abstractions To Remove (Anti-Slop)
None — diff is minimal and proportionate (`5` XML/manifest files, `0` Kotlin files, `0` redundant tests).

### 2.3 Follow-ups, Spec-Smell Advisories & Non-Blocking Observations (Low / Out-of-Scope)
- `CityWeatherScreen` and `FavoritesScreen` continue to display OpenWeather API `weatherDescription` (`"few clouds"`) as returned by the server, which is explicitly documented as a Non-Goal in `spec.md` §1.3 / §2.
- `3` pre-existing unused string keys (`weather_warnings_tab`, `location_rationale_action`, `train_again`) were translated in `values-ca/strings.xml` to preserve 100% Lint key parity; their removal remains deferred to `codebase-simplification-anti-overengineering`.

---

## 3. Security Assessment Summary
* **Status**: `No issues found`
* **Details**: Only `android:localeConfig="@xml/locales_config"` and `tools:targetApi="33"` were added to `<application>` in `app/src/main/AndroidManifest.xml`. No exported component flags, Intent filters, permissions, or `BuildConfig` secrets were altered.

---

## 3.1 Per-Test Value & Falsifiability Audit
N/A — 0 unit tests added/modified (`testing-setup` §2 & §3.2; translation parity and format specifiers enforced deterministically by Android Lint).

---

## 3.2 Verification & Edge-Case Audit (SHA `d07ecdb`)

| Check / Adversarial Hypothesis Probed | Verification Type (`Executed` / `Inspected` / `Inferred` / `Pending`) | Result | Concise Evidence |
| :--- | :---: | :---: | :--- |
| `static-audit.mjs --base feature/catalan-i18n-localization` | `Executed` | `PASS` | `STATIC_AUDIT_STATUS=PASS`, `0 blockers, 0 warnings, 3 pre-existing info, PITEST_REQUIRED=false, SNAPSHOT_VISUAL_AUDIT_REQUIRED=0 @ d07ecdb` |
| `[Pass-1 Hypothesis 1] Key parity & format specifier mismatches (%s / %1$s / %.1f) or missing config.xml translatable="false"` | `Executed` | `PASS` | Custom Node parity check across `values/strings.xml` (89 keys: 2 `translatable="false"`, 87 translatable) & `values-ca/strings.xml` (87 keys): `0` missing, `0` extra, `0` format mismatches; `config.xml` has all 5 numeric keys marked `translatable="false"`. |
| `[Pass-1 Hypothesis 2] Unescaped Catalan apostrophes / XML encoding errors / Lint translation errors` | `Executed` | `PASS` | Regex check for `(^|[^\\])'` returned `[]`; `.\gradlew.bat testPreDebugUnitTest lintPreDebug --parallel --build-cache --configuration-cache` on `jbr-21.0.11` passed (`BUILD SUCCESSFUL`), `lint-results-preDebug.xml` had `0` `MissingTranslation`/`ExtraTranslation`/`StringFormat*`/`UnusedAttribute` entries. |
| `[Pass-1 Hypothesis 3] Flavor app_name override (pre vs pro) or Roborazzi English snapshot drift` | `Executed` | `PASS` | `app_name` marked `translatable="false"` and omitted from `values-ca/strings.xml`; emulator window title remained `"MeteoMartoCompose PRE"` under `ca` locale; `.\gradlew.bat :app:verifyRoborazziPreDebug --no-daemon` passed (`BUILD SUCCESSFUL`). |
| `[Pass-1 Hypothesis 4] Catalan UI text clipping/overflow & per-app locale survival across Activity recreation & Process Death` | `Executed` | `PASS` | Live `emulator-5554` UI layout & `run-probe.mjs --mode=both` confirmed `"Meteo Marto"`, `"Ciutats Favorites"`, `"Temps de la ciutat"`, `"Actualitza la previsió"`, `"Ciutat"`, `"Favorites"` fit cleanly with zero clipping and survive Probes 4A & 4B, plus clean English fallback on `--locales ""`. |

---

## 3.3 Level 4 Process Death & Recreation Matrix

| Screen / Destination & Active State | Probe 4A (Activity Recreation) | Probe 4B (LMK `am kill` + Recents) | Logcat & Restored UI Evidence |
| :--- | :---: | :---: | :--- |
| `CityWeatherScreen` (`DashboardScreens.CityForecast(null)`, `"Girona"`, Catalan `ca`) | `PASS` | `PASS` | `0` crashes; 4A `PID 25662 -> 25662`; 4B `PID 26120 -> killed=true -> 26324`; restored `"Girona"`, `"Temperatura: 10,3°C"`, `"Màx: 11,7°C"`, `"Mín: 9,3°C"`, `"Pressió: 1008 hPa"`, `"Sense pluja recent"`, `"Actualitza la previsió"`, `"Ciutat"`, `"Favorites"`. *(Initial 4B run with `"Actualitza la previsió"` caught transient `"Carregant"` loading state; re-run confirmed full restored telemetry.)* |
| `FavoritesScreen` (`DashboardScreens.Favorites`, `"Ciutats Favorites"`, `"Girona"`, Catalan `ca`) | `PASS` | `PASS` | `0` crashes; 4A `PID 26324 -> 26324`; 4B `PID 26324 -> killed=true -> 26704`; restored `"Ciutats Favorites"`, `"Girona"`, `"10,3°C"`/`"10,9°C"`, `"Elimina Girona de favorites"`. |
| `FavoritesDetailScreen` (`DashboardScreens.CityForecast("Girona")`, Catalan `ca`) | `PASS` | `PASS` | `0` crashes; 4A `PID 26704 -> 26704`; 4B `PID 26704 -> killed=true -> 26983`; restored `"Temps de la ciutat"`, `"Enrere"`, `"Girona"`, `"Temperatura: 10,9°C"`, `"Màx: 12,3°C"`, `"Mín: 9,3°C"`, `"Pressió: 1008 hPa"`, `"Sense pluja recent"`. |
| Default English Fallback (`--locales ""` on `FavoritesDetailScreen`) | `N/A (Locale toggle)` | `N/A (Locale toggle)` | `android layout` confirmed immediate fallback to `"City weather"`, `"Back"`, `"Temperature: 10,9°C"`, `"Pressure: 1008 hPa"`, `"No recent rain"`. Hygiene reset verified: `always_finish_activities=0 | Night mode: no`. |

---

## PR Review Round #1 Validation (Fast Path — SHA `e8068e0`, consolidated @ `1b2c932`)

> 🟢 **Validator**: `[VALIDATOR · workflow-validator]` | **Verdict**: `accept` | **Mode**: `Fast Path`

- **Finding Resolved (`pr-review.md` Round #1)**: `FavoritesDetailViewModel` now caches `lastLoadedCity` and `lastMappedLocale` in memory and re-maps `DetailContent.Success` inside `onStart()` whenever `Locale.getDefault() != lastMappedLocale`, without issuing a redundant `loadCityWeatherByNameUseCase` call.
- **Verification**:
  - `static-audit.mjs --base feature/catalan-i18n-localization`: `PASS` (`0` blockers, `2` files, `0` new `@Test` methods; `3` false-positive `MODEL_DEFAULT_PARAM` warnings on ViewModel properties/call site inspected and cleared).
  - `:app:testPreDebugUnitTest --tests "...FavoritesDetailViewModelTest" --rerun-tasks` (`jbr-21.0.11`): `3/3` passed (`"40.0"` -> `"40,0"` on `Locale.US` -> `ca-ES` switch with `loadCityByNameCalls.size == 1`, `Locale.setDefault` restored in `finally`).
  - `lint-results-preDebug.xml`: `0` issues on `FavoritesDetailViewModel.kt` / `FavoritesDetailViewModelTest.kt`.
  - Roborazzi (`72/72`) & Level 4 Emulator Probes (4A/4B): carried forward from `d07ecdb` (`bd0bcce`).

---

## PR Review Round #2 Validation (Fast Path + Mandatory PITest — SHA `e2f2b8f`, consolidated @ `5d285f0`)

> 🟢 **Validator**: `[VALIDATOR · workflow-validator]` | **Verdict**: `accept` | **Mode**: `Fast Path`

- **Finding Resolved (`pr-review.md` Round #2)**: Added `@Query("lang") lang: String` to `CityWeatherServerDataSource.getWeather`, normalized `Locale.getDefault().language` to `"ca"` / `"en"` in `CityWeatherRepositoryImpl.loadCityCurrentWeather` (matching `locales_config.xml`), and updated `CityWeatherServerDataSourceTest` (`2/2` tests asserting `lang=ca` / `lang=en`).
- **Verification**:
  - `static-audit.mjs --base feature/catalan-i18n-localization`: `PASS` (`0` blockers, `0` warnings, `3` files, `0` new `@Test` methods).
  - Mandatory `:data:pitest` (`-Ppitest.enabled=true`, `CityWeatherServerDataSource*`, `jbr-21.0.11`): `Executed` (`BUILD SUCCESSFUL`, `0` mutation units — Retrofit `interface`).
  - `:data:test --rerun-tasks` (`jbr-21.0.11`): `BUILD SUCCESSFUL` (`10/10` tasks).
  - `lint-results-preDebug.xml`: `0` issues on touched files.
  - Roborazzi (`72/72`) & Level 4 Emulator Probes (4A/4B): carried forward from `d07ecdb` (`bd0bcce`).
