# Progress Board

## Current State

- Repository root: `.` (temporary integration base branch: `feature/MM-02-design-system`)
- Canonical verification gate: `./gradlew testPreDebugUnitTest lintPreDebug --parallel --build-cache --configuration-cache` (JDK 21)
- Design System visual gate: `./gradlew :app:verifyRoborazziPreDebug --no-daemon`
- Active / next ready feature: `auth-textfield-error-stability` (`accepted`, PR #42; next ready: `forecast-atmospheric-backdrop-unification`, `favorites-title-and-background-polish`, `gps-recovery-fresh-location`)
- Open PRs / blockers: PR #42 `feature/auth-textfield-error-stability` -> `feature/MM-02-design-system` (awaiting human review & merge)
- Last verified: `2026-12-16 @ bf85238`

## Active Handoff

- Goal: Review & merge `feature/auth-textfield-error-stability` PR into `feature/MM-02-design-system`, then continue with `forecast-atmospheric-backdrop-unification`, `favorites-title-and-background-polish`, or `gps-recovery-fresh-location`.
- In-flight notes / pending decisions: Removed `MmTextField` focus-shake animation and dead `FndMotion.ErrorShake` / `SpringExpressiveFloat`, added `AuthFieldSupportingText` (`alpha(0f).clearAndSetSemantics {}` when hidden) on `LoginScreen` & `SignUpScreen`; verified `60/60` Roborazzi, `@compiler`, and live API 37 emulator (`Δy = 0 px`, Probes 4A/4B).
- Next step: Review CI + CodeRabbit on PR, merge into `feature/MM-02-design-system`, and run `@workflow-orchestrator` on the next ready feature.

## Recent Milestones (Last 5 — Rolling FIFO)

| Date | Feature | Status / PR | SHA | Key Summary |
| :--- | :--- | :--- | :--- | :--- |
| `2026-12-16` | `auth-textfield-error-stability` | `accepted (PR #42)` | `bf85238` | Made `MmTextField` stateless (zero focus-shake), pruned dead `FndMotion.ErrorShake`/`SpringExpressiveFloat`, and added `AuthFieldSupportingText` on `LoginScreen`/`SignUpScreen` (`Δy = 0 px`, `60/60` Roborazzi, `@compiler`, live API 37 green). |
| `2026-12-16` | `auth-backgrounds-edge-to-edge` | `merged (PR #41)` | `e312adc` | Full-bleed Login/SignUp edge-to-edge backdrop (`applyContentPadding = false`), IME-safe snackbar, clearer KDoc, and stronger morning-mist radial glow; `60/60` Roborazzi, `@compiler`, live API 37 green. |
| `2026-12-15` | `splash-logo-fix` | `merged (PR #40)` | `3773f06` | Restored authentic MeteoMarto sun-cloud-lightning logo (`ic_logo.webp`) and `20%` SplashScreen inset; `100/100` tests, `60/60` Roborazzi, live API 37 cold launch green. |
| `2026-12-15` | `target-sdk-37-migration` | `merged (PR #39)` | `72e00fb` | Migrated `compileSdk`/`targetSdk` to Android 17 (API 37) on AGP `8.12.2`; `107/107` tests, `60/60` Roborazzi, live API 37 + tablet + Probes 4A/4B green. |
| `2026-12-15` | `foundation-v3-harness-migration` | `merged (PR #38)` | `0541243` | Compacted `feature_list.json` to 8 uniform fields, extracted on-demand `brief.md`, synced Foundation v3.1.0. |
