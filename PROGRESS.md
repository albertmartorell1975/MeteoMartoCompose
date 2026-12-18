# Progress Board

## Current State

- Repository root: `.` (temporary integration base branch: `feature/MM-02-design-system`)
- Canonical verification gate: `./gradlew testPreDebugUnitTest lintPreDebug --parallel --build-cache --configuration-cache` (JDK 21)
- Design System visual gate: `./gradlew :app:verifyRoborazziPreDebug --no-daemon`
- Active / next ready feature: `weather-metric-units-display` (`accepted` on `feature/weather-metric-units-display` @ `f2dd81a`; awaiting PR merge into `feature/MM-02-design-system`)
- Open PRs / blockers: `weather-metric-units-display` PR open vs `feature/MM-02-design-system` (blocks `catalan-i18n-localization` until merged)
- Last verified: `2026-12-18 @ f2dd81a`

## Active Handoff

- Goal: Human review and merge of `weather-metric-units-display` PR, then run `catalan-i18n-localization`.
- In-flight notes / pending decisions: `weather-metric-units-display` accepted (`static-audit.mjs` 0 blockers, `72/72` Roborazzi, `@compiler`, emulator Probes 4A/4B).
- Next step: Review & merge the PR for `weather-metric-units-display`, then run `@workflow-orchestrator`.

## Recent Milestones (Last 5 — Rolling FIFO)

| Date | Feature | Status / PR | SHA | Key Summary |
| :--- | :--- | :--- | :--- | :--- |
| `2026-12-18` | `weather-metric-units-display` | `accepted (PR #49)` | `f2dd81a` | Appended metric units (`°C` with `U+00B0`, `hPa`, `mm`) to 7 telemetry strings in `strings.xml`, regenerated `7/72` `MmWeatherInfoKt.*.png` Roborazzi snapshots, and verified `72/72` Roborazzi, `@compiler`, and live API 37 Probes 4A/4B across `FavoritesScreen`, `FavoritesDetailScreen`, and `CityWeatherScreen`. |
| `2026-12-18` | `offline-cached-forecast-staleness` | `merged (PR #48)` | `e4ff17b` | Persisted OpenWeather `dt` via Room `v4 -> v5` (`MIGRATION_4_5` + `5.json`), added `NetworkMonitor`/`ObserveNetworkConnectivityUseCase`, cached-city offline fallback on `CityWeatherViewModel`, passive connectivity staleness on `FavoritesDetailViewModel`, `MmOfflineBanner` (`72/72` Roborazzi, 3/3 PITest, live API 37 Probes 4A/4B), and PR #48 Round #1 fixes (`onCapabilitiesChanged`, `close()`, `permissionsGranted = true`). |
| `2026-12-17` | `openweather-units-and-rain-parsing` | `merged (PR #46)` | `5f7fe19` | Added `units=metric`, 8 split `:data` DTOs (`Coordinates`, camelCase `Main`, `Rain` `1h`/`3h`), `:domain` `RainWindow`, Room `v3 -> v4` (`MIGRATION_3_4` + legacy Celsius conversion + `4.json`), targeted `updateFavoriteStatus`, dynamic `MmWeatherInfo` rain-window copy (`67/67` Roborazzi), mandatory PITest (`0 SURVIVED`), and live API 37 Probes 4A/4B green. |
| `2026-12-17` | `gps-recovery-fresh-location` | `merged (PR #45)` | `e789abf` | Upgraded `LocationServerDataSourceImpl` to fresh `getCurrentLocation` + `CancellationTokenSource` + `lastLocation` fallback and differentiated `Unavailable` vs `Disabled` in `CityWeatherViewModel`; Round #1 KDoc/comments + live API 37 permission, GPS-toggle & city-switch probes all passed. |
| `2026-12-17` | `favorites-title-and-background-polish` | `merged (PR #44)` | `33862f8` | Renamed `favorite_top_bar_title` to `"Favorite Cities"` in `strings.xml`; verified seamless `#F8F9FA` `DayBaselinePalette` background in OS Light & Dark modes, `67/67` Roborazzi, `@compiler`, and live API 37 Probes 4A/4B. |
