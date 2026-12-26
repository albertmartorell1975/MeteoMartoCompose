# Progress Board

## Current State

- Repository root: `.` (base: `feature/MM-02-design-system` @ `12cd337`; active branch: `feature/favorites-detail-hero-transition` @ `e41e8ca`)
- Canonical verification gate: `./gradlew testPreDebugUnitTest lintPreDebug --parallel --build-cache --configuration-cache` (JDK 21)
- Design System visual gate: `./gradlew :app:verifyRoborazziPreDebug --no-daemon`
- Active / next ready feature: `favorites-detail-hero-transition` (`accepted`, awaiting PR review/merge; next independent queued: `city-startup-cache-first-loading`)
- Open PRs / blockers: PR #58 (`favorites-detail-hero-transition` -> `feature/MM-02-design-system`) open, awaiting human review/merge
- Last verified: `2026-12-26 @ e41e8ca`

## Active Handoff

- Goal: Await human review/merge of PR #58 (`favorites-detail-hero-transition`), or start independent `city-startup-cache-first-loading`.
- In-flight notes / pending decisions: Validator accepted `0efd0e8` (code-tree parity `e41e8ca`) across all 4 levels (`130/130` tests, `72/72` Roborazzi, API 37 live Hero morph + predictive back + RTL + `200%` font scale + Probes 4A/4B).
- Next step: Review & merge `favorites-detail-hero-transition` PR (or run `review-fix`), or start independent `city-startup-cache-first-loading`.

## Recent Milestones (Last 5 — Rolling FIFO)

| Date | Feature | Status / PR | SHA | Key Summary |
| :--- | :--- | :--- | :--- | :--- |
| `2026-12-26` | `favorites-detail-hero-transition` | `accepted (PR #58)` | `e41e8ca` | Added `SharedTransitionLayout` 4-anchor Hero container transform (`CONTAINER`, `TITLE`, `ICON`, `TEMPERATURE`) with `420ms` `FastOutSlowInEasing` sync, `FavoriteHeroKeys` duplicate-key guard, `RESUMED` double-tap guard, and `skipToLookaheadSize()` (`130/130` tests, `72/72` Roborazzi, API 37 Level 4 + Probes 4A/4B, `0` new ANRs). |
| `2026-12-24` | `defer-app-startup-di-graph` | `merged (PR #57)` | `3584df9` | Deferred `WorkScheduler`, `RemoteConfigRepositoryImpl` (`by lazy` + `SharingStarted.Lazily`), `FirebaseRemoteConfig` (`@IoDispatcher` + `safeSyncCall`), and `AuthRoomDataSource` off Main Thread; centralized `dagger.Lazy::get` in `*ProvideModule` & added `THRESHOLD_CHECK_TAG` logout cancellation (`129/129` tests, API 37 `10/10` cold starts + `6/6` Probes 4A/4B, `ANRS: 0`). |
| `2026-12-24` | `offload-firebase-auth-startup` | `merged (PR #56)` | `bb56a1a` | Added `di/Qualifiers.kt` (`@IoDispatcher`, `@ApplicationScope` on `Dispatchers.Default`), offloaded `AccountServiceImpl` via lazy `FirebaseAuthClientAdapter`, and scoped `WorkScheduler` `collectLatest` logout cancellation (`125/125` `:app` tests, `10/10` API 37 cold-start stress cycles + `6/6` Probes 4A/4B, `ANRS: 0`). |
| `2026-12-23` | `favorites-nocturnal-shell-theme` | `merged (PR #55)` | `8a9b03b` | Ambient nocturnal `FavoritesScreen` shell (`AMBIENT_DAY_NIGHT` + `KEY_IS_NIGHT` `SavedStateHandle`), elevated dark `FavoriteItem` cards, "Brisa i Boira" v2 motion, and Round #1 zero-flash `DetailContent.Initial` + live logout `isNight` reset (`122/122` tests, `72/72` Roborazzi, API 37 Level 4 + Probes 4A/4B). |
| `2026-12-23` | `forecast-ux-and-screen-transitions` | `merged (PR #54)` | `1956960` | Gated forecast scroll, hoisted edge-to-edge `MmLoadingOverlay` (pointer + keyboard focus lock), unified `MmNavigation` (`NavigationSuiteType.None`), and tuned RTL "Brisa i Boira" transitions + `HighTemperatureAlert` `rememberSaveable` guard (`122/122` tests, `72/72` Roborazzi, API 37 Level 4 + Probes 4A/4B). |
