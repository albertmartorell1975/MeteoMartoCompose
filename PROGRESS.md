# Progress Board

## Current State

- Repository root: `.` (temporary integration base branch: `feature/MM-02-design-system`)
- Canonical verification gate: `./gradlew testPreDebugUnitTest lintPreDebug --parallel --build-cache --configuration-cache` (JDK 21)
- Design System visual gate: `./gradlew :app:verifyRoborazziPreDebug --no-daemon`
- Active / next ready feature: `offline-cached-forecast-staleness` (`in_progress` — Stage 2 `workflow-implementer` in `.worktrees/impl-offline-cached-forecast-staleness`, 3-block mode)
- Open PRs / blockers: none (`chore/harden-validator-blind-first` PR #47 merged into `feature/MM-02-design-system @ 60c3d15`)
- Last verified: `2026-12-18 @ 60c3d15`

## Active Handoff

- Goal: Implement `offline-cached-forecast-staleness` in `.worktrees/impl-offline-cached-forecast-staleness` (3-block mode: pause after `"implementer"` so developer switches to `High` before `"validator"`).
- In-flight notes / pending decisions: `spec.md` approved (`complexity: medium`, `UI Involved: yes`, Room `v4 -> v5` `MIGRATION_4_5` + `5.json`, `NetworkMonitor`, `MmOfflineBanner` `+5` Roborazzi PNGs -> `72/72`, `5` pure-JVM `@Test` methods).
- Next step: Complete `workflow-implementer` in `.worktrees/impl-offline-cached-forecast-staleness`, mark `status: "passing"`, and pause at the `"implementer"` checkpoint before launching `workflow-validator`.

## Recent Milestones (Last 5 — Rolling FIFO)

| Date | Feature | Status / PR | SHA | Key Summary |
| :--- | :--- | :--- | :--- | :--- |
| `2026-12-17` | `openweather-units-and-rain-parsing` | `merged (PR #46)` | `5f7fe19` | Added `units=metric`, 8 split `:data` DTOs (`Coordinates`, camelCase `Main`, `Rain` `1h`/`3h`), `:domain` `RainWindow`, Room `v3 -> v4` (`MIGRATION_3_4` + legacy Celsius conversion + `4.json`), targeted `updateFavoriteStatus`, dynamic `MmWeatherInfo` rain-window copy (`67/67` Roborazzi), mandatory PITest (`0 SURVIVED`), and live API 37 Probes 4A/4B green. |
| `2026-12-17` | `gps-recovery-fresh-location` | `merged (PR #45)` | `e789abf` | Upgraded `LocationServerDataSourceImpl` to fresh `getCurrentLocation` + `CancellationTokenSource` + `lastLocation` fallback and differentiated `Unavailable` vs `Disabled` in `CityWeatherViewModel`; Round #1 KDoc/comments + live API 37 permission, GPS-toggle & city-switch probes all passed. |
| `2026-12-17` | `favorites-title-and-background-polish` | `merged (PR #44)` | `33862f8` | Renamed `favorite_top_bar_title` to `"Favorite Cities"` in `strings.xml`; verified seamless `#F8F9FA` `DayBaselinePalette` background in OS Light & Dark modes, `67/67` Roborazzi, `@compiler`, and live API 37 Probes 4A/4B. |
| `2026-12-17` | `forecast-atmospheric-backdrop-unification` | `merged (PR #43)` | `5e0b918` | Unified `AuthAtmosphericBackdrop` & `ForecastAtmosphericBackdrop` into stateless `MmAtmosphericBackdrop` (light `0.85f`/`0.65f`, nocturnal `primaryContainer @ 0.95f` + `secondary @ 0.22f`, `ExtremeAlert` `0.85f`/`0.85f`); `67/67` Roborazzi, `@compiler`, live API 37 authenticated Probes 4A/4B green. |
| `2026-12-16` | `auth-textfield-error-stability` | `merged (PR #42)` | `d705a26` | Made `MmTextField` stateless (zero focus-shake), pruned dead `FndMotion.ErrorShake`/`SpringExpressiveFloat`, and added `AuthFieldSupportingText` on `LoginScreen`/`SignUpScreen` (`Δy = 0 px`, `60/60` Roborazzi, `@compiler`, live API 37 green). |
