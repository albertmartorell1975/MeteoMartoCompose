# Validation Report: auth-splash-overhaul

> 🟢 **Validator**: `[VALIDATOR · workflow-validator]`
> **Verdict**: `accept`
> **Spec Contract**: `docs/features/auth-splash-overhaul/spec.md`
> **Iteration**: `1` (Initial Implementation — Commit `121201f` over Spec Base `5c251e8`)

---

## 1. 4-Level Validation Matrix

| Validation Level | Status (`PASS` / `FAIL` / `SKIPPED`) | Summary & Evidence |
| :--- | :--- | :--- |
| **1. Spec Contract & Acceptance Scenarios** | `PASS` | All 4 `Given/When/Then` Acceptance Scenarios (`spec.md` §2) and every item in §6 verified against commit `121201f`. `SplashScreen`/`SplashContent` matches Stitch `docs/ui/screens/meteomarto_splash_welcome/{screen.png,code.html}` layout hierarchy under pinned `DayBaselinePalette` using text-free `R.drawable.ic_logo`, localized `R.string.login_title`, and pill `LinearProgressIndicator` (`R.string.loading_content_description`). Stitch's fabricated `"DYNAMIC FORECASTS & RADAR"` subtitle is omitted and `app/src/main/res/values/strings.xml` is completely untouched. KDoc authoring strictly deferred (`0` KDoc on `MainViewModel.kt`, `SplashScreen.kt`, and `SPLASH_DISPLAY_DURATION_MS`). |
| **2. Security & Scope Discipline** | `PASS` | `git diff --name-status 5c251e8..HEAD` touches strictly the 11 planned code/resource/test files + `PROGRESS.md` + `feature_list.json` (`0` edits to `ui/designsystem/**`, `MeteoMartoComposeLayout.kt`, `ui/screens/{auth,city,favorites}/**`, `strings.xml`, `di/**`, `:domain`, `:data`, `:usecases`, or `app/src/test/snapshots/**`). `MainActivity` validates `intent?.data?.scheme == AppConstants.DEEP_LINK_SCHEME` before invoking synchronous `viewModel.skipSplashDelay()`, introduces zero Intent Redirection risks, keeps `android:exported="true"` strictly on launcher/deep-link `MainActivity` with `adjustResize`, and exposes zero hardcoded secrets. |
| **3. Compiler Evidence, Lint & Architecture** | `PASS` | Independently verified on JDK `21.0.11` (`C:\Users\JoanGN\.jdks\jbr-21.0.11`): `assemblePreDebug --no-daemon` (`BUILD SUCCESSFUL in 2m 5s`, `0` compiler warnings), canonical `testPreDebugUnitTest lintPreDebug --parallel --build-cache --configuration-cache` (`BUILD SUCCESSFUL in 1m 19s`, config cache stored), uncached `:app:verifyRoborazziPreDebug :domain:test :usecases:test :data:test --rerun-tasks --no-daemon` (`BUILD SUCCESSFUL in 2m 14s`, `51/51` executed: `:app` `97/97` = `37` pure JVM unit tests incl. `MainViewModelTest` `2/2` + `60/60` Roborazzi previews `unchanged`; `:domain` `1/1`, `:usecases` `3/3`, `:data` `3/3` -> `44` total pure JVM unit tests). `lint-results-preDebug.xml` inspected: `0` warnings on all modified/new code (`MainActivity.kt`, `MainViewModel.kt`, `Navigation.kt`, `SplashScreen.kt`, `AndroidManifest.xml`, `FakeAuthSources.kt`, `MainViewModelTest.kt`, and new `SPLASH_DISPLAY_DURATION_MS`). All **18 Mandatory REVISE Triggers** pass (`2/2` new tests audited as `KEEP`). |
| **4. Runtime, Activity Recreation & Process Death (`@android-cli`)** | `SKIPPED` | `SKIPPED (headless — no active emulator; physical device untouched)`. `adb devices -l` reported only the developer's physical wireless Pixel 7a (`adb-2C241JEHN09429-gECfDm._adb-tls-connect._tcp`) and zero `emulator-*` instances. Per device safety rules, the physical device was left untouched; process-death restoration, passive startup, and deep-link delay bypass were independently verified via Pure JVM `SavedStateHandle(mapOf(...))` tests (`MainViewModelTest` `2/2`), static Trigger #18 audit, and `@MmPreview`/`@MmDevicePreview` declarations. |

