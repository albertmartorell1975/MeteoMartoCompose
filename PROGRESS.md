# Progress Board

## Current State

- Repository root: `.` (temporary integration base branch: `feature/MM-02-design-system`)
- Canonical verification gate: `./gradlew testPreDebugUnitTest lintPreDebug --parallel --build-cache --configuration-cache` (JDK 21)
- Design System visual gate: `./gradlew :app:verifyRoborazziPreDebug --no-daemon`
- Active / next ready feature: `splash-logo-fix` (`accepted`, awaiting PR review & merge; next ready: `auth-backgrounds-edge-to-edge`, `favorites-title-and-background-polish`, `gps-recovery-fresh-location`)
- Open PRs / blockers: `feature/splash-logo-fix` -> `feature/MM-02-design-system` (awaiting human review & merge)
- Last verified: `2026-12-15 @ 3773f06`

## Active Handoff

- Goal: Review & merge `feature/splash-logo-fix` PR into `feature/MM-02-design-system`, then continue with `auth-backgrounds-edge-to-edge`, `favorites-title-and-background-polish`, and `gps-recovery-fresh-location`.
- In-flight notes / pending decisions: Replaced deformed Stitch `ic_logo.webp` in `docs/ui/resources/` and `app/src/main/res/drawable/` with authentic `meteo_marto.webp` and tuned `ic_logo_splash.xml` inset to `20%` (`60/60` Roborazzi PNGs unchanged).
- Next step: Review CI + CodeRabbit on PR, merge into `feature/MM-02-design-system`, and run `@workflow-orchestrator` on the next ready feature.

## Recent Milestones (Last 5 — Rolling FIFO)

| Date | Feature | Status / PR | SHA | Key Summary |
| :--- | :--- | :--- | :--- | :--- |
| `2026-12-15` | `splash-logo-fix` | `accepted (PR pending)` | `3773f06` | Restored authentic MeteoMarto sun-cloud-lightning logo (`ic_logo.webp`) and `20%` SplashScreen inset; `100/100` tests, `60/60` Roborazzi, live API 37 cold launch green. |
| `2026-12-15` | `target-sdk-37-migration` | `merged (PR #39)` | `72e00fb` | Migrated `compileSdk`/`targetSdk` to Android 17 (API 37) on AGP `8.12.2`; `107/107` tests, `60/60` Roborazzi, live API 37 + tablet + Probes 4A/4B green. |
| `2026-12-15` | `foundation-v3-1-compact-backlog` | `merged (PR #38)` | `0541243` | Compacted `feature_list.json` to 8 uniform fields, extracted on-demand `brief.md`, synced Foundation v3.1.0. |
| `2026-12-15` | `secure-google-services` | `merged (PR #37)` | `8fc9412` | Untracked `google-services.json` and injected it in CI from `GOOGLE_SERVICES_JSON` secret. |
| `2026-12-14` | `crashlytics-integration` | `accepted (PR #36)` | `7bb4c0e` | Integrated Firebase Crashlytics (`3.0.8` plugin, all flavors) and migrated Firebase deps to BoM 34.2.0 (zero `-ktx`). |
