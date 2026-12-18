# Feature Brief: weather-metric-units-display

## Goal & Expected User-Visible Behavior
All numeric weather telemetry values displayed across the app include their corresponding metric measurement units so users immediately understand each reading:
- **Temperature** (`CityWeatherScreen`, `FavoritesDetailScreen`, `FavoriteItem`, and `HighTemperatureAlertScreen` / notification): degrees Celsius (`°C`) for current, min, and max temperatures.
- **Atmospheric pressure** (`CityWeatherScreen`, `FavoritesDetailScreen`): hectopascals (`hPa`).
- **Rain volume** (`CityWeatherScreen`, `FavoritesDetailScreen`): millimeters (`mm`) for both 1-hour and 3-hour precipitation windows (`No recent rain` remains unitless).

## Technical Context & Constraints
- Sequenced immediately before `catalan-i18n-localization` so all English string resources in `app/src/main/res/values/strings.xml` include final unit formatting before Catalan translation begins.
- OpenWeather requests already use `units=metric` (from `openweather-units-and-rain-parsing`), returning temperature in `°C`, atmospheric pressure in `hPa`, and rain volume in `mm`.
- Keep `CityForecastUiModel` / `CityForecastUiMapper` unit-free and localize unit suffixes in `app/src/main/res/values/strings.xml` (`city_current_temperature`, `city_min_temperature`, `city_max_temperature`, `city_pressure`, `city_rain_last_hour`, `city_rain_last_3_hours`, and audit `favorite_item_temperature` / `high_temp_notif_content` for consistent `°C` formatting).
- Update affected `MmWeatherInfo` Roborazzi Design System golden snapshots (`:app:recordRoborazziPreDebug` / `:app:verifyRoborazziPreDebug`).

## Key Verification Expectations
- Verify unit formatting across `MmWeatherInfo` (`CityWeatherScreen` & `FavoritesDetailScreen`), `FavoriteItem` (`FavoritesScreen`), and `HighTemperatureAlertScreen`.
- Verify Roborazzi Design System golden snapshots and canonical verification gate (`testPreDebugUnitTest lintPreDebug`) pass cleanly.
