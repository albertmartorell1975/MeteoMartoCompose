# Validation Report: auth-terms-overhaul

> 🟢 **Validator**: `[VALIDATOR · workflow-validator]`
> **Verdict**: `accept`
> **Spec Contract**: `docs/features/auth-terms-overhaul/spec.md`
> **Iteration**: 1

---

## 1. 4-Level Validation Matrix

| Validation Level | Status (`PASS` / `FAIL` / `SKIPPED`) | Summary & Evidence |
| :--- | :--- | :--- |
| **1. Spec Contract & Acceptance Scenarios** | `PASS` | `git diff --stat dabf801..HEAD` touches strictly the 6 scoped code/resource files (`TermsScreen.kt` deleted; `Destinations.kt`, `AppState.kt`, `authSubGraph.kt`, `LoginScreen.kt`, `strings.xml` modified) + `spec.md`, `feature_list.json`, `PROGRESS.md`. All 3 Acceptance Scenarios verified: clean `LoginScreen` under immutable `DayBaselinePalette` without Terms link, clean `Login -> SignUp -> Back` navigation, and `Login` email draft survival across process death. Single-child `Column` in `LoginContent` cleanly unwrapped (`LoginScreen.kt:299-310`). Existing KDoc, durable Markdown docs, `docs/ui/screens/meteomarto_termes_i_condicions/`, `ui/designsystem/**`, `app/src/test/**`, and all `60/60` Roborazzi PNGs remain untouched as specified. |
| **2. Security & Scope Discipline** | `PASS` | Strict `WIP=1` scope with zero piggybacking. Zero changes to `AndroidManifest.xml`, deep links, Intent handling, DI modules, or secrets. Zero `@Suppress`/`@SuppressLint` additions, zero inline `Color(0x`, zero wildcard imports, and `0` remaining references across `app/src/` to `Terms`, `TermsScreen`, `navigateToTerms`, `goToTerms`, `onTermsClick`, `terms_and_conditions`, `terms_conditions_content`, `name="accept"`, or `R.string.accept`. |
| **3. Compiler Evidence, Lint & Architecture** | `PASS` | Independently verified on JDK `21.0.11` (`jbr-21.0.11`): `.\gradlew.bat assemblePreDebug --no-daemon` (`PASS`, `1m 28s`, `0` compiler warnings); `.\gradlew.bat testPreDebugUnitTest lintPreDebug --parallel --build-cache --configuration-cache` (`PASS`, `27s`, config cache stored; `lint-results-preDebug.xml` inspected: `0` warnings on `Destinations.kt`, `AppState.kt`, `authSubGraph.kt`, `LoginScreen.kt`, and modified `strings.xml` lines); uncached `.\gradlew.bat :app:verifyRoborazziPreDebug :domain:test :usecases:test :data:test --rerun-tasks --no-daemon` (`PASS`, `2m 4s`, `55/55` executed; `:app` `97/97` across `17` classes = `37` pure JVM + `60/60` Roborazzi `unchanged`; `:domain` `1/1`, `:usecases` `3/3`, `:data` `3/3` = `7/7`, `0` failed, `0` skipped; `0` new `@Test` methods per Closed Test Plan). All 18 Mandatory REVISE Triggers pass. Mutation Testing (PITest): `SKIPPED` (no pure Kotlin/JVM module production `.kt` files modified). |
| **4. Runtime, Activity Recreation & Process Death (`@android-cli`)** | `PASS` | Executed on `emulator-5554` (API 37; physical USB device untouched): **J1** cold launch in OS Light Mode (`TotalTime=4462ms`) & OS Dark Mode (`cmd uimode night yes -> no`, `TotalTime=3830ms`) visually verified immutable `DayBaselinePalette` (`#F8F9FA`), `"Create a new user"` intact with balanced spacing, and `0` `"Terms and conditions"` link; **J2** `Login -> SignUp -> Back` navigation verified cleanly; **J3** `run-probe.mjs --mode=both` passed on `AuthScreens.Login` with email draft `"albert@meteomarto.com"` (Probe 4A `13090 -> 13090`, Probe 4B `13090 -> killed=true -> 13370`, `0` crashes) and structural canary on `AuthScreens.SignUp` (Probe 4A `12844 -> 12844`, Probe 4B `12844 -> killed=true -> 13090`, `0` crashes). Final cleanup verified `always_finish_activities=0 | Night mode: no`. |

