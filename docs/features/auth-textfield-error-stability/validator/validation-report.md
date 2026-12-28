# Validation Report: auth-textfield-error-stability

> 🟢 **Validator**: `[VALIDATOR · workflow-validator]`
> **Verdict**: `accept`
> **Reviewed SHA**: `0bfe680` (`0bfe68010c985495e74f3946de64a56e8e446353`)
> **Published Code SHA**: `bf85238` (parity verified against `0bfe680`)
> **Mode**: `Full 4-Level`
> **Spec Contract**: `docs/features/auth-textfield-error-stability/spec.md`
> **Iteration**: 1

---

## 1. 4-Level Validation Matrix

| Validation Level | Status | Summary & Evidence |
| :--- | :--- | :--- |
| **1. Spec Contract, Behavior & Anti-Slop** | `PASS` | All 4 Acceptance Scenarios satisfied: `MmTextField` is stateless with zero `Animatable`/`LaunchedEffect`/horizontal `.offset` shake; dead `FndMotion.SpringExpressiveFloat` and `FndMotion.ErrorShake` deleted (`0` remaining refs in `app/`); `AuthFieldSupportingText` in `AuthFormSupport.kt` shared by `LoginScreen` & `SignUpScreen`; `CONSTRAINTS.md` respected; KDoc accurate with zero forbidden-zone bloat. |
| **2. Security & Scope Discipline** | `PASS` | `git diff --name-only feature/auth-textfield-error-stability..0bfe680` lists strictly the `5` expected files (`MmTextField.kt`, `FndMotion.kt`, `AuthFormSupport.kt`, `LoginScreen.kt`, `SignUpScreen.kt`). Zero harness/CI/domain/navigation/secret/manifest edits; `isPasswordVisible` and password value remain unpersisted across process death. |
| **3. `static-audit`, Compiler/Tests, Architecture, Perf & Memory** | `PASS` | `static-audit.mjs --base feature/auth-textfield-error-stability` exited `0` (`FILES_AUDITED=5`, `ADDED_LINES=55`, `ADDED_TESTS=0`, `BLOCKERS=0`, `WARNINGS=0`, `PRE_EXISTING_INFO=0`). `./gradlew testPreDebugUnitTest lintPreDebug :app:verifyRoborazziPreDebug --parallel --build-cache --configuration-cache --no-daemon` on JDK 21 succeeded (`LoginViewModelTest`: 3/3 passed; `SignUpViewModelTest`: 3/3 passed; `lintPreDebug` & `verifyRoborazziPreDebug` passed). `design-system-governance` & `compose-modifier-and-layout-style` compliant. |
| **4. Runtime, Activity Recreation & Process Death** | `PASS` | Executed on `emulator-5554` (`com.martorell.albert.meteomartocompose`): focus/blur invalid-field traversal on both `LoginScreen` and `SignUpScreen` confirmed `Δy = 0 px` (and `Δx = 0 px`) across title, Email, Password, CTA, and secondary link, with hidden errors absent from UI hierarchy when `visible = false` and present when `visible = true`. Probes 4A & 4B passed on both `LoginScreen` and `SignUpScreen` (`0` crashes, `PID_AFTER != PID_BEFORE`), followed by `--reset-only` hygiene cleanup. |

---

## 2. Findings

### 2.1 Blocking Findings (Critical / High / Medium)
No blocking findings identified.

### 2.2 Code & Abstractions To Remove (Anti-Slop)
None — diff is minimal and proportionate (`5` files, `55` added lines, dead `FndMotion.SpringExpressiveFloat` & `FndMotion.ErrorShake` removed).

### 2.3 Follow-ups & Non-Blocking Observations (Low / Out-of-Scope)
* `docs/design-system.md` §2.3 / §3 still reference `ErrorShake` / horizontal shake animation (resolved during Stage 4 Orchestrator consolidation per `spec.md` §5).

---

