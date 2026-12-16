# Feature Brief: forecast-atmospheric-backdrop-unification

## Goal & Expected User-Visible Behavior
`CityForecastScreen` (both current location and favorite city detail) keeps deterministic KISS dynamic weather palettes (`ExtremeAlert > Night > Sunny > Rain > DayBaseline`, resolved from OpenWeather condition and day/night `isNight`) while displaying the same clear, balanced atmospheric radial gradient geometry and intensity used on `Login` and `SignUp`.

## Technical Context & Constraints
- Unify the duplicated `AuthAtmosphericBackdrop` (`AuthFormSupport.kt`, strengthened in PR #41 `e312adc` to two radial glows at `0.85f` / `0.65f` alpha and `0.88f` / `0.78f` radius) and `ForecastAtmosphericBackdrop` (`ForecastAtmosphericBackdrop.kt`, still at faint `0.38f` / `0.26f` / `0.20f` alphas) into a single shared atmospheric backdrop composable consuming active `MeteoMartoTheme.colors` container tokens (`primaryContainer`, `secondaryContainer`).
- Calibrate radial glow contrast if needed for dark polarity (`NightPalette`) so foreground typography, cards, and top/bottom chrome maintain WCAG AA legibility across all 4 forecast palettes (`DayBaseline`, `Sunny`, `Rain`, `Night`).
- Preserve `HighTemperatureAlertScreen`'s dedicated `thermalAlertBackdrop` and keep `FavoritesScreen` shell strictly neutral (`DayBaselinePalette` with no atmospheric backdrop glow).
- Keep edge-to-edge full-bleed continuity behind status bar and navigation bar (`Navigation.kt` shell) and update `DESIGN.md` / `docs/design-system.md` if a shared Design System component (`Mm*`) is introduced.

## Key Verification Expectations
- `./gradlew testPreDebugUnitTest lintPreDebug --parallel --build-cache --configuration-cache`
- `./gradlew :app:verifyRoborazziPreDebug --no-daemon` (record updated snapshots only if a Design System component preview is added/modified)
- Verify visually on emulator across light (`DayBaseline`, `Sunny`, `Rain`) and dark (`Night`) forecast palettes that the atmospheric gradient matches `Login`/`SignUp` clarity with zero contrast or edge-to-edge regressions.
