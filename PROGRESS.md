# Progress Board

## Current State

- Repository root: `.` (temporary integration base branch: `feature/MM-02-design-system`)
- Canonical verification gate: `./gradlew testPreDebugUnitTest lintPreDebug --parallel --build-cache --configuration-cache` (JDK 21)
- Design System visual gate: `./gradlew :app:verifyRoborazziPreDebug --no-daemon`
- Active / next ready feature: `forecast-atmospheric-backdrop-unification` (`accepted`, PR #43; next ready: `favorites-title-and-background-polish`, `gps-recovery-fresh-location`)
- Open PRs / blockers: PR #43 `feature/forecast-atmospheric-backdrop-unification` -> `feature/MM-02-design-system` (awaiting human review & merge)
- Last verified: `2026-12-16 @ 1d592f6`

## Active Handoff

- Goal: Review & merge `feature/forecast-atmospheric-backdrop-unification` PR into `feature/MM-02-design-system`, then continue with `favorites-title-and-background-polish` or `gps-recovery-fresh-location`.
- In-flight notes / pending decisions: PR #43 Round #1 review-fix complete: `MmAtmosphericBackdropPreview` switched to `MeteoMartoTheme` (dark `NightPalette` snapshot verified), duplicate `Navigation.kt` import removed, and live API 37 authenticated Probes 4A/4B (`CityWeatherScreen` & `FavoritesDetailScreen`) + neutral `FavoritesScreen` visually verified (`67/67` Roborazzi, `0` blockers/warnings).
- Next step: Review CI + CodeRabbit on PR, merge into `feature/MM-02-design-system`, and run `@workflow-orchestrator` on the next ready feature.

## Recent Milestones (Last 5 — Rolling FIFO)

| Date | Feature | Status / PR | SHA | Key Summary |
| :--- | :--- | :--- | :--- | :--- |
| `2026-12-16` | `forecast-atmospheric-backdrop-unification` | `accepted (PR #43)` | `1d592f6` | Unified `AuthAtmosphericBackdrop` & `ForecastAtmosphericBackdrop` into stateless `MmAtmosphericBackdrop` (`0.85f`/`0.65f` light, `0.65f`/`0.50f` dark, `surfaceContainerHigh` on `ExtremeAlert`); `67/67` Roborazzi (incl. `NightPalette`), `@compiler`, live API 37 authenticated Probes 4A/4B (`CityWeatherScreen`, `FavoritesDetailScreen`) green. |
| `2026-12-16` | `auth-textfield-error-stability` | `merged (PR #42)` | `d705a26` | Made `MmTextField` stateless (zero focus-shake), pruned dead `FndMotion.ErrorShake`/`SpringExpressiveFloat`, and added `AuthFieldSupportingText` on `LoginScreen`/`SignUpScreen` (`Δy = 0 px`, `60/60` Roborazzi, `@compiler`, live API 37 green). |
| `2026-12-16` | `auth-backgrounds-edge-to-edge` | `merged (PR #41)` | `e312adc` | Full-bleed Login/SignUp edge-to-edge backdrop (`applyContentPadding = false`), IME-safe snackbar, clearer KDoc, and stronger morning-mist radial glow; `60/60` Roborazzi, `@compiler`, live API 37 green. |
| `2026-12-15` | `splash-logo-fix` | `merged (PR #40)` | `3773f06` | Restored authentic MeteoMarto sun-cloud-lightning logo (`ic_logo.webp`) and `20%` SplashScreen inset; `100/100` tests, `60/60` Roborazzi, live API 37 cold launch green. |
| `2026-12-15` | `target-sdk-37-migration` | `merged (PR #39)` | `72e00fb` | Migrated `compileSdk`/`targetSdk` to Android 17 (API 37) on AGP `8.12.2`; `107/107` tests, `60/60` Roborazzi, live API 37 + tablet + Probes 4A/4B green. |
