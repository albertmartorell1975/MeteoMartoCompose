# Validation Report: simplify-di-usecases-and-data-contracts

> 🟢 **Validator**: `[VALIDATOR · workflow-validator]`
> **Verdict**: `accept`
> **Reviewed SHA**: `2b1584e` (`2b1584e15865e2e1e3da6c2d527624f27fc4d626`)
> **Published Code SHA**: `691cf8b` *(byte-for-byte code-tree parity verified via `git diff --quiet 2b1584e 691cf8b -- ':!PROGRESS.md' ':!feature_list.json' ':!docs/'`)*
> **Mode**: `Full 4-Level` (Not Fast Path eligible: `complexity == "medium"`, rewires `SavedStateHandle` persistence)
> **Spec Contract**: `docs/features/simplify-di-usecases-and-data-contracts/spec.md`
> **Iteration**: 1

---

## 1. 4-Level Validation Matrix

| Validation Level | Status | Summary & Evidence |
| :--- | :---: | :--- |
| **1. Spec Contract, Behavior & Anti-Slop** | `PASS` | All 3 Acceptance Scenarios verified 1:1 against `spec.md`. Diff is net `-331` lines (`+87 / -418` across 36 files: 13 deleted, 1 renamed `R100`, 14 production modified, 8 test/fake modified). Zero dead symbols remain; `CityWeatherInteractors` (15 UseCases) and `LocationDao.cleanTable()` preserved; KDoc updated concisely on `SavedStateAuthEmailDraftStore`, `LoginViewModel`, `SignUpViewModel`, and `FavoritesViewModel` with zero broken symbol links or forbidden-zone bloat. |
| **2. Security & Scope Discipline** | `PASS` | Exact 36-file match with `spec.md` (`WIP=1`, zero Slice 3 `UserPreferences`/Auth UI edits, zero Compose/Design System/resource edits, zero Room schema/migration edits, zero protected-path edits). `SavedStateAuthEmailDraftStore` continues to exclude passwords and `isPasswordVisible` from `SavedStateHandle` (OWASP MASVS-STORAGE); `APIKeyInterceptor` preserves `BuildConfig.API_KEY_VALUE` injection with `@Singleton @Inject constructor()`. |
| **3. `static-audit`, Compiler/Tests, Architecture, Perf & Memory** | `PASS` | `static-audit.mjs` exits `0` (`BLOCKERS=0, WARNINGS=0, PRE_EXISTING_INFO=0, ROOM_MIGRATION_CHANGED=false`). Both mandatory scoped PITest targets (`:usecases:pitest` and `:data:pitest`) executed fresh with `--rerun-tasks` (`0` mutations, `0 SURVIVED`). Full `assemblePreDebug` (Hilt `SingletonComponent` + `ViewModelComponent`), `:domain:test`, `:data:test`, `:usecases:test`, `testPreDebugUnitTest`, `lintPreDebug` (0 errors/warnings on modified hunks), and forced `--rerun-tasks` on all 6 modified `*Test.kt` classes + `MeteoMartoDatabaseMigrationTest` all passed on JDK 21 (`0` new `@Test`s added). |
| **4. Runtime, Activity Recreation & Process Death** | `SKIPPED` | `SKIPPED (UI Involved: no / headless)`. Zero Compose UI, navigation, or resource files modified; Process Death restoration invariants on `FavoritesViewModel`, `LoginViewModel`, and `SignUpViewModel` verified via pure JVM `SavedStateHandle(mapOf(...))` cold-restoration tests in Level 3 (Trigger #18). |

---

## 2. Findings

### 2.1 Blocking Findings (Critical / High / Medium)
No blocking findings identified.

### 2.2 Code & Abstractions To Remove (Anti-Slop)
None — diff is minimal and proportionate (`+87 / -418`, net `-331` lines; 13 dead/single-use files removed).

### 2.3 Follow-ups, Spec-Smell Advisories & Non-Blocking Observations (Low / Out-of-Scope)
* **Pre-existing Data Layer Visibility (`Low`, out of scope)**: `CityRoomDataSource`, `CityWeatherRepositoryImpl`, and `LocationRoomDataImpl` remain `public` (pre-existing convention in `:app`); intentionally left untouched to avoid expanding Slice 2 scope.
* **Slice 3 Boundary Respected**: `UserPreferencesImpl`, `FndDesignSystemViewModel`, and Auth Compose UI consolidation remain cleanly deferred to Slice 3 (`simplify-auth-ui-and-speculative-scaling`).

---

## 3. Security Assessment Summary
* **Status**: `No issues found`
* **Details**: Zero `AndroidManifest.xml`, `Intent`, or `PendingIntent` changes. `APIKeyInterceptor` continues reading `BuildConfig.API_KEY_VALUE` (no hardcoded secrets). `LoginViewModel` and `SignUpViewModel` persist only `"auth_email_draft"` and `"auth_show_email_error"` via `SavedStateAuthEmailDraftStore`, explicitly excluding passwords and `isPasswordVisible` from `SavedStateHandle` and removing keys on `clear()`. `FavoritesViewModel` persists only a non-blank city key under `"favorites_pending_delete_city"` and explicitly removes it on dismiss/confirm/stale-target reconciliation.

---

## 3.1 Per-Test Value & Falsifiability Audit

All 6 modified `*Test.kt` files are pre-existing pure JVM tests mechanically updated for simplified constructors (`0` new `@Test` methods added; within strict test budget `<= 3/class`, `0` new total):

| `@Test` | Subject & Real Complexity | Production Line That Breaks If Inverted | Verdict |
| :--- | :--- | :--- | :---: |
| `MainViewModelTest` (2 tests) | Passive `StateFlow` startup & single-delivery buffered alert `Channel` | `MainViewModel.kt#L39-L49` (`userLoggedUseCase()` / `SharingStarted.Lazily`) | `KEEP` |
| `LoginViewModelTest` (3 tests) | Local validation, `SavedStateHandle` cold restoration, password non-persistence, single-flight login guard, error recovery | `LoginViewModel.kt#L68-L194`, `SavedStateAuthEmailDraftStore.kt#L20-L41` | `KEEP` |
| `SignUpViewModelTest` (3 tests) | Local validation, `SavedStateHandle` cold restoration, password non-persistence, single-flight sign-up guard, error recovery | `SignUpViewModel.kt#L68-L197`, `SavedStateAuthEmailDraftStore.kt#L20-L41` | `KEEP` |
| `FavoritesViewModelTest` (3 tests) | Passive Room stream filtering, `SavedStateHandle` Process Death restoration + blank pre-seeded key rejection + `remove<String>` cleanup, error retry without `WhileSubscribed` flicker | `FavoritesViewModel.kt#L48-L187` (`restorePendingDeleteCity`, `onDeleteCityRequested`, `clearPendingDeleteTarget`) | `KEEP` |
| `CityWeatherViewModelTest` & `CityWeatherOfflineFallbackTest` | Existing city forecast state machine, offline fallback, and `"cityName"` / logout-dialog `SavedStateHandle` invariants (updated only to remove deleted `IsCurrentCityFavoriteUseCase` arg) | `CityWeatherViewModel.kt` / `CityWeatherInteractors.kt` | `KEEP` |

---

## 3.2 Verification & Edge-Case Audit (SHA `2b1584e` -> Published `691cf8b`)

| Check / Adversarial Hypothesis Probed | Verification Type | Result | Concise Evidence |
| :--- | :---: | :---: | :--- |
| `static-audit.mjs --base feature/simplify-di-usecases-and-data-contracts` | `Executed` | `PASS` | `STATIC_AUDIT_STATUS=PASS`, `HEAD_SHA=2b1584e`, `FILES_AUDITED=23`, `ADDED_LINES=87`, `ADDED_TESTS=0`, `BLOCKERS=0`, `WARNINGS=0`, `PRE_EXISTING_INFO=0`, `PITEST_REQUIRED=true`, `SNAPSHOT_VISUAL_AUDIT_REQUIRED=0`, `ROOM_MIGRATION_CHANGED=false`. |
| `[Pass-1 Hypothesis 1]` **Hilt DI graph & `ViewModelComponent` `SavedStateHandle` injection / `@Singleton` `APIKeyInterceptor` / `LocationRoomDataImpl.kt` rename** | `Executed` | `PASS` | `assemblePreDebug` (`ASSEMBLE_EXIT=0`) + forced KSP/Hilt compilation (`hiltAggregateDepsPreDebug`, `hiltJavaCompilePreDebug`) succeeded; `APIKeyInterceptor.kt#L10-L11` declares `@Singleton @Inject constructor()`; `SavedStateAuthEmailDraftStore.kt#L16` is `public` `@Inject constructor(SavedStateHandle)`; `LocationRoomDataImpl.kt#L9` matches its filename (`R100`); workspace-wide `Select-String` scan confirmed `0` stale references to all 13 deleted symbols/methods. |
| `[Pass-1 Hypothesis 2]` **Process Death `SavedStateHandle` key, blank-value, cleanup & password non-persistence regressions on `FavoritesViewModel`, `LoginViewModel`, `SignUpViewModel`** | `Executed` | `PASS` | Verified `FavoritesViewModel.kt#L96-L118,L181-L187,L202` (`"favorites_pending_delete_city"`, `isBlank()` guard on save, `takeIf { it.isNotBlank() }` on restore, `remove<String>` on dismiss/confirm/reconcile) and `SavedStateAuthEmailDraftStore.kt#L16-L41` (`"auth_email_draft"`, `"auth_show_email_error"`, `remove` on `clear()`, zero password persistence); forced `--rerun-tasks` of `FavoritesViewModelTest`, `LoginViewModelTest`, `SignUpViewModelTest` passed (`MODIFIED_TESTS_EXIT=0`). |
| `[Pass-1 Hypothesis 3]` **Room v5 schema/migration invariance, transactional `refreshCity` & `LocationDao.cleanTable()` preservation** | `Executed` | `PASS` | Inspected `CityRoomDataSource.kt#L26-L54,L91` (`private suspend fun isEmpty()` actively called at L29 inside `db.withTransaction`), `CityDao.kt#L11-L61` (9 active queries preserved), `LocationDao.kt#L15-L16` (`cleanTable()` preserved and invoked by `LocationRoomDataImpl.kt#L20`), `ROOM_MIGRATION_CHANGED=false`, and forced `--rerun-tasks` of `MeteoMartoDatabaseMigrationTest` passed (`MODIFIED_TESTS_EXIT=0`). |
| `[Pass-1 Hypothesis 4]` **Mandatory Scoped PITest — `:usecases:pitest`** (`CityWeatherInteractors*`) | `Executed` | `PASS` | `.\gradlew.bat :usecases:pitest "-PpitestTargetClasses=com.martorell.albert.meteomartocompose.usecases.cityweather.CityWeatherInteractors*" --rerun-tasks --configuration-cache` -> `USECASES_PITEST_EXIT=0` (`Generated 0 mutations Killed 0 (100%)`, `Mutations with no coverage 0`; pure `@Inject constructor` data class container). |
| **Mandatory Scoped PITest — `:data:pitest`** (`CityWeatherRepository*,CityWeatherLocalDataSource*`) | `Executed` | `PASS` | `.\gradlew.bat :data:pitest "-PpitestTargetClasses=com.martorell.albert.meteomartocompose.data.city.repositories.CityWeatherRepository*,com.martorell.albert.meteomartocompose.data.city.sources.CityWeatherLocalDataSource*" --rerun-tasks --configuration-cache` -> `DATA_PITEST_EXIT=0` (`Created 0 mutation test units in pre scan`, `No mutations found`; pure Kotlin interfaces). |
| **Canonical `@compiler` Gate & Forced Re-run of Modified Tests** | `Executed` | `PASS` | `:domain:test :data:test :usecases:test testPreDebugUnitTest lintPreDebug --parallel --build-cache --configuration-cache` -> `GATE_EXIT=0`; forced `--rerun-tasks` on all 6 modified `*Test.kt` classes + `MeteoMartoDatabaseMigrationTest` -> `50/50 tasks executed`, `MODIFIED_TESTS_EXIT=0`; `lint-results-preDebug.xml` has `0` Error/Fatal issues and `0` warnings on modified hunks. |
| **Scope & Read-Only Worktree Integrity** | `Inspected` | `PASS` | `git diff --name-status` matches all 36 files in `spec.md` (13 `D`, 1 `R100`, 22 `M`). `git status --porcelain` is empty and `HEAD == 2b1584e15865e2e1e3da6c2d527624f27fc4d626`. |

---

## 3.3 Level 4 Process Death & Recreation Matrix

`SKIPPED (UI Involved: no / headless)` — No Compose screens, Design System components, navigation routes, or XML resources were modified. Process Death persistence invariants for `FavoritesViewModel`, `LoginViewModel`, and `SignUpViewModel` were verified via pure JVM `SavedStateHandle(mapOf(...))` cold-restoration unit tests in Level 3 (Trigger #18).
