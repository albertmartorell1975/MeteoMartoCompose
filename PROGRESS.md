# Progress Board

## Current State

- Repository root: `.` (temporary integration base branch: `feature/MM-02-design-system` @ `9be9ca5`)
- Canonical verification gate: `./gradlew testPreDebugUnitTest lintPreDebug --parallel --build-cache --configuration-cache` (JDK 21)
- Design System visual gate: `./gradlew :app:verifyRoborazziPreDebug --no-daemon`
- Active / next ready feature: `catalan-i18n-localization` (`not_started` on `feature/catalan-i18n-localization`; `spec.md` drafted, `complexity: low`, awaiting planner review checkpoint)
- Open PRs / blockers: None (`weather-metric-units-display` PR #49 merged @ `9be9ca5`)
- Last verified: `2026-12-18 @ 9be9ca5`

## Active Handoff

- Goal: Human review & approval of `docs/features/catalan-i18n-localization/spec.md` (`require_review_after: "planner"`), then run Stages 2–5 (`workflow-implementer` ⇄ `workflow-validator` → PR).
- In-flight notes / pending decisions: Pure XML/manifest localization (`5` files, `0` Kotlin edits, `0` new tests, `72/72` Roborazzi unchanged, `UI Involved: yes`); OpenWeather API `lang` parameter explicitly excluded per `brief.md`.
- Next step: Approve `spec.md` (optionally switching active chat model to `Medium` per `complexity: low` guidance) to start Stage 2 implementation.

## Recent Milestones (Last 5 — Rolling FIFO)

| Date | Feature | Status / PR | SHA | Key Summary |
| :--- | :--- | :--- | :--- | :--- |
| `2026-12-18` | `weather-metric-units-display` | `merged (PR #49)` | `9be9ca5` | Appended metric units (`°C` with `U+00B0`, `hPa`, `mm`) to 7 telemetry strings in `strings.xml`, regenerated `7/72` `MmWeatherInfoKt.*.png` Roborazzi snapshots, and verified `72/72` Roborazzi, `@compiler`, and live API 37 Probes 4A/4B across `FavoritesScreen`, `FavoritesDetailScreen`, and `CityWeatherScreen`. |
| `2026-12-18` | `offline-cached-forecast-staleness` | `merged (PR #48)` | `e4ff17b` | Persisted OpenWeather `dt` via Room `v4 -> v5` (`MIGRATION_4_5` + `5.json`), added `NetworkMonitor`/`ObserveNetworkConnectivityUseCase`, cached-city offline fallback on `CityWeatherViewModel`, passive connectivity staleness on `FavoritesDetailViewModel`, `MmOfflineBanner` (`72/72` Roborazzi, 3/3 PITest, live API 37 Probes 4A/4B), and PR #48 Round #1 fixes (`onCapabilitiesChanged`, `close()`, `permissionsGranted = true`). |
| `2026-12-17` | `openweather-units-and-rain-parsing` | `merged (PR #46)` | `5f7fe19` | Added `units=metric`, 8 split `:data` DTOs (`Coordinates`, camelCase `Main`, `Rain` `1h`/`3h`), `:domain` `RainWindow`, Room `v3 -> v4` (`MIGRATION_3_4` + legacy Celsius conversion + `4.json`), targeted `updateFavoriteStatus`, dynamic `MmWeatherInfo` rain-window copy (`67/67` Roborazzi), mandatory PITest (`0 SURVIVED`), and live API 37 Probes 4A/4B green. |
| `2026-12-17` | `gps-recovery-fresh-location` | `merged (PR #45)` | `e789abf` | Upgraded `LocationServerDataSourceImpl` to fresh `getCurrentLocation` + `CancellationTokenSource` + `lastLocation` fallback and differentiated `Unavailable` vs `Disabled` in `CityWeatherViewModel`; Round #1 KDoc/comments + live API 37 permission, GPS-toggle & city-switch probes all passed. |
| `2026-12-17` | `favorites-title-and-background-polish` | `merged (PR #44)` | `33862f8` | Renamed `favorite_top_bar_title` to `"Favorite Cities"` in `strings.xml`; verified seamless `#F8F9FA` `DayBaselinePalette` background in OS Light & Dark modes, `67/67` Roborazzi, `@compiler`, and live API 37 Probes 4A/4B. |
