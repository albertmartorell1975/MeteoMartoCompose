# Progress Board

## Current State

- Repository root: `.` (temporary integration base branch: `feature/MM-02-design-system`)
- Canonical verification gate: `./gradlew testPreDebugUnitTest lintPreDebug --parallel --build-cache --configuration-cache` (JDK 21)
- Design System visual gate: `./gradlew :app:verifyRoborazziPreDebug --no-daemon`
- Active / next ready feature: `none` (`crashlytics-integration` accepted; PR #36 open against `feature/MM-02-design-system`)
- Open PRs / blockers: `PR #36` (`feature/crashlytics-integration` -> `feature/MM-02-design-system`, awaiting human review & merge)
- Last verified: `2026-12-14 @ f455dea`

## Active Handoff

- Goal: Review & merge `feature/crashlytics-integration` PR into `feature/MM-02-design-system`, verify a manual test crash in Firebase Crashlytics console, then address `.worktrees/secure-google-services`.
- In-flight notes / pending decisions: Firebase libraries are now 100% BoM-managed (`firebase-bom:34.2.0`, zero `-ktx`), with Crashlytics Gradle plugin `3.0.8` active on all flavors (fatal crashes only, no Analytics/non-fatals).
- Next step: Review & merge PR into `feature/MM-02-design-system`, run `adb shell am crash com.martorell.albert.meteomartocompose` on a device/emulator, and confirm the crash in Firebase Console.

## Recent Milestones (Last 5 — Rolling FIFO)

| Date | Feature | Status / PR | SHA | Key Summary |
| :--- | :--- | :--- | :--- | :--- |
| `2026-12-14` | `crashlytics-integration` | `accepted (PR #36)` | `f455dea` | Integrated Firebase Crashlytics (`3.0.8` plugin, all flavors) and migrated Firebase deps to BoM 34.2.0 (zero `-ktx`). |
| `2026-12-11` | `foundation-v3-harness-migration` | `accepted (PR #35)` | `f27c71a` | Migrated harness to Foundation v3.0.2 (single worktree, inline KDoc, `static-audit.mjs`, linear $O(n)$ size hooks, compact board). |
| `2026-12-11` | `high-temp-alert-screen-overhaul` | `accepted (PR #34)` | `62e49ed` | Aligned `HighTemperatureAlertScreen` with `ExtremeAlertPalette`, hardened deep-link validation & `MainViewModel` conflation. |
| `2026-12-10` | `favorites-list-overhaul` | `accepted (PR #32)` | `79e1e8f` | Rebuilt neutral `FavoritesScreen`, atmospheric `FavoriteItem`, and empty state. |
| `2026-12-09` | `city-forecast-screen-and-error-ui` | `accepted (PR #30)` | `401e01a` | Rebuilt dynamic `CityForecastScreen`, `ErrorForecastScreen`, and `LogoutDialog`. |
