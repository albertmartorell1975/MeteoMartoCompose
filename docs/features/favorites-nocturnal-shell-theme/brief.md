# Feature Brief: favorites-nocturnal-shell-theme

## Goal & Expected User-Visible Behavior
Eliminate the jarring bright-white flash when navigating at night between `CityWeatherScreen` (`NightPalette` `#0E1419`) → `FavoritesScreen` (`DayBaselinePalette` `#F8F9FA`) → `FavoritesDetailScreen` (`NightPalette` `#0E1419`).

1. **Ambient nocturnal shell on `FavoritesScreen`**: When the user's current location is at night (`isNight == true` / `dashboardUiState?.palette == NightPalette`), `FavoritesScreen`'s shell (background, `TopAppBarCustom`, status/navigation bars, and bottom `NavigationBar`/`NavigationRail`) adopts `NightPalette` (`#0E1419` background, `#1A2025` nav bar, `#332B66` active pill). During daytime (`!isNight`), `FavoritesScreen` retains the neutral `DayBaselinePalette` (`#F8F9FA`).
2. **Per-city card palettes preserved with crisp dark-mode elevation**: Each `FavoriteItem` continues wrapping itself in `MeteoMartoTheme(palette = city.palette)`.
   - Nighttime favorite cards on a dark shell elevate cleanly using `surfaceContainerHigh` (`#242B30`) → `primaryContainer` (`#332B66`) with the `1.dp` `outlineVariant` (`#44474C`) border.
   - Daytime favorite cards in other timezones (`Sunny`, `Rain`, `DayBaseline`) preserve their bright atmospheric gradients and high-contrast dark text.

## Approved Visual Reference (Nano Banana Exploration)
- Daytime shell reference (DO NOT convert to `res/drawable/`): `docs/features/favorites-nocturnal-shell-theme/ui/screens/favorites_day_shell_mockup.jpg`
- Nighttime shell reference (DO NOT convert to `res/drawable/`): `docs/features/favorites-nocturnal-shell-theme/ui/screens/favorites_night_shell_mockup.jpg`

## Technical Context & Constraints
- Update `DESIGN.md` and `docs/navigation-shell.md` to record that `FavoritesScreen` reflects ambient day/night (`NightPalette` when current location is at night, `DayBaselinePalette` otherwise) while keeping `ExtremeAlert` strictly scoped to current-location forecast / `HighTemperatureAlert`.
- Preserve `72/72` Roborazzi snapshots unless a Design System `@Preview` intentionally changes.
- Verify live API 37 emulator transitions (`City <-> Favorites <-> FavoritesDetail`) under both daytime and nighttime palettes plus Probes 4A/4B.
