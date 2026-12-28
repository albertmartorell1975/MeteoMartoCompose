# Progress Board

## Current State

- Repository root: `.` (base: `feature/MM-02-design-system` @ `4fff123`; active branch: `feature/city-startup-cache-first-loading` @ `cae4164`)
- Canonical verification gate: `./gradlew testPreDebugUnitTest lintPreDebug --parallel --build-cache --configuration-cache` (JDK 21)
- Design System visual gate: `./gradlew :app:verifyRoborazziPreDebug --no-daemon`
- Active / next ready feature: `city-startup-cache-first-loading` (`accepted`, PR #59 Round #1 pushed against `feature/MM-02-design-system`)
- Open PRs / blockers: PR #59 (`city-startup-cache-first-loading` -> `feature/MM-02-design-system`) open, awaiting human review/merge (final queued feature of the modernization wave)
- Last verified: `2026-12-28 @ cae4164`

## Active Handoff

- Goal: Await human review/merge of PR #59 (`city-startup-cache-first-loading` Round #1 @ `cae4164` -> `feature/MM-02-design-system`).
- In-flight notes / pending decisions: Round #1 Validator accepted `ee73ad2` (code-tree parity `cae4164`, Fast Path) fixing CodeRabbit Finding #1 (`observeCurrentCity()` during SWR `isRefreshing`, `8/8` targeted tests, `0` lint issues, Roborazzi `72/72` & Level 4 API 37 carried forward from `e8667c3`).
- Next step: Review & merge PR #59, then optionally evolve `workflow-orchestrator` `review-fix` checkpoint wording in Foundation and open the final PR from `feature/MM-02-design-system` into `develop`.

## Recent Milestones (Last 5 — Rolling FIFO)

| Date | Feature | Status / PR | SHA | Key Summary |
| :--- | :--- | :--- | :--- | :--- |
| `2026-12-28` | `city-startup-cache-first-loading` | `accepted (PR #59 · R1)` | `cae4164` | Cache-first SWR startup (`isRefreshing` + top `LinearProgressIndicator`), active Favorite FAB, deterministic `onLogOutClicked()` cancellation, deferred `ExtremeAlert`, `KEY_IS_NIGHT` `Initial` `NightPalette`, guarded `200ms` Splash fade-out, and Round #1 live Room observation during SWR (`133/133` tests, `72/72` Roborazzi, API 37 Level 4 + Probes 4A/4B, `0` new ANRs). |
| `2026-12-26` | `favorites-detail-hero-transition` | `merged (PR #58)` | `4fff123` | Added `SharedTransitionLayout` 4-anchor Hero container transform (`CONTAINER`, `TITLE`, `ICON`, `TEMPERATURE`) with `420ms` `FastOutSlowInEasing` sync, `FavoriteHeroKeys` duplicate-key guard, `RESUMED` double-tap guard, and `skipToLookaheadSize()` (`130/130` tests, `72/72` Roborazzi, API 37 Level 4 + Probes 4A/4B, `0` new ANRs). |
| `2026-12-24` | `defer-app-startup-di-graph` | `merged (PR #57)` | `3584df9` | Deferred `WorkScheduler`, `RemoteConfigRepositoryImpl` (`by lazy` + `SharingStarted.Lazily`), `FirebaseRemoteConfig` (`@IoDispatcher` + `safeSyncCall`), and `AuthRoomDataSource` off Main Thread; centralized `dagger.Lazy::get` in `*ProvideModule` & added `THRESHOLD_CHECK_TAG` logout cancellation (`129/129` tests, API 37 `10/10` cold starts + `6/6` Probes 4A/4B, `ANRS: 0`). |
| `2026-12-24` | `offload-firebase-auth-startup` | `merged (PR #56)` | `bb56a1a` | Added `di/Qualifiers.kt` (`@IoDispatcher`, `@ApplicationScope` on `Dispatchers.Default`), offloaded `AccountServiceImpl` via lazy `FirebaseAuthClientAdapter`, and scoped `WorkScheduler` `collectLatest` logout cancellation (`125/125` `:app` tests, `10/10` API 37 cold-start stress cycles + `6/6` Probes 4A/4B, `ANRS: 0`). |
| `2026-12-23` | `favorites-nocturnal-shell-theme` | `merged (PR #55)` | `8a9b03b` | Ambient nocturnal `FavoritesScreen` shell (`AMBIENT_DAY_NIGHT` + `KEY_IS_NIGHT` `SavedStateHandle`), elevated dark `FavoriteItem` cards, "Brisa i Boira" v2 motion, and Round #1 zero-flash `DetailContent.Initial` + live logout `isNight` reset (`122/122` tests, `72/72` Roborazzi, API 37 Level 4 + Probes 4A/4B). |
