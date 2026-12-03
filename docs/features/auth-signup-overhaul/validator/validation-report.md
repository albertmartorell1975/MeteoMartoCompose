# Validation Report: auth-signup-overhaul

> 🟢 **Validator**: `[VALIDATOR · workflow-validator]`
> **Verdict**: `accept`
> **Spec Contract**: `docs/features/auth-signup-overhaul/spec.md`
> **Iteration**: 1

---

## 1. 4-Level Validation Matrix

| Validation Level | Status (`PASS` / `FAIL` / `SKIPPED`) | Summary & Evidence |
| :--- | :--- | :--- |
| **1. Spec Contract & Acceptance Scenarios** | `PASS` | All 5 Acceptance Scenarios (`Given/When/Then`) in `spec.md` §2 and all implementation items in §6 are satisfied with real logic: Stitch `meteomarto_registre_create_user/` layout under static immutable `DayBaselinePalette` (zero floating hamburger artifact, zero Terms link), shared internal `AuthFormSupport.kt` (`AuthAtmosphericBackdrop` + `FocusBlurTracker`) deduplicated with `LoginScreen.kt`, passive `SignUpViewModel` (zero `delay(...)`, zero `@Immutable`, synchronous double-submit guard, single `try/finally` `isLoading` reset, `SavedStateHandle` email-only persistence with `private const val KEY_*`), cleanly hoisted `SignUpScreen`/`SignUpContent` (`collectAsStateWithLifecycle()`, `repeatOnLifecycle(STARTED)`, `rememberUpdatedState`, 4 snackbar dismissal sites, `safeDrawingPadding()` before `verticalScroll`, `FocusRequester` Email -> Password traversal, 3 stateless `@MmPreview`/`@MmDevicePreview` previews wrapped in `MeteoMartoComposeLayout`), and `authSubGraph.kt` caller sizing (`Modifier.fillMaxSize()`). |
| **2. Security & Scope Discipline** | `PASS` | Exact 7 scoped code/test files changed (`AuthFormSupport.kt`, `LoginScreen.kt`, `SignUpViewModel.kt`, `SignUpScreen.kt`, `authSubGraph.kt`, `FakeAuthSources.kt`, `SignUpViewModelTest.kt`) + `PROGRESS.md` and `feature_list.json` (`0` edits to protected harness files, `spec.md`, `ui/designsystem/**`, `strings.xml`, `LoginViewModel*`, `:domain`, `:data`, `:usecases`, `di/**`, `AndroidManifest.xml`, `MainActivity.kt`, or `app/src/test/snapshots/**` with `60/60` PNGs intact). Plaintext `password` and `isPasswordVisible` are never written to `SavedStateHandle` or `rememberSaveable`; `KEY_EMAIL` is cleared on `SignUpSuccess`. Zero hardcoded secrets, zero `AndroidManifest.xml` / Intent regressions. |
| **3. Compiler Evidence, Lint & Architecture** | `PASS` | Independently verified on JDK `21.0.11` in `.worktrees/val-auth-signup-overhaul` (`7bea3a2`): `.\gradlew.bat assemblePreDebug --no-daemon` (`BUILD SUCCESSFUL in 1m 43s`, `0` compiler warnings on touched files), `.\gradlew.bat testPreDebugUnitTest lintPreDebug --parallel --build-cache --configuration-cache` (`BUILD SUCCESSFUL in 1m 11s`, `lint-results-preDebug.xml` inspected: `0` warnings/errors across all 7 touched files out of `62` pre-existing repo issues), and uncached `.\gradlew.bat :app:verifyRoborazziPreDebug :domain:test :usecases:test :data:test --rerun-tasks --no-daemon` (`BUILD SUCCESSFUL in 2m 45s`, `55/55` tasks executed: `:app:testPreDebugUnitTest` `97/97` across `17` classes = `37` pure JVM incl. `SignUpViewModelTest` `3/3` + `60` Roborazzi previews, `:domain:test` `1/1`, `:usecases:test` `3/3`, `:data:test` `3/3`, `0` failed/skipped; `results-summary.json`: `total=60, recorded=0, added=0, changed=0, unchanged=60`). All 18 Mandatory REVISE Triggers pass; `3/3` `@Test` methods audited `KEEP`. Mutation Testing (PITest): `SKIPPED` (`0` production `.kt` changes in pure JVM modules `:domain`, `:usecases`, `:data`). |
| **4. Runtime, Activity Recreation & Process Death (`@android-cli`)** | `SKIPPED (unresponsive emulator package service)` | Bounded probe on `emulator-5554` (API `37`; physical device `adb-2C241JEHN09429` strictly untouched): `adb -s emulator-5554 shell pm path` returned the pre-existing `2026-12-01 19:05:16` APK, and a single bounded `adb -s emulator-5554 install -r` of the freshly built `app-pre-debug.apk` timed out after 45s (`INSTALL_TIMEOUT_45S`), confirming `emulator-5554`'s package manager install service is wedged. Per protocol, Level 4 is recorded honestly as `SKIPPED (unresponsive emulator package service)`; Process Death & state restoration invariants are verified via static Trigger #18 audit, pure JVM `SavedStateHandle` cold-restoration tests (`SignUpViewModelTest` `3/3`), and stateless `@Preview`s. |

