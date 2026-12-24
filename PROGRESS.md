# Progress Board

## Current State

- Repository root: `.` (branch: `feature/offload-firebase-auth-startup` @ `afc4491`, base: `feature/MM-02-design-system` @ `8ef9929`)
- Canonical verification gate: `./gradlew testPreDebugUnitTest lintPreDebug --parallel --build-cache --configuration-cache` (JDK 21)
- Design System visual gate: `./gradlew :app:verifyRoborazziPreDebug --no-daemon`
- Active / next ready feature: `offload-firebase-auth-startup` (`accepted`, PR #56 Round #1 pushed; queued: `defer-app-startup-di-graph`, `city-startup-cache-first-loading`, `favorites-detail-hero-transition`)
- Open PRs / blockers: PR #56 (`feature/offload-firebase-auth-startup` -> `feature/MM-02-design-system`, awaiting CI & human review/merge)
- Last verified: `2026-12-24 @ afc4491` (`Round #1 VALIDATED_SHA: 0679936`)

## Active Handoff

- Goal: Await CI & human merge on PR #56 (`offload-firebase-auth-startup` Round #1 -> `feature/MM-02-design-system`); queued next: `defer-app-startup-di-graph` (after PR #56), `city-startup-cache-first-loading`, `favorites-detail-hero-transition`.
- In-flight notes / pending decisions: Round #1 resolved `Qualifiers.kt`, `WorkScheduler` structured `collectLatest` logout cancellation, fake initial auth emission, and `.gitleaksignore` false positives (`125/125` `:app` tests, `0` touched Lint issues); pending post-PR skill update to `.agents/skills/hilt/SKILL.md` (dedicated `Qualifiers.kt` rule).
- Next step: Verify green CI on PR #56, merge PR #56, update `hilt` skill, then start `defer-app-startup-di-graph` or another ready feature.

## Recent Milestones (Last 5 — Rolling FIFO)

| Date | Feature | Status / PR | SHA | Key Summary |
| :--- | :--- | :--- | :--- | :--- |
| `2026-12-24` | `offload-firebase-auth-startup` | `accepted (PR #56)` | `afc4491` | Added `di/Qualifiers.kt` (`@IoDispatcher`, `@ApplicationScope` on `Dispatchers.Default`), offloaded `AccountServiceImpl` via lazy `FirebaseAuthClientAdapter`, and scoped `WorkScheduler` `collectLatest` logout cancellation (`125/125` `:app` tests, `10/10` API 37 cold-start stress cycles + `6/6` Probes 4A/4B, `ANRS: 0`). |
| `2026-12-23` | `favorites-nocturnal-shell-theme` | `merged (PR #55)` | `8a9b03b` | Ambient nocturnal `FavoritesScreen` shell (`AMBIENT_DAY_NIGHT` + `KEY_IS_NIGHT` `SavedStateHandle`), elevated dark `FavoriteItem` cards, "Brisa i Boira" v2 motion, and Round #1 zero-flash `DetailContent.Initial` + live logout `isNight` reset (`122/122` tests, `72/72` Roborazzi, API 37 Level 4 + Probes 4A/4B). |
| `2026-12-23` | `forecast-ux-and-screen-transitions` | `merged (PR #54)` | `1956960` | Gated forecast scroll, hoisted edge-to-edge `MmLoadingOverlay` (pointer + keyboard focus lock), unified `MmNavigation` (`NavigationSuiteType.None`), and tuned RTL "Brisa i Boira" transitions + `HighTemperatureAlert` `rememberSaveable` guard (`122/122` tests, `72/72` Roborazzi, API 37 Level 4 + Probes 4A/4B). |
| `2026-12-22` | `simplify-auth-ui-and-speculative-scaling` | `merged (PR #53)` | `d881c59` | Extracted shared `AuthFormContent` into `AuthFormSupport.kt` and removed unused `UserPreferences`/`FndDesignSystemViewModel`/`FndDensityProvider` + `androidx-datastore-preferences` (`+300/-596`, `131/131` tests, `72/72` Roborazzi, API 37 Probes 4A/4B across 5 screens). |
| `2026-12-22` | `simplify-di-usecases-and-data-contracts` | `merged (PR #52)` | `e08834f` | Deleted 13 dead/single-use UseCase, Interactor, Hilt module, and `SavedState*Store` files; renamed `LocationRoomDataImpl.kt`; pruned dead DAO/DataSource/Repository methods (`+87/-418`, `131/131` JVM tests, PITest `0 SURVIVED`, Room v5 intact). |
