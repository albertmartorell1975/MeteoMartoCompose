# Validation Report: defer-app-startup-di-graph

> 🟢 **Validator**: `[VALIDATOR · workflow-validator]`
> **Verdict**: `accept`
> **Reviewed SHA (`VALIDATED_SHA`)**: `6e2cb2f` (`6e2cb2f8c2f5d5eadfe07d21963c2f42039972e1`)
> **Published Code SHA (`PUBLISHED_CODE_SHA`)**: `4becca3` *(verified 100% code-tree parity with `6e2cb2f` via `git diff --quiet`)*
> **Mode**: `Full 4-Level` (`complexity: medium`, `UI Involved: yes`, Fast Path = `false`)
> **Spec Contract**: `docs/features/defer-app-startup-di-graph/spec.md`
> **Iteration**: 1

---

## 1. 4-Level Validation Matrix

| Validation Level | Status | Summary & Evidence |
| :--- | :---: | :--- |
| **1. Spec Contract, Behavior & Anti-Slop** | `PASS` | All 4 Acceptance Scenarios (`Given/When/Then`) satisfied with real logic and zero stubs: `MeteoMartoApp` keeps `HiltWorkerFactory` eager for on-demand `Configuration.Provider` safety while deferring `dagger.Lazy<WorkScheduler>` onto `@ApplicationScope`; `RemoteConfigRepositoryImpl.thresholdFlow` uses `by lazy` + `SharingStarted.Lazily, replay = 1`; `FirebaseRemoteConfigDataSourceImpl` defers `dagger.Lazy<FirebaseRemoteConfig>` inside `callbackFlow` and offloads both flows onto `@IoDispatcher` (`.flowOn(ioDispatcher)`); `AuthRoomDataSource` injects `dagger.Lazy<MeteoMartoDatabase>`; and `WorkScheduler` tags expedited one-time threshold checks with `THRESHOLD_CHECK_TAG` and cancels both `TemperatureCheckWorker.WORK_NAME` and `THRESHOLD_CHECK_TAG` on logout. Both documented minor spec adjustments (`@ApplicationScope` without redundant `@field:` in `MeteoMartoApp.kt` for Android Lint `FieldSiteTargetOnQualifierAnnotation`, and `@ApplicationContext`/`@ApplicationScope` directly on the secondary `@Inject constructor` in `WorkScheduler.kt` for Kotlin 2.2.20) were audited against KSP-generated Hilt factories/injectors and confirmed 100% accurate. Diff is minimal and proportionate (`8` files, `+495/-56` lines) with accurate concise English KDoc and zero forbidden-zone KDoc. |
| **2. Security & Scope Discipline** | `PASS` | Strict `WIP=1` scope (`8` files match `spec.md` §3 `Expected File Changes` 1:1; zero `AndroidManifest.xml`, Room schema, Compose UI, or Gradle mutations). Zero hardcoded secrets, zero credential/PII logging, zero Bundle secret exposure, and `WorkScheduler.cancelAllWork()` cancels both periodic unique work and tagged `THRESHOLD_CHECK_TAG` one-time requests on logout so pending threshold checks cannot run post-sign-out. |
| **3. `static-audit`, Compiler/Tests, Architecture, Perf & Memory** | `PASS` | `static-audit.mjs --base feature/defer-app-startup-di-graph` exited `0` (`BLOCKERS=0`, `WARNINGS=1`, `PRE_EXISTING_INFO=0`, `PITEST_REQUIRED=false`, `SNAPSHOT_VISUAL_AUDIT_REQUIRED=0`, `ROOM_MIGRATION_CHANGED=false`; sole warning `MEMORY_LEAK_CONTEXT_CUE` at `WorkScheduler.kt:120` verified as a benign `@ApplicationContext` false positive). Forced `--rerun-tasks` on `RemoteConfigRepositoryImplTest` (`1/1`), `FirebaseRemoteConfigDataSourceImplTest` (`1/1`), and `WorkSchedulerTest` (`2/2`) passed on JDK 21 (`50/50` tasks executed). Canonical `@compiler` gate (`testPreDebugUnitTest lintPreDebug --parallel --build-cache --configuration-cache`) passed on JDK 21 with `129/129` `:app` tests (`57` pure JVM + `72` Roborazzi) green and `0` Lint issues on all touched files in `lint-results-preDebug.xml`. KSP-generated Hilt factories/injectors directly inspected (`DoubleCheck.lazy` verified for `WorkScheduler`, `FirebaseRemoteConfig`, and `MeteoMartoDatabase`). Pure-JVM test budget respected (`4` net new `@Test`, `<= 2/class`, zero MockK, zero Robolectric). |
| **4. Runtime, Activity Recreation & Process Death** | `PASS` | Executed on `emulator-5554` (API 37) against `6e2cb2f` `app-pre-debug.apk`. `run-probe.mjs --mode=both` verified Probes 4A & 4B (`PID_AFTER != PID_BEFORE`, `CRASHES: 0`, `ANRS: 0`) across `CityWeatherScreen`, `FavoritesScreen`, and `LoginScreen` (with email draft `"probe@test.com"`). Aggressive cold-start stress testing (`10` cycles: `5` authenticated + `5` unauthenticated) completed with `0` crashes, `0` `ActivityManager:E` ANRs, `0` new DropBox `data_app_anr` entries (`FINAL_DROPBOX_ANR_COUNT=10`, delta `0`), `0` unauthenticated `[RemoteConfig] Starting threshold flow...` invocations, and `WorkScheduler`/`RemoteConfig` strictly on worker threads (`TID != Main PID`). Live SignUp + Logout -> Re-Login round-trip in `PID 15297` verified lazy Room `newUser()`, lazy first-time `RemoteConfig` startup on SignUp, off-main Logout cancellation, and instant `replay = 1` Re-Login with zero second RemoteConfig flow startup and zero duplicate collectors. Hygiene verified clean (`always_finish_activities=0 | Night mode: no`). |