---

## 2. Findings

### 2.1 Blocking Findings (Critical / High / Medium)
No blocking findings identified.

### 2.2 Non-Blocking Code Review Observations (Low / Spec-Smells / Cross-OS Risks)

* **Observation 1 (`LoginScreen.kt#L114` vs. `SignUpScreen.kt#L110-L113`)**: `SignUpScreen` proactively calls `snackbarHostState.currentSnackbarData?.dismiss()` inside `onLoginClick` before calling `goToLogin()`, whereas sibling `LoginScreen` passes `onSignUpClick = goToSignUp` directly without dismissing an active login error snackbar when navigating to `SignUpScreen`. Keeping `LoginScreen.kt` untouched here was strictly required by `spec.md` §2 Non-Goals (`WIP=1`), so this is non-blocking; consider aligning `LoginScreen.onSignUpClick` in a future auth polish pass if lingering snackbars across `Login -> SignUp` navigation are undesirable.
* **Observation 2 (`SignUpScreen.kt#L254-L259`)**: Pressing IME `Done` on the Password field invokes `onSignUpClick()` even when `state.canSubmit == false`. This is intentional and required by Acceptance Scenario 2 (submitting invalid credentials via IME `Done` surfaces both inline validation errors without calling `signUpUseCase`), and `SignUpViewModel.onSignUpClick()` guards both `isLoading` and invalid credentials cleanly.
* **Observation 3 (`Level 4 Runtime Coverage`)**: Because `emulator-5554`'s `pm install` service remained unresponsive (`INSTALL_TIMEOUT_45S`), live visual inspection of `SignUpScreen` (OS Light/Dark `DayBaselinePalette` pinning, IME scroll above soft keyboard, and Before/After Probe 4B on `AuthScreens.SignUp`) could not run in this iteration. Once the emulator is cold-booted, a quick manual spot-check on `AuthScreens.SignUp` is recommended during PR review.

---

## 3. Security Assessment Summary
* **Status**: `No issues found`
* **Details**:
  * **Credential Storage (`SavedStateHandle`)**: Audited `SignUpViewModel.kt#L50-L191`. Only non-secret primitives `KEY_EMAIL` (`"sign_up_email"`) and `KEY_SHOW_EMAIL_ERROR` (`"sign_up_show_email_error"`) are persisted in `SavedStateHandle`. `onPasswordChange`, `onPasswordFocus`, `onPasswordBlur`, and `onPasswordVisibilityChange` never touch `savedStateHandle`, preventing plaintext passwords from being marshaled across Binder IPC into `system_server`. On `Result.Success`, both `KEY_EMAIL` (`""`) and `KEY_SHOW_EMAIL_ERROR` (`false`) are immediately cleared.
  * **Android Component, Intent & Secrets Hygiene**: `AndroidManifest.xml`, `MainActivity.kt`, `di/**`, `:domain`, `:data`, and `:usecases` are completely untouched. Zero hardcoded API keys, credentials, or `Log.*` statements introduced in the diff.

---

## 3.1 Per-Test Value & Falsifiability Audit

