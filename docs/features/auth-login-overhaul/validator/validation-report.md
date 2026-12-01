# Validation Report: auth-login-overhaul

> 🟢 **Validator**: `[VALIDATOR · workflow-validator]`
> **Verdict**: `accept`
> **Spec Contract**: `docs/features/auth-login-overhaul/spec.md`
> **Iteration**: 1

---

## 1. 4-Level Validation Matrix

| Validation Level | Status (`PASS` / `FAIL` / `SKIPPED`) | Summary & Evidence |
| :--- | :--- | :--- |
| **1. Spec Contract & Acceptance Scenarios** | `PASS` | All 5 Acceptance Scenarios (`Given/When/Then`) verified in code, pure JVM tests, and live runtime. `LoginScreen` / `LoginContent` visually aligned with `docs/ui/screens/meteomarto_login_atmospheric/screen.png` under immutable `DayBaselinePalette` (`#F8F9FA`) without the extraneous floating hamburger menu artifact. `LoginViewModel` eliminates legacy `delay(2000.milliseconds)`, dead `UiState` flags, and imperative `buttonEnabled()`, and wires `ValidateLoginUseCase` + `SavedStateHandle` draft persistence with zero plaintext password persistence. |
| **2. Security & Scope Discipline** | `PASS` | `git diff --stat 3ce12bd..HEAD` strictly touches only the 6 planned code/test files (`LoginViewModel.kt`, `LoginScreen.kt`, `authSubGraph.kt`, `strings.xml`, `FakeAuthSources.kt`, `LoginViewModelTest.kt`) + `feature_list.json` + `PROGRESS.md` (`8 files changed, 646 insertions(+), 341 deletions(-)`). `0` edits to `spec.md`, `ui/designsystem/**`, `app/src/test/snapshots/**` (`60/60` PNGs intact), `SignUp*`, `Terms*`, `MainActivity.kt`, `AndroidManifest.xml`, `di/**`, `:domain`, `:data`, `:usecases`, or durable docs. `0` KDoc authored on `LoginViewModel.kt` / `LoginScreen.kt`. Password & visibility flag never persisted in `SavedStateHandle`. |
| **3. Compiler Evidence, Lint & Architecture** | `PASS` | Independently verified on JDK `21.0.11` in `.worktrees/val-auth-login-overhaul`: `assemblePreDebug --no-daemon` (`BUILD SUCCESSFUL in 1m 26s`, `0` compiler warnings on modified files); `testPreDebugUnitTest lintPreDebug --parallel --build-cache --configuration-cache` (`BUILD SUCCESSFUL in 52s`, config cache stored, `lint-results-preDebug.xml` `0` warnings on all 5 modified `.kt` files and `0` warnings on modified/Login lines in `strings.xml`); uncached `:app:verifyRoborazziPreDebug :domain:test :usecases:test :data:test --rerun-tasks --no-daemon` (`BUILD SUCCESSFUL in 1m 56s`, `97/97` `:app` across 17 suites = `37` pure JVM + `60` Roborazzi `unchanged`, `1/1` `:domain`, `3/3` `:usecases`, `3/3` `:data`). All **18 Mandatory REVISE Triggers** pass. `LoginViewModelTest.kt` `3/3` `@Test` audited as `KEEP` (`<= 3`/class, `0` MockK, `0` Robolectric). Mutation Testing (PITest): `SKIPPED` (`0` production `.kt` files touched in pure JVM modules `:domain`, `:usecases`, or `:data`). |
| **4. Runtime, Activity Recreation & Process Death (`@android-cli`)** | `PASS` | Executed all 5 journeys (J1–J5) on `emulator-5554` (API `37`, pre-installed `preDebug` APK; physical device untouched): **J1** Probe 4A (`PID 7347->7347`) + Probe 4B (`PID 7347->8637`) valid email restored & password/visibility securely cleared (`Login` disabled) + invalid email & `"Invalid email format"` Probe 4B (`PID 9035->9258`); **J2** `Login -> Terms -> Probe 4B (PID 8637->8805) -> Back` restored email draft; **J3** OS Light & Dark Mode visual audit (`DayBaselinePalette` `#F8F9FA` pinned, zero hamburger overlay), IME scroll with zero overlap (`1337 < 1517`), IME `Next`/`Done` inline validation, invalid credentials `"Invalid email or password"` snackbar; **J4** offline `svc wifi/data disable` -> `"Connectivity error"` + `"Accept"` snackbar -> dismissed on field edit -> connectivity restored; **J5** Demo Access `LoginSuccess -> SubGraphs.Dashboard -> Logout` returned to `LoginScreen` with `email == ""` and `0` `AndroidRuntime:E`/`JavaBinder:E` errors in `logcat`. Cleanup `--reset-only` verified `always_finish_activities=0 | Night mode: no`. |