---

## 2. Findings

### 2.1 Blocking Findings (Critical / High / Medium)
No blocking findings identified.

### 2.2 Non-Blocking Code Review Observations (Low / Spec-Smells / Cross-OS Risks)

* **Observation 1 (`app/src/main/java/com/martorell/albert/meteomartocompose/MainActivity.kt#L21-L22`) — System-Bar Icon Polarity Under OS Dark Mode**: Default `enableEdgeToEdge()` uses `SystemBarStyle.auto(...)`, which switches status and navigation bar icons to light (white) when the device runs in OS Dark Mode (`UI_MODE_NIGHT_YES`), even though `MeteoMartoComposeLayout` pins light `DayBaselinePalette` (`#F8F9FA`). `spec.md` §2 explicitly defers dynamic system-bar polarity control to downstream dynamic weather screens, so this is non-blocking for `auth-splash-overhaul`; ensure downstream `city-forecast-screen-and-error-ui` (or `MeteoMartoTheme`) synchronizes `WindowInsetsControllerCompat.isAppearanceLightStatusBars` / `isAppearanceLightNavigationBars` with `MeteoMartoTheme.colors.isLight` to prevent light-on-light system bar icons.
* **Observation 2 (`app/src/main/java/com/martorell/albert/meteomartocompose/MainActivity.kt#L24-L26`) — Deep-Link Intent Specificity**: Checking `intent?.data?.scheme == AppConstants.DEEP_LINK_SCHEME` matches `spec.md` §6 verbatim and only toggles the cosmetic 2-second splash wait (never bypassing auth or routing directly). When warm `onNewIntent` deep-link handling is added in `high-temp-alert-screen-overhaul`, consider narrowing the predicate to also require `intent?.action == Intent.ACTION_VIEW && intent?.data?.host == AppConstants.DEEP_LINK_HOST_ALERT` so it mirrors the Manifest `<data>` filter 1:1.
* **Observation 3 (`app/src/main/java/com/martorell/albert/meteomartocompose/ui/MainViewModel.kt#L34-L38`) — `skipSplashDelay()` Timing Semantics**: `skipSplashDelay()` writes `KEY_SKIP_SPLASH_DELAY = true` to `SavedStateHandle`, which `shouldSkipDelay` reads before entering `delay(...)`. This is deterministic for cold launch (`MainActivity.onCreate()` calls it prior to `setContent`), though calling `skipSplashDelay()` *after* collection has already suspended inside `delay(...)` would not cancel the active wait. Harmless today; worth keeping in mind for future callers.
* **Observation 4 (`app/src/main/res/values/dimens.xml#L3-L5`) — Pre-Existing Unused Legacy Dimens**: `lint-results-preDebug.xml` reports 3 pre-existing `UnusedResources` warnings (`padding_small`, `medium_spacer`, `standard_height_button` — confirmed `0` code references via `git grep`). Leaving them untouched respects `WIP=1` scope (this feature cleanly deleted only `standard_height` after retiring `SplashUI.kt`); consider pruning them alongside `weather_icon_size` when legacy `FavoriteItem.kt` is replaced in `favorites-screen-overhaul`.
* **Observation 5 (`app/src/main/java/com/martorell/albert/meteomartocompose/ui/screens/splash/SplashScreen.kt#L145-L201`) — Per-Draw `Brush.radialGradient` Allocation**: `Canvas` allocates 3 radial gradient brushes inside `onDraw`. Because the backdrop `Canvas` is static (halo pulse runs strictly inside a separate `Box`'s `graphicsLayer { ... }`), redraws are minimal; switching to `Modifier.drawWithCache` is a minor optional polish if ever profiled.

---

## 3. Security Assessment Summary
* **Status**: `No issues found`
* **Details**:
  * **Android Component & Intent Security (`android-intent-security`)**: `AndroidManifest.xml` adds only `android:windowSoftInputMode="adjustResize"` on `MainActivity` (already legitimately `android:exported="true"` for `LAUNCHER` + `meteomarto://alert` deep link); `InitializationProvider` remains `android:exported="false"`. `MainActivity.onCreate()` validates `intent?.data?.scheme == AppConstants.DEEP_LINK_SCHEME` before calling `viewModel.skipSplashDelay()`, does not extract/forward nested Intents (zero Intent Redirection surface), and does not alter `NavHost` deep-link URI matching (`DashboardScreens.HighTemperatureAlert`).
  * **Secrets & Logging**: Zero hardcoded secrets, API keys, or sensitive `Log.*` statements introduced; `local.properties` and `app/google-services.json` remain git-ignored (`git status -sb` clean).
  * **Auth & Session Boundaries**: `MainViewModel` delegates live session resolution to `SplashInteractors.userLoggedUseCase()` (`AuthRepository.userLogged()`), storing only primitive boolean flags (`KEY_SKIP_SPLASH_DELAY`, `KEY_STARTUP_RESOLVED`) in `SavedStateHandle` — never tokens, credentials, or user PII.

---

## 3.1 Per-Test Value & Falsifiability Audit

| `@Test` | Subject & Real Complexity | Production Line That Breaks If Inverted | Verdict (`KEEP` / `CONSOLIDATE` / `DELETE`) |
| :--- | :--- | :--- | :--- |
| `MainViewModelTest.passive startup resolves authenticated and unauthenticated states after splash display duration` | Passive `SharingStarted.Lazily` deferral (`userLoggedCallCount == 0` prior to collection), exact `SPLASH_DISPLAY_DURATION_MS` (`2_000L`) boundary gating (`1_999ms` holds `Loading`, `2_000ms` emits), both `Authenticated` & `Unauthenticated` branches, and `SavedStateHandle[KEY_STARTUP_RESOLVED] = true` write. | `MainViewModel.kt#L49` (`Lazily` -> `Eagerly`), `MainViewModel.kt#L37` (removing/shortening `delay`), `MainViewModel.kt#L39` (omitting `KEY_STARTUP_RESOLVED`), `MainViewModel.kt#L41-L45` (inverting `isLoggedIn`). | `KEEP` |
| `MainViewModelTest.deep link skip and process death SavedStateHandle restoration resolve session without splash delay` | Cold deep-link delay bypass (`skipSplashDelay()` -> `KEY_SKIP_SPLASH_DELAY`) and Trigger #18 OS LMK process-death cold restoration (`SavedStateHandle(mapOf(KEY_STARTUP_RESOLVED to true))`) resolving both `Unauthenticated` and `Authenticated` states at virtual time `0ms` while remaining passive pre-collection. | `MainViewModel.kt#L31-L32` (removing either `shouldSkipDelay` condition), `MainViewModel.kt#L36` (inverting `if (!shouldSkipDelay)`), `MainViewModel.kt#L54` (`skipSplashDelay()`). | `KEEP` |

*Test Budget Check*: `2` new pure JVM `@Test` methods in `1` new test class (`<= 3`/class, `<= 6`/feature; `0` MockK, `0` Robolectric in unit tests; total pure JVM unit tests = `44` across `:app` `37`, `:domain` `1`, `:usecases` `3`, `:data` `3`).

---

## 3.2 Adversarial Attempts Log

1. **Attempt — Force uncached full test + Roborazzi execution (`--rerun-tasks`) to refute cached green claims**: Observed `:app:testPreDebugUnitTest FROM-CACHE` during the canonical cached gate, so executed `.\gradlew.bat :app:verifyRoborazziPreDebug :domain:test :usecases:test :data:test --rerun-tasks --no-daemon` on JDK `21.0.11` and parsed all JUnit XML suites + `app/build/test-results/roborazzi/preDebug/results-summary.json` -> **Result**: `PASS` (`51/51` tasks executed fresh; `:app` `97/97` tests across `17` classes with `MainViewModelTest` `2/2`, `:domain` `1/1`, `:usecases` `3/3`, `:data` `3/3`, `0` failures/errors/skipped; Roborazzi `total=60, recorded=0, added=0, changed=0, unchanged=60`).
2. **Attempt — Inspect raw Lint XML (`lint-results-preDebug.xml`) rather than trusting Gradle exit code**: Parsed all `65` issues in `app/build/reports/lint-results-preDebug.xml` filtered against every touched file (`MainActivity.kt`, `MainViewModel.kt`, `Navigation.kt`, `SplashScreen.kt`, `AppConstants.kt`, `AndroidManifest.xml`, `dimens.xml`, `FakeAuthSources.kt`, `MainViewModelTest.kt`) -> **Result**: `PASS` (`0` warnings on all new/modified lines; only pre-existing `InlinedApi` at `AppConstants.kt:33` and 3 pre-existing unused dimens at `dimens.xml:3-5`, logged in §2.2).
3. **Attempt — Probe `MainViewModel` state machine for background-return backstack reset, premature LMK kill, and `SavedStateHandle` bloat**: Traced `SharingStarted.Lazily` (does not restart completed one-shot flow after >5s backgrounding, preventing mid-session login/logout from mutating `NavHost.startDestination`), traced LMK kill during the 2s Splash wait (`KEY_STARTUP_RESOLVED` written only *after* `delay`, so interrupted cold launch safely resumes Splash while deep-link `KEY_SKIP_SPLASH_DELAY` persists), and confirmed only primitive `Boolean` keys are stored in `SavedStateHandle` -> **Result**: `PASS` (zero dead states, zero `TransactionTooLargeException` risk, zero backstack reset regressions).
4. **Attempt — Audit `Navigation.kt` composition slot invariance on Process Death (`Loading -> Resolved`)**: Verified `appState: AppState = rememberAppState()` is hoisted to `Navigation(...)` above the `if (startDestination == null)` branch inside a single `MeteoMartoComposeLayout(fontScale = fontScale)` (no double `FndDensityProvider` scaling), so `rememberNavController()` retains its restored `NavHostController` state across the 1-frame `Loading -> Authenticated/Unauthenticated` transition before `NavHost` attaches -> **Result**: `PASS`.
5. **Attempt — Static grep & scope drift sweep across all 18 REVISE Triggers, Stitch copy hygiene, and KDoc deferral**: Executed `git diff --name-status 5c251e8..HEAD` and `git grep` sweeps for `SplashUI`, `ic_splash`, `standard_height`, `checkAuthStatus`, `init {` in `MainViewModel.kt`, `import.*.R$`, `_state.value =`, inline `Color(0x`, wildcard imports, `@Suppress`, `/**` KDoc in deferred files, `io.mockk`, `RobolectricTestRunner`, `strings.xml` edits, and snapshot PNG count (`60`) -> **Result**: `PASS` (`0` violations; `"DYNAMIC FORECASTS & RADAR"` completely absent; `strings.xml` untouched; worktree `git status -sb` clean).
6. **Attempt — Verify `SplashScreen` / `SplashContent` modifier discipline, 200% font scaling, RTL, and accessibility**: Audited `SplashScreen.kt` line-by-line against `compose-modifier-and-layout-style`, `design-system-governance`, and `edge-to-edge`: `MmScaffold(modifier = modifier)` has zero hardcoded root `.fillMaxSize()`, all 3+-call modifier chains are multiline, `LocalInspectionMode` guards `rememberInfiniteTransition`, `graphicsLayer` isolates halo pulse from composition, `safeDrawingPadding()` protects hero and bottom pill indicator, `verticalScroll(rememberScrollState())` + `widthIn(max = maxContentWidth)` prevents clipping at `fontScale = 2.0f` and tablets, zero `left`/`right` directional APIs, `R.drawable.ic_logo` decorative (`contentDescription = null`), and `LinearProgressIndicator` announces `R.string.loading_content_description` -> **Result**: `PASS`.
7. **Attempt — Check `adb devices -l` for active emulator to execute Level 4 Probes 4A/4B without touching developer hardware**: Ran `adb devices -l` -> **Result**: `SKIPPED (headless)` (only physical wireless Pixel 7a `adb-2C241JEHN09429-gECfDm._adb-tls-connect._tcp` attached; zero `emulator-*` running; physical device untouched).

---

## 3.3 Level 4 Process Death & Recreation Matrix

`SKIPPED (headless — no active emulator; physical device untouched)` — `adb devices -l` reported only the developer's physical Pixel 7a (`adb-2C241JEHN09429-gECfDm._adb-tls-connect._tcp`) with zero running `emulator-*` AVDs. Process-death resilience (`SavedStateHandle[KEY_STARTUP_RESOLVED]` + hoisted `rememberAppState()`), deep-link delay bypass (`skipSplashDelay()`), passive `SharingStarted.Lazily` startup, and `DayBaselinePalette` Splash previews were independently verified via Pure JVM unit tests (`MainViewModelTest` `2/2` uncached), static Trigger #18 audit, and `@MmPreview`/`@MmDevicePreview` inspection.

---

## 4. Implementation Repair Brief

N/A — Feature accepted and ready for `workflow-documenter`.
