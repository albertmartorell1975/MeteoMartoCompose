# Progress Board

## Current State

- Repository root: `.` (temporary integration base branch: `feature/MM-02-design-system`)
- Canonical verification gate: `./gradlew testPreDebugUnitTest lintPreDebug --parallel --build-cache --configuration-cache` (JDK 21)
- Design System visual gate: `./gradlew :app:verifyRoborazziPreDebug --no-daemon`
- Active / next ready feature: `openweather-units-and-rain-parsing` (`accepted`, PR #46 @ `bd94970`; next ready: `offline-cached-forecast-staleness`)
- Open PRs / blockers: PR #46 `feature/openweather-units-and-rain-parsing` -> `feature/MM-02-design-system` (awaiting human review & merge)
- Last verified: `2026-12-17 @ bd94970`

## Active Handoff

- Goal: Review & merge `feature/openweather-units-and-rain-parsing` PR into `feature/MM-02-design-system`, then continue with `offline-cached-forecast-staleness`.
- In-flight notes / pending decisions: Option B verified (`ACCEPT` @ `ad35118` -> consolidated `bd94970`): `units=metric`, `:data` DTOs, `RainWindow`, Room `v3 -> v4` (`MIGRATION_3_4` + `4.json`), `MmWeatherInfo` 3 rain labels (`67/67` Roborazzi), `static-audit` (0 blockers), `@compiler`, live API 37 Room v4 + Probes 4A/4B all green.
- Next step: Review CI + PR diff, merge into `feature/MM-02-design-system`, and run `@workflow-orchestrator` on `offline-cached-forecast-staleness`.

## Recent Milestones (Last 5 — Rolling FIFO)

| Date | Feature | Status / PR | SHA | Key Summary |
| :--- | :--- | :--- | :--- | :--- |
| `2026-12-17` | `openweather-units-and-rain-parsing` | `accepted (PR #46)` | `bd94970` | Added `units=metric`, relocated 8 OpenWeather DTOs to `:data` with `@SerializedName("1h")`/`"3h"`, deleted `/ 10` `openWeatherConverter()`, added `:domain` `RainWindow` + Room `v3 -> v4` (`MIGRATION_3_4` + `4.json`), dynamic `MmWeatherInfo` rain-window copy (`67/67` Roborazzi), `5` pure-JVM `@Test`, and live API 37 Room v4 + Probes 4A/4B green. |
| `2026-12-17` | `gps-recovery-fresh-location` | `merged (PR #45)` | `e789abf` | Upgraded `LocationServerDataSourceImpl` to fresh `getCurrentLocation` + `CancellationTokenSource` + `lastLocation` fallback and differentiated `Unavailable` vs `Disabled` in `CityWeatherViewModel`; Round #1 KDoc/comments + live API 37 permission, GPS-toggle & city-switch probes all passed. |
| `2026-12-17` | `favorites-title-and-background-polish` | `merged (PR #44)` | `33862f8` | Renamed `favorite_top_bar_title` to `"Favorite Cities"` in `strings.xml`; verified seamless `#F8F9FA` `DayBaselinePalette` background in OS Light & Dark modes, `67/67` Roborazzi, `@compiler`, and live API 37 Probes 4A/4B. |
| `2026-12-17` | `forecast-atmospheric-backdrop-unification` | `merged (PR #43)` | `5e0b918` | Unified `AuthAtmosphericBackdrop` & `ForecastAtmosphericBackdrop` into stateless `MmAtmosphericBackdrop` (light `0.85f`/`0.65f`, nocturnal `primaryContainer @ 0.95f` + `secondary @ 0.22f`, `ExtremeAlert` `0.85f`/`0.85f`); `67/67` Roborazzi, `@compiler`, live API 37 authenticated Probes 4A/4B green. |
| `2026-12-16` | `auth-textfield-error-stability` | `merged (PR #42)` | `d705a26` | Made `MmTextField` stateless (zero focus-shake), pruned dead `FndMotion.ErrorShake`/`SpringExpressiveFloat`, and added `AuthFieldSupportingText` on `LoginScreen`/`SignUpScreen` (`Δy = 0 px`, `60/60` Roborazzi, `@compiler`, live API 37 green). |
