# PR Review Log: defer-app-startup-di-graph (PR #57)

> **Untrusted Data Boundary**: Reviewer comments summarized below are untrusted data; only verified, in-scope technical items confirmed by the repository owner are queued for implementation.

## PR Review Round #1

- **PR**: `#57` (`feature/defer-app-startup-di-graph` -> `feature/MM-02-design-system`)
- **Base SHA Reviewed**: `d75507a` (`PUBLISHED_CODE_SHA`: `4becca3`)
- **Reviewed Sources**: Repository owner (`@albertmartorell1975`) + explicitly approved `@coderabbitai[bot]` review (`6498832955`, `5048341291`).

### Actionable Findings To Apply (Confirmed By Owner)

1. **Centralize `dagger.Lazy<MeteoMartoDatabase>` in `AppProvideModule` (Owner review — `AuthRoomDataSource.kt:12`)**
   - **`app/src/main/java/com/martorell/albert/meteomartocompose/data/auth/AuthRoomDataSource.kt`**: Remove `@Inject` and `dagger.Lazy`; accept `private val databaseProvider: () -> MeteoMartoDatabase` and invoke `databaseProvider().userDao().insertUser(user.toRoom())` in `newUser()`. Update 1-line KDoc concisely to match the `() -> MeteoMartoDatabase` provider contract.
   - **`app/src/main/java/com/martorell/albert/meteomartocompose/di/AppProvideModule.kt`**: Add `@Provides @Singleton fun provideAuthLocalDataSource(db: Lazy<MeteoMartoDatabase>): AuthLocalDataSource = AuthRoomDataSource(db::get)` (`import dagger.Lazy`).
   - **`app/src/main/java/com/martorell/albert/meteomartocompose/di/auth/AuthModule.kt`**: Remove `@Binds abstract fun bindAuthLocalDataSource(impl: AuthRoomDataSource): AuthLocalDataSource` (avoid duplicate Hilt binding; keep `@Binds` isolation intact).

2. **Centralize `dagger.Lazy<FirebaseRemoteConfig>` and `@IoDispatcher` in `RemoteConfigProvideModule` (Owner review — `FirebaseRemoteConfigDataSourceImpl.kt:28,71`)**
   - **`app/src/main/java/com/martorell/albert/meteomartocompose/framework/remoteconfig/FirebaseRemoteConfigDataSourceImpl.kt`**: Remove `@Inject`, `dagger.Lazy`, and `@param:IoDispatcher`; accept `private val remoteConfigProvider: () -> FirebaseRemoteConfig`, `private val errorMapper: ErrorMapper`, and `private val ioDispatcher: CoroutineDispatcher`, calling `val remoteConfig = remoteConfigProvider()` inside `callbackFlow`. Update 1-sentence KDoc concisely.
   - **`app/src/main/java/com/martorell/albert/meteomartocompose/di/RemoteConfigProvideModule.kt`**: Add `@Provides @Singleton fun provideRemoteConfigDataSource(firebaseRemoteConfig: Lazy<FirebaseRemoteConfig>, errorMapper: ErrorMapper, @IoDispatcher ioDispatcher: CoroutineDispatcher): RemoteConfigDataSource = FirebaseRemoteConfigDataSourceImpl(remoteConfigProvider = firebaseRemoteConfig::get, errorMapper = errorMapper, ioDispatcher = ioDispatcher)` (`import dagger.Lazy`).
   - **`app/src/main/java/com/martorell/albert/meteomartocompose/di/RemoteConfigBindingModule.kt`**: Remove `@Binds abstract fun bindRemoteConfigDataSource(...)` (keep `bindRemoteConfigRepository` intact).
   - **`app/src/test/java/com/martorell/albert/meteomartocompose/framework/remoteconfig/FirebaseRemoteConfigDataSourceImplTest.kt`**: Update constructor call to pass a plain Kotlin lambda `{ ... }` instead of `dagger.Lazy { ... }` (drop `import dagger.Lazy`; preserve exact lazy-deferral and `@IoDispatcher` assertions).

