# Progress Board

## Current State

- Repository root: `.` (base: `feature/MM-02-design-system` @ `12cd337`; active branch: `feature/favorites-detail-hero-transition`)
- Canonical verification gate: `./gradlew testPreDebugUnitTest lintPreDebug --parallel --build-cache --configuration-cache` (JDK 21)
- Design System visual gate: `./gradlew :app:verifyRoborazziPreDebug --no-daemon`
- Active feature: `favorites-detail-hero-transition` (`complexity: medium`, `spec.md` ready for planner checkpoint review; queued: `city-startup-cache-first-loading`)
- Open PRs / blockers: None (PR #57 merged into `feature/MM-02-design-system`)
- Last verified: `2026-12-24 @ 12cd337`

## Active Handoff

- Goal: Human checkpoint review of `docs/features/favorites-detail-hero-transition/spec.md`, then launch `workflow-implementer` in `.worktrees/impl-favorites-detail-hero-transition`.
- In-flight notes / pending decisions: `spec.md` specifies a 4-anchor `SharedTransitionLayout` container transform (`CONTAINER`, `TITLE`, `ICON`, `TEMPERATURE`) wrapped inside `MmNavigation` with `420ms` `FastOutSlowInEasing` sync, zero new dependencies, and zero Roborazzi snapshot churn (`72/72` preserved).
- Next step: Approve `docs/features/favorites-detail-hero-transition/spec.md` to proceed to Stage 2 (`workflow-implementer`, checkpoint configured after `planner` and `implementer`).

## Recent Milestones (Last 5 — Rolling FIFO)

| Date | Feature | Status / PR | SHA | Key Summary |
| :--- | :--- | :--- | :--- | :--- |
| `2026-12-24` | `defer-app-startup-di-graph` | `merged (PR #57)` | `3584df9` | Deferred `WorkScheduler`, `RemoteConfigRepositoryImpl` (`by lazy` + `SharingStarted.Lazily`), `FirebaseRemoteConfig` (`@IoDispatcher` + `safeSyncCall`), and `AuthRoomDataSource` off Main Thread; centralized `dagger.Lazy::get` in `*ProvideModule` & added `THRESHOLD_CHECK_TAG` logout cancellation (`129/129` tests, API 37 `10/10` cold starts + `6/6` Probes 4A/4B, `ANRS: 0`). |
| `2026-12-24` | `offload-firebase-auth-startup` | `merged (PR #56)` | `bb56a1a` | Added `di/Qualifiers.kt` (`@IoDispatcher`, `@ApplicationScope` on `Dispatchers.Default`), offloaded `AccountServiceImpl` via lazy `FirebaseAuthClientAdapter`, and scoped `WorkScheduler` `collectLatest` logout cancellation (`125/125` `:app` tests, `10/10` API 37 cold-start stress cycles + `6/6` Probes 4A/4B, `ANRS: 0`). |
| `2026-12-23` | `favorites-nocturnal-shell-theme` | `merged (PR #55)` | `8a9b03b` | Ambient nocturnal `FavoritesScreen` shell (`AMBIENT_DAY_NIGHT` + `KEY_IS_NIGHT` `SavedStateHandle`), elevated dark `FavoriteItem` cards, "Brisa i Boira" v2 motion, and Round #1 zero-flash `DetailContent.Initial` + live logout `isNight` reset (`122/122` tests, `72/72` Roborazzi, API 37 Level 4 + Probes 4A/4B). |
| `2026-12-23` | `forecast-ux-and-screen-transitions` | `merged (PR #54)` | `1956960` | Gated forecast scroll, hoisted edge-to-edge `MmLoadingOverlay` (pointer + keyboard focus lock), unified `MmNavigation` (`NavigationSuiteType.None`), and tuned RTL "Brisa i Boira" transitions + `HighTemperatureAlert` `rememberSaveable` guard (`122/122` tests, `72/72` Roborazzi, API 37 Level 4 + Probes 4A/4B). |
| `2026-12-22` | `simplify-auth-ui-and-speculative-scaling` | `merged (PR #53)` | `d881c59` | Extracted shared `AuthFormContent` into `AuthFormSupport.kt` and removed unused `UserPreferences`/`FndDesignSystemViewModel`/`FndDensityProvider` + `androidx-datastore-preferences` (`+300/-596`, `131/131` tests, `72/72` Roborazzi, API 37 Probes 4A/4B across 5 screens). |