---

## 2. Findings

### 2.1 Blocking Findings (Critical / High / Medium)
No blocking findings identified.

### 2.2 Code & Abstractions To Remove (Anti-Slop)
None — diff is minimal and proportionate.
- Verified co-located `internal interface TemperatureWorkClient` + `private class AndroidWorkManagerClient` in `WorkScheduler.kt`: matches the repository's established pure-JVM SDK testability precedent (`AccountServiceImpl.kt`, `LocationServerDataSourceImpl.kt`), avoids MockK/Robolectric (`CONSTRAINTS.md` #7), introduces zero extra files or Hilt `@Binds` boilerplate, and resolves `WorkManager.getInstance(context)` lazily per method call (never in `<init>`).

### 2.3 Follow-ups, Spec-Smell Advisories & Non-Blocking Observations (Low / Out-of-Scope)
1. **[Low · Pre-Existing Race (Phase 3A Carry-Forward)]** `RemoteConfigProvideModule.kt:45-47` calls `setDefaultsAsync(R.xml.remote_config_defaults)` asynchronously without awaiting completion before `FirebaseRemoteConfigDataSourceImpl.kt:34-40` performs its initial `remoteConfig.getDouble(TEMPERATURE_THRESHOLD_KEY)` read (existed identically prior to this diff; `RemoteConfigMapper` guards invalid/zero reads with `DEFAULT_THRESHOLD`). Out-of-scope (`RemoteConfigProvideModule.kt` is explicitly a Non-Goal).
2. **[Low · Runtime Note on `CityWeatherScreen` Probe 4B]** During `CityWeatherScreen` Probe 4B (`PID 12642 -> 13098` and `PID 13098 -> 13377`), `run-probe.mjs`'s immediate `UI_AFTER` capture observed the restored shell chrome (`"Meteo Marto"`, `"Tanca la sessió"`, `"Ciutat"`, `"Favorites"`) with the active `"Carregant"` state while GPS/OpenWeather fetched fresh weather (followed moments later by `"Horinouchi"` `9,0°C` verified via `android layout`). Expected current behavior prior to queued feature `city-startup-cache-first-loading`.

