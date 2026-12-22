# Validation Report: simplify-auth-ui-and-speculative-scaling

> 🟢 **Validator**: `[VALIDATOR · workflow-validator]`
> **Verdict**: `accept`
> **Published Code SHA**: `1c163c2` *(parity-verified against Validated Origin SHA `2b1586b` / `2b1586b6854bc27c15f07acf2271dd11bd0890f3`)*
> **Mode**: `Full 4-Level` (`UI Involved: yes`, `complexity: medium`, touches root `Navigation.kt`, `MeteoMartoComposeLayout.kt`, `DesignSystem.kt`, `LoginScreen.kt`, `SignUpScreen.kt`)
> **Spec Contract**: `docs/features/simplify-auth-ui-and-speculative-scaling/spec.md`
> **Iteration**: `1`

---

## 1. 4-Level Validation Matrix

| Validation Level | Status (`PASS` / `FAIL` / `SKIPPED` / `FAST-PATH`) | Summary & Evidence |
| :--- | :---: | :--- |
| **1. Spec Contract, Behavior & Anti-Slop** | `PASS` | All 3 `Given/When/Then` Acceptance Scenarios verified with real logic and zero stubs. Net `-296` LOC (`+300 / -596`) across the exact 13 planned files (`4` deleted, `9` modified, `0` created). `AuthFormContent` uses flat primitive/`@StringRes`/callback parameters with zero speculative wrapper DTOs. Public signatures (`LoginScreen`, `LoginContent`, `SignUpScreen`, `SignUpContent`) and all 6 Auth `@Preview`s preserved. KDoc accurately updated on `AuthFormContent`, `MeteoMartoTheme`, `MeteoMartoComposeLayout`, and `Navigation` with zero forbidden-zone bloat. |
| **2. Security & Scope Discipline** | `PASS` | Strict `WIP=1` scope: exact 13 files matching `spec.md` §3, zero edits to ViewModels, Room, `strings.xml`, Roborazzi snapshots, or `.agents/skills/`. Zero dangling references to `UserPreferences`, `UserPreferencesImpl`, `FndDesignSystemViewModel`, `FndDensityProvider`, or `datastore` across code, resources, ProGuard, or Gradle files. `SavedStateAuthEmailDraftStore` invariant verified in both unit tests and live LMK process death (email draft + email error persisted; raw password & visibility flag never stored in Bundle). |
| **3. `static-audit`, Compiler/Tests, Architecture, Perf & Memory** | `PASS` | `static-audit.mjs` `PASS` (`0` blockers, `0` warnings, `38` pre-existing info outside hunks, `PITEST_REQUIRED=false`, `SNAPSHOT_VISUAL_AUDIT_REQUIRED=0`, `ROOM_MIGRATION_CHANGED=false`). Forced `--rerun-tasks` JVM tests + `lintPreDebug` + `:domain:test` + `:data:test` + `:usecases:test` (`131/131` total: `2` domain, `5` data, `3` usecases, `49` app JVM, `72` Roborazzi) all `PASS`. `:app:verifyRoborazziPreDebug --no-daemon` passed `72/72` with zero PNG diffs. Compose Perf & Memory lenses clean (removing `FndDensityProvider` eliminates per-composition `Density(...)` allocation and root `FndDesignSystemViewModel` DataStore flow). |
| **4. Runtime, Activity Recreation & Process Death** | `PASS` | Verified on `emulator-5554` (`API 37`) across all 5 screens (`LoginScreen`, `SignUpScreen`, `CityForecast(null)`, `Favorites`, `FavoritesDetail`) with Probes 4A & 4B (`PID_AFTER != PID_BEFORE`, `0` crashes), 0px vertical layout jump measured via `android layout` bounds on both Auth screens, native OS `font_scale=2.0` rendering verified without crash/overlap, visual inspection of 4 captured screenshots via `read_file`, and final `--reset-only` hygiene confirmed (`always_finish_activities=0`, `Night mode: no`, `font_scale=1.0`). |

---

## 2. Findings

### 2.1 Blocking Findings (Critical / High / Medium)
No blocking findings identified.

### 2.2 Code & Abstractions To Remove (Anti-Slop)
None — diff is minimal and proportionate (`-296` net LOC across 13 files, removing 4 unused speculative files and ~180 lines of duplicated Compose layout without adding wrapper DTOs or speculative helpers).

### 2.3 Follow-ups, Spec-Smell Advisories & Non-Blocking Observations (Low / Out-of-Scope)
* **[Low / Non-Blocking] Single-file visibility tightening opportunity (`AuthFormSupport.kt`)**: Now that `LoginContent` and `SignUpContent` both delegate to `internal fun AuthFormContent(...)`, the pre-existing helpers `internal class FocusBlurTracker` (`AuthFormSupport.kt:254`) and `internal fun AuthFieldSupportingText` (`AuthFormSupport.kt:277`) are referenced exclusively inside `AuthFormSupport.kt` and could be narrowed from `internal` to `private` in a future cleanup if desired. Left untouched here because they were pre-existing `internal` symbols and out of blocking scope.
* **[Operational Note — Level 4 `CityForecast` Cold-Restore Timing]**: During Probe 4B on `DashboardScreens.CityForecast(null)`, `run-probe.mjs` captured the immediate cold-start transient loading state (`"Carregant"`, `0` crashes, `PID 25411 -> 25771`) right after LMK process restart; a follow-up UI check ~2s later on the exact same restored PID (`25771`) confirmed full settlement onto `"Girona"` (`lleugerament ennuvolat`, `12,3°C`) with zero crashes.

