# Validation Report: target-sdk-37-migration

> 🟢 **Validator**: `[VALIDATOR · workflow-validator]`
> **Verdict**: `accept`
> **Reviewed SHA**: `69e4457` (`69e4457528dba0c3250010aae1bab544159da5bb`)
> **Published Code SHA**: `72e00fb` (code-tree parity verified against `69e4457`)
> **Mode**: `Full 4-Level` (`complexity: medium`, `UI Involved: yes` — Fast Path ineligible)
> **Spec Contract**: `docs/features/target-sdk-37-migration/spec.md`
> **Iteration**: 1

---

## 1. 4-Level Validation Matrix

| Validation Level | Status | Summary & Evidence |
| :--- | :--- | :--- |
| **1. Spec Contract, Behavior & Anti-Slop** | `PASS` | Strictly scoped 2-file diff (`+5/-3`: `app/build.gradle.kts`, `gradle.properties`). `compileSdk = 37`, `targetSdk = 37`, `android.suppressUnsupportedCompileSdk=37.0`. Independently verified Implementer's Roborazzi refinement: generated `RoborazziPreviewParameterizedTests.kt` from Roborazzi `1.73.0` already emits `@Config(sdk = [33], qualifiers = RobolectricDeviceQualifiers.Pixel4a)`; leaving `robolectricConfig` unset avoids overwriting the default `Pixel4a` qualifier (preventing DPI mismatch) while keeping `robolectric = "4.14.1"` off SDK 37 and preserving `60/60` golden PNGs byte-identical. Zero unrelated upgrades, zero Kotlin/Manifest edits, zero KDoc drift (0 `.kt` files touched). Orchestrator-owned CI workflows & `CONSTRAINTS.md` applied in Stage 4 Consolidation. |
| **2. Security & Scope Discipline** | `PASS` | `WIP=1` verified (`git diff --stat feature/target-sdk-37-migration..69e4457` = 2 build files only); zero protected harness/CI edits inside `.worktrees/impl-target-sdk-37-migration`. `AndroidManifest.xml` untouched: zero orientation/resizability locks, `adjustResize`, `InitializationProvider` `exported="false"`, `MainActivity` `meteomarto://alert` deep link sanitized via `AlertDeepLinkValidator`. `flavors.gradle` enforces HTTPS endpoints; `local.defaults.properties` uses placeholder key; zero secrets in diff. |
| **3. `static-audit`, Compiler/Tests, Architecture, Perf & Memory** | `PASS` | `static-audit.mjs --base feature/target-sdk-37-migration` passed (`BLOCKERS=0`, `WARNINGS=0`, `PRE_EXISTING_INFO=0`). `aapt2 dump badging` & merged/packaged manifests confirm `compileSdkVersion='37'` (`platformBuildVersionName='17'`), `minSdkVersion='30'`, `targetSdkVersion='37'`. Canonical Gradle gate + pure JVM modules on JDK 21 (`jbr-21.0.11`) passed (`107/107` tests: `:app` `100/100` [40 pure JVM + 60 Roborazzi], `:domain` `1/1`, `:usecases` `3/3`, `:data` `3/3`; `0` Lint errors/fatal, `0` warnings on modified files; configuration cache stored). `:app:verifyRoborazziPreDebug` passed `60/60` with `0` modified PNGs. PITest `SKIPPED` (0 production `.kt` changes in pure JVM modules). Compose Perf & Memory Leak lenses not triggered (0 UI/lifecycle `.kt` changes). |
| **4. Runtime, Activity Recreation & Process Death** | `PASS` | Live-verified on Android 17 `emulator-5554` (`ro.build.version.sdk=37`, `dumpsys package` confirms `targetSdk=37`). Probes 4A & 4B (`PID_AFTER != PID_BEFORE`) passed across all 3 critical stateful flows (`LoginScreen` draft email, `CityForecast` + `LogoutDialog`, `Favorites -> FavoritesDetail`). Verified live Firebase Auth, OpenWeather HTTPS (`200 OK` under API 37 default Certificate Transparency), Firebase Remote Config (`30.0°C` threshold), `TemperatureCheckWorker` (`SUCCESS`), OS Light & Dark bar contrast, predictive back (`FavoritesDetail -> Favorites`), and API 37 large-screen resizability (`1800x2560 @ 280dpi` portrait & landscape Navigation Rail, zero letterboxing). Zero runtime crashes (`AndroidRuntime:E`, `JavaBinder:E`, `SSLHandshakeException`, `IllegalAccessException`). Display and probe settings cleanly reset. |

---

## 2. Findings

### 2.1 Blocking Findings (Critical / High / Medium)
No blocking findings identified.

### 2.2 Code & Abstractions To Remove (Anti-Slop)
None — diff is minimal and proportionate (`2 files changed, 5 insertions(+), 3 deletions(-)`). Omitting `robolectricConfig` in `app/build.gradle.kts` improved proportionality over the initial spec draft by relying on Roborazzi `1.73.0`'s built-in `@Config(sdk = [33], qualifiers = RobolectricDeviceQualifiers.Pixel4a)` default.

