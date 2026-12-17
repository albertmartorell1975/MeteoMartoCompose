# Progress Board

## Current State

- Repository root: `.` (temporary integration base branch: `feature/MM-02-design-system`)
- Canonical verification gate: `./gradlew testPreDebugUnitTest lintPreDebug --parallel --build-cache --configuration-cache` (JDK 21)
- Design System visual gate: `./gradlew :app:verifyRoborazziPreDebug --no-daemon`
- Active / next ready feature: `gps-recovery-fresh-location` (`in_progress`; next ready: `openweather-units-and-rain-parsing`)
- Open PRs / blockers: None (PR #44 merged into `feature/MM-02-design-system`)
- Last verified: `2026-12-17 @ 0584c75`

## Active Handoff

- Goal: Implement `gps-recovery-fresh-location` (fresh `getCurrentLocation` + `CancellationTokenSource` + `lastLocation` fallback + `CityWeatherViewModel` `Unavailable` vs `Disabled` differentiation).
- In-flight notes / pending decisions: `spec.md` approved at Planner checkpoint (`complexity: medium`, `UI Involved: yes`); queued `openweather-units-and-rain-parsing` as next backlog feature.
- Next step: Run `workflow-implementer` and `workflow-validator` inside `.worktrees/impl-gps-recovery-fresh-location`, consolidate, and open PR.

## Recent Milestones (Last 5 — Rolling FIFO)

| Date | Feature | Status / PR | SHA | Key Summary |
| :--- | :--- | :--- | :--- | :--- |
| `2026-12-17` | `favorites-title-and-background-polish` | `accepted (PR #44)` | `33862f8` | Renamed `favorite_top_bar_title` to `"Favorite Cities"` in `strings.xml`; verified seamless `#F8F9FA` `DayBaselinePalette` background in OS Light & Dark modes, `67/67` Roborazzi, `@compiler`, and live API 37 Probes 4A/4B. |
| `2026-12-17` | `forecast-atmospheric-backdrop-unification` | `merged (PR #43)` | `5e0b918` | Unified `AuthAtmosphericBackdrop` & `ForecastAtmosphericBackdrop` into stateless `MmAtmosphericBackdrop` (light `0.85f`/`0.65f`, nocturnal `primaryContainer @ 0.95f` + `secondary @ 0.22f`, `ExtremeAlert` `0.85f`/`0.85f`); `67/67` Roborazzi, `@compiler`, live API 37 authenticated Probes 4A/4B green. |
| `2026-12-16` | `auth-textfield-error-stability` | `merged (PR #42)` | `d705a26` | Made `MmTextField` stateless (zero focus-shake), pruned dead `FndMotion.ErrorShake`/`SpringExpressiveFloat`, and added `AuthFieldSupportingText` on `LoginScreen`/`SignUpScreen` (`Δy = 0 px`, `60/60` Roborazzi, `@compiler`, live API 37 green). |
| `2026-12-16` | `auth-backgrounds-edge-to-edge` | `merged (PR #41)` | `e312adc` | Full-bleed Login/SignUp edge-to-edge backdrop (`applyContentPadding = false`), IME-safe snackbar, clearer KDoc, and stronger morning-mist radial glow; `60/60` Roborazzi, `@compiler`, live API 37 green. |
| `2026-12-15` | `splash-logo-fix` | `merged (PR #40)` | `3773f06` | Restored authentic MeteoMarto sun-cloud-lightning logo (`ic_logo.webp`) and `20%` SplashScreen inset; `100/100` tests, `60/60` Roborazzi, live API 37 cold launch green. |
