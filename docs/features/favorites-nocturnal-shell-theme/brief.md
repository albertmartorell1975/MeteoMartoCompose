# Feature Brief: favorites-nocturnal-shell-theme

## Goal & Expected User-Visible Behavior
Eliminate the jarring bright-white flash and abrupt transition feel when navigating at night between `CityWeatherScreen` (`NightPalette` `#0E1419`) → `FavoritesScreen` → `FavoritesDetailScreen` (`NightPalette` `#0E1419`):

1. **Ambient nocturnal shell on `FavoritesScreen` (driven strictly by `isNight`)**:
   - When the user's current location is at night (explicitly driven by the current location's `isNight == true` state, **never** by checking `dashboardUiState?.palette == NightPalette` — because an active nighttime `ExtremeAlert` resolves `ExtremeAlertPalette` while it is still night), `FavoritesScreen`'s shell (background, `TopAppBarCustom`, status/navigation bars, and bottom `NavigationBar`/`NavigationRail`) adopts `NightPalette` (`#0E1419` background, `#1A2025` nav bar, `#332B66` active pill).
   - During daytime (`!isNight`, or when no current-location forecast is loaded yet), `FavoritesScreen` retains the neutral `DayBaselinePalette` (`#F8F9FA`).
   - Mirror `CityWeatherContent` / `FavoritesDetailContent` by supporting `drawOwnBackdrop: Boolean = true` on `FavoritesContent` (passing `drawOwnBackdrop = false` from shell-hosted `FavoritesScreen` so `MmScaffold` uses `Color.Transparent` instead of painting an opaque rectangle over `NavigationShell`'s animated background, while preserving standalone `@Preview`s).
2. **Per-city card palettes preserved with crisp dark-mode elevation**:
   - Each `FavoriteItem` continues wrapping itself in `MeteoMartoTheme(palette = city.palette)`.
   - Nighttime favorite cards (`NightPalette`) elevate cleanly over the `#0E1419` dark shell using `surfaceContainerHigh` (`#242B30`) → `primaryContainer` (`#332B66`) with the `1.dp` `outlineVariant` (`#44474C`) border (matching the approved Nano Banana night mockup).
   - Daytime favorite cards in other timezones (`Sunny`, `Rain`, `DayBaseline`) preserve their bright atmospheric gradients and high-contrast dark text.
   - Ensure `FavoriteEmptyState`, `FavoritesContent` error state, and `DeleteFavoriteConfirmationDialog` inherit the active `FavoritesScreen` shell palette (`NightPalette` at night, `DayBaselinePalette` during the day) cleanly instead of hardcoding `DayBaselinePalette`.
3. **Smooth, clearly perceptible "Brisa i Boira" v2 navigation motion (folded in from PR #54 Round #2)**:
   - Replace front-loaded `EaseOutQuart` (`CubicBezierEasing(0.25f, 1f, 0.5f, 1f)`, which finishes ~76% of travel in the first 100ms) with smooth `FastOutSlowInEasing` in `FndMotion.kt` / `NavTransitions.kt`:
     - **Brisa lateral (`Favorites <-> FavoritesDetail`, `Login <-> SignUp`)**: `NAVIGATION_SLIDE_FRACTION = 0.30f`, `NAVIGATION_EXIT_SLIDE_FRACTION = 0.15f`, `SlideOffsetSpec` (`420ms`), `SlideFadeEnterSpec` (`360ms`), `SlideFadeExitSpec` (`300ms`).
     - **Boira ascendent/descendent (`City <-> Favorites`, `Auth <-> Dashboard`)**: `NAVIGATION_DRIFT_FRACTION = 0.05f` (upward enter), `NAVIGATION_EXIT_DRIFT_FRACTION = 0.04f` (downward exit), `FadeThroughExitSpec`/`FadeThroughExitDriftSpec` (`220ms`), `FadeThroughEnterSpec`/`FadeThroughDriftSpec` (`360ms`, `delayMillis = 80`).
     - **Shell surface & background crossfade**: `SurfaceColorSpec` (`480ms` `FastOutSlowInEasing`) and `SurfaceFadeSpec` (`340ms` `FastOutSlowInEasing`), removing the unused `NavigationEasing` constant.

## Approved Visual Reference (Nano Banana Exploration)
- Daytime shell reference (DO NOT convert to `res/drawable/`): `docs/features/favorites-nocturnal-shell-theme/ui/screens/favorites_day_shell_mockup.jpg`
- Nighttime shell reference (DO NOT convert to `res/drawable/`): `docs/features/favorites-nocturnal-shell-theme/ui/screens/favorites_night_shell_mockup.jpg`

## Technical Context & Constraints
- Update `DESIGN.md` and `docs/navigation-shell.md` (Stage 4 Orchestrator) to record that `FavoritesScreen` reflects ambient day/night (`NightPalette` when current location `isNight == true`, `DayBaselinePalette` otherwise) while keeping `ExtremeAlert` strictly scoped to current-location forecast / `HighTemperatureAlert` (`CONSTRAINTS.md` rule #14 preserved).
- Check whether `CityWeatherViewModel.UiState` or `CityForecastUiModel` already exposes `isNight` (or how `NavigationShell` should read `isNight` cleanly without adding unnecessary layers or violating Clean Architecture).
- Preserve `72/72` Roborazzi Design System snapshots (no unintended drift on `ui.designsystem.components`).
- Verify live API 37 emulator transitions (`City <-> Favorites <-> FavoritesDetail`) under daytime and nighttime states plus Probes 4A/4B.
