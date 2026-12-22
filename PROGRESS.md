# Progress Board

## Current State

- Repository root: `.` (base: `feature/MM-02-design-system` @ `5211cc3`, PR #51 merged @ `af74ba0`)
- Canonical verification gate: `./gradlew testPreDebugUnitTest lintPreDebug --parallel --build-cache --configuration-cache` (JDK 21)
- Design System visual gate: `./gradlew :app:verifyRoborazziPreDebug --no-daemon`
- Active / next ready feature: `simplify-di-usecases-and-data-contracts` (`accepted` on `feature/simplify-di-usecases-and-data-contracts` @ `691cf8b`; PR #52 open vs `feature/MM-02-design-system`)
- Open PRs / blockers: `simplify-di-usecases-and-data-contracts` PR #52 open vs `feature/MM-02-design-system` (blocks Slice 3 `simplify-auth-ui-and-speculative-scaling` until merged)
- Last verified: `2026-12-22 @ 691cf8b`

## Active Handoff

- Goal: Human review & merge of `simplify-di-usecases-and-data-contracts` PR (Slice 2/3), then continue sequentially with `simplify-auth-ui-and-speculative-scaling` -> `forecast-ux-and-screen-transitions`.
- In-flight notes / pending decisions: Full 4-Level Validator `ACCEPT` (`36` files, `+87/-418`, `0` blockers/warnings, `131/131` JVM tests, `assemblePreDebug` green, scoped PITest `:usecases` & `:data` `0 SURVIVED`, Room v5 unchanged).
- Next step: Review & merge Slice 2 PR, then start Slice 3 (`simplify-auth-ui-and-speculative-scaling`).

## Recent Milestones (Last 5 — Rolling FIFO)

| Date | Feature | Status / PR | SHA | Key Summary |
| :--- | :--- | :--- | :--- | :--- |
| `2026-12-22` | `simplify-di-usecases-and-data-contracts` | `accepted (PR #52)` | `691cf8b` | Deleted 13 dead/single-use UseCase, Interactor, Hilt module, and `SavedState*Store` files; renamed `LocationRoomDataImpl.kt`; pruned dead DAO/DataSource/Repository methods (`+87/-418`, `131/131` JVM tests, PITest `0 SURVIVED`, Room v5 intact). |
| `2026-12-21` | `cleanup-dead-code-and-unused-resources` | `merged (PR #51)` | `af74ba0` | Deleted legacy `ui/theme/*`, 13 obsolete `ic_launcher*` assets, 3 dead `Extensions.kt` helpers, unused `MmSnackbar(...)`, 3 unused EN/CA strings, and 7 legacy colors; trimmed forbidden-zone KDocs (`+5/-442` lines, `72/72` Roborazzi unchanged, `0` blockers). |
| `2026-12-20` | `catalan-i18n-localization` | `merged (PR #50)` | `c0fbe59` | Added `values-ca/strings.xml` (`87/87` Catalan keys incl. `"Ciutats Favorites"`), `translatable="false"` on brand/config strings, Android 13+ `locales_config.xml`, Round #1 `FavoritesDetailViewModel` locale re-format + `SKILL.md` CodeRabbit post-push rule, and Round #2 OpenWeather `@Query("lang")` (`ca`/`en`). |
| `2026-12-18` | `weather-metric-units-display` | `merged (PR #49)` | `9be9ca5` | Appended metric units (`°C` with `U+00B0`, `hPa`, `mm`) to 7 telemetry strings in `strings.xml`, regenerated `7/72` `MmWeatherInfoKt.*.png` Roborazzi snapshots, and verified `72/72` Roborazzi, `@compiler`, and live API 37 Probes 4A/4B across `FavoritesScreen`, `FavoritesDetailScreen`, and `CityWeatherScreen`. |
| `2026-12-18` | `offline-cached-forecast-staleness` | `merged (PR #48)` | `e4ff17b` | Persisted OpenWeather `dt` via Room `v4 -> v5` (`MIGRATION_4_5` + `5.json`), added `NetworkMonitor`/`ObserveNetworkConnectivityUseCase`, cached-city offline fallback on `CityWeatherViewModel`, passive connectivity staleness on `FavoritesDetailViewModel`, `MmOfflineBanner` (`72/72` Roborazzi, 3/3 PITest, live API 37 Probes 4A/4B), and PR #48 Round #1 fixes (`onCapabilitiesChanged`, `close()`, `permissionsGranted = true`). |