---

## 3. Security Assessment Summary
* **Status**: `No issues found`
* **Details**: No `AndroidManifest.xml`, exported component, Intent, deep-link, network, or secret changes in diff. Removing `androidx-datastore-preferences` reduces attack surface and dependency footprint with zero residual DataStore references in code, XML backup rules, or ProGuard. `SavedStateAuthEmailDraftStore` (`LoginViewModel` / `SignUpViewModel`) persists strictly `auth_email_draft` and `auth_show_email_error` while keeping raw passwords and `isPasswordVisible` strictly in memory — corroborated both by pure-JVM tests (`LoginViewModelTest`, `SignUpViewModelTest`) and live LMK Process Death probes (`PID 26461 -> 26936` on Login, `PID 26936 -> 27274` on SignUp).

---

## 3.1 Per-Test Value & Falsifiability Audit
N/A — 0 unit tests added/modified (`spec.md` §6 Closed Test Plan budget: `0` new `@Test` methods; all `131/131` existing tests executed and passed).

---

## 3.2 Verification & Edge-Case Audit (SHA `2b1586b` -> Published Code SHA `1c163c2`)

| Check / Adversarial Hypothesis Probed | Verification Type (`Executed` / `Inspected` / `Inferred` / `Pending`) | Result | Concise Evidence |
| :--- | :---: | :---: | :--- |
| `static-audit.mjs --base feature/simplify-auth-ui-and-speculative-scaling` | `Executed` | `PASS` | `0 blockers, 0 warnings, 38 pre-existing info, PITEST_REQUIRED=false, SNAPSHOT_VISUAL_AUDIT_REQUIRED=0, ROOM_MIGRATION_CHANGED=false @ 2b1586b` |
| `[Pass-1 Hypothesis 1] Behavioral drift or subtle regression between LoginContent and SignUpContent after extracting AuthFormContent (labels, IME Next/Done when invalid/loading, focus/blur tracking, error layout jump)` | `Executed` | `PASS` | Inspected `AuthFormSupport.kt`, `LoginScreen.kt`, `SignUpScreen.kt`, `LoginViewModel.kt`, `SignUpViewModel.kt` line-by-line + executed live emulator journeys on both screens: distinct Catalan titles/CTAs, IME `Next` moves focus to password, IME `Done` hides keyboard and triggers ViewModel validation without submitting invalid input, and `android layout` confirmed `0px` vertical jump on Password `[63,1107][1017,1323]` & Primary CTA `[63,1365][1017,1491]` when inline errors appear. |
| `[Pass-1 Hypothesis 2] Dangling Hilt DI bindings, orphaned DataStore/UserPreferences/FndDensityProvider references, or Roborazzi golden snapshot regressions (incl. 2.0x Large Font previews)` | `Executed` | `PASS` | Repo-wide `git grep` across `app/`, `data/`, `domain/`, `usecases/`, `gradle/`, `res/`, `proguard-rules.pro` confirmed `0` non-preview references; empty `preferences/` dirs removed; `:app:verifyRoborazziPreDebug --no-daemon` passed `72/72` with `0` PNG diffs; native OS `font_scale=2.0` on `emulator-5554` scaled `"Temperatura: 12,3°C"` height from `49px` to `86px` cleanly with `0` crashes. |
| `[Pass-1 Hypothesis 3] Auth Process Death restoration & OWASP MASVS-STORAGE password/visibility non-persistence invariant + FocusBlurTracker cold-restore reset safety` | `Executed` | `PASS` | Forced `--rerun-tasks` on `LoginViewModelTest` & `SignUpViewModelTest` (`PASS`) + live Probe 4B LMK kills (`Login`: `PID 26461 -> 26936`; `SignUp`: `PID 26936 -> 27274`): restored active route + email draft (`"invalid"` / `"badsignup"`) + inline email error while clearing password `"123"` and resetting visibility toggle; `FocusBlurTracker` reset to `hasBeenFocused=false` avoided spurious blur overrides on cold restore. |
| `[Pass-1 Hypothesis 4] Root NavigationShell / MeteoMartoComposeLayout theme & atmospheric backdrop double-rendering or missing-binding crash after removing FndDesignSystemViewModel` | `Inspected` | `PASS` | Verified `Navigation.kt:60,155-165` and `AuthFormSupport.kt:86-92`: Auth routes use `ShellPaletteSource.STATIC_DAY_BASELINE` so `NavigationShell` skips `MmAtmosphericBackdrop` while `AuthFormContent` renders it once; authenticated routes (`CityForecast`, `Favorites`, `FavoritesDetail`) cold-launched and survived Probes 4A/4B with `0` crashes. |
| Scoped `@compiler` (`testPreDebugUnitTest`, `lintPreDebug`, `:domain:test`, `:data:test`, `:usecases:test`) & forced `--rerun-tasks` | `Executed` | `PASS` | JDK 21: `BUILD SUCCESSFUL`; forced `--rerun-tasks` executed on `LoginViewModelTest`, `SignUpViewModelTest`, `MainViewModelTest`, `AppShellStateTest`, `WeatherThemePaletteTest`, `DesignSystemResourcesTest` (`131/131` total: `2` domain, `5` data, `3` usecases, `49` app JVM, `72` Roborazzi); Lint XML confirmed `0` errors/warnings on modified hunks. |
| Visual inspection of Auth screen captures (`login_default.png`, `login_error.png`, `signup_default.png`, `signup_error.png`) | `Inspected` | `PASS` | Saved strictly outside repo under scratch dir and inspected via `read_file`: clean `DayBaselinePalette` backdrop, crisp Roboto Flex typography, red error borders & supporting texts with identical vertical coordinates, clear password visibility toggle icon, proper edge-to-edge dark system bar contrast, zero clipping. |
| Read-only worktree integrity & code-tree parity (`git status --porcelain`, `HEAD`, `git diff --quiet 2b1586b 1c163c2`) | `Executed` | `PASS` | Pre/post-Validator worktree clean at `2b1586b`; consolidated atomic commits `de2fb83` -> `f8192a1` -> `1c163c2` verified byte-identical to `2b1586b` (`PARITY_EXIT=0`). |

