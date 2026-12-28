# Progress Board

## Current State

- Repository root: `.` (base: `develop` @ `5b59331`; active branch: `feature/MM-02-design-system` @ `5a9d55b`)
- Canonical verification gate: `./gradlew testPreDebugUnitTest lintPreDebug --parallel --build-cache --configuration-cache` (JDK 21)
- Design System visual gate: `./gradlew :app:verifyRoborazziPreDebug --no-daemon`
- Active / next ready feature: None — all `38/38` features in `feature_list.json` are `accepted` and merged into `feature/MM-02-design-system`
- Open PRs / blockers: Opening final epic PR (`feature/MM-02-design-system` -> `develop`), awaiting human review & merge
- Last verified: `2026-12-28 @ 5a9d55b` (`143/143` tests across `:domain`/`:data`/`:usecases`/`:app`, `72/72` Roborazzi snapshots, `0` Lint errors)

## Active Handoff

- Goal: Human review and merge of final epic PR (`feature/MM-02-design-system` -> `develop`) delivering all 38 modernization features plus Foundation `v3.5.0` sync.
- In-flight notes / pending decisions: PR #59 (`city-startup-cache-first-loading`) merged at `34fbd37`; Foundation synced to `v3.5.0` (`android-cli`, triage gate, hooks, `.aiexclude`) at `5a9d55b`; final local verification gates green on JDK 21.
- Next step: Review & merge the `feature/MM-02-design-system` -> `develop` PR, then sync `develop` and prune merged feature branches.

## Recent Milestones (Last 5 — Rolling FIFO)

| Date | Feature | Status / PR | SHA | Key Summary |
| :--- | :--- | :--- | :--- | :--- |
| `2026-12-28` | `city-startup-cache-first-loading` | `merged (PR #59)` | `34fbd37` | Cache-first SWR startup (`isRefreshing` + top `LinearProgressIndicator`), active Favorite FAB, deterministic `onLogOutClicked()` cancellation, deferred `ExtremeAlert`, `KEY_IS_NIGHT` `Initial` `NightPalette`, guarded `200ms` Splash fade-out, and Round #1 live Room observation during SWR (`133/133` tests, `72/72` Roborazzi, API 37 Level 4 + Probes 4A/4B, `0` new ANRs). |
| `2026-12-26` | `favorites-detail-hero-transition` | `merged (PR #58)` | `4fff123` | Added `SharedTransitionLayout` 4-anchor Hero container transform (`CONTAINER`, `TITLE`, `ICON`, `TEMPERATURE`) with `420ms` `FastOutSlowInEasing` sync, `FavoriteHeroKeys` duplicate-key guard, `RESUMED` double-tap guard, and `skipToLookaheadSize()` (`130/130` tests, `72/72` Roborazzi, API 37 Level 4 + Probes 4A/4B, `0` new ANRs). |
| `2026-12-24` | `defer-app-startup-di-graph` | `merged (PR #57)` | `3584df9` | Deferred `WorkScheduler`, `RemoteConfigRepositoryImpl` (`by lazy` + `SharingStarted.Lazily`), `FirebaseRemoteConfig` (`@IoDispatcher` + `safeSyncCall`), and `AuthRoomDataSource` off Main Thread; centralized `dagger.Lazy::get` in `*ProvideModule` & added `THRESHOLD_CHECK_TAG` logout cancellation (`129/129` tests, API 37 `10/10` cold starts + `6/6` Probes 4A/4B, `ANRS: 0`). |
| `2026-12-24` | `offload-firebase-auth-startup` | `merged (PR #56)` | `bb56a1a` | Added `di/Qualifiers.kt` (`@IoDispatcher`, `@ApplicationScope` on `Dispatchers.Default`), offloaded `AccountServiceImpl` via lazy `FirebaseAuthClientAdapter`, and scoped `WorkScheduler` `collectLatest` logout cancellation (`125/125` `:app` tests, `10/10` API 37 cold-start stress cycles + `6/6` Probes 4A/4B, `ANRS: 0`). |
| `2026-12-23` | `favorites-nocturnal-shell-theme` | `merged (PR #55)` | `8a9b03b` | Ambient nocturnal `FavoritesScreen` shell (`AMBIENT_DAY_NIGHT` + `KEY_IS_NIGHT` `SavedStateHandle`), elevated dark `FavoriteItem` cards, "Brisa i Boira" v2 motion, and Round #1 zero-flash `DetailContent.Initial` + live logout `isNight` reset (`122/122` tests, `72/72` Roborazzi, API 37 Level 4 + Probes 4A/4B). |