## 3. Security Assessment Summary
* **Status**: `No issues found`
* **Details**: No `AndroidManifest.xml`, Intent, PendingIntent, `BuildConfig`, or storage changes. Non-secret `email` draft and `showEmailError` persist via `SavedStateHandle`, while `password` and `isPasswordVisible` reset cleanly on OS LMK process death (verified in Probe 4B).

---

## 3.1 Per-Test Value & Falsifiability Audit
N/A — 0 unit tests added/modified (pure JVM test budget `0` new `@Test` methods respected; existing `LoginViewModelTest` `3/3` and `SignUpViewModelTest` `3/3` passed).

---

## 3.2 Verification & Edge-Case Audit (SHA `0bfe680`)

| Check / Edge Case Probed | Verification Type | Result | Concise Evidence |
| :--- | :---: | :---: | :--- |
| `static-audit.mjs --base feature/auth-textfield-error-stability` | `Executed` | `PASS` | `0` blockers, `0` warnings, `0` pre-existing info; `5` files, `55` added lines, `0` added tests @ `0bfe680` |
| Scope & dead-token removal (`ErrorShake`, `SpringExpressiveFloat`) | `Executed` | `PASS` | `git diff --name-only` = 5 expected files; `git grep` in `app/` returned `0` remaining references |
| Gradle `@compiler` + Roborazzi (`testPreDebugUnitTest lintPreDebug :app:verifyRoborazziPreDebug`) on JDK 21 | `Executed` | `PASS` | `BUILD SUCCESSFUL in 1m 2s`; `LoginViewModelTest` `3/3` & `SignUpViewModelTest` `3/3` (`0` skipped/failed) |
| `design-system-governance` & `compose-modifier-and-layout-style` | `Inspected` | `PASS` | `MmTextField.kt` stateless (`modifier = modifier`); `AuthFieldSupportingText` uses `modifier: Modifier = Modifier` first and inline `.then(if (visible) Modifier else Modifier.alpha(HIDDEN_ERROR_ALPHA).clearAndSetSemantics {})` |
| `LoginScreen` focus/blur bounds & semantics (`emulator-5554`) | `Executed` | `PASS` | Title `[63,700][1017,786]`, Email `[63,870][1017,1086]`, Password `[63,1107][1017,1323]`, `Login` `[493,1407][587,1450]`, `Create a new user` `[393,1617][689,1660]` (`Δy = 0 px` across initial, email error, and password error states; hidden error absent from dump) |
| `SignUpScreen` focus/blur bounds & semantics (`emulator-5554`) | `Executed` | `PASS` | Title `[63,700][1017,786]`, Email `[63,870][1017,1086]`, Password `[63,1107][1017,1323]`, `Sign up` `[63,1365][1017,1491]`, `Already have an account? Login` `[247,1575][834,1701]` (`Δy = 0 px` across initial, email error, and password error states; hidden error absent from dump) |
| Read-only worktree integrity & emulator hygiene cleanup | `Executed` | `PASS` | `git status --porcelain` empty, `HEAD == 0bfe68010c985495e74f3946de64a56e8e446353`; `HYGIENE_RESET: always_finish_activities=0 \| Night mode: no` |

---

## 3.3 Level 4 Process Death & Recreation Matrix

| Screen / Destination & Active State | Probe 4A (Activity Recreation) | Probe 4B (LMK `am kill` + Recents) | Logcat & Restored UI Evidence |
| :--- | :---: | :---: | :--- |
| `LoginScreen` (`AuthScreens.Login`) — `invalid` email + error state | `PASS` | `PASS` | Probe 4A (`PID 31124 -> 31124`, `0` crashes); Probe 4B (`PID 31697 -> killed=true -> 31894`, `0` crashes; `"Welcome to Meteo Marto"`, `"invalid"`, `"Invalid email format"` restored; password cleared as designed) |
| `SignUpScreen` (`AuthScreens.SignUp`, non-root) — `invalid` email + `"Invalid email format"` | `PASS` | `PASS` | Probe 4A (`PID 31894 -> 31894`, `0` crashes); Probe 4B (`PID 31894 -> killed=true -> 32258`, `0` crashes; `"Create a new user"`, `"invalid"`, `"Invalid email format"` restored) |