---

## 3.3 Level 4 Process Death & Recreation Matrix

| Screen / Destination & Active State | Probe 4A (Activity Recreation) | Probe 4B (LMK `am kill` + Recents) | Logcat & Restored UI Evidence |
| :--- | :---: | :---: | :--- |
| `AuthScreens.Login` (`email="invalid"`, `password="123"`, `showEmailError=true`, `isPasswordVisible=true`) | `PASS` (`PID 26461 -> 26461`) | `PASS` (`PID 26461 -> 26936`) | `0` crashes. Probe 4A preserved in-memory VM state; Probe 4B restored `"Benvingut a Meteo Marto"`, `"invalid"`, `"Format de correu electrònic no vàlid"` and cleanly cleared `"123"` & `"La contrasenya és massa curta"`. `0px` vertical jump verified (`[63,1107][1017,1323]`, `[63,1365][1017,1491]`). |
| `AuthScreens.SignUp` (non-root auth route; `email="badsignup"`, `password="123"`, `showEmailError=true`, `isPasswordVisible=true`) | `PASS` (`PID 26936 -> 26936`) | `PASS` (`PID 26936 -> 27274`) | `0` crashes. Probe 4B restored directly onto `SignUpScreen` (`"Crea un compte nou"`, `"Registra't"`), preserved `"badsignup"` + `"Format de correu electrònic no vàlid"`, and cleared `"123"` & password error. `0px` vertical jump verified. |
| `DashboardScreens.CityForecast(null)` (`Girona`, `lleugerament ennuvolat`, `12,3°C`) | `PASS` (`PID 25411 -> 25411`) | `PASS` (`PID 25411 -> 25771`, settled) | `0` crashes. Probe 4A restored `"Girona"` immediately; Probe 4B cold-restarted on `PID 25771` (`"Carregant"` -> settled cleanly onto `"Girona"`, `"Temperatura: 12,3°C"`, `"Meteo Marto"`, bottom tabs intact). |
| `DashboardScreens.Favorites` (`Ciutats Favorites` list with `Girona` card) | `PASS` (`PID 25771 -> 25771`) | `PASS` (`PID 25771 -> 26179`) | `0` crashes. Both Probe 4A and Probe 4B restored `"Ciutats Favorites"` with `"Girona"` (`12,3°C`) card and selected `Favorites` tab intact. |
| `DashboardScreens.CityForecast(cityName="Girona")` (`FavoritesDetail`, non-root detail route + `font_scale=2.0` check) | `PASS` (`PID 26179 -> 26179`) | `PASS` (`PID 26179 -> 26461`) | `0` crashes. Both Probe 4A and Probe 4B restored `"Temps de la ciutat"` (`Enrere` back nav + `"Girona"`, `12,3°C`) via `SavedStateHandle` `"cityName"` + Room SSOT. Native `font_scale=2.0` scaled text bounds cleanly (`49px -> 86px`) with zero overlap, then restored to `1.0`. |

*Hygiene cleanup executed:* `node .agents/skills/workflow-validator/scripts/run-probe.mjs --reset-only --device=emulator-5554` -> `always_finish_activities=0 | Night mode: no`, `font_scale=1.0`, emulator left open.

---

## 4. Implementation Repair Brief
N/A — Verdict is `accept`.
