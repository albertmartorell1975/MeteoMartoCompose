# Validation Report: offload-firebase-auth-startup

> 🟢 **Validator**: `[VALIDATOR · workflow-validator]`
> **Verdict**: `accept`
> **Reviewed SHA (`VALIDATED_SHA`)**: `ceed48a` (`ceed48a5475a46f947a48840ffc50768bcbbff3e`)
> **Published Code SHA (`PUBLISHED_CODE_SHA`)**: `2f0837d` *(verified byte-for-byte code-tree parity with `ceed48a` via `git diff --quiet`)*
> **Mode**: `Full 4-Level` (`complexity: medium`, `UI Involved: yes`, Fast Path = `false`)
> **Spec Contract**: `docs/features/offload-firebase-auth-startup/spec.md`
> **Iteration**: 1

---

## 1. 4-Level Validation Matrix

| Validation Level | Status | Summary & Evidence |
| :--- | :---: | :--- |
| **1. Spec Contract, Behavior & Anti-Slop** | `PASS` | All 4 Acceptance Scenarios (`Given/When/Then`) satisfied with real logic and zero stubs: `@IoDispatcher` (`Dispatchers.IO`) injected into `AccountServiceImpl`, `authState` offloaded via `.flowOn(ioDispatcher)` (covering both `observeAuthState` and `awaitClose { unregister() }`), `hasUser()`/`singUp()`/`logIn()` wrapped in `withContext(ioDispatcher)` with `safeCall(mapper = authErrorMapper::map)` preserving `CancellationException` rethrow, `signOut()` intentionally kept synchronous, and `@ApplicationScope` switched from `Dispatchers.Main` to `Dispatchers.Default`. Diff is minimal and proportionate (`5` files, `+345/-20` lines); `FirebaseAuthClientAdapter` seam matches `LocationServerDataSourceImpl.kt` precedent. Concise English KDoc added on `@ApplicationScope`, `@IoDispatcher`, `AccountServiceImpl`, and `internal interface FirebaseAuthClientAdapter` with zero KDoc drift and zero forbidden-zone KDoc. |
| **2. Security & Scope Discipline** | `PASS` | Strict `WIP=1` scope (`5` files match `spec.md` §3 `Expected File Changes` 1:1; zero piggybacking, zero Manifest/Room/UI/Gradle mutations). Zero hardcoded secrets, zero credential/PII logging, zero Bundle secret exposure, and `Firebase.auth` resolved lazily per method call (never in constructors or `SavedStateHandle`). |
| **3. `static-audit`, Compiler/Tests, Architecture, Perf & Memory** | `PASS` | `static-audit.mjs --base feature/offload-firebase-auth-startup` exited `0` (`BLOCKERS=0`, `WARNINGS=0`, `PRE_EXISTING_INFO=0`, `PITEST_REQUIRED=false`, `SNAPSHOT_VISUAL_AUDIT_REQUIRED=0`, `ROOM_MIGRATION_CHANGED=false`). Forced `--rerun-tasks` on `AccountServiceImplTest` (`3/3`) and `MainViewModelTest` (`2/2`) passed on JDK 21 (`jbr-21.0.11`); canonical `@compiler` gate (`testPreDebugUnitTest lintPreDebug assemblePreDebug --parallel --build-cache --configuration-cache`) passed with `125/125` `:app` tests (`53` pure JVM + `72` Roborazzi) green, full Hilt DI graph verified, and `0` Lint issues on all 5 touched files in `lint-results-preDebug.xml`. Clean Architecture, Hilt structural module isolation (`object` `@Provides` vs `abstract class` `@Binds`), structured concurrency, Memory/Lifecycle safety (`awaitClose { unregister() }` on `ioDispatcher`), and Process Death (#18) all pass. Pure-JVM test budget respected (`3` net new `@Test`, `<= 3/class`, zero MockK, zero Robolectric). |
| **4. Runtime, Activity Recreation & Process Death** | `PASS` | Executed on `emulator-5554` (API 37) against `ceed48a` APK. `run-probe.mjs --mode=both` passed Probes 4A & 4B (`PID_AFTER != PID_BEFORE`, `CRASHES: 0`, `ANRS: 0`) across `LoginScreen` (with email draft `"probe@test.com"`), `CityWeatherScreen`, and `FavoritesScreen` (`Tokyo`, `Horinouchi`). Aggressive cold-start stress testing (`10` back-to-back `am force-stop` + `am start` + rapid splash `tap`/`KEYCODE_BACK` bursts: `5` unauthenticated + `5` authenticated) completed in `+1.60s`–`+2.25s` with `0` crashes, `0` `ActivityManager:E` ANRs, and `0` new DropBox `data_app_anr` entries; live logcat thread IDs proved `RemoteConfig` and `FirebaseAuth`/`WorkScheduler` executed strictly on background worker threads (`TID != Main PID`) across cold starts and live Logout -> Re-Login round-trip. Hygiene verified clean (`always_finish_activities=0`, `Night mode: no`). |

---

## 2. Findings

### 2.1 Blocking Findings (Critical / High / Medium)
No blocking findings identified.

### 2.2 Code & Abstractions To Remove (Anti-Slop)
None — diff is minimal and proportionate.
- Verified `FirebaseAuthClientAdapter` (`internal interface`) + `DefaultFirebaseAuthClientAdapter` (`private class`) co-located inside `AccountServiceImpl.kt`: directly mirrors the repository's established pure-JVM SDK testability precedent (`LocationServerDataSourceImpl.kt`), avoids MockK/Robolectric (`CONSTRAINTS.md` #7), introduces zero extra files or Hilt `@Binds` boilerplate, and enables deterministic `TrackingDispatcher` proof of `@IoDispatcher` offloading and `awaitClose` cleanup.

### 2.3 Follow-ups, Spec-Smell Advisories & Non-Blocking Observations (Low / Out-of-Scope)
1. **[Low · Pre-existing Visibility]** `AccountServiceImpl` remains `public` (`class AccountServiceImpl`), preserving its pre-diff visibility; `FirebaseAuthClientAdapter` is `internal` and `DefaultFirebaseAuthClientAdapter` is `private`. (Non-blocking; changing pre-existing class visibility is out-of-scope.)
2. **[Low · Out-of-Scope Follow-up]** Pre-existing untouched `WorkScheduler.kt:51-106` launches `observeIntervalAndSchedule()` and `observeThresholdAndTrigger()` directly on `@ApplicationScope` (`scope.launch`) inside `collectLatest`, so repeated `false -> true` session transitions within the same process can accumulate concurrent inner collectors until process exit. Unchanged by this diff (and out-of-scope per `spec.md` Non-Goals); worth tracking as a small future hardening slice.
3. **[Low · Runtime Note on `CityWeatherScreen` Probe 4B]** During `CityWeatherScreen` Probe 4B (`PID 5063 -> killed=true -> 5737`), `run-probe.mjs`'s 5-second `UI_AFTER` capture observed the active `"Carregant"` state while GPS/OpenWeather fetched fresh weather (followed ~2s later by `"Horinouchi"` `11,0°C` verified via `android layout`), which is expected current behavior prior to queued feature `city-startup-cache-first-loading`.

### 2.4 ⚠️ Runtime Anomalies (Pre-Existing / Out-of-Scope ANRs & Crashes)
No `FirebaseAuth` / `AccountServiceImpl` ANRs and `0` crashes occurred on `ceed48a` across all probes, stress cycles, and auth round-trips. In compliance with the **Zero-Silent-ANR Policy**, the following **pre-existing** and **degraded-emulator environment** DropBox `data_app_anr` entries observed on `emulator-5554` are reported transparently:

1. **Pre-Existing Baseline ANR from PR #55 (Root Cause Fixed by This PR)**
   - **Timestamp / PID**: `2026-12-23 15:28:26` | `PID=9488` (Crashlytics issue `01793ca05a5a28d7e1a5497d1ea0f175`)
   - **Subject**: `Input dispatching timed out (Application does not have a focused window).`
   - **Key Main-Thread Frame**: `AccountServiceImpl$authState$1.invokeSuspend(AccountServiceImpl.kt:24)` -> `FirebaseAuth.getInstance()` (from pre-fix PR #55 APK).
   - **Scope / Status**: Pre-existing baseline on `emulator-5554`; **eliminated by `ceed48a`**.
2. **Pre-Existing Pre-Fix Reproduction Attempt ANR**
   - **Timestamp / PID**: `2026-12-23 19:41:42` | `PID=16341`
   - **Subject**: `Input dispatching timed out (Application does not have a focused window).`
   - **Key Main-Thread Frame**: `FirebaseInitProvider.onCreate(FirebaseInitProvider.java:69)` -> `FirebaseApp.initializeApp` -> `ComponentDiscovery.instantiate` (`handleBindApplication` prior to `MeteoMartoApp.onCreate()`).
   - **Scope**: Pre-existing on `emulator-5554` prior to `ceed48a`.
3. **Degraded Pre-Reboot Emulator Environment ANRs (`2026-12-24 10:32:07` – `10:50:15`, Zero `AccountServiceImpl`/`FirebaseAuth` Frames)**
   - **Observed Entries** (`8` total while `emulator-5554` was running at `up 4h05m–4h30m`, `load average: 13.71–27.12`, `0% user + 181–450% kernel` guest CPU thrashing with `android.hardware.sensors-service.multihal` pegged at ~94% kernel, and newly `adb install -r`'d debug APK in `[status=run-from-apk]` verifying single Kotlin methods at `150–260ms`/method):
     - `2026-12-24 10:32:07` (`PID=18020`, `Foreground: No`, right after `adb install -r` prior to Phase 3B): `FirebaseInitProvider.onCreate` -> `FirebaseSessionsComponent.loadDataStoreSharedCounter` -> `System.loadLibrary` / `ZipFile$Source.initCEN`.
     - `2026-12-24 10:34:40` (`PID=18402`, launched during concurrent host Gradle compilation): `MeteoMartoApp.onCreate` -> `RemoteConfigRepositoryImpl.<init>(RemoteConfigRepositoryImpl.kt:26)` -> `MutableSharedFlow` (`243% CPU: 10% user + 232% kernel`).
     - `2026-12-24 10:35:05` (`PID=18464`): `androidx.startup.InitializationProvider.onCreate` -> `okhttp3.internal.platform.Platform.<clinit>`.
     - `2026-12-24 10:36:08` (`PID=18589`): `FirebaseInitProvider.onCreate` -> `FirebaseSessionsComponent.sessionConfigsDataStore` -> `CoroutineScope`.
     - `2026-12-24 10:36:32` (`PID=18699`): `FirebaseInitProvider.onCreate` -> `SettingsCacheImpl.<init>` -> `Dispatchers.<clinit>` (`DefaultScheduler.<init>`).
     - `2026-12-24 10:37:37` (`PID=18846`): `androidx.startup.InitializationProvider.onCreate` -> `ProfileInstallerInitializer.create` -> `Choreographer.getInstance`.
     - `2026-12-24 10:48:47` (`PID=0`) & `2026-12-24 10:50:15` (`PID=20502`): `Input dispatching timed out` during pre-reboot stress tap burst while `AndroidComposeView.<init>` -> `androidx.compose.ui.text.SaversKt.<clinit>` ran on the wedged `load average: 27` guest.
   - **Proof Out-of-Scope**: Exhaustive `dumpsys dropbox --print` search across all 2026-12-24 entries confirmed **`0` occurrences of `AccountServiceImpl` or `FirebaseAuth`**. Moreover, even during the degraded emulator runs (`PID 18969`, `19616`, `20041`, `20301`), logcat proved `firebase-auth-api` and `WorkScheduler`/`RemoteConfig` executed strictly on background worker threads (`TID 19037`, `19649`/`19650`, `20124`/`20125`, `20347`/`20348`) while `Main` was unblocked.
   - **Post-Recovery Verification**: After running standard ART post-install verification (`adb shell cmd package compile -m verify -f com.martorell.albert.meteomartocompose`) and rebooting the wedged emulator (`adb -s emulator-5554 reboot`), cold start dropped from `+1m58s` to **`+1.60s`–`+2.25s`** with **`0` new DropBox `data_app_anr` entries** and **`0` `ActivityManager:E` ANRs** across all 10 aggressive cold-start stress cycles, all 6 Probe 4A/4B runs, and the Logout -> Re-Login round-trip.
   - **Recommended Follow-up**: For developer/CI emulator hygiene, keep long-lived API 37 emulators rebooted when `sensors-service.multihal` wedges guest kernel CPU, and optionally consider deferring `RemoteConfigRepositoryImpl` `shareIn` (`SharingStarted.Lazily` vs `Eagerly`) only if real-device Perfetto startup traces show `RemoteConfigRepositoryImpl.<init>` overhead.

---

## 3. Security Assessment Summary
* **Status**: `No issues found`
* **Details**: Diff touches zero `AndroidManifest.xml` components, zero `Intent`/`PendingIntent` paths, zero Room queries, zero Gradle/dependency files, and zero network/TLS settings. `AccountServiceImpl` does not log email/password/token values, does not store auth state in `SavedStateHandle`/RAM singletons, and maps all non-cancellation SDK failures through `safeCall(mapper = authErrorMapper::map)` to typed `DomainError` values while rethrowing `CancellationException`.

---

## 3.1 Per-Test Value & Falsifiability Audit

| `@Test` | Subject & Real Complexity | Production Line That Breaks If Inverted | Verdict |
| :--- | :--- | :--- | :---: |
| `AccountServiceImplTest.authState resolves auth client and unregisters listener on ioDispatcher while emitting session transitions` | Coroutine dispatcher offloading (`.flowOn(ioDispatcher)`), reactive `callbackFlow` emissions (`false -> true -> false`), and `awaitClose` listener unregistration on `ioDispatcher` | `AccountServiceImpl.kt#L54-L61` (removing `.flowOn(ioDispatcher)` or `unregister()` inside `awaitClose`) | `KEEP` |
| `AccountServiceImplTest.hasUser runs on ioDispatcher without blocking caller dispatcher and reflects current user presence` | Non-blocking dispatch onto `ioDispatcher` (`CoroutineStart.UNDISPATCHED` caller check proving `hasCurrentUser()` is NOT invoked synchronously before `runCurrent()`) + `true`/`false` branches | `AccountServiceImpl.kt#L63-L65` (removing `withContext(ioDispatcher)` or inverting boolean) | `KEEP` |
| `AccountServiceImplTest.logIn and singUp run on ioDispatcher map errors via AuthErrorMapper and rethrow CancellationException` | Dispatcher offloading for both suspending auth mutations, `safeCall` + `AuthErrorMapper` (`IOException` -> `DomainError.Network.NoInternet`), `CancellationException` rethrow invariant, and synchronous `signOut()` delegation | `AccountServiceImpl.kt#L67-L83` (removing `withContext(ioDispatcher)`, swallowing `CancellationException`, or breaking `safeCall`/`signOut`) | `KEEP` |
| `MainViewModelTest.passive startup stays Loading until subscribed and delivers buffered alert temperature once` | Strengthened (`0` net new `@Test`): proves passive `SharingStarted.Lazily`, `MainUiState.Loading` held across suspended background `userLoggedUseCase()` (`CompletableDeferred`), conflated alert buffering during suspension, and one-shot delivery upon `Authenticated` | `MainViewModel.kt#L40-L53` (changing `SharingStarted.Lazily`, skipping `Loading`, or dropping buffered alerts) | `KEEP` |
| `MainViewModelTest.passive startup resolves Unauthenticated once without re-running on resubscription` | Pre-existing untouched `@Test` in modified file: verifies `Unauthenticated` branch and single execution across resubscription | `MainViewModel.kt#L40-L53` (re-executing `userLoggedUseCase()` on resubscription or inverting `isLoggedIn`) | `KEEP` |

*(Test budget check: `3` net new `@Test` methods total across feature, `3` in `AccountServiceImplTest` (`<= 3/class`), `2` in `MainViewModelTest` (`<= 3/class`); `0` MockK; `0` Robolectric; `0` KDoc in `*Test.kt`.)*

---

## 3.2 Verification & Edge-Case Audit (SHA `ceed48a` -> `2f0837d`)

| Check / Mechanical Trace Probed | Verification Type | Result | Concise Evidence |
| :--- | :---: | :---: | :--- |
| `static-audit.mjs --base feature/offload-firebase-auth-startup` | `Executed` | `PASS` | `STATIC_AUDIT_STATUS=PASS`, `HEAD_SHA=ceed48a`, `FILES_AUDITED=5`, `ADDED_LINES=345`, `ADDED_TESTS=3`, `BLOCKERS=0`, `WARNINGS=0`, `PRE_EXISTING_INFO=0`, `PITEST_REQUIRED=false`, `SNAPSHOT_VISUAL_AUDIT_REQUIRED=0`, `ROOM_MIGRATION_CHANGED=false` |
| `[Phase 3A · Trace 1 — Untouched-Caller Ripple Trace]` | `Inspected` | `PASS` | Verified all `@ApplicationScope` consumers (`WorkScheduler`, `RemoteConfigRepositoryImpl` -> `FirebaseRemoteConfigDataSourceImpl`) are non-UI and thread-safe on `Dispatchers.Default`; `MeteoMartoApp.onCreate()` completes Hilt injection before `WorkScheduler`; `AppProvideModule` (`@Singleton @IoDispatcher`) + `AuthModule` (`@Binds AccountServiceImpl`) wire cleanly; all `AccountService`/`AuthRepository` callers (`MainViewModel`, `LoginViewModel`, `SignUpViewModel`, `CityWeatherViewModel` sync `signOut()`) remain consistent |
| `[Phase 3A · Trace 2 — SDK Callback & Failure-Path Trace]` | `Inspected` | `PASS` | Verified `authState` `.flowOn(ioDispatcher)` runs both `observeAuthState` and `awaitClose { unregister() }` on `ioDispatcher`; `FirebaseAuth.getInstance()` uses thread-safe `ComponentRuntime` `Lazy` DCL; `hasUser()`/`singUp()`/`logIn()` preserve `CancellationException` rethrow via `safeCall` + `AuthErrorMapper`; `DefaultFirebaseAuthClientAdapter` resolves `Firebase.auth` lazily per call (never in constructor) |
| `[Phase 3A · Trace 3 — State/Data Continuity & Preview Trace]` | `Inspected` | `PASS` | Verified `MainViewModel` (`SharingStarted.Lazily`) preserves in-flight `hasUser()` and conflated alerts across recreation; `AccountServiceImpl` holds zero mutable RAM session state across Process Death; `SavedStateHandle`, Compose UI, `@Preview`, Room (`v5`), and `AndroidManifest.xml` untouched (`0` files) |
| Forced `--rerun-tasks` (`AccountServiceImplTest` + `MainViewModelTest`, JDK 21) | `Executed` | `PASS` | `.\gradlew.bat :app:testPreDebugUnitTest --tests "...AccountServiceImplTest" --tests "...MainViewModelTest" --rerun-tasks` (`50/50` tasks executed): `AccountServiceImplTest` `3/3` passed (`0.189s`), `MainViewModelTest` `2/2` passed (`0.074s`) @ `ceed48a` |
| Canonical `@compiler` gate + `assemblePreDebug` (JDK 21) | `Executed` | `PASS` | `.\gradlew.bat testPreDebugUnitTest lintPreDebug assemblePreDebug --parallel --build-cache --configuration-cache`: `BUILD SUCCESSFUL` (`125/125` `:app` tests green: `53` pure JVM + `72` Roborazzi; Hilt DI graph verified; `0` Lint matches on all 5 touched files in `lint-results-preDebug.xml`) @ `ceed48a` |
| Scoped Mutation Testing (`PITEST_REQUIRED=false`) | `N/A` | `N/A` | `static-audit.mjs` reported `PITEST_REQUIRED=false` (`0` pure Kotlin/JVM `:domain`/`:usecases`/`:data` production files changed) |
| Roborazzi Visual Snapshot Audit (`SNAPSHOT_VISUAL_AUDIT_REQUIRED=0`) | `N/A` | `N/A` | `static-audit.mjs` reported `SNAPSHOT_VISUAL_AUDIT_REQUIRED=0` (`0` UI/snapshot files changed; `72/72` Roborazzi tests green) |
| Aggressive Unauthenticated Cold-Start ANR Stress (`5` cycles, API 37) | `Executed` | `PASS` | `5/5` back-to-back `am force-stop` + `am start` + 4x splash `tap`/`KEYCODE_BACK` bursts (`PIDs 4505, 4652, 4792, 4925, 5063`): `Displayed` `+1.73s`–`+2.25s`, `CRASHES: 0`, `LOGCAT_ANR: 0`, `NEW_DROPBOX: 0`; `RemoteConfig` + `WorkScheduler` auth ran strictly on worker TIDs (`!= Main PID`) |
| Aggressive Authenticated Cold-Start ANR Stress (`5` cycles, API 37) | `Executed` | `PASS` | `5/5` back-to-back `am force-stop` + `am start` + 4x splash `tap`/`KEYCODE_BACK` bursts (`PIDs 6216, 6366, 6516, 6668, 6845`): `Displayed` `+1.60s`–`+2.03s`, `CRASHES: 0`, `LOGCAT_ANR: 0`, `NEW_DROPBOX: 0`; `WorkScheduler` logged-in auth transition, `THRESHOLD EMITTED`, and `Interval update` ran strictly on worker TIDs (`!= Main PID`) |
| Live SignUp + Logout -> Re-Login Round-Trip (API 37) | `Executed` | `PASS` | Disposable Firebase Auth session (`validator.probe.1224@meteomarto.test`) registered via `SignUpScreen` -> `CityWeatherScreen` (`Horinouchi`, `11,0°C`) -> live Logout (`Tanca la sessió`) emitted logged-out transition on worker `TID 6885` and routed to `LoginScreen` -> Re-Login emitted logged-in transition on worker `TID 6886` and restored `CityWeatherScreen` with `0` crashes and `0` new DropBox ANRs |
| Read-Only Worktree & Emulator Hygiene Verification | `Executed` | `PASS` | `git rev-parse HEAD` == `ceed48a5475a46f947a48840ffc50768bcbbff3e`, `git status --porcelain` = `0` lines; `run-probe.mjs --reset-only --device=emulator-5554` confirmed `always_finish_activities=0 | Night mode: no` |

---

## 3.3 Level 4 Process Death & Recreation Matrix

| Screen / Destination & Active State | Probe 4A (Activity Recreation) | Probe 4B (LMK `am kill` + Recents) | Logcat & Restored UI Evidence |
| :--- | :---: | :---: | :--- |
| `AuthScreens.Login` (`LoginScreen` + email draft `"probe@test.com"`) | `PASS` | `PASS` | `run-probe.mjs --mode=both`: Probe 4A `PID 3151 -> 3151`, Probe 4B `PID 3151 -> killed=true -> 4363` (`PID_AFTER != PID_BEFORE`); `CRASHES: 0`, `ANRS: 0`; `"Benvingut a Meteo Marto"` & `"probe@test.com"` restored cleanly across both probes |
| `DashboardScreens.CityForecast(null)` (`CityWeatherScreen`, authenticated session, `"Horinouchi"` `11,0°C`) | `PASS` | `PASS` | `run-probe.mjs --mode=both`: Probe 4A `PID 5063 -> 5063` (`"Horinouchi"`, `"Actualitza la previsió"` restored immediately), Probe 4B `PID 5063 -> killed=true -> 5737` (`PID_AFTER != PID_BEFORE`, `CRASHES: 0`, `ANRS: 0`; SplashScreen resolved `MainUiState.Authenticated` off-main into `CityWeatherScreen` `"Carregant"` -> `"Horinouchi"` `11,0°C` verified via `android layout` on `PID 5737`) |
| `DashboardScreens.Favorites` (`FavoritesScreen`, authenticated session, persisted Room favorites `"Tokyo"` & `"Horinouchi"`) | `PASS` | `PASS` | `run-probe.mjs --mode=both`: Probe 4A `PID 5737 -> 5737`, Probe 4B `PID 5737 -> killed=true -> 6078` (`PID_AFTER != PID_BEFORE`); `CRASHES: 0`, `ANRS: 0`; `"Ciutats Favorites"`, `"Tokyo"` (`6,1°C`), and `"Horinouchi"` (`11,0°C`) restored cleanly across both probes |

---

**VERDICT: ACCEPT**


---

## PR Review Round #1 Re-Validation (PR #56)

> 🟢 **Validator**: `[VALIDATOR · workflow-validator]`
> **Verdict**: `accept`
> **Reviewed SHA (`VALIDATED_SHA`)**: `0679936` (`067993673487581789eedb813873c11d71c869e7`)
> **Published Code SHA (`PUBLISHED_CODE_SHA`)**: `afc4491` *(verified byte-for-byte code-tree parity with `0679936` via `git diff --quiet`)*
> **Mode**: `Fast Path` (`review-fix` Round #1 — zero navigation/routes, zero persistable state, zero Room migrations, zero visual UI layouts; prior Level 4 & Roborazzi verified `Executed`/`PASS` on `ceed48a` -> `2f0837d`)
> **Spec Contract**: `docs/features/offload-firebase-auth-startup/spec.md`
> **PR Review Brief**: `docs/features/offload-firebase-auth-startup/validator/pr-review.md` (`## PR Review Round #1`)

### Round #1 Verification & Edge-Case Audit (`0679936` -> `afc4491`)

| Check / Mechanical Trace Probed | Verification Type | Result | Concise Evidence |
| :--- | :---: | :---: | :--- |
| `static-audit.mjs --base feature/offload-firebase-auth-startup` | `Executed` | `PASS` | `STATIC_AUDIT_STATUS=PASS`, `HEAD_SHA=0679936`, `FILES_AUDITED=4`, `ADDED_LINES=52`, `ADDED_TESTS=0`, `BLOCKERS=0`, `WARNINGS=0`, `PRE_EXISTING_INFO=0`, `PITEST_REQUIRED=false`, `SNAPSHOT_VISUAL_AUDIT_REQUIRED=0`, `ROOM_MIGRATION_CHANGED=false` |
| `[Phase 3A · Trace 1 — Untouched-Caller Ripple Trace]` | `Inspected` | `PASS` | `@ApplicationScope` & `@IoDispatcher` in `Qualifiers.kt` keep identical package (`com.martorell.albert.meteomartocompose.di`), visibility, `@Qualifier`, and `BINARY` retention; all 4 consumers (`AppProvideModule`, `AccountServiceImpl`, `RemoteConfigRepositoryImpl`, `WorkScheduler`) and all `WorkScheduler` callers (`MeteoMartoApp`, `cancelAllWork`) verified consistent |
| `[Phase 3A · Trace 2 — SDK Callback & Failure-Path Trace]` | `Inspected` | `PASS` | `WorkScheduler.kt:52-68` `coroutineScope` inside `collectLatest` cancels and joins both session collectors (invoking `FirebaseRemoteConfigDataSourceImpl` `awaitClose { registration.remove() }`) strictly before `else { cancelAllWork() }`; remote config flows catch/map errors safely via `safeSyncCall`; `FakeFirebaseAuthClientAdapter.observeAuthState` synchronously emits initial `currentUserPresent` matching `FirebaseAuth.addAuthStateListener` |
| `[Phase 3A · Trace 3 — State/Data Continuity & Preview Trace]` | `Inspected` | `PASS` | Room / `SavedStateHandle` / Compose UI / `@Preview` untouched; repeated `false -> true -> false -> true` auth transitions on stateless `WorkScheduler` cleanly tear down and re-subscribe once with zero collector/listener accumulation |
| Forced `--rerun-tasks` (`AccountServiceImplTest` + `MainViewModelTest`, JDK 21) | `Executed` | `PASS` | `50/50` tasks executed: `AccountServiceImplTest` `3/3` passed (`0.492s`), `MainViewModelTest` `2/2` passed (`0.115s`) @ `0679936` |
| Canonical `@compiler` gate + `assemblePreDebug` (JDK 21) | `Executed` | `PASS` | `BUILD SUCCESSFUL` (`125/125` `:app` tests green: `53` pure JVM + `72` Roborazzi; Hilt DI graph verified with `Qualifiers.kt`; `0` Lint issues on `Qualifiers.kt`, `AppProvideModule.kt`, `WorkScheduler.kt`, `AccountServiceImplTest.kt` in `lint-results-preDebug.xml`) @ `0679936` |
| Level 4 Runtime & Roborazzi (Fast Path) | `N/A` | `PASS` | Carried forward from `ceed48a` -> `2f0837d` (`Executed`, `PASS` on API 37 emulator with `CRASHES: 0`, `ANRS: 0`); Round #1 touches zero navigation, persistable state, Room, or UI layout files |

### Round #1 Findings Resolved
1. **`di/AppProvideModule.kt` -> `di/Qualifiers.kt`** *(Owner comment `5045634522`)*: Extracted `@ApplicationScope` and `@IoDispatcher` to dedicated `Qualifiers.kt` in the same package (`di`) with concise KDoc.
2. **`framework/worker/WorkScheduler.kt`** *(CodeRabbit Architecture Finding + Inline #2, owner opt-in)*: Structured `observeIntervalAndSchedule()` and `observeThresholdAndTrigger()` as `private suspend fun`s under `coroutineScope { launch { ... }; launch { ... } }` inside `collectLatest`, closing the multi-threaded `Dispatchers.Default` logout interleaving race and preventing collector accumulation.
3. **`data/auth/AccountServiceImplTest.kt`** *(CodeRabbit Inline #1, owner opt-in)*: `FakeFirebaseAuthClientAdapter.observeAuthState` synchronously emits initial `currentUserPresent` on registration, asserted in Test 1 (`0` net new `@Test`).
4. **CI Gitleaks False Positive**: Added `.gitleaksignore` for the false-positive logcat fingerprints from commits `6cff41a` and `f381578`, and rephrased the report lines.

*(Non-blocking `Low` note: pre-existing `WorkScheduler.kt:101-104,112` enqueues anonymous one-time `TemperatureCheckWorker` while `cancelAllWork()` calls `cancelUniqueWork` — unchanged and out-of-scope for Round #1.)*

**ROUND #1 VERDICT: ACCEPT**
