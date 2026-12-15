# Feature Brief: favorites-title-and-background-polish

## Goal & Expected User-Visible Behavior
The Favorites screen header displays `"Favorite Cities"` and renders a clean, seamless neutral `DayBaselinePalette` (`#F8F9FA`) background across status bar, top bar, list, and bottom navigation without visual seams.

## Technical Context & Constraints
- Pixel 7a visual review findings #4b & #5 (user decision): update `favorite_top_bar_title` in `app/src/main/res/values/strings.xml` from `"List of Favorites"` to `"Favorite Cities"` (keeping the app in English until `catalan-i18n-localization`).
- Audit `FavoritesScreen` / `TopAppBarCustom` / `Navigation` background continuity under `DayBaselinePalette` (`#F8F9FA`) in both OS Light and Dark mode while preserving atmospheric `FavoriteItem` cards.