| `@Test` | Subject & Real Complexity | Production Line That Breaks If Inverted | Verdict (`KEEP` / `CONSOLIDATE` / `DELETE`) |
| :--- | :--- | :--- | :--- |
| `SignUpViewModelTest.passive initialization, local field validation, and SavedStateHandle cold restoration enforce email persistence without storing passwords` | Passive init (`0` repo calls), email/password blur & focus validation branches, invalid submit guard, `SavedStateHandle` password/visibility non-persistence security invariant, and black-box `createViewModel(savedStateHandle)` cold restoration for both invalid and valid drafts | `SignUpViewModel.kt#L69-L82`, `#L126-L136`, `#L171-L181` (and `#L84-L92` if password persisted) | `KEEP` |
| `SignUpViewModelTest.onSignUpClick guards against double submission while loading and emits SignUpSuccess clearing saved draft` | Asynchronous in-flight `CompletableDeferred` state machine (`isLoading == true` & `canSubmit == false` intermediate assertion), synchronous double-submit guard, `try/finally` `isLoading` reset, `SignUpEvent.SignUpSuccess` emission, and post-success `SavedStateHandle` draft clearing | `SignUpViewModel.kt#L122`, `#L154`, `#L159-L161` | `KEEP` |
| `SignUpViewModelTest.onSignUpClick emits SignUpError event and re-enables submission when registration fails` | `Result.Error(DomainError.Auth.EmailAlreadyInUse)` branch, `SignUpEvent.SignUpError` emission, `isLoading == false` & `canSubmit == true` retry readiness, and `SavedStateHandle` email draft preservation across failure | `SignUpViewModel.kt#L154`, `#L164-L166` | `KEEP` |

*(Strict Test Budget: `3` `@Test` methods in `SignUpViewModelTest.kt` `<= 3`/class, `0` net increase over legacy tests, `0` MockK, `0` Robolectric in unit tests, `0` private `KEY_*` coupling.)*

---

## 3.2 Adversarial Attempts Log

1. **Attempt — Scope & Protected-File Integrity Sweep**: Ran `git diff --name-status feature/auth-signup-overhaul..HEAD` and counted `app/src/test/snapshots/*.png` -> **Result**: `PASS` (exact `7` scoped code/test files + `PROGRESS.md` & `feature_list.json`; `0` edits to harness files, `spec.md`, `ui/designsystem/**`, `strings.xml`, `LoginViewModel*`, `:domain`, `:data`, `:usecases`, `di/**`, or snapshots; `60/60` PNGs intact).
2. **Attempt — 18 Mandatory REVISE Triggers & Static Grep Sweep**: Scanned `SignUpViewModel.kt`, `SignUpScreen.kt`, `LoginScreen.kt`, `AuthFormSupport.kt`, `SignUpViewModelTest.kt`, and the full diff for `delay(`, `@Immutable`, `CancellationException`, `buttonEnabled`, `signUpUnchecked`, `validUser`, `signUpChecked`, `signUpStatus`, `init {`, `internal const val KEY_`, `R.string`, `collectAsState(`, `LaunchedEffect(Unit)`, `Color(0x`, `State<`, `.height(MeteoMartoTheme.dimensions.buttonHeight)`, `SnackbarDuration`, wildcard imports, `@Suppress`, `remember { mutableStateOf`, `override fun onCleared`, `_state.value =`, `io.mockk`, `RobolectricTestRunner`, and premature KDoc (`/**`) -> **Result**: `PASS` (`0` violations across all patterns; `4` `currentSnackbarData?.dismiss()` sites in `SignUpScreen.kt`; `0` KDoc on `SignUpViewModel.kt`, `SignUpScreen.kt`, `AuthFormSupport.kt`; existing `LoginScreen.kt` KDoc preserved verbatim; `companion object` at bottom of `SignUpViewModel.kt#L188-L191` with `private const val KEY_*`).
3. **Attempt — Dead State & Stale Restored Error Audit (`SignUpUiState` & `createInitialState`)**: Traced every `SignUpUiState` property from write to UI read and simulated submitting an empty email (`KEY_SHOW_EMAIL_ERROR = true` with `KEY_EMAIL = ""`) followed by process-death cold restoration -> **Result**: `PASS` (all 7 properties + `canSubmit` are read in `SignUpScreen.kt`; `createInitialState()` guards `restoredShowEmailError = savedShowEmailError && restoredEmail.isNotEmpty() && !validateEmailUseCase(restoredEmail)`, preventing stale red error UI on empty restored drafts).
4. **Attempt — Cancellation Safety & Double-Submit Race Audit**: Inspected `SignUpViewModel.onSignUpClick()` (`#L120-L169`) for synchronous loading guard before `viewModelScope.launch` and `CancellationException` propagation -> **Result**: `PASS` (`snapshot.isLoading` checked synchronously before launch; `isLoading = true` set synchronously before launch; single `try { ... } finally { _state.update { it.copy(isLoading = false) } }` guarantees loading reset and propagates `CancellationException` cleanly).
5. **Attempt — Independent Uncached Build, Test, Lint XML & Roborazzi Verification (JDK `21.0.11`)**: Executed `assemblePreDebug --no-daemon` (`1m 43s`), `testPreDebugUnitTest lintPreDebug --parallel --build-cache --configuration-cache` (`1m 11s`) + parsed `lint-results-preDebug.xml` for all 7 touched files, and forced uncached `:app:verifyRoborazziPreDebug :domain:test :usecases:test :data:test --rerun-tasks --no-daemon` (`2m 45s`) + inspected `results-summary.json` and JUnit XMLs -> **Result**: `PASS` (`0` compiler warnings, `0` lint warnings on all 7 touched files, `97/97` `:app`, `1/1` `:domain`, `3/3` `:usecases`, `3/3` `:data`, `60/60` Roborazzi `unchanged`).
6. **Attempt — Bounded Emulator Package Manager & Install Probe (`emulator-5554`)**: Verified `adb -s emulator-5554 shell pm path` + `dumpsys package` (`lastUpdateTime=2026-12-01 19:05:16`, pre-overhaul APK) and attempted a single bounded `adb -s emulator-5554 install -r` (45s timeout) without touching physical device `adb-2C241JEHN09429` -> **Result**: `SKIPPED` (`INSTALL_TIMEOUT_45S`; `emulator-5554` package manager install service unresponsive).

