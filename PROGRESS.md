# Progress Board

## Current State

- Repository root: `.` (base: `feature/MM-02-design-system` @ `38f0444`, active branch: `feature/defer-app-startup-di-graph`)
- Canonical verification gate: `./gradlew testPreDebugUnitTest lintPreDebug --parallel --build-cache --configuration-cache` (JDK 21)
- Design System visual gate: `./gradlew :app:verifyRoborazziPreDebug --no-daemon`
- Active / next ready feature: `defer-app-startup-di-graph` (`in_progress`, `complexity: medium`, Stage 2 Implementer running in `.worktrees/impl-defer-app-startup-di-graph`)
- Open PRs / blockers: None (PR #56 merged into `feature/MM-02-design-system`)
- Last verified: `2026-12-24 @ 38f0444`

## Active Handoff

- Goal: Review and approve `docs/features/defer-app-startup-di-graph/spec.md` (`require_review_after: ["planner", "implementer"]`) before Stage 2 Implementer runs in `.worktrees/impl-defer-app-startup-di-graph`.
- In-flight notes / pending decisions: Single-PR slice (`5` `:app` prod files + `3` pure-JVM test files, `4` `@Test`s) deferring `WorkScheduler`, `RemoteConfigRepositoryImpl`, `FirebaseRemoteConfig`, and `AuthRoomDataSource` off Main Thread while adding `THRESHOLD_CHECK_TAG` logout cancellation.
- Next step: Approve `spec.md` (Implementer: `Medium`/`High`; Validator: **`High`** with full Level 4 API 37 probes & DropBox ANR check).

## Recent Milestones (Last 5 — Rolling FIFO)

| Date | Feature | Status / PR | SHA | Key Summary |
| :--- | :--- | :--- | :--- | :--- |
| `2026-12-24` | `offload-firebase-auth-startup` | `merged (PR #56)` | `bb56a1a` | Added `di/Qualifiers.kt` (`@IoDispatcher`, `@ApplicationScope` on `Dispatchers.Default`), offloaded `AccountServiceImpl` via lazy `FirebaseAuthClientAdapter`, and scoped `WorkScheduler` `collectLatest` logout cancellation (`125/125` `:app` tests, `10/10` API 37 cold-start stress cycles + `6/6` Probes 4A/4B, `ANRS: 0`). |
| `2026-12-23` | `favorites-nocturnal-shell-theme` | `merged (PR #55)` | `8a9b03b` | Ambient nocturnal `FavoritesScreen` shell (`AMBIENT_DAY_NIGHT` + `KEY_IS_NIGHT` `SavedStateHandle`), elevated dark `FavoriteItem` cards, "Brisa i Boira" v2 motion, and Round #1 zero-flash `DetailContent.Initial` + live logout `isNight` reset (`122/122` tests, `72/72` Roborazzi, API 37 Level 4 + Probes 4A/4B). |
| `2026-12-23` | `forecast-ux-and-screen-transitions` | `merged (PR #54)` | `1956960` | Gated forecast scroll, hoisted edge-to-edge `MmLoadingOverlay` (pointer + keyboard focus lock), unified `MmNavigation` (`NavigationSuiteType.None`), and tuned RTL "Brisa i Boira" transitions + `HighTemperatureAlert` `rememberSaveable` guard (`122/122` tests, `72/72` Roborazzi, API 37 Level 4 + Probes 4A/4B). |
| `2026-12-22` | `simplify-auth-ui-and-speculative-scaling` | `merged (PR #53)` | `d881c59` | Extracted shared `AuthFormContent` into `AuthFormSupport.kt` and removed unused `UserPreferences`/`FndDesignSystemViewModel`/`FndDensityProvider` + `androidx-datastore-preferences` (`+300/-596`, `131/131` tests, `72/72` Roborazzi, API 37 Probes 4A/4B across 5 screens). |
| `2026-12-22` | `simplify-di-usecases-and-data-contracts` | `merged (PR #52)` | `e08834f` | Deleted 13 dead/single-use UseCase, Interactor, Hilt module, and `SavedState*Store` files; renamed `LocationRoomDataImpl.kt`; pruned dead DAO/DataSource/Repository methods (`+87/-418`, `131/131` JVM tests, PITest `0 SURVIVED`, Room v5 intact). |