### 2.4 ⚠️ Runtime Anomalies (Pre-Existing / Out-of-Scope ANRs & Crashes)
**Zero (`0`) crashes and zero (`0`) new ANR / DropBox `data_app_anr` entries** occurred during all `6e2cb2f` Level 4 probes, stress cycles, and auth round-trips (`FINAL_DROPBOX_ANR_COUNT=10`, identical to pre-session baseline `10`).

In compliance with the **Zero-Silent-ANR Policy**, the `5` pre-existing `DROPBOX_PRE_EXISTING_ANRS` surfaced by `run-probe.mjs` on `emulator-5554` are documented transparently below:
- **Timestamps / PIDs**: `2026-12-24 10:36:08` (`PID=18589`), `10:36:32` (`PID=18699`), `10:37:37` (`PID=18846`), `10:48:47` (`PID=0`), `10:50:15` (`PID=20502`) — all recorded >5.5 hours prior to this Phase 3B session (`16:16`–`16:26`) on the earlier PR #56 APK during a degraded pre-reboot emulator state.
- **Subjects & Key Main-Thread Frames**: `FirebaseSessionsComponent.sessionConfigsDataStore`, `CoroutineScheduler.<init>`, `Choreographer.<init>`, and `androidx.compose.ui.text.SaversKt.<clinit>`.
- **Proof Out-of-Scope**: Every entry predates `6e2cb2f` installation and testing (`10:36`–`10:50` vs `16:16`–`16:26`) and contains `0` stack frames from `defer-app-startup-di-graph`. No further action required.

---

## 3. Security Assessment Summary
* **Status**: `No issues found`
* **Details**: Diff touches zero `AndroidManifest.xml` components, zero `Intent`/`PendingIntent` paths, zero Room `@Query` definitions, zero Gradle/dependency files, and zero network/TLS settings. Zero secrets or PII are logged or persisted in Bundles. `WorkScheduler.cancelAllWork()` closes the logout window by cancelling both periodic `TemperatureCheckWorker.WORK_NAME` and tagged one-time `THRESHOLD_CHECK_TAG` requests on sign-out, preventing stale background execution for a logged-out user.

---

## 3.1 Per-Test Value & Falsifiability Audit

| `@Test` | Subject & Real Complexity | Production Line That Breaks If Inverted | Verdict |
| :--- | :--- | :--- | :---: |
| `RemoteConfigRepositoryImplTest.thresholdFlow stays lazy until first subscriber then shares mapped updates with replay across subscribers` | Lazy initialization (`by lazy`), `SharingStarted.Lazily` single upstream subscription across multiple subscribers, `replay = 1` retention across unsubscribe, and `Result.Error` -> `DEFAULT_THRESHOLD` fallback | `RemoteConfigRepositoryImpl.kt#L25-L29` (reverting to eager `SharingStarted.Eagerly`, dropping `replay = 1`, or breaking `result.getOrNull()` mapping) | `KEEP` |
| `FirebaseRemoteConfigDataSourceImplTest.defers FirebaseRemoteConfig resolution until collection and resolves on ioDispatcher for threshold and interval flows` | Deferred `dagger.Lazy<FirebaseRemoteConfig>.get()` (zero `<init>` or flow-creation resolution) and `.flowOn(ioDispatcher)` offloading verified via `TrackingDispatcher` for both threshold and interval flows | `FirebaseRemoteConfigDataSourceImpl.kt#L32-L101` (eagerly resolving `firebaseRemoteConfig` in `<init>` or removing `.flowOn(ioDispatcher)` on either flow) | `KEEP` |
| `WorkSchedulerTest.authenticated session schedules unique periodic work and tagged expedited threshold checks while deduplicating intervals` | Session state transition (`false -> true`), `distinctUntilChanged` interval deduplication, unique periodic scheduling (`WORK_NAME`), and expedited one-time scheduling tagged with `THRESHOLD_CHECK_TAG` | `WorkScheduler.kt#L68-L110` (removing `distinctUntilChanged`, dropping `THRESHOLD_CHECK_TAG`, or inverting auth guard) | `KEEP` |
| `WorkSchedulerTest.logout cancels structured collectors and cancels both unique periodic work and tagged threshold checks without leaks across re-login` | Structured `coroutineScope` collector cancellation inside `collectLatest` on `true -> false`, dual cancellation (`WORK_NAME` + `THRESHOLD_CHECK_TAG`), and leak-free single-collector re-subscription on `false -> true` | `WorkScheduler.kt#L69-L90` (breaking `collectLatest`/`coroutineScope` teardown or omitting `THRESHOLD_CHECK_TAG` from `cancelAllWork()`) | `KEEP` |