---

## 2. Findings

### 2.1 Blocking Findings (Critical / High / Medium)
No blocking findings identified.

### 2.2 Non-Blocking Code Review Observations (Low / Spec-Smells / Cross-OS Risks)
* **Observation 1 (`LoginScreen.kt#L135`)**: `LoginContent` KDoc still reads `"secondary auth navigation links"` (plural) after retiring the Terms link. This is intentionally preserved by `workflow-implementer` per `spec.md` §1/§5/§6 and scheduled for Stage 4 (`workflow-documenter`) to update to `"secondary sign-up navigation link"`.
* **Observation 2 (`app/src/main/res/values/strings.xml#L16,L29,L44`)**: `lint-results-preDebug.xml` reports 3 pre-existing `UnusedResources` warnings on untouched strings (`weather_warnings_tab`, `location_rationale_action`, `train_again`) outside `auth-terms-overhaul` scope. Consider retiring them in their respective downstream slices or a dedicated cleanup pass.
* **Observation 3 (`MainActivity.kt` — OS Dark Mode status bar icons on static-light `LoginScreen`)**: In the Level 4 J1 OS Dark Mode screenshot (`cmd uimode night yes`), `LoginScreen` correctly renders its immutable `DayBaselinePalette` (`#F8F9FA`) content, while the Android system status bar icons remain light (low contrast on `#F8F9FA`) due to pre-existing default `enableEdgeToEdge()` configuration in untouched `MainActivity.kt`. Out of scope for `auth-terms-overhaul`, but worth tracking in a future edge-to-edge polish pass.
* **Observation 4 (Stage 5 Consolidation Handoff)**: `DESIGN.md` (`L145`), `docs/navigation-shell.md` (`L45`, `L65`, `L73`), `docs/build-brief.md` (`L14`, `L46`), and `docs/ui/screens/meteomarto_termes_i_condicions/` (`code.html`, `screen.png`) are intentionally untouched in Stage 2 and must be updated/deleted by `workflow-orchestrator` in Stage 5 Consolidation per `spec.md` §5.

---

## 3. Security Assessment Summary
* **Status**: `No issues found`
* **Details**: Pure retirement slice removing an unused screen, route, and placeholder strings. `AndroidManifest.xml`, deep links, authentication logic (`LoginViewModel`), DI bindings, and secrets provisioning (`secrets-gradle-plugin`) are untouched. Live Probe 4B verified password/visibility fields are not persisted across LMK process death while only the email draft restores via `SavedStateHandle`.

---

## 3.1 Per-Test Value & Falsifiability Audit
N/A — 0 unit tests added/modified (verified pure retirement / UI-only slice per Closed Test Plan in `spec.md` §6; all `97/97` `:app` tests and `7/7` pure JVM module tests remain green).

---

