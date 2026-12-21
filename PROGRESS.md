# Progress Board

## Current State

- Repository root: `.` (temporary integration base branch: `feature/MM-02-design-system` @ `c0fbe59`)
- Canonical verification gate: `./gradlew testPreDebugUnitTest lintPreDebug --parallel --build-cache --configuration-cache` (JDK 21)
- Design System visual gate: `./gradlew :app:verifyRoborazziPreDebug --no-daemon`
- Active / next ready feature: `cleanup-dead-code-and-unused-resources` (`accepted` on `feature/cleanup-dead-code-and-unused-resources` @ `80be5a1`; awaiting PR review & merge into `feature/MM-02-design-system`)
- Open PRs / blockers: `cleanup-dead-code-and-unused-resources` PR pending merge vs `feature/MM-02-design-system` (blocks Slice 2 `simplify-di-usecases-and-data-contracts` until merged)
- Last verified: `2026-12-21 @ 80be5a1`

## Active Handoff

- Goal: Human review & merge of `cleanup-dead-code-and-unused-resources` PR (Slice 1 of 3), then continue sequentially with `simplify-di-usecases-and-data-contracts` -> `simplify-auth-ui-and-speculative-scaling` -> `forecast-ux-and-screen-transitions`.
- In-flight notes / pending decisions: 3-Block Model Split tested cleanly (`Helium Medium` Implementer -> `Neon Medium` Validator Fast Path `ACCEPT`; `26` files, `+5/-442` lines, `72/72` Roborazzi unchanged, `0` Lint/static-audit blockers).
- Next step: Review & merge Slice 1 PR, then start Slice 2 (`simplify-di-usecases-and-data-contracts`).

## Recent Milestones (Last 5 — Rolling FIFO)

| Date | Feature | Status / PR | SHA | Key Summary |
| :--- | :--- | :--- | :--- | :--- |
| `2026-12-21` | `cleanup-dead-code-and-unused-resources` | `accepted` | `80be5a1` | Deleted legacy `ui/theme/*`, 13 obsolete `ic_launcher*` assets, 3 dead `Extensions.kt` helpers, unused `MmSnackbar(...)`, 3 unused EN/CA strings, and 7 legacy colors; trimmed forbidden-zone KDocs (`+5/-442` lines, `72/72` Roborazzi unchanged, `0` blockers). |
| `2026-12-20` | `catalan-i18n-localization` | `merged (PR #50)` | `c0fbe59` | Added `values-ca/strings.xml` (`87/87` Catalan keys incl. `"Ciutats Favorites"`), `translatable="false"` on brand/config strings, Android 13+ `locales_config.xml`, Round #1 `FavoritesDetailViewModel` locale re-format + `SKILL.md` CodeRabbit post-push rule, and Round #2 OpenWeather `@Query("lang")` (`ca`/`en`). |
| `2026-12-18` | `weather-metric-units-display` | `merged (PR #49)` | `9be9ca5` | Appended metric units (`°C` with `U+00B0`, `hPa`, `mm`) to 7 telemetry strings in `strings.xml`, regenerated `7/72` `MmWeatherInfoKt.*.png` Roborazzi snapshots, and verified `72/72` Roborazzi, `@compiler`, and live API 37 Probes 4A/4B across `FavoritesScreen`, `FavoritesDetailScreen`, and `CityWeatherScreen`. |
| `2026-12-18` | `offline-cached-forecast-staleness` | `merged (PR #48)` | `e4ff17b` | Persisted OpenWeather `dt` via Room `v4 -> v5` (`MIGRATION_4_5` + `5.json`), added `NetworkMonitor`/`ObserveNetworkConnectivityUseCase`, cached-city offline fallback on `CityWeatherViewModel`, passive connectivity staleness on `FavoritesDetailViewModel`, `MmOfflineBanner` (`72/72` Roborazzi, 3/3 PITest, live API 37 Probes 4A/4B), and PR #48 Round #1 fixes (`onCapabilitiesChanged`, `close()`, `permissionsGranted = true`). |
| `2026-12-17` | `openweather-units-and-rain-parsing` | `merged (PR #46)` | `5f7fe19` | Added `units=metric`, 8 split `:data` DTOs (`Coordinates`, camelCase `Main`, `Rain` `1h`/`3h`), `:domain` `RainWindow`, Room `v3 -> v4` (`MIGRATION_3_4` + legacy Celsius conversion + `4.json`), targeted `updateFavoriteStatus`, dynamic `MmWeatherInfo` rain-window copy (`67/67` Roborazzi), mandatory PITest (`0 SURVIVED`), and live API 37 Probes 4A/4B green. |