*(Test budget check: `4` net new `@Test` methods total across `3` new test classes: `1` in `RemoteConfigRepositoryImplTest`, `1` in `FirebaseRemoteConfigDataSourceImplTest`, `2` in `WorkSchedulerTest`; `<= 2/class`, `<= 6/feature`; `0` MockK; `0` Robolectric; `0` KDoc in `*Test.kt`.)*

---

## 3.2 Verification & Edge-Case Audit (SHA `6e2cb2f`)

| Check / Mechanical Trace Probed | Verification Type | Result | Concise Evidence |
| :--- | :---: | :---: | :--- |
| `static-audit.mjs --base feature/defer-app-startup-di-graph` | `Executed` | `PASS` | `STATIC_AUDIT_STATUS=PASS`, `HEAD_SHA=6e2cb2f`, `FILES_AUDITED=8`, `ADDED_LINES=495`, `ADDED_TESTS=4`, `BLOCKERS=0`, `WARNINGS=1` (`WorkScheduler.kt:120` benign `@ApplicationContext`), `PRE_EXISTING_INFO=0`, `PITEST_REQUIRED=false`, `SNAPSHOT_VISUAL_AUDIT_REQUIRED=0`, `ROOM_MIGRATION_CHANGED=false` |
| `[Phase 3A · Trace 1 — Untouched-Caller Ripple Trace]` | `Inspected` | `PASS` | `HiltWorkerFactory` remains eager for `Configuration.Provider` with happens-before before `applicationScope.launch`; `AuthRoomDataSource` defers `MeteoMartoDatabase` via Dagger `Lazy` (`DoubleCheck` `@Singleton`); `RemoteConfigRepositoryImpl.thresholdFlow` (`by lazy` + `SharingStarted.Lazily, replay = 1`) preserves single-upstream replay semantics across `WorkScheduler`, `CityWeatherViewModel.startMonitoring()`, and `TemperatureCheckCoordinator.execute()` |
| `[Phase 3A · Trace 2 — SDK Callback & Failure-Path Trace]` | `Inspected` | `PASS` | `FirebaseRemoteConfigDataSourceImpl` resolves `firebaseRemoteConfig.get()`, reads, registers `ConfigUpdateListener`, and runs `awaitClose { registration.remove() }` on `@IoDispatcher` via `.flowOn(ioDispatcher)` with `safeSyncCall`; `WorkScheduler` cancels both `TemperatureCheckWorker.WORK_NAME` and `THRESHOLD_CHECK_TAG` on logout; `MEMORY_LEAK_CONTEXT_CUE` at `WorkScheduler.kt:120` verified benign (`@ApplicationContext`) |
| `[Phase 3A · Trace 3 — State/Data Continuity & Preview Trace]` | `Inspected` | `PASS` | `ROOM_MIGRATION_CHANGED=false`, zero Room/navigation/`SavedStateHandle`/UI/`@Preview` changes; session transitions (`out -> in -> out -> in`) stay leak-free |
| Generated Hilt KSP Graph Audit (`MeteoMartoApp_MembersInjector`, `WorkScheduler_Factory`, `FirebaseRemoteConfigDataSourceImpl_Factory`, `AuthRoomDataSource_Factory`) | `Inspected` | `PASS` | Confirmed `DoubleCheck.lazy(...)` on `workSchedulerProvider`, `firebaseRemoteConfigProvider`, and `dbProvider`; confirmed eager `workerFactoryProvider.get()`; confirmed `@QualifierMetadata` for `@ApplicationScope`, `@ApplicationContext`, and `@IoDispatcher` @ `6e2cb2f` |
| Forced `--rerun-tasks` (`RemoteConfigRepositoryImplTest`, `FirebaseRemoteConfigDataSourceImplTest`, `WorkSchedulerTest`, JDK 21) | `Executed` | `PASS` | `.\gradlew :app:testPreDebugUnitTest --tests "...RemoteConfigRepositoryImplTest" --tests "...FirebaseRemoteConfigDataSourceImplTest" --tests "...WorkSchedulerTest" --rerun-tasks --no-daemon`: `BUILD SUCCESSFUL in 1m 29s` (`50/50` tasks executed): `RemoteConfigRepositoryImplTest` `1/1` (`0.571s`), `FirebaseRemoteConfigDataSourceImplTest` `1/1` (`0.059s`), `WorkSchedulerTest` `2/2` (`0.068s`) @ `6e2cb2f` |
| Canonical `@compiler` gate (`testPreDebugUnitTest lintPreDebug`, JDK 21) | `Executed` | `PASS` | `.\gradlew testPreDebugUnitTest lintPreDebug --parallel --build-cache --configuration-cache --no-daemon`: `BUILD SUCCESSFUL in 55s`; `129/129` `:app` tests (`26` suites: `57` pure JVM + `72` Roborazzi) green; `0` Lint matches on all touched files in `lint-results-preDebug.xml` @ `6e2cb2f` |
| Scoped Mutation Testing (`PITEST_REQUIRED=false`) | `N/A` | `N/A` | `static-audit.mjs` reported `PITEST_REQUIRED=false` (`0` pure Kotlin/JVM `:domain`/`:usecases`/`:data` production files changed) |
| Roborazzi Visual Snapshot Audit (`SNAPSHOT_VISUAL_AUDIT_REQUIRED=0`) | `N/A` | `N/A` | `static-audit.mjs` reported `SNAPSHOT_VISUAL_AUDIT_REQUIRED=0` (`0` UI/snapshot files changed; `72/72` Roborazzi tests green) |
| Authenticated Cold-Start Stress (`5` cycles, API 37) | `Executed` | `PASS` | `5/5` back-to-back `am force-stop` + `am start` + rapid splash `tap`/`KEYCODE_BACK` bursts (`PIDs 13880, 14014, 14139, 14280, 14408`): `Displayed` `+888ms`–`+3s935ms`, `CRASHES: 0`, `LOGCAT_ANR: 0`, `DROPBOX_DELTA: 0`; single `[RemoteConfig] Starting threshold flow...` per process; all `WorkScheduler` & `RemoteConfig` logs on worker TIDs (`!= Main PID`) |
| Unauthenticated Cold-Start Stress (`5` cycles, API 37) | `Executed` | `PASS` | `5/5` back-to-back `am force-stop` + `am start` + rapid splash `tap`/`KEYCODE_BACK` bursts (`PIDs 14618, 14709, 14804, 14897, 14989`): `Displayed` `+566ms`–`+1s186ms`, `CRASHES: 0`, `LOGCAT_ANR: 0`, `DROPBOX_DELTA: 0`, **`TOTAL_RC_STARTS_UNAUTH=0`** (zero `FirebaseRemoteConfig` initialization on unauthenticated startup); `WorkScheduler` strictly on worker TIDs (`!= Main PID`) |
| Live SignUp + Logout -> Re-Login Round-Trip (`PID 15297`, API 37) | `Executed` | `PASS` | SignUp (`validator.di.1224@meteomarto.test`) lazily initialized Room (`AuthRoomDataSource.newUser()`), triggered `WorkScheduler` `isLoggedIn=true` (`TID 15339`), first-time `[RemoteConfig] Starting threshold flow...` (`TID 15339`), `THRESHOLD EMITTED` (`TID 15569`), and `Interval update: 15 min` (`TID 15340`) -> `CityWeatherScreen` (`Horinouchi`); live Logout emitted `isLoggedIn=false` (`TID 15335`) -> `LoginScreen`; live Re-Login in same `PID 15297` emitted `isLoggedIn=true` (`TID 15335`), replayed `THRESHOLD EMITTED: 30.0` (`TID 15335`) & `Interval update: 15 min` (`TID 15569`) exactly once each with `0` second RemoteConfig flow start and `0` crashes/ANRs |
| Read-Only Worktree & Emulator Hygiene Verification | `Executed` | `PASS` | `git rev-parse HEAD` == `6e2cb2f8c2f5d5eadfe07d21963c2f42039972e1`, `git status --porcelain` = `0` lines; `run-probe.mjs --reset-only --device=emulator-5554` confirmed `always_finish_activities=0 | Night mode: no`; `FINAL_DROPBOX_ANR_COUNT=10` (delta `0`) |

