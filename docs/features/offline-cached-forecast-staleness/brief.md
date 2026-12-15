# Feature Brief: offline-cached-forecast-staleness

## Goal & Expected User-Visible Behavior
When offline, `CityWeatherScreen` (if a cached city exists in Room) and `FavoritesDetailScreen` display the stored forecast with a discreet `"Offline · Last updated: <date/time>"` banner instead of hiding data; `ErrorForecastScreen` is shown only when no cached city is available.

## Technical Context & Constraints
- Pixel 7a finding #6b (user decision): persist forecast observation/fetch timestamp (OpenWeather `dt` / epoch millis) via an explicit non-destructive Room `Migration` with exported `app/schemas/` JSON (zero `fallbackToDestructiveMigration`).
- Propagate through `CityWeatherDomain` -> `CityForecastUiModel`.
- Fall back to the cached Room city when offline on `CityWeatherScreen` (showing `ErrorForecastScreen` only when cache is empty), and display a discreet `"Offline · Last updated: <date/time>"` banner on both `CityWeatherScreen` and `FavoritesDetailScreen`.

## Key Verification Expectations
- Pure JVM unit tests verify Room schema migration for `lastUpdatedEpochMillis`, timestamp formatting, offline fallback to cached city on `CityWeatherViewModel`, and staleness state on `FavoritesDetailViewModel` (plus opt-in diff-scoped PITest on touched pure JVM modules).
