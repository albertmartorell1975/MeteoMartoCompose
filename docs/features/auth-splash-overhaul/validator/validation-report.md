# Validation Report: auth-splash-overhaul

> 🟢 **Validator**: `[VALIDATOR · workflow-validator]`
> **Verdict**: `accept`
> **Spec Contract**: `docs/features/auth-splash-overhaul/spec.md` + `docs/features/auth-splash-overhaul/validator/pr-review.md` (`## PR Review Round #2`)
> **Iteration**: `4` (PR #17 Review Round #2 `review-fix` on Commit `1f6df65` over Round #2 Base `67ac1a4` / Cumulative over `feature/MM-02-design-system` @ `ed7bab4`; live emulator verification strictly on `emulator-5554` API `37`, `1080x2400`)

---

## 1. 4-Level Validation Matrix

| Validation Level | Status (`PASS` / `FAIL` / `SKIPPED`) | Summary & Evidence |
| :--- | :---: | :--- |
| **1. Spec Contract & Acceptance Scenarios** | `PASS` | 100% of PR #17 Review Round #2 Finding 1 (`pr-review.md` §PR Review Round #2, Option 1) verified on commit `1f6df65` with zero regression against Round #1 or `spec.md` §2 Acceptance Scenarios: (1) `app/src/main/res/values/colors.xml` adds `<color name="splash_background">#F8F9FA</color>` matching `FndColorPrimitives.DayBaselineBackground` (`Color(0xFFF8F9FA)`) while preserving all existing colors; (2) `app/src/main/res/values/themes.xml` sets `<item name="android:windowBackground">@color/splash_background</item>` inside `Theme.MeteoMartoCompose`; (3) `app/src/main/res/values-v31/themes.xml` defines `Theme.MeteoMartoCompose` (`parent="android:Theme.Material.Light.NoActionBar"`) with `android:windowBackground=@color/splash_background`, `android:windowSplashScreenBackground=@color/splash_background`, `android:windowSplashScreenAnimatedIcon=@android:color/transparent`, and `android:windowLightStatusBar=true`. Confirmed zero conflicting `values-night/themes.xml`, `values-v31-night/themes.xml`, or flavor-specific theme overrides across `app/src/**`. |
| **2. Security & Scope Discipline** | `PASS` | `git diff --name-status 67ac1a4..1f6df65` touches strictly `app/src/main/res/values/colors.xml`, `app/src/main/res/values/themes.xml`, `app/src/main/res/values-v31/themes.xml` (added), `feature_list.json`, and `PROGRESS.md` (`0` `.kt` changes, `0` new `@Test` methods, `0` edits to `spec.md`, `AndroidManifest.xml`, `strings.xml`, `ui/designsystem/**`, `app/build.gradle.kts`, `gradle/libs.versions.toml`, `:domain`, `:data`, `:usecases`, or `app/src/test/snapshots/**` — `60/60` tracked PNGs intact). Cumulative diff (`ed7bab4..1f6df65`) preserves `android:windowSoftInputMode="adjustResize"`, deep-link scheme validation in `MainActivity.kt`, `android:exported="false"` on `InitializationProvider`, primitive-only `SavedStateHandle` keys, and zero hardcoded secrets. |
| **3. Compiler Evidence, Lint & Architecture** | `PASS` | Independently verified on JDK `21.0.11` (`C:\Users\JoanGN\.jdks\jbr-21.0.11`): `.\gradlew.bat assemblePreDebug --no-daemon` (`BUILD SUCCESSFUL in 1m 17s`, `48/48` executed, `0` compiler warnings); canonical `.\gradlew.bat testPreDebugUnitTest lintPreDebug --parallel --build-cache --configuration-cache` (`BUILD SUCCESSFUL in 39s`, `54` tasks, configuration cache stored); forced uncached `.\gradlew.bat :app:verifyRoborazziPreDebug :domain:test :usecases:test :data:test --rerun-tasks --no-daemon` (`BUILD SUCCESSFUL in 2m 24s`, `51/51` executed: `:app` `97/97` across `17` classes = `37` pure JVM unit tests incl. `MainViewModelTest` `2/2` + `60/60` Roborazzi previews, `0` failures/errors/skipped; `:domain` `1/1`, `:usecases` `3/3`, `:data` `3/3` -> `44` total pure JVM unit tests, `0` failures/errors/skipped). Inspected raw `app/build/reports/lint-results-preDebug.xml` (`65` total issues): **0** warnings on `splash_background` (`colors.xml:10`), `values/themes.xml`, `values-v31/themes.xml`, or any modified/new line in the cumulative diff. All **18 Mandatory REVISE Triggers** pass (`0` `.kt` delta in Round #2; `2/2` `MainViewModelTest` methods remain `KEEP`). |
| **4. Runtime, Activity Recreation & Process Death (`@android-cli` / `adb`)** | `PASS` | Independently verified pre-installed Round #2 `app-pre-debug.apk` strictly on `emulator-5554` (API `37`, `1080x2400`, `com.martorell.albert.meteomartocompose`; physical Pixel 7a untouched): captured and visually inspected + mathematically pixel-sampled (`4,400` interior grid points) Android 12+ starting-window frames in **both** OS Light Mode (`r2_start_early1.png` at `+279ms..+2089ms`, strictly prior to `Displayed +4s636ms`) and OS Dark Mode (`r2_dark_win1.png` at `+1224ms..+4451ms` & `r2_dark_win2.png`) — both measured exact `center=#F8F9FA`, `top=#F8F9FA`, `bot=#F8F9FA`, `non_F8F9FA_samples=0` with crisp dark status-bar icons (`windowLightStatusBar=true`) and **ZERO** `@mipmap/meteo_marto` icon flash or dark flash. Confirmed seamless transition into Compose `SplashScreen` (`r2_start_settled.png`, `r2_dark_splash.png`: `ic_logo` + `"Welcome to Meteo Marto"` + warm glow + dark pill bar) -> `AuthScreens.Login` (`r2_light_login.png`, `r2_dark_login.png`) with `0` app/runtime errors in `logcat`. Cleanup verified: `always_finish_activities = 0`, `Night mode: no`. |

---

## 2. Findings

### 2.1 Blocking Findings (Critical / High / Medium)
No blocking findings identified.

### 2.2 Non-Blocking Code Review Observations (Low / Spec-Smells / Cross-OS Risks)

* **Observation 1 (`app/src/main/res/values-v31/themes.xml#L7` vs `MainActivity.kt#L21`) — Status-Bar Icon Polarity Handoff Under OS Dark Mode**: Verified live on `emulator-5554`: during the Android 12+ OS starting window under `cmd uimode night yes`, `r2_dark_win1.png` renders high-contrast **dark** status-bar icons (`android:windowLightStatusBar=true`), and once `MainActivity.onCreate()` invokes default `enableEdgeToEdge()` (`SystemBarStyle.auto`), status-bar icons switch to light on `r2_dark_splash.png` / `r2_dark_login.png`. Explicitly deferred to downstream dynamic weather screens (`city-forecast-screen-and-error-ui`) per `spec.md` §2 Non-Goals.
* **Observation 2 (`app/src/main/res/values/themes.xml#L3-L5`) — API 30 (`minSdk = 30`) `windowLightStatusBar` Omission**: `values/themes.xml` inherits `android:Theme.Material.Light.NoActionBar` and sets `android:windowBackground=@color/splash_background`; zero impact on Android 12+ (`API >= 31`).
* **Observation 3 (`app/src/main/res/values/colors.xml#L3-L9`, `dimens.xml#L3-L5`, `AppConstants.kt#L36`) — Pre-Existing Lint Warnings**: `lint-results-preDebug.xml` reports pre-existing `UnusedResources` warnings on untouched legacy template colors (`purple_200`..`white`), `dimens.xml:3-5`, and `InlinedApi` on `AppConstants.kt:36` (`0` warnings on `splash_background`, `values/themes.xml`, or `values-v31/themes.xml`).
* **Observation 4 (Carried Forward from Iteration 3)**: `SplashScreen.kt#L273-L281` uncached halo radial brush (negligible — `graphicsLayer` avoids frame recomposition) and `SplashScreen.kt#L157-L158` direct `SunnyFndColors` reference (safely pinned to static `DayBaselinePalette` per Round #1 Finding 2).

---

## 3. Security Assessment Summary
* **Status**: `No issues found`
* **Details**: Round #2 introduces strictly static XML color/theme declarations (`colors.xml`, `themes.xml`, `values-v31/themes.xml`) with zero Manifest, Intent, permission, or Kotlin code changes. Cumulative diff (`ed7bab4..1f6df65`) maintains full `android-intent-security` compliance (`adjustResize`, validated `AppConstants.DEEP_LINK_SCHEME` deep-link check, `android:exported="false"` on `InitializationProvider`, primitive-only `SavedStateHandle` keys, zero hardcoded secrets).

---

## 3.1 Per-Test Value & Falsifiability Audit

Round #2 made `0` `.kt` or test changes (`0` new `@Test` methods). Cumulative feature test suite (`MainViewModelTest.kt`) re-executed uncached (`--rerun-tasks`) and verified passing:

| `@Test` | Subject & Real Complexity | Production Line That Breaks If Inverted | Verdict (`KEEP` / `CONSOLIDATE` / `DELETE`) |
| :--- | :--- | :--- | :---: |
| `MainViewModelTest.passive startup resolves authenticated and unauthenticated states after splash display duration` | Passive `SharingStarted.Lazily` deferral, exact `kotlin.time.Duration` boundary gating (`SPLASH_DISPLAY_DURATION - 1.milliseconds` -> `+ 1.milliseconds`), both `Authenticated` & `Unauthenticated` branches, and `SavedStateHandle[KEY_STARTUP_RESOLVED] = true` write. | `MainViewModel.kt#L54`, `#L42`, `#L44`, `#L46-L50`; `AppConstants.kt#L44`. | `KEEP` |
| `MainViewModelTest.deep link skip and process death SavedStateHandle restoration resolve session without splash delay` | Cold deep-link delay bypass (`skipSplashDelay()`) and Trigger #18 OS LMK process-death cold restoration (`SavedStateHandle(mapOf(KEY_STARTUP_RESOLVED to true))`) resolving at virtual time `0ms` while remaining passive pre-collection. | `MainViewModel.kt#L36-L37`, `#L41`, `#L60`. | `KEEP` |

*Test Budget Check*: `2` pure JVM `@Test` methods in `1` test class (`<= 3`/class, `<= 6`/feature; `0` MockK, `0` Robolectric in unit tests; total pure JVM unit tests = `44` across `:app` `37`, `:domain` `1`, `:usecases` `3`, `:data` `3`, plus `60/60` Roborazzi previews).

---

## 3.2 Adversarial Attempts Log (Iteration 4 — PR #17 Review Round #2)

1. **Attempt — Audit Round #2 delta (`67ac1a4..1f6df65`) and cumulative diff (`ed7bab4..1f6df65`) for scope creep, `.kt` drift, or snapshot mutations**: Inspected `git diff --name-status`, full XML patch, and `git ls-files app/src/test/snapshots/` -> **Result**: `PASS` (only `colors.xml`, `themes.xml`, `values-v31/themes.xml`, `feature_list.json`, `PROGRESS.md` changed in Round #2; `0` `.kt` changes; `60/60` tracked snapshot PNGs untouched).
2. **Attempt — Hunt for conflicting night/flavor theme overrides and verify `#F8F9FA` token parity**: Enumerated all `*theme*`, `*style*`, `*color*`, `*Manifest*` files under `app/src/` and cross-checked `values/colors.xml` against `FndColorPrimitives.DayBaselineBackground` -> **Result**: `PASS` (no `values-night/themes.xml` or flavor overrides exist; `#F8F9FA` matches `Color(0xFFF8F9FA)` identically).
3. **Attempt — Independent full build, canonical gate, raw Lint XML inspection, and forced uncached (`--rerun-tasks`) test/Roborazzi verification on JDK `21.0.11`**: Executed `assemblePreDebug --no-daemon` (`1m 17s`, `48/48` executed), `testPreDebugUnitTest lintPreDebug --parallel --build-cache --configuration-cache` (`39s`, config cache stored), parsed all `65` issues in `app/build/reports/lint-results-preDebug.xml`, and executed uncached `:app:verifyRoborazziPreDebug :domain:test :usecases:test :data:test --rerun-tasks --no-daemon` (`2m 24s`, `51/51` executed) -> **Result**: `PASS` (`:app` `97/97`, `:domain` `1/1`, `:usecases` `3/3`, `:data` `3/3`, `0` failures/errors/skipped; `0` Lint warnings on `splash_background`, `values/themes.xml`, `values-v31/themes.xml`).
4. **Attempt — Race the Android 12+ cold-start OS starting window on `emulator-5554` (API 37) in OS Light Mode (`cmd uimode night no`) to catch any `@mipmap/meteo_marto` icon flash**: Force-stopped app, cleared logcat, launched `am start -n .../.MainActivity`, captured `r2_start_early1.png` (`+279ms..+2089ms`, strictly prior to `Displayed +4s636ms`) followed by `r2_start_settled.png` and `r2_light_login.png`; visually inspected and sampled `4,400` interior pixels -> **Result**: `PASS` (`center=#F8F9FA`, `top=#F8F9FA`, `bot=#F8F9FA`, `non_F8F9FA_samples=0`; zero `@mipmap/meteo_marto` flash; smooth `#F8F9FA` -> Compose `SplashScreen` -> `AuthScreens.Login`; `0` errors in `logcat`).
5. **Attempt — Force OS Dark Mode (`cmd uimode night yes`) cold-start on `emulator-5554` to provoke either a dark background flash or a fallback launcher-icon flash on API 37**: Captured starting-window frames `r2_dark_win1.png` (`+1224ms..+4451ms`) and `r2_dark_win2.png` plus `r2_dark_splash.png` and `r2_dark_login.png`; visually inspected and sampled `4,400` interior pixels -> **Result**: `PASS` (`center=#F8F9FA`, `top=#F8F9FA`, `bot=#F8F9FA`, `non_F8F9FA_samples=0`; dark status-bar icons via `windowLightStatusBar=true`; zero dark flash, zero `@mipmap/meteo_marto` icon flash; smooth transition to Compose `SplashScreen` -> `AuthScreens.Login`; `0` errors in `logcat`).
6. **Attempt — Verify emulator cleanup and device isolation**: Confirmed `adb devices -l` targeted exclusively `emulator-5554` (physical Pixel 7a untouched) and restored `always_finish_activities = 0` & `cmd uimode night no` (`Night mode: no`) -> **Result**: `PASS`.

---

## 3.3 Level 4 Process Death & Recreation Matrix

Target device: `emulator-5554` (`sdk_gphone64_x86_64`, API `37`, `1080x2400`, package `com.martorell.albert.meteomartocompose`; physical Pixel 7a untouched). Cleanup verified: `always_finish_activities = 0`, `Night mode: no`.

| Screen / Destination & Active State | Probe 4A (Activity Recreation) | Probe 4B (LMK `am kill` + Recents) | Logcat & Restored UI Evidence |
| :--- | :---: | :---: | :--- |
| **Android 12+ OS Starting Window** -> `SplashScreen` -> `AuthScreens.Login` (**OS Light Mode — Iteration 4 Round #2 live**) | `N/A` *(transient startup)* | `N/A` *(cold launch)* | `Displayed +4s636ms`. Pre-`Displayed` starting-window capture `r2_start_early1.png` (`+279ms..+2089ms`) visually verified & pixel-sampled (`center=#F8F9FA`, `non_F8F9FA_samples=0` across `4,400` grid points, dark status-bar icons, **zero `@mipmap/meteo_marto` icon flash**) -> Compose `SplashScreen` (`r2_start_settled.png`: `ic_logo` + `"Welcome to Meteo Marto"` + warm glow + dark pill bar) -> `AuthScreens.Login` (`r2_light_login.png`); `0` errors in `logcat`. |
| **Android 12+ OS Starting Window** -> `SplashScreen` -> `AuthScreens.Login` (**OS Dark Mode — Iteration 4 Round #2 live**) | `N/A` *(transient startup)* | `N/A` *(cold launch)* | `cmd uimode night yes`; starting-window captures `r2_dark_win1.png` (`+1224ms..+4451ms`) & `r2_dark_win2.png` visually verified & pixel-sampled (`center=#F8F9FA`, `non_F8F9FA_samples=0` across `4,400` grid points, dark status-bar icons via `windowLightStatusBar=true`, **zero dark flash and zero `@mipmap/meteo_marto` icon flash**) -> Compose `SplashScreen` (`r2_dark_splash.png`: pinned `DayBaselinePalette` + warm glow) -> `AuthScreens.Login` (`r2_dark_login.png`); `0` errors in `logcat`. |
| `DashboardScreens.HighTemperatureAlert(38.5)` (Cold Deep Link — carried forward from Iter 3/2; `0` `.kt`/Manifest delta in Round #2) | `N/A` | `PASS` *(Iter 2: `8233 -> 8358`)* | Iter 3 live verified cold deep-link bypass (`+400ms` `"High Temperature Alert!"` / `"38.5°C"` / `"Understood"`, `0` logcat errors). |
| `AuthScreens.Terms` (non-root — carried forward from Iter 3/2; `0` `.kt`/Navigation delta in Round #2) | `PASS` *(Iter 2: `always_finish_activities=1`, `+350ms`)* | `PASS` *(Iter 3: `PID 10500 -> "" -> 10642`)* | Restored `"Terms and conditions"` directly without splash replay (`0` logcat errors; `> 5s` background return also verified in Iter 2). |
| `AuthScreens.Login` (root — carried forward from Iter 2; `0` `.kt`/Navigation delta in Round #2) | `PASS` *(Iter 2: `+350ms`, zero splash flash)* | `PASS` *(Iter 2: `PID 7687 -> 8008`)* | Restored directly onto `AuthScreens.Login` (`0` logcat errors). |
| `AuthScreens.SignUp` (non-root — carried forward from Iter 2; `0` `.kt`/Navigation delta in Round #2) | `PASS` *(Iter 2: `+350ms`, zero splash flash)* | `PASS` *(Iter 2: `PID 6365 -> 6965`)* | Restored directly onto `AuthScreens.SignUp` (`0` logcat errors). |

---

## 4. Implementation Repair Brief

N/A — PR #17 Review Round #2 accepted (`accept`) across all 4 validation levels (`0` `.kt` changes, so Stage 4 `workflow-documenter` is N/A for Round #2).
