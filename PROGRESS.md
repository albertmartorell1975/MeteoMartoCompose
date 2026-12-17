# Progress Board

## Current State

- Repository root: `.` (temporary integration base branch: `feature/MM-02-design-system`)
- Canonical verification gate: `./gradlew testPreDebugUnitTest lintPreDebug --parallel --build-cache --configuration-cache` (JDK 21)
- Design System visual gate: `./gradlew :app:verifyRoborazziPreDebug --no-daemon`
- Active / next ready feature: `openweather-units-and-rain-parsing` (`accepted`, PR #46 Round #1 @ `d61a1f0`; next ready: `offline-cached-forecast-staleness`)
- Open PRs / blockers: PR #46 `feature/openweather-units-and-rain-parsing` -> `feature/MM-02-design-system` (awaiting human review & merge)
- Last verified: `2026-12-17 @ d61a1f0`

## Active Handoff

- Goal: Review & merge `feature/openweather-units-and-rain-parsing` PR #46 into `feature/MM-02-design-system`, then decide whether to commit/evolve the local `.agents/` Blind-First Validator hardening and continue with `offline-cached-forecast-staleness`.
- In-flight notes / pending decisions: PR #46 Round #1 verified (`ACCEPT` @ `e02e917` -> `d61a1f0`) by hardened Blind-First Validator: 8 split DTOs (`Coordinates`, camelCase `Main`), `MIGRATION_3_4` legacy `Kelvin/10 -> Celsius` conversion, targeted `updateFavoriteStatus`, mandatory PITest (`:domain` 5/5, `:data` 11/11, `0 SURVIVED`), `7/7` PNG visual audit + `67/67` Roborazzi, `@compiler`, and live API 37 SQLite v4 + Probes 4A/4B green.
- Next step: Review CI + CodeRabbit on PR #46, merge into `feature/MM-02-design-system`, and consolidate local `.agents/` Validator v3.3 hardening before `@foundation-evolve`.

## Recent Milestones (Last 5 — Rolling FIFO)

| Date | Feature | Status / PR | SHA | Key Summary |
| :--- | :--- | :--- | :--- | :--- |
| `2026-12-17` | `openweather-units-and-rain-parsing` | `accepted (PR #46)` | `d61a1f0` | Added `units=metric`, 8 split `:data` DTOs (`Coordinates`, camelCase `Main`, `Rain` `1h`/`3h`), `:domain` `RainWindow`, Room `v3 -> v4` (`MIGRATION_3_4` + legacy Celsius conversion + `4.json`), targeted `updateFavoriteStatus`, dynamic `MmWeatherInfo` rain-window copy (`67/67` Roborazzi), mandatory PITest (`0 SURVIVED`), and live API 37 Probes 4A/4B green. |
| `2026-12-17` | `gps-recovery-fresh-location` | `merged (PR #45)` | `e789abf` | Upgraded `LocationServerDataSourceImpl` to fresh `getCurrentLocation` + `CancellationTokenSource` + `lastLocation` fallback and differentiated `Unavailable` vs `Disabled` in `CityWeatherViewModel`; Round #1 KDoc/comments + live API 37 permission, GPS-toggle & city-switch probes all passed. |
| `2026-12-17` | `favorites-title-and-background-polish` | `merged (PR #44)` | `33862f8` | Renamed `favorite_top_bar_title` to `"Favorite Cities"` in `strings.xml`; verified seamless `#F8F9FA` `DayBaselinePalette` background in OS Light & Dark modes, `67/67` Roborazzi, `@compiler`, and live API 37 Probes 4A/4B. |
| `2026-12-17` | `forecast-atmospheric-backdrop-unification` | `merged (PR #43)` | `5e0b918` | Unified `AuthAtmosphericBackdrop` & `ForecastAtmosphericBackdrop` into stateless `MmAtmosphericBackdrop` (light `0.85f`/`0.65f`, nocturnal `primaryContainer @ 0.95f` + `secondary @ 0.22f`, `ExtremeAlert` `0.85f`/`0.85f`); `67/67` Roborazzi, `@compiler`, live API 37 authenticated Probes 4A/4B green. |
| `2026-12-16` | `auth-textfield-error-stability` | `merged (PR #42)` | `d705a26` | Made `MmTextField` stateless (zero focus-shake), pruned dead `FndMotion.ErrorShake`/`SpringExpressiveFloat`, and added `AuthFieldSupportingText` on `LoginScreen`/`SignUpScreen` (`Δy = 0 px`, `60/60` Roborazzi, `@compiler`, live API 37 green). |
