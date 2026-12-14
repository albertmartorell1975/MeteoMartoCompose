# Progress Board

## Current State

- Repository root: `.` (temporary integration base branch: `feature/MM-02-design-system`)
- Canonical verification gate: `./gradlew testPreDebugUnitTest lintPreDebug --parallel --build-cache --configuration-cache` (JDK 21)
- Design System visual gate: `./gradlew :app:verifyRoborazziPreDebug --no-daemon`
- Active / next ready feature: `crashlytics-integration` (Stage 1 Planner, branch `feature/crashlytics-integration`)
- Open PRs / blockers: `none` (PR #35 merged as `6418365`; `gh` CLI needs re-auth before PR delivery)
- Last verified: `2026-12-11 @ f27c71a`

## Active Handoff

- Goal: Integrate Firebase Crashlytics (fatal crashes, all flavors) and migrate Firebase `-ktx` artifacts to BoM-managed libraries.
- In-flight notes / pending decisions: No non-fatal reporting, no Analytics. `.worktrees/secure-google-services` deferred until after this feature.
- Next step: Planner writes `docs/features/crashlytics-integration/spec.md`; human checkpoint after planner.

## Recent Milestones (Last 5 — Rolling FIFO)

| Date | Feature | Status / PR | SHA | Key Summary |
| :--- | :--- | :--- | :--- | :--- |
| `2026-12-11` | `foundation-v3-harness-migration` | `accepted (PR #35)` | `f27c71a` | Migrated harness to Foundation v3.0.2 (single worktree, inline KDoc, `static-audit.mjs`, linear $O(n)$ size hooks, compact board). |
| `2026-12-11` | `high-temp-alert-screen-overhaul` | `accepted (PR #34)` | `62e49ed` | Aligned `HighTemperatureAlertScreen` with `ExtremeAlertPalette`, hardened deep-link validation & `MainViewModel` conflation. |
| `2026-12-10` | `favorites-list-overhaul` | `accepted (PR #32)` | `79e1e8f` | Rebuilt neutral `FavoritesScreen`, atmospheric `FavoriteItem`, and empty state. |
| `2026-12-09` | `city-forecast-screen-and-error-ui` | `accepted (PR #30)` | `401e01a` | Rebuilt dynamic `CityForecastScreen`, `ErrorForecastScreen`, and `LogoutDialog`. |
| `2026-12-09` | `city-forecast-state-and-palette` | `accepted (PR #28)` | `d7145b2` | Unified `CityForecast` state, UI mappers, and dynamic palette resolution. |
