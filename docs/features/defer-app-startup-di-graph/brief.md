# Feature Brief: defer-app-startup-di-graph

## Problem Observed & Root Cause
During PR #56 (`offload-firebase-auth-startup`) Level 4 cold-start stress testing under heavy emulator load (`emulator-5554`, API 37) and confirmed in Firebase Crashlytics (`time=60m`), `MeteoMartoApp.onCreate()` triggered an ANR stack pointing to `RemoteConfigRepositoryImpl.<init>(RemoteConfigRepositoryImpl.kt:26)` on the main thread during `super.onCreate()` Hilt field injection.

Root cause in the startup DI graph:
1. `MeteoMartoApp` eagerly injects `@Inject internal lateinit var workScheduler: WorkScheduler` on the main thread inside `super.onCreate()`.
2. Eagerly instantiating `WorkScheduler` forces Hilt to synchronously construct the entire transitive dependency chain on the main thread before `MainActivity.onCreate()` even runs:
   - `RemoteConfigRepositoryImpl.<init>` (which eagerly executes `shareIn(scope, SharingStarted.Eagerly, replay = 1)` during construction)
   - `RemoteConfigProvideModule.provideFirebaseRemoteConfig()` (`FirebaseRemoteConfig.getInstance()`, `setConfigSettingsAsync`, `setDefaultsAsync`, `fetchAndActivate`)
   - `AuthRepositoryImpl` -> `AuthRoomDataSource` -> `MeteoMartoDatabase` (`Room.databaseBuilder(...)`)

## Goal & Expected User-Visible Behavior
- Remove eager `WorkScheduler` / `RemoteConfigRepositoryImpl` / `FirebaseRemoteConfig.getInstance()` / `MeteoMartoDatabase` construction from the main thread during `MeteoMartoApp.onCreate()`.
- Defer `WorkScheduler` resolution via `dagger.Lazy<WorkScheduler>` (or `@ApplicationScope` startup initialization off the main thread) while preserving `Configuration.Provider` (`HiltWorkerFactory`) safety and session-reactive WorkManager scheduling.
- Evaluate switching `RemoteConfigRepositoryImpl.thresholdFlow` or deferring its initialization cleanly without losing live threshold/interval updates for `WorkScheduler` and `CityWeatherViewModel`.
- Tag threshold-triggered one-time `TemperatureCheckWorker` requests in `WorkScheduler.observeThresholdAndTrigger()` (`THRESHOLD_CHECK_TAG`) and cancel them in `WorkScheduler.cancelAllWork()` via `cancelAllWorkByTag(THRESHOLD_CHECK_TAG)` so a pending one-time check cannot fire after logout (PR #56 CodeRabbit Round #2 & Phase 3A follow-up).
- Verify with pure JVM tests (`<= 3/class`, zero MockK/Robolectric) and Level 4 API 37 cold-start + Probe 4A/4B verification (`ANRS: 0`, `CRASHES: 0`).

## Technical Context & Complexity Note
- **Depends on:** `offload-firebase-auth-startup` (PR #56, which already moved `@ApplicationScope` to `Dispatchers.Default`, offloaded `FirebaseAuth`, and scoped `WorkScheduler`'s `collectLatest` session collectors).
- **Planner note on `complexity`:** Assess carefully (`medium` expected, with `UI Involved: yes` for Level 4 cold-start & Process Death verification on API 37). Check `Configuration.Provider` (`HiltWorkerFactory`) interaction with `WorkManager` initialization in `MeteoMartoApp`.
