# Validation Report: auth-splash-overhaul

> 🟢 **Validator**: `[VALIDATOR · workflow-validator]`
> **Verdict**: `accept`
> **Spec Contract**: `docs/features/auth-splash-overhaul/spec.md` + `docs/features/auth-splash-overhaul/validator/pr-review.md` (`## PR Review Round #3 — Option 2: Android 12+ core-splashscreen:1.2.0`)
> **Iteration**: `5 — PR #17 Review Round #3 (Explicit Option 2: Android 12+ core-splashscreen:1.2.0)`
> **Validated Commits**: Round #3 Delta `d10034a..1e07120` | Cumulative `ed7bab4..1e07120` (live emulator verification strictly on `emulator-5554` API `37`, `1080x2400`)

---

## 1. 4-Level Validation Matrix

| Validation Level | Status (`PASS` / `FAIL` / `SKIPPED`) | Summary & Evidence |
| :--- | :---: | :--- |
| **1. Spec Contract & Acceptance Scenarios** | `PASS` | 100% of PR #17 Review Round #3 (Option 2) requirements satisfied without regressions against cumulative `auth-splash-overhaul` goals: `androidx-core-splashscreen = "1.2.0"` added in `gradle/libs.versions.toml` & `app/build.gradle.kts`; `drawable/ic_logo_splash.xml` (`17%` `<inset>` around `@drawable/ic_logo`) created; `values/themes.xml` defines `Theme.MeteoMartoCompose` (`android:windowBackground=@color/splash_background`, `android:windowLightStatusBar=true`) and `Theme.MeteoMartoCompose.Starting` (`parent="Theme.SplashScreen"`, `postSplashScreenTheme`); `values-v31/themes.xml` & `ui/screens/splash/SplashScreen.kt` (and their empty parent dirs) deleted; `AndroidManifest.xml` uses `Theme.MeteoMartoCompose.Starting` + `adjustResize`; `AppConstants.kt` removes `SPLASH_DISPLAY_DURATION` & `Duration` imports; `MainViewModel.kt` simplified to passive `SharingStarted.Lazily` without `SavedStateHandle`/delay/dead code; `MainActivity.kt` calls `installSplashScreen()` before `super.onCreate`, `enableEdgeToEdge()`, `window.isNavigationBarContrastEnforced = false`, and `setKeepOnScreenCondition { viewModel.state.value is MainUiState.Loading }`; `Navigation.kt` keeps single root `MeteoMartoComposeLayout(fontScale)` + hoisted `appState = rememberAppState()` and clean `MeteoMartoTheme.colors.background` `Box` while `startDestination == null`. |
| **2. Security & Scope Discipline** | `PASS` | `AndroidManifest.xml` preserves explicit `android:exported="true"` solely for `MainActivity` (`MAIN/LAUNCHER` + `meteomarto://alert` `VIEW` deep link) and `android:exported="false"` on `androidx.startup.InitializationProvider`; zero Intent redirection, zero hardcoded secrets, trusted `androidx.core:core-splashscreen:1.2.0` from Google Maven. Scope strictly `WIP=1` (`14` files in Round #3 delta; `0` edits to `strings.xml`, `ui/designsystem/**`, `:domain`, `:data`, `:usecases`, or `app/src/test/snapshots/**` — exact `60/60` PNGs untouched). |
| **3. Compiler Evidence, Lint & Architecture** | `PASS` | Independently verified on JDK `21.0.11` (`C:\Users\JoanGN\.jdks\jbr-21.0.11`): (1) `.\gradlew.bat assemblePreDebug --no-daemon` -> `BUILD SUCCESSFUL in 1m 32s` (`48/48` executed, `0` compiler warnings on modified/new files); (2) `.\gradlew.bat testPreDebugUnitTest lintPreDebug --parallel --build-cache --configuration-cache` -> `BUILD SUCCESSFUL in 48s` (config cache stored); `lint-results-preDebug.xml` inspected -> `0` warnings on all modified/new lines; (3) uncached `.\gradlew.bat :app:verifyRoborazziPreDebug :domain:test :usecases:test :data:test --rerun-tasks --no-daemon` -> `BUILD SUCCESSFUL in 2m 6s` (`51/51` executed; `:app` `97/97` across `17` classes = `37` pure JVM + `60` Roborazzi `unchanged`, `:domain` `1/1`, `:usecases` `3/3`, `:data` `3/3`, `0` failed/skipped). All 18 Architecture/SOLID Triggers pass; `MainViewModelTest.kt` `2/2` `@Test` audited `KEEP` (`0` MockK, `0` Robolectric). Post-KDoc (`8b125d9`) verified via `compilePreDebugKotlin prepareKotlinBuildScriptModel`. |
| **4. Runtime, Activity Recreation & Process Death (`@android-cli`)** | `PASS` | Executed exclusively on `emulator-5554` (API `37`, pre-installed Option 2 `app-pre-debug.apk`; physical `Pixel_7a` untouched). Visual screenshots (`r3_splash_light.png`, `r3_splash_dark.png`, `r3_login_light.png`, `r3_login_dark.png`, `r3_deeplink.png`, `r3_p4a_login.png`, `r3_p4a_terms.png`, `r3_p4b_terms.png`, `r3_p4b_login.png`) confirm: (a) **ZERO deadlock/hang** with `setKeepOnScreenCondition` + `SharingStarted.Lazily`; (b) crisp centered `ic_logo` (`17%` inset) on `#F8F9FA` in both OS Light & OS Dark Modes (`101,798 B` byte-identical splash frame, zero clipping, zero square-corner artifacts, zero legacy `@mipmap/meteo_marto` icon, zero second Compose splash); (c) smooth transition straight to `AuthScreens.Login`; (d) Cold Deep Link `meteomarto://alert/high-temperature/38.5` opens `HighTemperatureAlert(38.5)` with `0` crashes; (e) Probe 4A (`always_finish_activities = 1 -> 0`) and Probe 4B (`KEYCODE_HOME` -> `am kill` -> Recents restore with `PID_AFTER != PID_BEFORE`: `17116 -> 17390` on `Terms`, `17390 -> 17522` on `Login`) both `PASS` with `0` app crashes. Cleanup verified (`always_finish_activities = 0`, `Night mode: no`). |

---

## 2. Findings

### 2.1 Blocking Findings (Critical / High / Medium)
No blocking findings identified.

### 2.2 Non-Blocking Code Review Observations (Low / Spec-Smells / Cross-OS Risks)

* **Observation 1 (`app/src/main/java/com/martorell/albert/meteomartocompose/ui/MainViewModel.kt#L24`) — Stage 4 KDoc Sync Resolved**: Pre-existing stale `[SavedStateHandle]` mention in `MainViewModel` KDoc was updated by `workflow-documenter` (`8b125d9`) to accurately describe `installSplashScreen().setKeepOnScreenCondition` + passive `SharingStarted.Lazily`.
* **Observation 2 (`app/src/main/java/com/martorell/albert/meteomartocompose/MainActivity.kt#L23-L24`, live visual evidence `r3_login_dark.png` vs `r3_splash_dark.png`)**: During the native Android 12+ SplashScreen in OS Dark Mode (`cmd uimode night yes`), status-bar icons are dark and crisp (`android:windowLightStatusBar = true`). Once `MainActivity.onCreate()` executes `enableEdgeToEdge()` with default `SystemBarStyle.auto`, status-bar icons switch to light against pinned `#F8F9FA` on `AuthScreens.Login`. Explicitly deferred to downstream dynamic weather screens (`city-forecast-screen-and-error-ui`).
* **Observation 3 (`app/src/main/java/com/martorell/albert/meteomartocompose/MainActivity.kt#L26-L28`)**: `splashScreen.setKeepOnScreenCondition { viewModel.state.value is MainUiState.Loading }` coupled with `SharingStarted.Lazily` relies on `Navigation()` running `collectAsStateWithLifecycle()` before `OnPreDraw` releases the splash. Empirically verified non-deadlocking on `emulator-5554` API `37` across Light/Dark Mode, Deep Link, and Probes 4A/4B.

---

## 3. Security Assessment Summary
* **Status**: `No issues found`
* **Details**:
  * **Android Component & Intent Security**: `AndroidManifest.xml` exports only `MainActivity` (`android:exported="true"`, `singleTop`, `adjustResize`, `Theme.MeteoMartoCompose.Starting`) for `MAIN/LAUNCHER` and `meteomarto://alert` `VIEW` deep links; `androidx.startup.InitializationProvider` remains explicitly `android:exported="false"`. Zero Intent redirection or hardcoded secrets.
  * **Dependencies**: `androidx.core:core-splashscreen:1.2.0` declared via version catalog (`gradle/libs.versions.toml`) from Google Maven (`google()`).

---

## 3.1 Per-Test Value & Falsifiability Audit

| `@Test` | Subject & Real Complexity | Production Line That Breaks If Inverted | Verdict (`KEEP` / `CONSOLIDATE` / `DELETE`) |
| :--- | :--- | :--- | :---: |
| `MainViewModelTest.passive startup stays Loading with zero repository calls until subscribed` | Passive ViewModel initialization (Trigger #6) + `StateFlow` `Loading -> Authenticated` transition (`userLoggedCallCount == 0` pre-subscription, then `Loading` -> `Authenticated` with `1` call) | `MainViewModel.kt#L31-L44` (replacing `SharingStarted.Lazily` with `Eagerly`, moving check into `init {}`, or inverting `if (isLoggedIn)`) | `KEEP` |
| `MainViewModelTest.passive startup resolves Unauthenticated once without re-running on resubscription` | `Loading -> Unauthenticated` branch + `SharingStarted.Lazily` one-shot idempotency across collector disconnect/reconnect (`expectNoEvents()`, `userLoggedCallCount == 1`) | `MainViewModel.kt#L34-L42` (changing `SharingStarted.Lazily` to `WhileSubscribed(0)` re-triggers `userLoggedUseCase()` -> `userLoggedCallCount == 2`, or inverting `Unauthenticated` branch) | `KEEP` |

*(Strict Test Budget: `2` `@Test` methods in `1` class `<= 3`/class, `0` MockK, `0` Robolectric; `44` total pure JVM unit tests across all modules + `60/60` Roborazzi previews.)*

---

## 3.2 Adversarial Attempts Log (Iteration 5 — PR #17 Review Round #3 Option 2)

1. **Attempt — Deadlock / Infinite Splash Hang Probe (`setKeepOnScreenCondition` + `SharingStarted.Lazily`)**: Force-stopped app on `emulator-5554` (API `37`), launched cold in OS Light & OS Dark Mode, waited 6s, inspected `dumpsys window windows` + `uiautomator dump`. -> **Result**: `PASS` (`TotalTime: 3417–4723ms`, native splash dismissed cleanly into `AuthScreens.Login`, `0` hangs, `0` logcat errors).
2. **Attempt — Visual Audit of `ic_logo_splash.xml` (`17%` inset) for Clipping, Square Corner Artifacts, Legacy Icon Flash & Double Splash**: Captured cold-launch splash frames in OS Light (`r3_splash_light.png`, `101,798 B`) and OS Dark (`r3_splash_dark.png`, `101,798 B`) plus settled `Login` frames. -> **Result**: `PASS` (byte-identical `#F8F9FA` splash with crisp centered circular `ic_logo`, zero clipping, zero corners, dark status bar, zero legacy `@mipmap/meteo_marto` flash, zero blank screen, zero second Compose splash).
3. **Attempt — Cold Deep Link Routing Without `skipSplashDelay()`**: Force-stopped app and launched `meteomarto://alert/high-temperature/38.5`. -> **Result**: `PASS` (`TotalTime: 3882ms`, `r3_deeplink.png` renders `"High Temperature Alert! / Current temperature is 38.5°C, exceeding the threshold."`, `0` logcat errors).
4. **Attempt — Activity Destruction (`Probe 4A`: `always_finish_activities = 1 -> 0`) on Root & Non-Root Routes**: Tested `AuthScreens.Login` and `AuthScreens.Terms` -> **Result**: `PASS` (both restored intact with `0` crashes and `0` splash hangs).
5. **Attempt — True OS LMK Process Death (`Probe 4B`: `KEYCODE_HOME` -> `am kill` -> Recents Restore)**: Verified `PID_AFTER != PID_BEFORE` (`Terms`: `17116 -> 17390`; `Login`: `17390 -> 17522`) -> **Result**: `PASS` (`0` app crashes; exact destination restored directly).
6. **Attempt — Lint XML Deep Inspection & Uncached Test Execution**: Filtered `lint-results-preDebug.xml` across all touched files/lines and ran uncached `:app:verifyRoborazziPreDebug :domain:test :usecases:test :data:test --rerun-tasks --no-daemon` -> **Result**: `PASS` (`0` lint warnings on modified/new lines; `:app` `97/97` = `37` pure JVM + `60/60` Roborazzi `unchanged`, `:domain` `1/1`, `:usecases` `3/3`, `:data` `3/3`).
7. **Attempt — Static SOLID, Orphaned-Resource & Scope Hygiene Sweep**: Verified deletion of `values-v31/`, `ui/screens/splash/`, `SPLASH_DISPLAY_DURATION`, `skipSplashDelay`, `KEY_STARTUP_RESOLVED`, untouched `strings.xml`/`ui/designsystem/**`/`60/60` snapshots -> **Result**: `PASS`.

---

## 3.3 Level 4 Process Death & Recreation Matrix

*(Executed exclusively on `emulator-5554` API `37`, `1080x2400`, pre-installed Option 2 `app-pre-debug.apk`; physical `Pixel_7a` untouched. Cleanup verified: `always_finish_activities = 0`, `Night mode: no`.)*

| Screen / Destination & Active State | Probe 4A (Activity Recreation) | Probe 4B (LMK `am kill` + Recents) | Logcat & Restored UI Evidence |
| :--- | :---: | :---: | :--- |
| **Cold Launch (OS Light Mode)** — Native Android 12+ Splash -> `AuthScreens.Login` | `N/A (cold launch)` | `N/A (cold launch)` | `PASS` — `r3_splash_light.png` (`101,798 B`: `#F8F9FA`, crisp centered `ic_logo`, `0` clipping/corners, dark status bar) -> `r3_login_light.png` (`TotalTime: 3937ms`), `0` deadlock, `0` logcat errors. |
| **Cold Launch (OS Dark Mode `night yes`)** — Native Android 12+ Splash -> `AuthScreens.Login` | `N/A (cold launch)` | `N/A (cold launch)` | `PASS` — `r3_splash_dark.png` (`101,798 B` byte-identical to Light Mode, `#F8F9FA`, crisp centered `ic_logo`, dark status bar) -> `r3_login_dark.png` (`TotalTime: 3417ms`, `DayBaselinePalette` pinned), `0` deadlock, `0` logcat errors. |
| **Cold Deep Link** — `meteomarto://alert/high-temperature/38.5` -> `DashboardScreens.HighTemperatureAlert(38.5)` | `N/A (cold deep link)` | `N/A (cold deep link)` | `PASS` — `r3_deeplink.png` (`TotalTime: 3882ms`) renders `"High Temperature Alert! / Current temperature is 38.5°C, exceeding the threshold."`, `0` logcat errors. |
| **`AuthScreens.Login`** (root destination) | `PASS` (`always_finish_activities = 1 -> 0`, PID `17116`) | `PASS` (`PID 17390 -> empty -> 17522`) | `0` app crashes; `Login` restored intact. |
| **`AuthScreens.Terms`** (non-root destination) | `PASS` (`always_finish_activities = 1 -> 0`, PID `17116`) | `PASS` (`PID 17116 -> empty -> 17390`) | `0` app crashes; `Terms and conditions` restored directly without resetting to `Login`. |

---

## 4. Implementation Repair Brief

N/A — PR #17 Review Round #3 (Option 2: `androidx.core:core-splashscreen:1.2.0`) accepted (`accept`) across all 4 validation levels, with KDoc synchronized by `workflow-documenter` (`8b125d9`).