---

## 2. Findings

### 2.1 Blocking Findings (Critical / High / Medium)
No blocking findings identified.

### 2.2 Non-Blocking Code Review Observations (Low / Spec-Smells / Cross-OS Risks)

* **Observation 1 (`LoginScreen.kt#L90-L104`, `#L121`)**: In `LoginScreen`, `viewModel.events.collect` awaits `snackbarHostState.showMmSnackbar(...)` sequentially, and `snackbarHostState.currentSnackbarData?.dismiss()` is wired on `onEmailChange` and `onPasswordChange` (matching `spec.md`), but not on `onLoginClick`. If a user receives a transient `Connectivity error` snackbar, regains connectivity, and immediately taps `"Login"` again without editing either field while the snackbar is still displayed, the buffered `LoginEvent.LoginSuccess` event will wait until the snackbar auto-dismisses (~`Short` duration) before invoking `latestGoToDashboard()`. Dismissing `snackbarHostState.currentSnackbarData?.dismiss()` inside `onLoginClick` as well (or launching snackbar display in a child coroutine) would make immediate retries feel instantaneous.
* **Observation 2 (`login_dark.png` visual inspection — untouched `MainActivity.kt` & `MmNavigation.kt`)**: In OS Dark Mode (`cmd uimode night yes`), `LoginScreen` stays strictly pinned to `DayBaselinePalette` (`#F8F9FA`) as required by `DESIGN.md`, while the Android system status bar icons (`12:50`, Wi-Fi, battery) render light-on-light because untouched `MainActivity.kt` uses `enableEdgeToEdge()` with default `SystemBarStyle.auto(...)`, and a very faint tonal edge appears at the top status-bar inset (`y=63px`) where `MmNavigation`'s `innerPadding` begins. Both files are explicitly `Non-Goals` in `spec.md` §2; worth noting for a future edge-to-edge system bar contrast pass when dynamic palettes are wired into `MainActivity`.
* **Observation 3 (`LoginViewModel.kt#L124-L149`)**: The synchronous double-submit guard (`val snapshot = _state.value; if (snapshot.isLoading) return` followed by `_state.update { it.copy(isLoading = true, ...) }`) relies on UI event handlers being invoked on the main thread (standard for Compose + `viewModelScope`), rather than an atomic compare-and-set transition inside a single `_state.update` loop. In practice Compose guarantees main-thread delivery, so this is safe and readable, though a pure CAS guard would also be resilient to multi-threaded callers.

---

