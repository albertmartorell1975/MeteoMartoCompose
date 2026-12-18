# Progress Board

## Current State

- Repository root: `.` (temporary integration base branch: `feature/MM-02-design-system`)
- Canonical verification gate: `./gradlew testPreDebugUnitTest lintPreDebug --parallel --build-cache --configuration-cache` (JDK 21)
- Design System visual gate: `./gradlew :app:verifyRoborazziPreDebug --no-daemon`
- Active / next ready feature: `catalan-i18n-localization` (`not_started`; blocked until `offline-cached-forecast-staleness` PR merges into `feature/MM-02-design-system`)
- Open PRs / blockers: PR #48 (`feature/offline-cached-forecast-staleness` -> `feature/MM-02-design-system`, accepted @ `1f22ee4`, awaiting human merge)
- Last verified: `2026-12-18 @ 1f22ee4`

## Active Handoff

- Goal: Review and merge the `offline-cached-forecast-staleness` PR into `feature/MM-02-design-system`, then start `catalan-i18n-localization`.
- In-flight notes / pending decisions: `offline-cached-forecast-staleness` passed Foundation v3.3.0 Blind-First Validator (`ACCEPT` @ `07e6a31` -> `1f22ee4`): Room `v4 -> v5` (`MIGRATION_4_5` + `5.json`), `NetworkMonitor`/`AndroidNetworkMonitor`, `MmOfflineBanner` (`72/72` Roborazzi + 5/5 PNG visual audit), 3/3 PITest targets, `@compiler`, and live API 37 Airplane Mode Probes 4A/4B.
- Next step: Human reviews and merges PR for `offline-cached-forecast-staleness` (or leaves PR comments for `review-fix`), then run `@workflow-orchestrator` on `catalan-i18n-localization`.

## Recent Milestones (Last 5 — Rolling FIFO)

| Date | Feature | Status / PR | SHA | Key Summary |
| :--- | :--- | :--- | :--- | :--- |
| `2026-12-18` | `offline-cached-forecast-staleness` | `accepted (PR #48)` | `1f22ee4` | Persisted OpenWeather `dt` via Room `v4 -> v5` (`MIGRATION_4_5` + `5.json`), added `NetworkMonitor`/`ObserveNetworkConnectivityUseCase`, cached-city offline fallback on `CityWeatherViewModel`, passive connectivity staleness on `FavoritesDetailViewModel`, and `MmOfflineBanner` (`72/72` Roborazzi, 3/3 PITest, live API 37 Airplane Mode Probes 4A/4B green). |
| `2026-12-17` | `openweather-units-and-rain-parsing` | `merged (PR #46)` | `5f7fe19` | Added `units=metric`, 8 split `:data` DTOs (`Coordinates`, camelCase `Main`, `Rain` `1h`/`3h`), `:domain` `RainWindow`, Room `v3 -> v4` (`MIGRATION_3_4` + legacy Celsius conversion + `4.json`), targeted `updateFavoriteStatus`, dynamic `MmWeatherInfo` rain-window copy (`67/67` Roborazzi), mandatory PITest (`0 SURVIVED`), and live API 37 Probes 4A/4B green. |
| `2026-12-17` | `gps-recovery-fresh-location` | `merged (PR #45)` | `e789abf` | Upgraded `LocationServerDataSourceImpl` to fresh `getCurrentLocation` + `CancellationTokenSource` + `lastLocation` fallback and differentiated `Unavailable` vs `Disabled` in `CityWeatherViewModel`; Round #1 KDoc/comments + live API 37 permission, GPS-toggle & city-switch probes all passed. |
| `2026-12-17` | `favorites-title-and-background-polish` | `merged (PR #44)` | `33862f8` | Renamed `favorite_top_bar_title` to `"Favorite Cities"` in `strings.xml`; verified seamless `#F8F9FA` `DayBaselinePalette` background in OS Light & Dark modes, `67/67` Roborazzi, `@compiler`, and live API 37 Probes 4A/4B. |
| `2026-12-17` | `forecast-atmospheric-backdrop-unification` | `merged (PR #43)` | `5e0b918` | Unified `AuthAtmosphericBackdrop` & `ForecastAtmosphericBackdrop` into stateless `MmAtmosphericBackdrop` (light `0.85f`/`0.65f`, nocturnal `primaryContainer @ 0.95f` + `secondary @ 0.22f`, `ExtremeAlert` `0.85f`/`0.85f`); `67/67` Roborazzi, `@compiler`, live API 37 authenticated Probes 4A/4B green. |
