# Feature Brief: favorites-detail-hero-transition

## Goal & Expected User-Visible Behavior
Upgrade the `FavoritesScreen` (`FavoriteItem`) ↔ `FavoritesDetailScreen` navigation transition to a smooth Jetpack Compose **Hero / Shared Element Container Transform** (`SharedTransitionLayout` + `Modifier.sharedBounds(...)` / `Modifier.sharedElement(...)`):
1. When the user taps a `FavoriteItem` card in `FavoritesScreen`:
   - The card container smoothly expands/morphs into `FavoritesDetailScreen` while key shared visual anchors (city name, weather icon, and temperature — exact element set refined in `spec.md`) glide seamlessly into their final hero positions.
   - Shell background color (`animatedShellBackground`), `MmAtmosphericBackdrop`, and system-bar polarity crossfade smoothly in sync with the card's own weather palette (`Sunny`, `Rain`, `Night`, `DayBaseline`).
2. When the user navigates back (`Enrere` / system Back / predictive back gesture):
   - `FavoritesDetailScreen` smoothly collapses/reverses back into the exact `FavoriteItem` card inside `FavoritesScreen`'s `LazyColumn` (both daytime `DayBaselinePalette` and nighttime `NightPalette` shells).
3. Keep all other transitions (`City <-> Favorites`, `Auth <-> Dashboard`, `Login <-> SignUp`) on the existing "Brisa i Boira" v2 motion contract, and preserve clean fallback when a `FavoriteItem` is rendered in standalone `@Preview`s (outside `SharedTransitionLayout`).

## Technical Context & Constraints
- `gradle/libs.versions.toml` already uses `androidx-compose-bom = "2025.08.01"` and `androidx-navigation = "2.9.3"`, which include `SharedTransitionLayout`, `SharedTransitionScope`, `AnimatedVisibilityScope`, `sharedBounds`, and `sharedElement` with **zero new dependencies**.
- Ensure shared-element keys are deterministic and unique per `cityKey` (never crashing on duplicate keys or Process Death restore directly onto `FavoritesDetailScreen` followed by Back).
- Verify interaction with `NavigationShell` (`MmNavigation` chrome visibility toggle `BottomBar` ↔ `NavigationSuiteType.None`), `TopAppBarCustom`, `drawOwnBackdrop = false`, RTL layouts, and `200%` font scale.
- Preserve `72/72` Roborazzi Design System snapshots (`ui.designsystem.components` untouched unless strictly required) and verify live transitions + Probes 4A/4B on API 37 emulator.