---

## 3.3 Level 4 Process Death & Recreation Matrix

Level 4 runtime probes (`J1–J5`, Probe 4A & Probe 4B) are **`SKIPPED (unresponsive emulator package service)`** on `emulator-5554` (API `37`): `pm path` resolved the stale `2026-12-01 19:05:16` APK, and a bounded 45-second `adb -s emulator-5554 install -r` of the freshly built `app-pre-debug.apk` timed out (`INSTALL_TIMEOUT_45S`). Physical device `adb-2C241JEHN09429` was strictly untouched. Process Death restoration and security invariants for non-root `AuthScreens.SignUp` (`email` + `showEmailError` survival, `password` / `isPasswordVisible` non-persistence, post-success clearing) were verified via static Trigger #18 audit, pure JVM `SignUpViewModelTest` (`3/3` uncached PASS), and stateless `@Preview`s.

---

## 4. Implementation Repair Brief

N/A — Feature accepted and ready for `workflow-documenter`.


---

# Validation Report Addendum: Iteration 2 — Live Level 4 Runtime, Activity Recreation & Process Death

> 🟢 **Validator**: `[VALIDATOR · workflow-validator]`
> **Verdict**: `accept`
> **Spec Contract**: `docs/features/auth-signup-overhaul/spec.md`
> **Iteration**: 2 (Live Level 4 Runtime Verification on `emulator-5554`, API `37`, `wt/val-auth-signup-l4` @ `a0f7ba2`; Levels 1–3 passed in Iteration 1 with `0` behavioral code changes since, only Stage 4 KDoc `+20/-0` + post-KDoc `compilePreDebugKotlin` & `assemblePreDebug` PASS)

---

## 1. 4-Level Validation Matrix (Updated — Iteration 2)

