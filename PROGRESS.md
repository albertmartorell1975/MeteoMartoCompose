# Progress Board

## Current State

- Repository root: `.` (temporary integration base branch: `feature/MM-02-design-system` @ `9be9ca5`)
- Canonical verification gate: `./gradlew testPreDebugUnitTest lintPreDebug --parallel --build-cache --configuration-cache` (JDK 21)
- Design System visual gate: `./gradlew :app:verifyRoborazziPreDebug --no-daemon`
- Active / next ready feature: `catalan-i18n-localization` (`accepted` on `feature/catalan-i18n-localization` @ `1b2c932`; PR #50 Round #1 applied, awaiting merge into `feature/MM-02-design-system`)
- Open PRs / blockers: `catalan-i18n-localization` PR #50 open vs `feature/MM-02-design-system` (blocks `codebase-simplification-anti-overengineering` until merged)
- Last verified: `2026-12-18 @ 1b2c932`

## Active Handoff

- Goal: Human review and merge of `catalan-i18n-localization` PR #50, then add `openweather-localized-descriptions` (`lang` API parameter) and sync `workflow-orchestrator/SKILL.md` to Foundation via `@foundation-evolve`.
- In-flight notes / pending decisions: PR #50 Round #1 accepted (`FavoritesDetailViewModel` locale re-format on `onStart()` + `workflow-orchestrator/SKILL.md` CodeRabbit post-push sequencing rule); `static-audit.mjs` 0 blockers, `3/3` `FavoritesDetailViewModelTest`, `0` Lint issues, `72/72` Roborazzi & API 37 Probes 4A/4B carried forward from `bd0bcce`.
- Next step: Review & merge PR #50, then run `@foundation-evolve` / start `openweather-localized-descriptions`.

## Recent Milestones (Last 5 — Rolling FIFO)

| Date | Feature | Status / PR | SHA | Key Summary |
| :--- | :--- | :--- | :--- | :--- |
| `2026-12-18` | `catalan-i18n-localization` | `accepted (PR #50)` | `1b2c932` | Added `values-ca/strings.xml` (`87/87` Catalan keys incl. `"Ciutats Favorites"`), `translatable="false"` on brand/config strings, Android 13+ `locales_config.xml` (`en`, `ca`), PR #50 Round #1 `FavoritesDetailViewModel` locale re-format on `onStart()`, and post-push CodeRabbit trigger sequencing in `workflow-orchestrator/SKILL.md`. |
| `2026-12-18` | `weather-metric-units-display` | `merged (PR #49)` | `9be9ca5` | Appended metric units (`°C` with `U+00B0`, `hPa`, `mm`) to 7 telemetry strings in `strings.xml`, regenerated `7/72` `MmWeatherInfoKt.*.png` Roborazzi snapshots, and verified `72/72` Roborazzi, `@compiler`, and live API 37 Probes 4A/4B across `FavoritesScreen`, `FavoritesDetailScreen`, and `CityWeatherScreen`. |
| `2026-12-18` | `offline-cached-forecast-staleness` | `merged (PR #48)` | `e4ff17b` | Persisted OpenWeather `dt` via Room `v4 -> v5` (`MIGRATION_4_5` + `5.json`), added `NetworkMonitor`/`ObserveNetworkConnectivityUseCase`, cached-city offline fallback on `CityWeatherViewModel`, passive connectivity staleness on `FavoritesDetailViewModel`, `MmOfflineBanner` (`72/72` Roborazzi, 3/3 PITest, live API 37 Probes 4A/4B), and PR #48 Round #1 fixes (`onCapabilitiesChanged`, `close()`, `permissionsGranted = true`). |
| `2026-12-17` | `openweather-units-and-rain-parsing` | `merged (PR #46)` | `5f7fe19` | Added `units=metric`, 8 split `:data` DTOs (`Coordinates`, camelCase `Main`, `Rain` `1h`/`3h`), `:domain` `RainWindow`, Room `v3 -> v4` (`MIGRATION_3_4` + legacy Celsius conversion + `4.json`), targeted `updateFavoriteStatus`, dynamic `MmWeatherInfo` rain-window copy (`67/67` Roborazzi), mandatory PITest (`0 SURVIVED`), and live API 37 Probes 4A/4B green. |
| `2026-12-17` | `gps-recovery-fresh-location` | `merged (PR #45)` | `e789abf` | Upgraded `LocationServerDataSourceImpl` to fresh `getCurrentLocation` + `CancellationTokenSource` + `lastLocation` fallback and differentiated `Unavailable` vs `Disabled` in `CityWeatherViewModel`; Round #1 KDoc/comments + live API 37 permission, GPS-toggle & city-switch probes all passed. |