### 2.3 Follow-ups & Non-Blocking Observations (Low / Out-of-Scope)
1. **Stage 4 `CONSTRAINTS.md` Wording Accuracy (`Low`, Resolved in Stage 4):** Recorded in `CONSTRAINTS.md` that Roborazzi `1.73.0` defaults generated preview tests to `@Config(sdk = [33], qualifiers = RobolectricDeviceQualifiers.Pixel4a)` (so `robolectricConfig` must not be partially overridden without preserving `qualifiers`) and that `gradle.properties` uses `android.suppressUnsupportedCompileSdk=37.0` for AGP `8.12.2`.
2. **Stage 4 CI Workflows (`Low`, Applied in Stage 4):** `.github/workflows/gate.yml` and `.github/workflows/design-system-ci.yml` updated in Stage 4 Consolidation to ensure `platforms;android-37.0` / `platforms;android-37` is available on `ubuntu-latest`; Acceptance Scenario 6 will be verified on the GitHub Actions PR run.
3. **Pre-existing Debug Logcat URL Logging (`Low`, Out-of-Scope):** During live `preDebug` verification, `OkHttpClient` (`HttpLoggingInterceptor`) logged the OpenWeather request URL including the `appid` query parameter in debug logcat. Pre-existing debug-only behavior outside `target-sdk-37-migration` scope.

---

## 3. Security Assessment Summary
* **Status**: `No issues found`
* **Details**:
  * **Android Component & Intent Security (`android-intent-security`)**: `app/src/main/AndroidManifest.xml` was not modified. Only `MainActivity` is `exported="true"` (LAUNCHER + `meteomarto://alert` deep link strictly validated/sanitized by `AlertDeepLinkValidator`); `androidx.startup.InitializationProvider` is `exported="false"`. Zero orientation/resizability locks (`screenOrientation`, `resizeableActivity="false"`).
  * **Secrets & Configuration**: Zero secrets in diff; `local.defaults.properties` retains non-sensitive placeholder `API_KEY_VALUE=DEFAULT_OPENWEATHER_API_KEY`; `secrets` plugin ignores `sdk.*`.
  * **Network Security (API 37 Default Certificate Transparency)**: `flavors.gradle` uses HTTPS exclusively. Live runtime confirmed Firebase Auth, Firebase Remote Config, and OpenWeather HTTPS (`200 OK`) succeed cleanly under Android 17's default Certificate Transparency enforcement with zero TLS/certificate exceptions.
  * **Tooling Risk**: Zero dependency additions or upgrades in `gradle/libs.versions.toml` or `gradle-wrapper.properties`.

---

## 3.1 Per-Test Value & Falsifiability Audit
N/A — 0 unit tests added/modified (aligned with `spec.md` §6 test budget: `0` new `@Test` methods).

---

## 3.2 Verification & Edge-Case Audit (SHA `69e4457` / Published `72e00fb`)