| Validation Level | Status (`PASS` / `FAIL` / `SKIPPED`) | Summary & Evidence |
| :--- | :--- | :--- |
| **1. Spec Contract & Acceptance Scenarios** | `PASS` | Verified in Iteration 1; all 5 live runtime Acceptance Scenarios (`J1–J5`) independently confirmed end-to-end on `emulator-5554` (API `37`) in Iteration 2. |
| **2. Security & Scope Discipline** | `PASS` | Verified in Iteration 1; confirmed live on `emulator-5554` via Probe 4B (`PID 7736 -> 8471`) that plaintext `password` (`"Secret123"`) and `isPasswordVisible` (`true`) are NEVER persisted across OS LMK process death (`password == ""`, `isPasswordVisible == false`, `canSubmit == false`). Worktree `.worktrees/val-auth-signup-l4` remained strictly read-only (`git status --short` clean). |
| **3. Compiler Evidence, Lint & Architecture** | `PASS` | Verified in Iteration 1 (JDK `21.0.11`, `0` compiler/lint warnings on touched files, `97/97` `:app`, `1/1` `:domain`, `3/3` `:usecases`, `3/3` `:data`, `60/60` Roborazzi `unchanged`, all 18 Mandatory REVISE Triggers PASS, `3/3` `@Test` `KEEP`) + post-KDoc `compilePreDebugKotlin` & `assemblePreDebug` PASS at `a0f7ba2`. |
| **4. Runtime, Activity Recreation & Process Death (`@android-cli`)** | `PASS` | All 5 live journeys (`J1–J5`) executed cleanly on `emulator-5554` (API `37`, pre-installed `a0f7ba2` `preDebug` APK; physical device `adb-2C241JEHN09429` strictly untouched): visual parity verified via `android screen capture` + `read_file` against `docs/ui/screens/meteomarto_registre_create_user/screen.png` in OS Light & OS Dark Mode; IME `Next` Email -> Password traversal with zero keyboard overlap (`y <= 1243` above IME `y = 1428`); inline validation & focus-clear; Probe 4A (`always_finish_activities = 1 -> 0`, `PID 7736 -> 7736`, `0` crashes); Probe 4B Sub-probe 3a (`PID 7736 -> killed=true -> 8471`, valid draft preserved, password & visibility wiped, Back -> `Login`) and Sub-probe 3b (`PID 8471 -> killed=true -> 8711`, invalid draft + `"Invalid email format"` preserved); offline `Connectivity error` + edit dismissal; live Firebase `This email address is already in use.` (`meteomarto@gmail.com`) and `The password is too weak.` (5-char password) with zero throwaway accounts created and `0` `AndroidRuntime:E` / `JavaBinder:E` errors in `logcat`. |

---

## 2. Findings (Iteration 2)

### 2.1 Blocking Findings (Critical / High / Medium)
No blocking findings identified.

### 2.2 Non-Blocking Code Review Observations (Low / Spec-Smells / Cross-OS Risks)

