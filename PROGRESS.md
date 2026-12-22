# Progress Board

## Current State

- Repository root: `.` (base: `feature/MM-02-design-system` @ `e08834f`, PR #52 merged)
- Canonical verification gate: `./gradlew testPreDebugUnitTest lintPreDebug --parallel --build-cache --configuration-cache` (JDK 21)
- Design System visual gate: `./gradlew :app:verifyRoborazziPreDebug --no-daemon`
- Active / next ready feature: `simplify-auth-ui-and-speculative-scaling` (`accepted` on `feature/simplify-auth-ui-and-speculative-scaling` @ `1c163c2`; PR #53 open vs `feature/MM-02-design-system`)
- Open PRs / blockers: `simplify-auth-ui-and-speculative-scaling` PR #53 open vs `feature/MM-02-design-system` (blocks `forecast-ux-and-screen-transitions` until merged)
- Last verified: `2026-12-22 @ 1c163c2`

## Active Handoff

- Goal: Human review & merge of `simplify-auth-ui-and-speculative-scaling` PR #53 (Slice 3/3), then continue with `forecast-ux-and-screen-transitions`.
- In-flight notes / pending decisions: Full 4-Level Validator `ACCEPT` (`13` files, `+300/-596`, `0` blockers/warnings, `131/131` forced JVM/Roborazzi tests, `72/72` Roborazzi unchanged, API 37 Probes 4A/4B across all 5 screens + native `font_scale=2.0`).
- Next step: Review & merge Slice 3 PR, then start `forecast-ux-and-screen-transitions`.

## Recent Milestones (Last 5 — Rolling FIFO)

| Date | Feature | Status / PR | SHA | Key Summary |
| :--- | :--- | :--- | :--- | :--- |
| `2026-12-22` | `simplify-auth-ui-and-speculative-scaling` | `accepted (PR #53)` | `1c163c2` | Extracted shared `AuthFormContent` into `AuthFormSupport.kt` and removed unused `UserPreferences`/`FndDesignSystemViewModel`/`FndDensityProvider` + `androidx-datastore-preferences` (`+300/-596`, `131/131` tests, `72/72` Roborazzi, API 37 Probes 4A/4B across 5 screens). |
| `2026-12-22` | `simplify-di-usecases-and-data-contracts` | `merged (PR #52)` | `e08834f` | Deleted 13 dead/single-use UseCase, Interactor, Hilt module, and `SavedState*Store` files; renamed `LocationRoomDataImpl.kt`; pruned dead DAO/DataSource/Repository methods (`+87/-418`, `131/131` JVM tests, PITest `0 SURVIVED`, Room v5 intact). |
| `2026-12-21` | `cleanup-dead-code-and-unused-resources` | `merged (PR #51)` | `af74ba0` | Deleted legacy `ui/theme/*`, 13 obsolete `ic_launcher*` assets, 3 dead `Extensions.kt` helpers, unused `MmSnackbar(...)`, 3 unused EN/CA strings, and 7 legacy colors; trimmed forbidden-zone KDocs (`+5/-442` lines, `72/72` Roborazzi unchanged, `0` blockers). |
| `2026-12-20` | `catalan-i18n-localization` | `merged (PR #50)` | `c0fbe59` | Added `values-ca/strings.xml` (`87/87` Catalan keys incl. `"Ciutats Favorites"`), `translatable="false"` on brand/config strings, Android 13+ `locales_config.xml`, Round #1 `FavoritesDetailViewModel` locale re-format + `SKILL.md` CodeRabbit post-push rule, and Round #2 OpenWeather `@Query("lang")` (`ca`/`en`). |
| `2026-12-18` | `weather-metric-units-display` | `merged (PR #49)` | `9be9ca5` | Appended metric units (`°C` with `U+00B0`, `hPa`, `mm`) to 7 telemetry strings in `strings.xml`, regenerated `7/72` `MmWeatherInfoKt.*.png` Roborazzi snapshots, and verified `72/72` Roborazzi, `@compiler`, and live API 37 Probes 4A/4B across `FavoritesScreen`, `FavoritesDetailScreen`, and `CityWeatherScreen`. |