## 3. Security Assessment Summary
* **Status**: `No issues found`
* **Details**:
  * **Password Non-Persistence (OWASP MASVS-STORAGE / Binder IPC)**: Audited `LoginViewModel.kt` and verified via both pure JVM test (`savedStateHandle.keys() == setOf(KEY_EMAIL, KEY_SHOW_EMAIL_ERROR)`) and live Probe 4B (`am kill`) on `emulator-5554` that plaintext `password` and `isPasswordVisible` are never written to `SavedStateHandle` or `rememberSaveable`; after Process Death, `password` resets to `""`, `isPasswordVisible` resets to `false`, and `canSubmit` resets to `false`.
  * **Draft Cleanup on Authentication**: On `Result.Success`, `savedStateHandle[KEY_EMAIL]` is cleared to `""` and `KEY_SHOW_EMAIL_ERROR` to `false` (verified in JVM test and live J5 Logout journey).
  * **Android Components & Secrets**: `0` edits to `AndroidManifest.xml`, `MainActivity.kt`, or Gradle/BuildConfig provisioning; `0` hardcoded credentials or API keys introduced in code, tests, or resources.

---

## 3.1 Per-Test Value & Falsifiability Audit

| `@Test` | Subject & Real Complexity | Production Line That Breaks If Inverted | Verdict (`KEEP` / `CONSOLIDATE` / `DELETE`) |
| :--- | :--- | :--- | :--- |
| `LoginViewModelTest.passive initialization, local field validation, and SavedStateHandle cold restoration enforce email persistence without storing passwords` | Passive init (`0` repo calls), blur/focus/submit validation branches, `SavedStateHandle` security key-set invariant, and cold restoration of both valid & invalid drafts (`SavedStateHandle(mapOf(...))` — Trigger #18). | `LoginViewModel.kt#L55-L85`, `#L128-L140`, `#L178-L188` | `KEEP` |
| `LoginViewModelTest.onLoginClick guards against double submission while loading and emits LoginSuccess clearing saved draft` | Asynchronous in-flight state machine (`CompletableDeferred`), intermediate `isLoading == true` / `canSubmit == false` assertion, duplicate-submit rejection (`logInCalls.size == 1`), `LoginEvent.LoginSuccess` emission, and saved draft clearing. | `LoginViewModel.kt#L125-L126`, `#L143-L168` | `KEEP` |
| `LoginViewModelTest.onLoginClick emits LoginError event and re-enables submission when authentication fails` | Typed `Result.Error(DomainError.Auth.InvalidCredentials)` branch, `LoginEvent.LoginError` emission, `isLoading == false` / `canSubmit == true` recovery, and email draft preservation in both `state` and `SavedStateHandle`. | `LoginViewModel.kt#L170-L173` | `KEEP` |

---

## 3.2 Adversarial Attempts Log

1. **Attempt — Scope & Non-Goal Boundary Audit (`git diff 3ce12bd..HEAD`)**: Checked every modified path against `spec.md` §3 Expected File Changes and Non-Goals (`ui/designsystem/**`, `snapshots/**`, `SignUp*`, `Terms*`, `MainActivity.kt`, `AndroidManifest.xml`, `di/**`, `:domain`, `:data`, `:usecases`, `spec.md`). -> **Result**: `PASS` (exact 6 planned code/test files + `feature_list.json` + `PROGRESS.md`; `60/60` PNGs untouched; `0` KDoc authored).
2. **Attempt — 18-Trigger & Spec Hygiene Static Grep Sweep**: Ran regex sweeps across `LoginViewModel.kt`, `LoginScreen.kt`, `app/src/`, `app/src/test/`, and `git diff 3ce12bd..HEAD` for `delay(`, `buttonEnabled`, `loginUnchecked`, `validUser`, `loginChecked`, `loginStatus`, `init {`, `R.string`, `_state.value =`, `collectAsState(`, `LaunchedEffect(Unit)`, `Color(0x`, `State<`, `.height(MeteoMartoTheme.dimensions.buttonHeight)`, wildcard imports, `/**`, `remember { mutableStateOf`, `@Suppress`, `withContext(Dispatchers.IO)`, `onCleared(`, `login_failure`, `title_login_snack_bar`, `io.mockk`, and `RobolectricTestRunner`. -> **Result**: `PASS` (`0` matches across all forbidden patterns; only single `values/strings.xml` locale exists).
3. **Attempt — Dead State & Focus/Blur Spurious Trigger Audit**: Traced every property of `LoginUiState` (`email`, `password`, `showEmailError`, `showPasswordError`, `isPasswordVisible`, `isLoading`, `isSubmitEnabled`, `canSubmit`) and `FocusBlurTracker` initial composition (`isFocused = false` before first focus). -> **Result**: `PASS` (100% of fields read by `LoginContent`; `FocusBlurTracker` suppresses spurious initial-composition blur; `CancellationException` explicitly rethrown after resetting `isLoading = false`).
4. **Attempt — Independent Uncached Compiler, Lint XML & Roborazzi Re-Verification**: Executed `assemblePreDebug --no-daemon`, `testPreDebugUnitTest lintPreDebug --parallel --build-cache --configuration-cache`, XML inspection of `app/build/reports/lint-results-preDebug.xml`, and uncached `:app:verifyRoborazziPreDebug :domain:test :usecases:test :data:test --rerun-tasks --no-daemon` on JDK `21.0.11`. -> **Result**: `PASS` (`0` compiler warnings, `0` lint warnings on all modified `.kt` files and Login strings; `97/97` `:app`, `60/60` Roborazzi `unchanged`, `1/1` `:domain`, `3/3` `:usecases`, `3/3` `:data`).
5. **Attempt — OS Dark Mode Pinning & Stitch Visual Alignment (`login_light.png` / `login_dark.png`)**: Captured live screenshots on `emulator-5554` in Light Mode and `cmd uimode night yes` (saved strictly to scratch dir) and inspected visually against `docs/ui/screens/meteomarto_login_atmospheric/screen.png`. -> **Result**: `PASS` (`LoginScreen` pinned to `DayBaselinePalette` `#F8F9FA` in both modes, zero floating hamburger button, clean hierarchy; minor OS dark status-bar contrast from untouched `MainActivity.kt` noted in §2.2).
6. **Attempt — Invalid-Input IME Traversal & Process Death Security Breakage**: Entered `"invalid"`, pressed IME `Next` -> focused Password and showed `"Invalid email format"`, typed `"123"`, pressed IME `Done` -> showed `"Password is too short"`, then executed Probe 4B (`am kill`, `PID 9035 -> 9258`). -> **Result**: `PASS` (`"invalid"` and `"Invalid email format"` survived Process Death, while password and `"Password is too short"` were securely wiped).
7. **Attempt — Offline Network Failure, Snackbar Edit Dismissal & Live Demo Access E2E**: Disabled Wi-Fi & mobile data (`svc wifi/data disable`), submitted valid-format credentials -> confirmed `"Connectivity error"` + `"Accept"` snackbar, edited Email -> confirmed immediate snackbar dismissal, restored network, signed in via Demo Access (`meteomarto@gmail.com`) -> confirmed `SubGraphs.Dashboard`, confirmed Logout -> returned to `LoginScreen` with `email == ""` and `0` logcat errors. -> **Result**: `PASS`.

---

## 3.3 Level 4 Process Death & Recreation Matrix

### Before / After Process Death Benchmark (`AuthScreens.Login` — Probe 4B)
| Benchmark Stage | Command & Target | PID Transition | Restored UI & Outcome |
| :--- | :--- | :---: | :--- |
| **Baseline (Legacy `LoginScreen` at `3ce12bd`, `LoginViewModelTest` `3/3` green)** | `run-probe.mjs --device=emulator-5554 --pkg=com.martorell.albert.meteomartocompose --mode=4b` | `3836 -> killed=true -> 4465` | `FAIL (MISSING_EXPECTED_TEXT (albert@meteomarto.com))` — `UI_BEFORE`: `["Welcome to Meteo Marto","albert@meteomarto.com [FOCUSED]","Email","Password",...]` -> `UI_AFTER`: `["Welcome to Meteo Marto","Email","Password",...]` (typed email wiped; `CRASHES: 0`). |
| **Post-Implementation (`auth-login-overhaul` at `d750d7a`)** | `run-probe.mjs --device=emulator-5554 --pkg=com.martorell.albert.meteomartocompose --mode=both --expect-text="albert@meteomarto.com"` | `7347 -> killed=true -> 8637` | `PASS (OK)` — `UI_BEFORE`: `["Welcome to Meteo Marto","albert@meteomarto.com [FOCUSED]","Email","Password",...]` -> `UI_AFTER`: `["Welcome to Meteo Marto","albert@meteomarto.com","Email","Password",...]` (email restored, password cleared to `""`, `isPasswordVisible == false`, `Login` disabled; `CRASHES: 0`). |

### Full Level 4 Runtime & Process Death Matrix (`emulator-5554`, API `37`)
| Screen / Destination & Active State | Probe 4A (Activity Recreation) | Probe 4B (LMK `am kill` + Recents) | Logcat & Restored UI Evidence |
| :--- | :---: | :---: | :--- |
| **J1a: `AuthScreens.Login` — Valid Email Draft (`"albert@meteomarto.com"`) + Password (`"secret123"`)** | `PASS` (`PID 7347 -> 7347`) | `PASS` (`PID 7347 -> killed=true -> 8637`) | `0` crashes; `"albert@meteomarto.com"` restored, password wiped to `""`, `isPasswordVisible == false`, `"Login"` disabled. |
| **J1b: `AuthScreens.Login` — Invalid Email Draft + Blurred Inline Error (`"Invalid email format"`) + Short Password (`"123"`)** | Covered by J1a & JVM | `PASS` (`PID 9035 -> killed=true -> 9258`) | `0` crashes; invalid email draft & `"Invalid email format"` survived Process Death while password (`•••`) & `"Password is too short"` cleared. |
| **J2: `AuthScreens.Login` (with draft) -> `AuthScreens.Terms` -> Probe 4B -> Back to `Login`** | Covered by J1a | `PASS` (`PID 8637 -> killed=true -> 8805`) | `0` crashes; `Terms` restored directly after LMK kill; Back returned to `LoginScreen` with `"albert@meteomarto.com"` intact. |
| **J3: `AuthScreens.Login` — OS Light/Dark Mode, IME Scroll & Invalid Credentials** | `N/A` (UI/flow check) | `N/A` (UI/flow check) | Light & Dark pinned to `DayBaselinePalette` (`#F8F9FA`), zero hamburger artifact, IME open with zero overlap (`1337 < 1517`), `"Invalid email or password"` + `"Accept"` snackbar shown; `0` crashes. |
| **J4: `AuthScreens.Login` — Offline (`svc wifi/data disable`) -> Snackbar -> Edit Dismiss -> Network Restore** | `N/A` (ephemeral error) | `N/A` (ephemeral error) | `"Connectivity error"` + `"Accept"` snackbar shown with draft preserved; typing in Email dismissed snackbar immediately; Wi-Fi & mobile data restored; `0` crashes. |
| **J5: Live `LoginSuccess -> SubGraphs.Dashboard -> Logout` (Demo Access)** | `N/A` (E2E auth flow) | `N/A` (E2E auth flow) | Demo Access transitioned into `SubGraphs.Dashboard`; Logout confirmation returned to `LoginScreen` with `email == ""` (`SavedStateHandle[KEY_EMAIL]` cleared); `0` `AndroidRuntime:E` / `JavaBinder:E` errors; `--reset-only` confirmed `always_finish_activities=0 | Night mode: no`. |

---

## 4. Implementation Repair Brief (Required when Verdict is `revise` or `block`)

N/A — Feature accepted and ready for `workflow-documenter`.


---

## Validation Iteration 2 — PR `#20` Review Round `#1` (`review-fix` Mode)

> 🟢 **Validator**: `[VALIDATOR · workflow-validator]`
> **Verdict**: `accept`
> **Contract**: `docs/features/auth-login-overhaul/spec.md` + `docs/features/auth-login-overhaul/validator/pr-review.md` (`## PR Review Round #1`)
> **Iteration**: 2 (`wt/val-auth-login-r1`, Round `#1` delta `4a0c9e3..147d2eb`, cumulative `3ce12bd..147d2eb`)

### 1. 4-Level Validation Matrix (Iteration 2)

| Validation Level | Status | Summary & Evidence |
| :--- | :---: | :--- |
| **1. Round #1 Findings & Spec Contract** | `PASS` | All 4 findings in `pr-review.md` Round `#1` satisfied cleanly with zero spec regressions: `@Immutable` removed from `LoginUiState` & `LoginEvent`; `onLoginClick()` simplified to `try/finally` `isLoading = false` reset (propagating `CancellationException`); `KEY_EMAIL` & `KEY_SHOW_EMAIL_ERROR` changed to `private const val` with decoupled `LoginViewModelTest` (`3/3` `@Test`, `0` private-key references); `LoginScreen.onLoginClick` dismisses active snackbar before invoking `viewModel.onLoginClick()`. Existing KDoc preserved untouched; `authSubGraph.kt:24` kept unchanged. |
| **2. Security & Scope Discipline** | `PASS` | Round `#1` diff touches strictly 5 files (`LoginViewModel.kt`, `LoginScreen.kt`, `LoginViewModelTest.kt`, `feature_list.json`, `PROGRESS.md`); `0` edits to `spec.md`, `pr-review.md`, `authSubGraph.kt`, `strings.xml`, `FakeAuthSources.kt`, `ui/designsystem/**`, `60/60` PNGs, `:domain`, `:data`, `:usecases`, or durable docs. Password & visibility remain strictly in-memory. |
| **3. Compiler Evidence, Lint & Architecture** | `PASS` | Independently verified on JDK `21.0.11`: `assemblePreDebug --no-daemon` (`1m 40s`, `0` warnings); `testPreDebugUnitTest lintPreDebug --parallel --build-cache --configuration-cache` (`32s`, `0` lint warnings on modified files); uncached `:app:verifyRoborazziPreDebug :domain:test :usecases:test :data:test --rerun-tasks --no-daemon` (`2m 18s`: `:app` `97/97` = `37` pure JVM + `60/60` Roborazzi `unchanged`, `:domain` `1/1`, `:usecases` `3/3`, `:data` `3/3`). All 18 Mandatory REVISE Triggers pass; `LoginViewModelTest` `3/3 KEEP`. PITest `SKIPPED` (`0` pure-JVM module changes). |
| **4. Runtime & Process Death (`emulator-5554` API `37`)** | `PASS` | Probe 4B on `LoginScreen` (`PID 8547 -> killed=true -> 8747`, `0` crashes) restored `"albert@meteomarto.com"`, wiped password, and disabled `"Login"`; `Login -> Terms -> Probe 4B (PID 8334 -> 8547) -> Back` preserved `"albert@meteomarto.com"`; live Finding 4 retry verified `"Connectivity error"` + `"Accept"` snackbar visible right before tapping `"Login"` (no field edit), dismissed within `250ms` with immediate transition into `SubGraphs.Dashboard`, followed by Logout restoring `email == ""` and `0` `logcat` errors. Cleanup `--reset-only`: `always_finish_activities=0 \| Night mode: no`. |

### 2. Non-Blocking Observations (Iteration 2)
* `LoginViewModelTest.kt`: Decoupling from private keys cleanly removes key-name coupling; the defensive `!validateEmailUseCase(restoredEmail)` guard in `createInitialState()` remains intact.
* `LoginScreen.kt`: `onEmailChange`, `onPasswordChange`, and `onLoginClick` dismiss active snackbars; `onTermsClick`/`onSignUpClick` rely on `Short` auto-dismiss (harmless and outside Round `#1` scope).

### 3. Implementation Repair Brief
N/A — Accepted and ready for Round `#1` consolidation and push to PR `#20`.