* **Observation 1 (OS Dark Mode Status Bar Icon Legibility — Untouched `MainActivity.kt`)**: Visual inspection of `signup_dark.png` under `cmd uimode night yes` confirmed `SignUpScreen` itself remains 100% pinned to immutable `DayBaselinePalette` (`#F8F9FA` + soft morning-mist wash, zero dark-mode inversion of app surfaces or typography), **however** Android's system status bar icons (`clock`, `signal`, `wifi`, `battery`) inverted to light/white glyphs against the light `#F8F9FA` background. This stems from untouched `MainActivity.kt` calling default `enableEdgeToEdge()` (`SystemBarStyle.auto` follows OS night mode) rather than pinning `SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)`. Because `MainActivity.kt` is explicitly out of scope (`spec.md` §3 Explicitly Untouched Adjacent Files), this is non-blocking for `auth-signup-overhaul`, but recommended for a dedicated `MainActivity` edge-to-edge polish ticket.
* **Observation 2 (API 37 `Probe 4A` In-Process `ViewModelStore` Retention)**: During `Probe 4A` (`always_finish_activities = 1`, `PID 7736 -> 7736`), `emulator-5554` (API `37`) restored `AuthScreens.SignUp` with `0` crashes and `email == "newuser@meteomarto.com"` intact, while in-memory `Secret123` remained populated across the `KEYCODE_HOME` -> Recents cycle (in-process `ViewModelStore` was not cleared by API 37's `always_finish_activities` path). True OS LMK Process Death (`Probe 4B`, `am kill`, `PID 7736 -> killed=true -> 8471`) immediately confirmed that `SavedStateHandle` never persists plaintext `password` or `isPasswordVisible` (`password == ""`, `isPasswordVisible == false`, `canSubmit == false`).
* **Observation 3 (Carried Forward from Iteration 1)**: `LoginScreen.kt#L114` passes `onSignUpClick = goToSignUp` without calling `snackbarHostState.currentSnackbarData?.dismiss()`, whereas `SignUpScreen.kt` proactively dismisses active snackbars on `onLoginClick`. Non-blocking (`LoginScreen` behavior frozen by `spec.md` §2 Non-Goals).

---

## 3.2 Adversarial Attempts Log (Iteration 2 — Live Level 4)

1. **Attempt — J1 Visual Parity & `DayBaselinePalette` Pinning (`OS Light` & `OS Dark`)**: Cold-launched `com.martorell.albert.meteomartocompose/.MainActivity` (`LaunchState: COLD`), navigated `Login -> SignUp`, captured `signup_light.png` (`cmd uimode night no`) and `signup_dark.png` (`cmd uimode night yes`, then immediately restored `no`), and visually inspected both via `read_file` against `docs/ui/screens/meteomarto_registre_create_user/screen.png` -> **Result**: `PASS` (`#F8F9FA` background + subtle top-start/mid-end morning-mist wash matching `LoginScreen`, centered `"Create a new user"` title, stacked outlined Email & Password fields with `126x126 px` / `48dp` eye toggle, disabled full-width pill `"Sign up"` CTA, centered `"Already have an account? Login"`, zero floating hamburger artifact, zero Terms link, zero dark-mode content inversion; noted pre-existing `MainActivity` status bar icon tint under OS Dark Mode in Observation 1).
2. **Attempt — J1 IME `Next` Traversal, Keyboard Overlap, Inline Errors & Back-to-Login**: Focused Email, typed `"invalid"`, sent IME `Next` (`KEYCODE_ENTER`), verified Password gained focus (`state:["FOCUSED"]`, `"Password keyboard"` with `"Done"` IME action) and `"Invalid email format"` appeared while Password (`y=676..844`), `"Sign up"` (`y=907..1033`), and footer (`y=1117..1243`) remained completely above the soft keyboard (`y=1428..2400`); typed `"123"` + tapped IME `Done` (`994, 2196`) -> verified `"Password is too short"` appeared and keyboard hid; tapped Email -> verified `"Invalid email format"` cleared immediately on focus; tapped `"Already have an account? Login"` -> verified clean return to `AuthScreens.Login` -> **Result**: `PASS`.
3. **Attempt — J2 Activity Recreation (`Probe 4A`, `always_finish_activities = 1 -> 0`)**: Populated `SignUpScreen` with `"newuser@meteomarto.com"`, `"Secret123"`, visibility toggle ON (`state:["CHECKED"]`), `"Sign up"` enabled (`FOCUSABLE`); executed `node .agents/skills/workflow-validator/scripts/run-probe.mjs --device=emulator-5554 --pkg=com.martorell.albert.meteomartocompose --mode=4a --expect-text="Create a new user" --expect-text="newuser@meteomarto.com"` -> **Result**: `PASS` (`PID 7736 -> 7736`, `RESTORE: recents-snapshot`, `CRASHES: 0`, `always_finish_activities=0` restored; see Observation 2 for API 37 in-process `ViewModelStore` retention).
4. **Attempt — J3 Sub-probe 3a (True OS LMK Process Death, Valid Draft + Password Security Invariant)**: From the same populated state (`email="newuser@meteomarto.com"`, `password="Secret123"`, `isPasswordVisible=true`, `canSubmit=true`), executed `run-probe.mjs --mode=4b` (`KEYCODE_HOME` -> `am kill` -> Recents restore), then inspected `android layout` and pressed `KEYCODE_BACK` -> **Result**: `PASS` (`PID 7736 -> killed=true -> 8471`, `CRASHES: 0`; restored directly onto `AuthScreens.SignUp` with `email == "newuser@meteomarto.com"` intact, `password == ""`, `isPasswordVisible == false` (toggle unchecked), `canSubmit == false` (`Sign up` disabled); `KEYCODE_BACK` returned cleanly to `AuthScreens.Login`).
5. **Attempt — J3 Sub-probe 3b (True OS LMK Process Death, Invalid Blurred Draft + Error Visibility)**: Navigated to `SignUpScreen`, typed `"invalid-signup"`, blurred via IME `Next` so `"Invalid email format"` displayed, executed `run-probe.mjs --mode=4b --expect-text="Create a new user" --expect-text="invalid-signup" --expect-text="Invalid email format"` -> **Result**: `PASS` (`PID 8471 -> killed=true -> 8711`, `CRASHES: 0`; restored directly onto `AuthScreens.SignUp` with BOTH `"invalid-signup"` AND `"Invalid email format"` intact).
6. **Attempt — J4 Offline Network Error (`DomainError.Network.NoInternet`) & Active Snackbar Dismissal**: Disabled emulator connectivity (`svc wifi disable` & `svc data disable`), submitted `"offline-signup@meteomarto.com"` + `"Password123"` on `SignUpScreen`, verified `MmSnackbarHost` showed `"Connectivity error"` + `"Accept"` while retaining `"offline-signup@meteomarto.com"` and `canSubmit == true`, typed `"x"` in Email -> verified active snackbar dismissed immediately, then immediately restored `svc wifi enable` & `svc data enable` -> **Result**: `PASS`.
7. **Attempt — J5 Live Firebase Typed `DomainError` Rejection (Zero Throwaway Accounts) & Logcat Audit**: With connectivity restored (`Wifi signal full`), submitted demo email `meteomarto@gmail.com` + `"Password123"` -> verified `MmSnackbarHost` displayed `"This email address is already in use."` + `"Accept"` (zero account created); re-entered clean `SignUpScreen` and submitted `"weak-pw-test@meteomarto.com"` + 5-char `"12345"` -> verified `MmSnackbarHost` displayed `"The password is too weak."` + `"Accept"` (zero account created); tapped `"Already have an account? Login"` while snackbar active -> verified snackbar dismissed and clean return to `AuthScreens.Login`; inspected `adb -s emulator-5554 logcat -d AndroidRuntime:E JavaBinder:E *:S` -> **Result**: `PASS` (`0` fatal/Binder errors; `run-probe.mjs --reset-only` confirmed `always_finish_activities=0 | Night mode: no`; `svc wifi enable` & `svc data enable` active; scratch PNGs deleted).

---

## 3.3 Level 4 Process Death & Recreation Matrix (`emulator-5554`, API `37`)

| Destination / Stateful Flow | Probe 4A (`always_finish_activities = 1 -> 0`) | Probe 4B (`KEYCODE_HOME` -> `am kill` -> Recents) | Restored Route & State Evidence | Logcat (`AndroidRuntime:E` / `JavaBinder:E`) |
| :--- | :--- | :--- | :--- | :--- |
| **Non-root `AuthScreens.SignUp` — Valid Draft + Password + Visibility ON (`J2` & `J3a`)** | `PASS` (`PID 7736 -> 7736`, recents-snapshot) | `PASS` (`PID 7736 -> killed=true -> 8471`, recents-snapshot) | Restored directly onto `AuthScreens.SignUp` (`"Create a new user"`): `email == "newuser@meteomarto.com"` intact; after Probe 4B `password == ""`, `isPasswordVisible == false`, `canSubmit == false`; `KEYCODE_BACK` returned cleanly to `AuthScreens.Login`. | `0` errors |
| **Non-root `AuthScreens.SignUp` — Invalid Blurred Draft + Error Visibility (`J3b`)** | Covered via `J2` | `PASS` (`PID 8471 -> killed=true -> 8711`, recents-snapshot) | Restored directly onto `AuthScreens.SignUp` (`"Create a new user"`): BOTH `"invalid-signup"` AND `"Invalid email format"` preserved intact across LMK kill. | `0` errors |

*(Emulator Hygiene Verified Post-Run: `always_finish_activities = 0`, `Night mode: no`, `svc wifi enable`, `svc data enable`. Physical device `adb-2C241JEHN09429` strictly untouched.)*

---

## 4. Implementation Repair Brief (Iteration 2)

N/A — All 4 validation levels (including live Level 4 runtime journeys `J1–J5`, Probe 4A, and Probe 4B 3a/3b) are **PASS** with `VERDICT: accept`.


---

# Validation Report Addendum: Iteration 3 — PR #24 Review Round #1

> 🟢 **Validator**: `[VALIDATOR · workflow-validator]`
> **Verdict**: `accept`
> **Spec Contract**: `docs/features/auth-signup-overhaul/spec.md` & `docs/features/auth-signup-overhaul/validator/pr-review.md` (`PR Review Round #1`)
> **Iteration**: `3 — PR #24 Review Round #1` (`wt/val-auth-signup-r1` @ `b817677`, diff base `ff82e2c`)

## 1. 4-Level Validation Matrix (Iteration 3 — PR #24 Round #1)

| Validation Level | Status | Summary & Evidence |
| :--- | :--- | :--- |
| **1. Spec Contract & Acceptance Scenarios** | `PASS` | `pr-review.md` Round #1 Finding 1 (`AuthEmailDraftStore` SRP/DIP extraction for `SignUpViewModel` & `LoginViewModel`) 100% implemented; `spec.md` untouched (`0` diff lines); Finding 2 KDoc deferred to Stage 4 `workflow-documenter`. |
| **2. Security & Scope Discipline** | `PASS` | Exact `7` scoped code/test files (`AuthEmailDraftStore.kt`, `SavedStateAuthEmailDraftStore.kt`, `AuthViewModelBindingModule.kt`, `SignUpViewModel.kt`, `LoginViewModel.kt`, `SignUpViewModelTest.kt`, `LoginViewModelTest.kt`) + `feature_list.json` & `PROGRESS.md`. `AuthEmailDraftStore.kt` is 100% pure Kotlin (`0` `androidx.*`/`javax.inject.*` imports); `clear()` calls `savedStateHandle.remove<...>(...)`; password & visibility never persisted. |
| **3. Compiler Evidence, Lint & Architecture** | `PASS` | Independent verification (JDK `21.0.11`): `assemblePreDebug --no-daemon` `PASS` (`1m 38s`, `0` warnings, full Hilt `ViewModelComponent` DI graph verified); `testPreDebugUnitTest lintPreDebug` `PASS` (`45s`, `0` lint warnings on all `7` Round #1 files); uncached `:app:verifyRoborazziPreDebug :domain:test :usecases:test :data:test --rerun-tasks --no-daemon` `PASS` (`2m 6s`, `:app` `97/97`, Roborazzi `60/60` `unchanged`, `:domain` `1/1`, `:usecases` `3/3`, `:data` `3/3`); `SignUpViewModelTest` (`3/3 KEEP`) & `LoginViewModelTest` (`3/3 KEEP`) both assert `savedStateHandle.keys().isEmpty()` on `Success`. |
| **4. Runtime, Activity Recreation & Process Death (`@android-cli`)** | `PASS` | Live cross-screen LMK Process Death isolation probe on `emulator-5554` (API `37`; physical Pixel 7a untouched): typed `"login-draft@meteomarto.com"` on `Login` -> navigated to `SignUp` -> typed `"signup-draft@meteomarto.com"` + `"Secret123"` + visibility ON -> **Probe 4B** (`PID 10836 -> 11246`): `SignUp` restored `"signup-draft@meteomarto.com"` with `password == ""`, `isPasswordVisible == false`, `canSubmit == false`; `KEYCODE_BACK` restored `Login` with `"login-draft@meteomarto.com"` intact (zero key collision across `NavBackStackEntry` `SavedStateHandle`s); `0` `AndroidRuntime:E` / `JavaBinder:E` errors; hygiene reset confirmed `always_finish_activities=0 | Night mode: no`. |

## 2. Non-Blocking Observations (Iteration 3)
* `SignUpViewModel.kt` and `LoginViewModel.kt` preserved class KDoc still reference `[SavedStateHandle]` — scheduled for Stage 4 `workflow-documenter` to update to `[AuthEmailDraftStore]`.
* Stage 4 `workflow-documenter` should note in `AuthEmailDraftStore` KDoc that `saveEmail` also resets `showEmailError` and `clear` removes persisted keys.

## 3. Implementation Repair Brief (Iteration 3)
N/A — Accepted (`VERDICT: accept`), ready for Stage 4 `workflow-documenter`.
