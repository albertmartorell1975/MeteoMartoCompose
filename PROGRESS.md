# Progress Board

## Current State

- Repository root: `.` (temporary integration base branch: `feature/MM-02-design-system`)
- Canonical verification gate: `./gradlew testPreDebugUnitTest lintPreDebug --parallel --build-cache --configuration-cache` (JDK 21)
- Design System visual gate: `./gradlew :app:verifyRoborazziPreDebug --no-daemon`
- Active / next ready feature: `gps-recovery-fresh-location` (`accepted`, PR #45; next ready: `openweather-units-and-rain-parsing`)
- Open PRs / blockers: PR #45 `feature/gps-recovery-fresh-location` -> `feature/MM-02-design-system` (awaiting human review & merge)
- Last verified: `2026-12-17 @ 7f5df55`

## Active Handoff

- Goal: Review & merge `feature/gps-recovery-fresh-location` PR into `feature/MM-02-design-system`, then continue with `openweather-units-and-rain-parsing`.
- In-flight notes / pending decisions: Fresh `getCurrentLocation` + `CancellationTokenSource` + `lastLocation` fallback and `CityWeatherViewModel` `Unavailable` vs `Disabled` differentiation verified (`ACCEPT` @ `7f5df55`: `static-audit.mjs`, `@compiler`, live API 37 GPS toggle recovery + Probes 4A/4B).
- Next step: Review CI + CodeRabbit on PR, merge into `feature/MM-02-design-system`, and run `@workflow-orchestrator` on `openweather-units-and-rain-parsing`.

## Recent Milestones (Last 5 — Rolling FIFO)

| Date | Feature | Status / PR | SHA | Key Summary |
| :--- | :--- | :--- | :--- | :--- |
| `2026-12-17` | `gps-recovery-fresh-location` | `accepted (PR #45)` | `7f5df55` | Upgraded `LocationServerDataSourceImpl` to fresh `getCurrentLocation` + `CancellationTokenSource` + `lastLocation` fallback and differentiated `Unavailable` vs `Disabled` in `CityWeatherViewModel`; `static-audit`, `@compiler`, and live API 37 GPS toggle recovery + Probes 4A/4B all passed. |
| `2026-12-17` | `favorites-title-and-background-polish` | `merged (PR #44)` | `33862f8` | Renamed `favorite_top_bar_title` to `"Favorite Cities"` in `strings.xml`; verified seamless `#F8F9FA` `DayBaselinePalette` background in OS Light & Dark modes, `67/67` Roborazzi, `@compiler`, and live API 37 Probes 4A/4B. |
| `2026-12-17` | `forecast-atmospheric-backdrop-unification` | `merged (PR #43)` | `5e0b918` | Unified `AuthAtmosphericBackdrop` & `ForecastAtmosphericBackdrop` into stateless `MmAtmosphericBackdrop` (light `0.85f`/`0.65f`, nocturnal `primaryContainer @ 0.95f` + `secondary @ 0.22f`, `ExtremeAlert` `0.85f`/`0.85f`); `67/67` Roborazzi, `@compiler`, live API 37 authenticated Probes 4A/4B green. |
| `2026-12-16` | `auth-textfield-error-stability` | `merged (PR #42)` | `d705a26` | Made `MmTextField` stateless (zero focus-shake), pruned dead `FndMotion.ErrorShake`/`SpringExpressiveFloat`, and added `AuthFieldSupportingText` on `LoginScreen`/`SignUpScreen` (`Δy = 0 px`, `60/60` Roborazzi, `@compiler`, live API 37 green). |
| `2026-12-16` | `auth-backgrounds-edge-to-edge` | `merged (PR #41)` | `e312adc` | Full-bleed Login/SignUp edge-to-edge backdrop (`applyContentPadding = false`), IME-safe snackbar, clearer KDoc, and stronger morning-mist radial glow; `60/60` Roborazzi, `@compiler`, live API 37 green. |