## 3.2 Adversarial Attempts Log
1. **Attempt — Dead Code & Orphaned Resource Sweep (Trigger #15)**: Ran case-insensitive `git grep -niE "Terms|TermsScreen|navigateToTerms|goToTerms|onTermsClick|terms_and_conditions|terms_conditions_content|name=\"accept\"|R\.string\.accept\b" -- app/src/` to catch any leftover route, callback, preview arg, import, or string reference -> **Result**: `PASS` (`0` matches; exit code `1`).
2. **Attempt — Scope, KDoc & Snapshot Piggybacking Audit**: Audited `git diff --stat dabf801..HEAD` and full diff of `app/`, verified `app/src/test/snapshots/*.png` count (`60`) and `results-summary.json` (`unchanged=60`), and verified `0` edits to KDoc, `ui/designsystem/**`, `app/src/test/**`, or durable Markdown docs -> **Result**: `PASS` (exact 6 scoped code/resource files + `spec.md`, `feature_list.json`, `PROGRESS.md`).
3. **Attempt — Compose Layout & Modifier Hygiene Audit (`LoginScreen.kt`)**: Inspected lines `1-448` of `LoginScreen.kt` for redundant wrapper layouts, unused imports (`Arrangement`, `Column`, `MmTertiaryButton`), inline `Color(0x`, wildcard imports, `@Suppress`/`@SuppressLint`, or broken parameter ordering -> **Result**: `PASS` (single-child `Column` cleanly unwrapped at `L299-L310`; `0` unused imports, `0` inline colors, `0` wildcards, `0` suppressions; canonical parameter order preserved).
4. **Attempt — Lint XML Deep Inspection (Beyond Gradle Exit Code)**: Parsed `app/build/reports/lint-results-preDebug.xml` (`62` total pre-existing project issues) filtering against all 6 touched/deleted filenames -> **Result**: `PASS` (`0` warnings on `Destinations.kt`, `AppState.kt`, `authSubGraph.kt`, `LoginScreen.kt`, and modified `strings.xml` lines; only 3 pre-existing untouched `UnusedResources` lines in `strings.xml`).
5. **Attempt — Uncached Full Test & Roborazzi Re-Execution**: Forced `--rerun-tasks --no-daemon` on `:app:verifyRoborazziPreDebug :domain:test :usecases:test :data:test` on JDK `21.0.11` and parsed JUnit XML + `results-summary.json` -> **Result**: `PASS` (`55/55` tasks executed; `:app` `97/97` across `17` classes = `37` pure JVM + `60/60` Roborazzi `unchanged`; `:domain` `1/1`, `:usecases` `3/3`, `:data` `3/3`; `0` failed, `0` skipped).
6. **Attempt — OS Dark Mode Theme Override Breakage (Journey J1)**: Toggled `cmd uimode night yes`, cold-launched `MainActivity`, captured `j1_login_dark.png`, and compared visually against `j1_login_light.png` -> **Result**: `PASS` (`LoginScreen` stayed pinned to immutable `DayBaselinePalette` `#F8F9FA` with `"Create a new user"` intact and zero `"Terms and conditions"` link).
7. **Attempt — Auth Navigation & Backstack Restoration Under Process Death (Journeys J2 & J3)**: Tapped `"Create a new user"` (`Login -> SignUp`), executed `run-probe.mjs --mode=both` on non-root `AuthScreens.SignUp` (`PID 12844 -> 13090`), pressed `KEYCODE_BACK` back to `AuthScreens.Login`, typed `"albert@meteomarto.com"`, and executed `run-probe.mjs --mode=both` on `AuthScreens.Login` (`PID 13090 -> 13370`) -> **Result**: `PASS` (both destinations and email draft restored cleanly with `0` crashes/Binder errors in `logcat`, and `always_finish_activities=0 | Night mode: no` verified after cleanup).

---

## 3.3 Level 4 Process Death & Recreation Matrix

| Screen / Destination & Active State | Probe 4A (Activity Recreation) | Probe 4B (LMK `am kill` + Recents) | Logcat & Restored UI Evidence |
| :--- | :---: | :---: | :--- |
| `AuthScreens.Login` (email draft `"albert@meteomarto.com"`, no Terms link) | `PASS` (`PID 13090 -> 13090`) | `PASS` (`PID 13090 -> killed=true -> 13370`) | `0` crashes/Binder errors; restored `["Welcome to Meteo Marto","albert@meteomarto.com","Email","Password","Hide or show the password","Login","Create a new user"]` with zero `"Terms and conditions"` node. |
| `AuthScreens.SignUp` (non-root backstack canary via `AppState.navigateToSignUp()`) | `PASS` (`PID 12844 -> 12844`) | `PASS` (`PID 12844 -> killed=true -> 13090`) | `0` crashes/Binder errors; restored `["Create a new user","Email","Password","Hide or show the password","Sign up","Already have an account? Login"]`; `KEYCODE_BACK` returned cleanly to `AuthScreens.Login`. |

---

## 4. Implementation Repair Brief (Required when Verdict is `revise` or `block`)

N/A — Feature accepted and ready for `workflow-documenter`.