| Check / Edge Case Probed | Verification Type | Result | Concise Evidence |
| :--- | :---: | :---: | :--- |
| Worktree read-only & scope check (`WIP=1`) | `Executed` | `PASS` | `git rev-parse HEAD` = `69e4457528dba0c3250010aae1bab544159da5bb`; `git status --porcelain` empty; `git diff --stat feature/target-sdk-37-migration..69e4457` = `app/build.gradle.kts`, `gradle.properties` (`+5/-3`). Published commit `72e00fb` verified identical (`PARITY_EXIT=0`). |
| `static-audit.mjs --base feature/target-sdk-37-migration` | `Executed` | `PASS` | `STATIC_AUDIT_STATUS=PASS`, `FILES_AUDITED=2`, `ADDED_LINES=5`, `ADDED_TESTS=0`, `BLOCKERS=0`, `WARNINGS=0`, `PRE_EXISTING_INFO=0` @ `69e4457`. |
| APK & Manifest SDK 37 verification (`aapt2` + merged/packaged manifests) | `Executed` | `PASS` | `aapt2 dump badging app-pre-debug.apk`: `platformBuildVersionName='17'`, `platformBuildVersionCode='37'`, `compileSdkVersion='37'`, `minSdkVersion:'30'`, `targetSdkVersion:'37'`; merged & packaged manifests declare `android:minSdkVersion="30"` and `android:targetSdkVersion="37"`. |
| Roborazzi default SDK & qualifier inspection | `Inspected` | `PASS` | Generated `RoborazziPreviewParameterizedTests.kt` emits `@Config(sdk = [33], qualifiers = RobolectricDeviceQualifiers.Pixel4a)` with `robolectricConfig` unset, preventing DPI mismatch and keeping `robolectric 4.14.1` off SDK 37. |
| Canonical Gradle Gate + Pure JVM modules (`JDK 21` `jbr-21.0.11`) | `Executed` | `PASS` | `.\gradlew.bat :domain:test :usecases:test :data:test testPreDebugUnitTest lintPreDebug --parallel --build-cache --configuration-cache --no-daemon` -> `BUILD SUCCESSFUL` (27s, configuration cache stored). Test XMLs: `:app` `100/100` (19 suites), `:domain` `1/1`, `:usecases` `3/3`, `:data` `3/3` (`107/107`, 0 failures/errors/skipped). |
| Lint XML hunk & severity audit (`lint-results-preDebug.xml`) | `Inspected` | `PASS` | `0` Errors, `0` Fatal, `0` warnings on `app/build.gradle.kts` or `gradle.properties` (56 pre-existing warnings exclusively in untouched `libs.versions.toml`/resources). Zero AGP unsupported-compileSdk warnings with `android.suppressUnsupportedCompileSdk=37.0`. |
| Roborazzi visual regression (`:app:verifyRoborazziPreDebug`) | `Executed` | `PASS` | `.\gradlew.bat :app:verifyRoborazziPreDebug --no-daemon` -> `BUILD SUCCESSFUL` (1m 3s); `RoborazziPreviewParameterizedTests` `60/60` passed; `0` modified `.png` files. |
| Scoped PITest Mutation Testing | `Inferred` | `SKIPPED` | `0` production `.kt` files modified in pure JVM modules (`:domain`, `:usecases`, `:data`). |
| Live API 37 package target & OS Light/Dark bar contrast | `Executed` | `PASS` | `emulator-5554` (`ro.build.version.sdk=37`, Android 17); `dumpsys package` confirms `minSdk=30 targetSdk=37`. Visual captures confirm deterministic `DayBaselinePalette` and crisp dark status/nav bar icons in both OS Light and Dark modes. |
| Live API 37 Firebase Auth, OpenWeather HTTPS (CT), Remote Config & WorkManager | `Executed` | `PASS` | Signed in live via Demo Access (`meteomarto@gmail.com`); `OkHttpClient` returned `<-- 200 OK https://api.openweathermap.org/data/2.5/weather?... (897ms)` under API 37 CT; `WM-WorkerWrapper: Worker result SUCCESS` for `TemperatureCheckWorker`; `TempAlert: Current Temperature: 28.2°C High Alert Threshold: 30.0°C`; `0` `AndroidRuntime:E`, `JavaBinder:E`, `SSLHandshakeException`, `IllegalAccessException`. |
| API 37 Predictive Back (`FavoritesDetail -> Favorites`) | `Executed` | `PASS` | `KEYCODE_BACK` from `City weather` (`Mountain View`) returned cleanly to `List of Favorites` with `0` crashes. |
| API 37 Large-Screen Resizability (`sw >= 600dp`, portrait & landscape) | `Executed` | `PASS` | `wm size 1800x2560; wm density 280` (`643x914dp` portrait & `914x643dp` landscape): Navigation Rail rendered on left (`bounds [0,49][140,252]`), zero letterboxing, zero forced orientation lock, zero clipping. Display restored cleanly to `1080x2400 @ 420dpi`. |
| API 37 Process Death & Activity Recreation (Probes 4A & 4B) | `Executed` | `PASS` | All 3 stateful flows passed Probes 4A & 4B with `PID_AFTER != PID_BEFORE` and `0` crashes (see §3.3). Final hygiene reset verified (`always_finish_activities=0`, `Night mode: no`). |
| GitHub Actions CI (`gate.yml` & `design-system-ci.yml`) SDK 37 availability (Scenario 6) | `Pending` | `PENDING` | Applied in Stage 4 Consolidation; verified on GitHub Actions PR run. |

---

## 3.3 Level 4 Process Death & Recreation Matrix

| Screen / Destination & Active State | Probe 4A (Activity Recreation) | Probe 4B (LMK `am kill` + Recents) | Logcat & Restored UI Evidence |
| :--- | :---: | :---: | :--- |
| `LoginScreen` (draft email `"validator.test@meteo.dev"`) | `PASS` | `PASS` | 4A: `PID 18220 -> 18220`, `0` crashes, `"validator.test@meteo.dev"` restored. 4B: `PID 18220 -> killed=true -> 18848` (`PID_AFTER != PID_BEFORE`), `0` crashes, `"validator.test@meteo.dev"` preserved across LMK death. |
| `CityForecast` (`cityName = null`) + `LogoutDialog` open | `PASS` | `PASS` | 4A: `PID 17406 -> 17406`, `0` crashes, `LogoutDialog` (`"Are you sure to want to log out?"`) restored. 4B: `PID 17406 -> killed=true -> 17917` (`PID_AFTER != PID_BEFORE`), `0` crashes, `LogoutDialog` + Room SSOT forecast restored. |
| `Favorites -> FavoritesDetail` (`CityForecast(cityName = "Mountain View")`) | `PASS` | `PASS` | 4A: `PID 17917 -> 17917`, `0` crashes, `"City weather"` + `"Mountain View"` restored. 4B: `PID 17917 -> killed=true -> 18220` (`PID_AFTER != PID_BEFORE`), `0` crashes, non-root detail destination & forecast restored; `KEYCODE_BACK` cleanly returned to `List of Favorites`. |

---

## 4. Implementation Repair Brief
Not required (`Verdict: accept`). Consolidated into `feature/target-sdk-37-migration`.
