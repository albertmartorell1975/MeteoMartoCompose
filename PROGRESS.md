# Progress Board

## Current State

- Repository root: `.` (base: `feature/MM-02-design-system` @ `4fff123`; active branch: `feature/city-startup-cache-first-loading`)
- Canonical verification gate: `./gradlew testPreDebugUnitTest lintPreDebug --parallel --build-cache --configuration-cache` (JDK 21)
- Design System visual gate: `./gradlew :app:verifyRoborazziPreDebug --no-daemon`
- Active / next ready feature: `city-startup-cache-first-loading` (`not_started`, paused at `"planner"` checkpoint awaiting `spec.md` approval)
- Open PRs / blockers: None (PR #58 `favorites-detail-hero-transition` merged into `feature/MM-02-design-system` @ `4fff123`)
- Last verified: `2026-12-26 @ 4fff123`

## Active Handoff

- Goal: `spec.md` finalized and approved (Option A non-blocking `LinearProgressIndicator`, active Favorite FAB, `onLogOutClicked()` job cancellation, 200 ms Splash exit fade-out, zero `values-night`/`isSystemInDarkTheme`); paused for chat model switch before Stage 2 (`workflow-implementer`).
- In-flight notes / pending decisions: `complexity: "medium"`, `UI Involved: yes`, 3 production files (`CityWeatherViewModel.kt`, `CityWeatherScreen.kt`, `MainActivity.kt`), 3 new pure JVM `@Test` methods, `72/72` Roborazzi preserved.
- Next step: Developer switches model and signals resume -> commit spec (done), create `.worktrees/impl-city-startup-cache-first-loading`, and launch `workflow-implementer`.

## Recent Milestones (Last 5 — Rolling FIFO)

| Date | Feature | Status / PR | SHA | Key Summary |
| :--- | :--- | :--- | :--- | :--- |
| `2026-12-26` | `favorites-detail-hero-transition` | `merged (PR #58)` | `4fff123` | Added `SharedTransitionLayout` 4-anchor Hero container transform (`CONTAINER`, `TITLE`, `ICON`, `TEMPERATURE`) with `420ms` `FastOutSlowInEasing` sync, `FavoriteHeroKeys` duplicate-key guard, `RESUMED` double-tap guard, and `skipToLookaheadSize()` (`130/130` tests, `72/72` Roborazzi, API 37 Level 4 + Probes 4A/4B, `0` new ANRs). |
| `2026-12-24` | `defer-app-startup-di-graph` | `merged (PR #57)` | `3584df9` | Deferred `WorkScheduler`, `RemoteConfigRepositoryImpl` (`by lazy` + `SharingStarted.Lazily`), `FirebaseRemoteConfig` (`@IoDispatcher` + `safeSyncCall`), and `AuthRoomDataSource` off Main Thread; centralized `dagger.Lazy::get` in `*ProvideModule` & added `THRESHOLD_CHECK_TAG` logout cancellation (`129/129` tests, API 37 `10/10` cold starts + `6/6` Probes 4A/4B, `ANRS: 0`). |
| `2026-12-24` | `offload-firebase-auth-startup` | `merged (PR #56)` | `bb56a1a` | Added `di/Qualifiers.kt` (`@IoDispatcher`, `@ApplicationScope` on `Dispatchers.Default`), offloaded `AccountServiceImpl` via lazy `FirebaseAuthClientAdapter`, and scoped `WorkScheduler` `collectLatest` logout cancellation (`125/125` `:app` tests, `10/10` API 37 cold-start stress cycles + `6/6` Probes 4A/4B, `ANRS: 0`). |
| `2026-12-23` | `favorites-nocturnal-shell-theme` | `merged (PR #55)` | `8a9b03b` | Ambient nocturnal `FavoritesScreen` shell (`AMBIENT_DAY_NIGHT` + `KEY_IS_NIGHT` `SavedStateHandle`), elevated dark `FavoriteItem` cards, "Brisa i Boira" v2 motion, and Round #1 zero-flash `DetailContent.Initial` + live logout `isNight` reset (`122/122` tests, `72/72` Roborazzi, API 37 Level 4 + Probes 4A/4B). |
| `2026-12-23` | `forecast-ux-and-screen-transitions` | `merged (PR #54)` | `1956960` | Gated forecast scroll, hoisted edge-to-edge `MmLoadingOverlay` (pointer + keyboard focus lock), unified `MmNavigation` (`NavigationSuiteType.None`), and tuned RTL "Brisa i Boira" transitions + `HighTemperatureAlert` `rememberSaveable` guard (`122/122` tests, `72/72` Roborazzi, API 37 Level 4 + Probes 4A/4B). |
