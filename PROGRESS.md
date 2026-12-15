# Progress Board

## Current State

- Repository root: `.` (temporary integration base branch: `feature/MM-02-design-system`)
- Canonical verification gate: `./gradlew testPreDebugUnitTest lintPreDebug --parallel --build-cache --configuration-cache` (JDK 21)
- Design System visual gate: `./gradlew :app:verifyRoborazziPreDebug --no-daemon`
- Active / next ready feature: `target-sdk-37-migration` (8 features queued in `feature_list.json`: Android 17 migration first, then 7 Pixel 7a review slices)
- Open PRs / blockers: `none` (`PR #36` & `PR #37` merged into `feature/MM-02-design-system`)
- Last verified: `2026-12-15 @ 8fc9412`

## Active Handoff

- Goal: Migrate `compileSdk`/`targetSdk` to Android 17 (API 37) first (`target-sdk-37-migration`), then execute the 7 atomic Pixel 7a review slices under Foundation v3.0.2 (`splash-logo-fix`, `auth-backgrounds-edge-to-edge`, `auth-textfield-error-stability`, `favorites-title-and-background-polish`, `gps-recovery-fresh-location`, `offline-cached-forecast-staleness`, `catalan-i18n-localization`).
- In-flight notes / pending decisions: All 8 entries have `require_review_after: "planner"` and clean acyclic `depends_on` sequencing to prevent file overlap across PRs.
- Next step: Invoke `@workflow-orchestrator` in Backlog Queue Mode on `target-sdk-37-migration`.

## Recent Milestones (Last 5 — Rolling FIFO)

| Date | Feature | Status / PR | SHA | Key Summary |
| :--- | :--- | :--- | :--- | :--- |
| `2026-12-15` | `secure-google-services` | `merged (PR #37)` | `8fc9412` | Untracked `google-services.json` and injected it in CI from `GOOGLE_SERVICES_JSON` secret. |
| `2026-12-14` | `crashlytics-integration` | `accepted (PR #36)` | `7bb4c0e` | Integrated Firebase Crashlytics (`3.0.8` plugin, all flavors) and migrated Firebase deps to BoM 34.2.0 (zero `-ktx`). |
| `2026-12-11` | `foundation-v3-harness-migration` | `accepted (PR #35)` | `6418365` | Migrated harness to Foundation v3.0.2 (single worktree, inline KDoc, `static-audit.mjs`, linear $O(n)$ size hooks, compact board). |
| `2026-12-11` | `high-temp-alert-screen-overhaul` | `accepted (PR #34)` | `62e49ed` | Aligned `HighTemperatureAlertScreen` with `ExtremeAlertPalette`, hardened deep-link validation & `MainViewModel` conflation. |
| `2026-12-10` | `favorites-list-overhaul` | `accepted (PR #32)` | `79e1e8f` | Rebuilt neutral `FavoritesScreen`, atmospheric `FavoriteItem`, and empty state. |
