# Progress Board

## Current State

- Repository root: `.` (temporary integration base branch: `feature/MM-02-design-system`)
- Canonical verification gate: `./gradlew testPreDebugUnitTest lintPreDebug --parallel --build-cache --configuration-cache` (JDK 21)
- Design System visual gate: `./gradlew :app:verifyRoborazziPreDebug --no-daemon`
- Active / next ready feature: `auth-textfield-error-stability` (`in_progress`; next ready: `forecast-atmospheric-backdrop-unification`, `favorites-title-and-background-polish`, `gps-recovery-fresh-location`)
- Open PRs / blockers: None (PR #41 `auth-backgrounds-edge-to-edge` merged into `feature/MM-02-design-system`)
- Last verified: `2026-12-16 @ e312adc`

## Active Handoff

- Goal: Implement `auth-textfield-error-stability` (`complexity: low`) in `.worktrees/impl-auth-textfield-error-stability` per `docs/features/auth-textfield-error-stability/spec.md`.
- In-flight notes / pending decisions: Planner checkpoint approved; delegating to `workflow-implementer` (5 `:app` files, `0` new `@Test`s, `60/60` Roborazzi preserved).
- Next step: Complete Implementer -> Validator (with live emulator Level 4 verification) -> Consolidation -> PR against `feature/MM-02-design-system`.

## Recent Milestones (Last 5 — Rolling FIFO)

| Date | Feature | Status / PR | SHA | Key Summary |
| :--- | :--- | :--- | :--- | :--- |
| `2026-12-16` | `auth-backgrounds-edge-to-edge` | `accepted (PR #41 R1)` | `e312adc` | Full-bleed Login/SignUp edge-to-edge backdrop (`applyContentPadding = false`), IME-safe snackbar, clearer KDoc, and stronger morning-mist radial glow; `60/60` Roborazzi, `@compiler`, live API 37 green. |
| `2026-12-15` | `splash-logo-fix` | `merged (PR #40)` | `3773f06` | Restored authentic MeteoMarto sun-cloud-lightning logo (`ic_logo.webp`) and `20%` SplashScreen inset; `100/100` tests, `60/60` Roborazzi, live API 37 cold launch green. |
| `2026-12-15` | `target-sdk-37-migration` | `merged (PR #39)` | `72e00fb` | Migrated `compileSdk`/`targetSdk` to Android 17 (API 37) on AGP `8.12.2`; `107/107` tests, `60/60` Roborazzi, live API 37 + tablet + Probes 4A/4B green. |
| `2026-12-15` | `foundation-v3-harness-migration` | `merged (PR #38)` | `0541243` | Compacted `feature_list.json` to 8 uniform fields, extracted on-demand `brief.md`, synced Foundation v3.1.0. |
| `2026-12-15` | `secure-google-services` | `merged (PR #37)` | `8fc9412` | Untracked `google-services.json` and injected it in CI from `GOOGLE_SERVICES_JSON` secret. |
