# Progress Board

## Current State

- Repository root: `.` (base: `feature/MM-02-design-system` @ `4fff123`; active branch: `feature/city-startup-cache-first-loading` @ `b829edb`)
- Canonical verification gate: `./gradlew testPreDebugUnitTest lintPreDebug --parallel --build-cache --configuration-cache` (JDK 21)
- Design System visual gate: `./gradlew :app:verifyRoborazziPreDebug --no-daemon`
- Active / next ready feature: `city-startup-cache-first-loading` (`passing` — PR #59 Round #1 paused at `"implementer"` checkpoint @ `ee73ad2`)
- Open PRs / blockers: PR #59 (`city-startup-cache-first-loading` -> `feature/MM-02-design-system`) open, addressing CodeRabbit Round #1 (`observeCurrentCity()` during `isRefreshing`)
- Last verified: `2026-12-27 @ b829edb`

## Active Handoff

- Goal: Review PR #59 Round #1 fix (`ee73ad2` in `.worktrees/impl-city-startup-cache-first-loading`) before Stage 3 Validator (Fast Path eligible: Phase 3A `bug-hunt` + Phase 3B `qa-verify`).
- In-flight notes / pending decisions: `2` files (`+11`), `0` new `@Test` methods, `static-audit` PASS (`0` blockers, `0` warnings), `testPreDebugUnitTest lintPreDebug` PASS.
- Next step: Developer switches model & approves `"implementer"` checkpoint -> launch `workflow-validator`.

## Recent Milestones (Last 5 — Rolling FIFO)

| Date | Feature | Status / PR | SHA | Key Summary |
| :--- | :--- | :--- | :--- | :--- |
| `2026-12-27` | `city-startup-cache-first-loading` | `accepted (PR #59)` | `b829edb` | Cache-first SWR startup (`isRefreshing` + top `LinearProgressIndicator`), active Favorite FAB, deterministic `onLogOutClicked()` cancellation, deferred `ExtremeAlert`, `KEY_IS_NIGHT` `Initial` `NightPalette` continuity, and guarded `200ms` Splash exit fade-out (`133/133` tests, `72/72` Roborazzi, API 37 Level 4 + Probes 4A/4B, `0` new ANRs). |
| `2026-12-26` | `favorites-detail-hero-transition` | `merged (PR #58)` | `4fff123` | Added `SharedTransitionLayout` 4-anchor Hero container transform (`CONTAINER`, `TITLE`, `ICON`, `TEMPERATURE`) with `420ms` `FastOutSlowInEasing` sync, `FavoriteHeroKeys` duplicate-key guard, `RESUMED` double-tap guard, and `skipToLookaheadSize()` (`130/130` tests, `72/72` Roborazzi, API 37 Level 4 + Probes 4A/4B, `0` new ANRs). |
| `2026-12-24` | `defer-app-startup-di-graph` | `merged (PR #57)` | `3584df9` | Deferred `WorkScheduler`, `RemoteConfigRepositoryImpl` (`by lazy` + `SharingStarted.Lazily`), `FirebaseRemoteConfig` (`@IoDispatcher` + `safeSyncCall`), and `AuthRoomDataSource` off Main Thread; centralized `dagger.Lazy::get` in `*ProvideModule` & added `THRESHOLD_CHECK_TAG` logout cancellation (`129/129` tests, API 37 `10/10` cold starts + `6/6` Probes 4A/4B, `ANRS: 0`). |
| `2026-12-24` | `offload-firebase-auth-startup` | `merged (PR #56)` | `bb56a1a` | Added `di/Qualifiers.kt` (`@IoDispatcher`, `@ApplicationScope` on `Dispatchers.Default`), offloaded `AccountServiceImpl` via lazy `FirebaseAuthClientAdapter`, and scoped `WorkScheduler` `collectLatest` logout cancellation (`125/125` `:app` tests, `10/10` API 37 cold-start stress cycles + `6/6` Probes 4A/4B, `ANRS: 0`). |
| `2026-12-23` | `favorites-nocturnal-shell-theme` | `merged (PR #55)` | `8a9b03b` | Ambient nocturnal `FavoritesScreen` shell (`AMBIENT_DAY_NIGHT` + `KEY_IS_NIGHT` `SavedStateHandle`), elevated dark `FavoriteItem` cards, "Brisa i Boira" v2 motion, and Round #1 zero-flash `DetailContent.Initial` + live logout `isNight` reset (`122/122` tests, `72/72` Roborazzi, API 37 Level 4 + Probes 4A/4B). |