---

## 3.3 Level 4 Process Death & Recreation Matrix

| Screen / Destination & Active State | Probe 4A (Activity Recreation) | Probe 4B (LMK `am kill` + Recents) | Logcat & Restored UI Evidence |
| :--- | :---: | :---: | :--- |
| `DashboardScreens.CityForecast(null)` (`CityWeatherScreen`, authenticated session, `"Horinouchi"` `8,9°C`–`9,0°C`) | `PASS` | `PASS` | `run-probe.mjs`: Probe 4A `PID 12642 -> 12642` (`"Horinouchi"`, `"Ciutat"`, `"Favorites"` restored immediately); Probe 4B `PID 12642 -> killed=true -> 13098` & `13098 -> killed=true -> 13377` (`PID_AFTER != PID_BEFORE`, `CRASHES: 0`, `ANRS: 0`; shell chrome `"Meteo Marto"`, `"Tanca la sessió"`, `"Ciutat"`, `"Favorites"` + `"Carregant"` restored immediately, settling to `"Horinouchi"` `9,0°C` verified via `android layout`; logcat on `PID 13098` confirmed `WorkScheduler` on `TIDs 13129/13130/13136` and `RemoteConfig` on `TID 13170`, all `!= 13098`) |
| `DashboardScreens.Favorites` (`FavoritesScreen`, authenticated session, Room favorites `"Tokyo"` & `"Horinouchi"`) | `PASS` | `PASS` | `run-probe.mjs --mode=both`: Probe 4A `PID 13377 -> 13377`, Probe 4B `PID 13377 -> killed=true -> 13731` (`PID_AFTER != PID_BEFORE`); `CRASHES: 0`, `ANRS: 0`; `"Ciutats Favorites"`, `"Tokyo"` (`6,1°C`), and `"Horinouchi"` (`9,0°C`) restored cleanly across both probes |
| `AuthScreens.Login` (`LoginScreen` + email draft `"probe@test.com"`) | `PASS` | `PASS` | `run-probe.mjs --mode=both`: Probe 4A `PID 14989 -> 14989`, Probe 4B `PID 14989 -> killed=true -> 15297` (`PID_AFTER != PID_BEFORE`); `CRASHES: 0`, `ANRS: 0`; `"Benvingut a Meteo Marto"` & `"probe@test.com"` restored cleanly across both probes with `0` `RemoteConfig` invocations |

---

**VERDICT: ACCEPT**
