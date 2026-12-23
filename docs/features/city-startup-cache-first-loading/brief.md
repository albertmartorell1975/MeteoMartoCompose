# Feature Brief: city-startup-cache-first-loading

## Problem Observed (User Video Review on PR #55)
On cold start at night (e.g., 19:49 in Sabadell), `CityWeatherScreen` displays a bright-white `DayBaselinePalette` (`#F8F9FA`) screen with a loading spinner for ~2.5 seconds (`00:00.0` – `00:02.5`) before snapping abruptly into `NightPalette` (`#0E1419`) with the loaded city forecast (`00:03.0`).

Root cause in `CityWeatherViewModel.performCurrentLocationLoad()`:
- `observeCurrentCity()` is only started **after** `loadCityWeatherByCoordinatesUseCase(...)` finishes (waiting for both GPS fix and OpenWeather network response).
- During those ~2.5 seconds, `state.content` remains `CityContent.Initial`, so `UiState.palette` falls back to bright-white `DayBaselinePalette` (`#F8F9FA`) even when Room already holds the cached current-location city (`justAdded == true`).

## Goal & Expected User-Visible Behavior
Eliminate the jarring bright-white cold-start flash on `CityWeatherScreen` using a **cache-first (Stale-While-Revalidate)** startup flow:
1. When `CityWeatherViewModel.onStart()` runs and Room already contains a cached current-location city (`justAdded == true`), render that cached forecast (and its resolved weather palette, e.g. `NightPalette` `#0E1419`) immediately on startup while the fresh GPS + OpenWeather refresh runs asynchronously.
2. Decide cleanly with Planner how loading feedback behaves when cached data is already visible (e.g., subtle non-blocking refresh state or keeping `MmLoadingOverlay` tinted in the cached city's `NightPalette` instead of a blank white screen — confirm exact UX at the `"planner"` checkpoint).
3. Preserve all existing safety invariants:
   - Passive Initialization Mandate (zero coroutines in `ViewModel.init`).
   - Runtime permission & GPS disabled handling (`NeedsLocation` / rationale / GPS dialog when permissions are missing or GPS is off).
   - Offline cached fallback + staleness banner (`isOffline` + `lastUpdatedTimestamp`) when offline or on network timeout.
   - `KEY_IS_NIGHT` `SavedStateHandle` sync for `FavoritesScreen` Process Death continuity.
   - `ExtremeAlert` strictly evaluated only after fresh/valid threshold check (`CONSTRAINTS.md` #14).
4. Evaluate whether the Android 12+ starting splash (`Theme.MeteoMartoCompose.Starting` / `values-night`) or initial cold-start empty-DB fallback should also respect system night mode to avoid a bright flash on first-ever launch at night.

## Technical Context & Constraints
- Inspect `CityWeatherViewModel.kt`, `CityWeatherScreen.kt`, `Navigation.kt` (`isShellLoading` + `MmLoadingOverlay`), `themes.xml` (`values/` & `values-night/`), and `CityWeatherViewModelTest.kt`.
- Preserve `72/72` Roborazzi Design System snapshots and verify live cold-start transitions (daytime & nighttime) plus Probes 4A/4B on API 37 emulator.