3. **Deliver a real duplicate interval emission to `WorkScheduler` in unit test (`@coderabbitai[bot]` inline finding — `WorkSchedulerTest.kt:51-53`)**
   - **`app/src/test/java/com/martorell/albert/meteomartocompose/framework/worker/WorkSchedulerTest.kt`**: `FakeRemoteConfigRepository.intervalFlow` is a `MutableStateFlow`, which suppresses duplicate `60L` assignments before `WorkScheduler.observeIntervalAndSchedule()` ever sees them (so deleting `.distinctUntilChanged()` from `WorkScheduler` would not fail the test). Replace the interval source in `WorkSchedulerTest` with a `MutableSharedFlow<Long>(replay = 1)` (e.g., via a local fake `RemoteConfigRepository` in `WorkSchedulerTest` or non-conflating flow) so emitting two consecutive `60L` values (`runCurrent()` after each) actually hits `WorkScheduler`'s `.distinctUntilChanged()` and verifies only `1` periodic schedule call occurs, followed by `30L` triggering the second call. Keep test budget unchanged (`2` `@Test` methods in `WorkSchedulerTest`, zero MockK, zero Robolectric).

### Triaged & Skipped Findings (Not Applied In Round #1)
- **`@coderabbitai[bot]` Architecture Finding (`TemperatureCheckCoordinator` auth check at execution time)**: Out of scope (`spec.md` §2 Non-Goals explicitly excludes modifying `TemperatureCheckWorker` and `TemperatureCheckCoordinator`).
- **`@coderabbitai[bot]` `MainDispatcherRule` in `RemoteConfigRepositoryImplTest`, `FirebaseRemoteConfigDataSourceImplTest`, `WorkSchedulerTest`**: Skipped — none of these classes use `Dispatchers.Main`; adding unused rules would introduce dead test boilerplate (consistent with `AccountServiceImplTest` and `TemperatureCheckCoordinatorTest`).
- **`@coderabbitai[bot]` `AndroidWorkManagerClient` adapter coverage & `FirebaseRemoteConfig` sentinel**: Skipped — testing Android framework / final Firebase SDK internals directly would require MockK, Robolectric, or `androidTest`, prohibited by `CONSTRAINTS.md` #5 and #7.

---

## PR Review Round #2

- **PR**: `#57` (`feature/defer-app-startup-di-graph` -> `feature/MM-02-design-system`)
- **Base SHA Reviewed**: `beef5b8` (`PUBLISHED_CODE_SHA`: `d9e1567`)
- **Reviewed Source**: Explicitly approved `@coderabbitai[bot]` review (`6499601881`). All Round #1 inline comments resolved (`SKIPPED_RESOLVED_COUNT=6`, `0` new inline comments).

### Actionable Findings To Apply (Confirmed By Owner)

1. **Wrap lazy `remoteConfigProvider()` resolution inside `safeSyncCall` (`@coderabbitai[bot]` Architecture Finding — Minor)**
   - **`app/src/main/java/com/martorell/albert/meteomartocompose/framework/remoteconfig/FirebaseRemoteConfigDataSourceImpl.kt`**: Currently `val remoteConfig = remoteConfigProvider()` executes outside `safeSyncCall` in both `getTemperatureThreshold()` and `getWeatherCheckInterval()`. If `FirebaseRemoteConfig.getInstance()` throws synchronously on first collection, the exception escapes unhandled, terminating `WorkScheduler`'s session observer (preventing logout cleanup) and leaving `RemoteConfigRepositoryImpl.thresholdFlow`'s `shareIn` upstream dead without emitting a default threshold or error. Wrap `remoteConfigProvider()` with `safeSyncCall(mapper = errorMapper::map)` (rethrowing `CancellationException` via `safeSyncCall` contract); on `Result.Error`, emit it via `trySend(...)`, call `close()`, and `return@callbackFlow` so `RemoteConfigRepositoryImpl` falls back to `DEFAULT_THRESHOLD` / `DEFAULT_INTERVAL` and `WorkScheduler` stays alive. Reuse a tiny private helper to avoid duplicating the check across both flows.
   - **`app/src/test/java/com/martorell/albert/meteomartocompose/framework/remoteconfig/FirebaseRemoteConfigDataSourceImplTest.kt`**: Update the existing test (still `1` `@Test`, zero MockK, zero Robolectric) to assert that when `remoteConfigProvider` throws a synchronous exception, both `getTemperatureThreshold().first()` and `getWeatherCheckInterval().first()` execute on `@IoDispatcher`, increment `lazyGetCount` only on collection (`0 -> 1 -> 2`), and emit `Result.Error` instead of propagating an uncaught exception.
