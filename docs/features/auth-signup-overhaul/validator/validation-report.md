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
