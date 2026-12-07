# PR Review Feedback: city-forecast-threshold-and-weather-info

## PR Review Round #1
- **PR:** `#27` (`feature/city-forecast-threshold-and-weather-info` -> `feature/MM-02-design-system`)
- **Base Head SHA:** `bb46c63efc67a1dc99f7333c3c70705e2343fa25`
- **Reviewer:** `@albertmartorell1975` (`OWNER`)
- **Date:** `2026-12-07`
- **Developer-Approved Resolution:** **Option 1 (KISS / DRY)** — Keep PR `#27` strictly scoped to the `CheckTemperatureThresholdUseCase` strict `>` boundary fix + `CheckTemperatureThresholdUseCaseTest` (`10/10` PITest KILLED) and revert `MmWeatherInfo.kt`, `CityWeatherScreen.kt`, `FavoritesDetailScreen.kt` (and `docs/design-system.md#L93` during Stage 5 Consolidation) to base `feature/MM-02-design-system` (`2bf8d46`). This avoids duplicating `CityForecastUiModel` with an extra `MmWeatherInfoData` wrapper inside the Layer-Based `:app` module.

### Findings & Actions

#### Finding 1 — Revert `MmWeatherInfo.kt` decoupling & call-site edits (`MmWeatherInfo.kt#L49`, `MmWeatherInfo.kt#L154`)
- **Reviewer feedback (`4787079186`, `4787087748`):** Questioned the benefit of replacing `CityWeatherDomain` with 11 loose parameters and rejected the 8 `private const val PREVIEW_*` constants; after reviewing alternatives, developer chose **Option 1 (KISS / DRY)** to avoid duplicating `CityForecastUiModel` with a second data class inside `:app`.
- **Action (`workflow-implementer`):**
  1. Restore `app/src/main/java/com/martorell/albert/meteomartocompose/ui/designsystem/components/MmWeatherInfo.kt`, `app/src/main/java/com/martorell/albert/meteomartocompose/ui/screens/city/CityWeatherScreen.kt`, and `app/src/main/java/com/martorell/albert/meteomartocompose/ui/screens/favorites/FavoritesDetailScreen.kt` verbatim to `2bf8d46` (`feature/MM-02-design-system`).
  2. Keep `usecases/src/main/java/com/martorell/albert/meteomartocompose/usecases/cityweather/CheckTemperatureThresholdUseCase.kt` (including its Stage 4 English KDoc) and `usecases/src/test/java/com/martorell/albert/meteomartocompose/usecases/cityweather/CheckTemperatureThresholdUseCaseTest.kt` intact.
  3. Do NOT modify `docs/design-system.md` or `spec.md` (orchestrator reverts `docs/design-system.md#L93` during Stage 5 Consolidation).

#### Finding 2 — Reviewer Questions on PITest & Process Death (`review #6173004782`)
- **Action (`workflow-orchestrator` post-push comment on PR `#27`):**
  - Confirm PITest was executed on `:usecases` (`10/10` mutations KILLED, `ConditionalsBoundaryMutator` `>` -> `>=` KILLED, `100%` line coverage & test strength).
  - Confirm Level 4 Process Death is `N/A` because PR `#27` modifies strictly `:usecases` (`CheckTemperatureThresholdUseCase`) with zero stateful screens, ViewModels, `SavedStateHandle`, or navigation changes (Probes 4A/4B run in downstream `city-forecast-state-and-palette`).
