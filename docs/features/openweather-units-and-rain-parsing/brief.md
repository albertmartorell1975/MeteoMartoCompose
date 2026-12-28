# Feature Brief: openweather-units-and-rain-parsing

## Goal & Expected User-Visible Behavior
Display accurate Celsius temperatures (`temp`, `temp_min`, `temp_max`) and accurate recent rainfall volume (`rain`) from OpenWeather on both Current Location and Favorite City forecast screens.

## Technical Context & Constraints
- **Temperature bug:** `CityWeatherServerDataSource.getWeather` calls OpenWeather `data/2.5/weather` without `units=metric`, so the API returns Kelvin (e.g. `285.15 K` for `12.0 °C`). `CityMapper.toRoom()` then passes `main.temp` / `temp_min` / `temp_max` through `Double.openWeatherConverter()` (`Extensions.kt`), which divides by `10` (`285.15 / 10 = 28.5`) instead of converting Kelvin to Celsius or requesting `units=metric`.
- **Rain bug:** OpenWeather returns `"rain": { "1h": <mm> }` (and optionally `"3h"`), whereas `domain/.../response/Rain.kt` declares `val quantity: Double` without Gson `@SerializedName("1h")` mapping, so Gson always deserializes `rain.quantity` as `0.0` even during heavy rain.
- Keep `:domain` free of Android/Gson framework annotations if DTOs are moved/adapted in `:data` or mapped cleanly according to `AGENTS.md` / `CONSTRAINTS.md`.
- Verify `HighTemperatureAlert` threshold comparisons (`temperature > threshold` in °C) and all existing unit tests remain consistent once real Celsius values are stored.

## Key Verification Expectations
- Pure JVM unit tests verify metric temperature mapping (no `/ 10` distortion, accurate negative/zero/positive Celsius values) and OpenWeather `"rain": { "1h": ... }` / missing-rain JSON deserialization.
