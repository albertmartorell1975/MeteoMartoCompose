# PR Review Log: auth-backgrounds-edge-to-edge

## PR Review Round #1
- **PR:** `#41` (`feature/auth-backgrounds-edge-to-edge` -> `feature/MM-02-design-system`)
- **Base SHA:** `9efe316fe9370d73e33e350524ac5464b5e48a49`
- **Source:** `fetch-pr-review.mjs` (`TRUSTED_COUNT=2`, `albertmartorell1975` OWNER) + explicit developer visual review directive on Pixel 7 screenshots.

### Untrusted PR Review Comments (Reference Data Only)
1. `id=4947145661` (`MmNavigation.kt:180`, `albertmartorell1975` OWNER):
   > en quines pantalles tenim applyContentPadding com a true?
2. `id=4947156200` (`AppShellState.kt:32`, `albertmartorell1975` OWNER):
   > No entenc el concepte de chormeless. En una PR anterior vaig comentar que no m'agrada el concepte de Chrome, ja que recorda al navegador.

### Scoped Repair Directives for Round #1
1. **Terminology & KDoc Clarity (`AppShellState.kt`, `MmNavigation.kt`):**
   - Remove all occurrences of `"chromeless"` (and `"chrome"`) from `AppShellState.kt` and `MmNavigation.kt` KDoc.
   - Replace with clear Android UI wording (e.g., *"full-bleed routes without a top app bar, bottom navigation, or FAB"* — explicitly noting `true` on `CityForecast`, `FavoritesDetail`, and `Favorites`, and `false` on `Login`, `SignUp`, and `HighTemperatureAlert` where appropriate).
2. **Strengthen `AuthAtmosphericBackdrop` Visibility (`AuthFormSupport.kt`):**
   - Increase the radial morning-mist gradient visibility in `AuthAtmosphericBackdrop` so the atmospheric gradient is clearly perceptible on physical OLED displays (Pixel 7) while remaining soft, legible, and strictly powered by `MeteoMartoTheme.colors.primaryContainer` and `MeteoMartoTheme.colors.secondaryContainer` (zero raw hex literals):
     - Increase `TOP_GLOW_ALPHA` (e.g., `0.45f` -> `0.85f`) and `TOP_GLOW_RADIUS_FRACTION` (e.g., `0.72f` -> `0.88f`).
     - Increase `SECONDARY_GLOW_ALPHA` (e.g., `0.30f` -> `0.65f`) and `SECONDARY_GLOW_RADIUS_FRACTION` (e.g., `0.62f` -> `0.78f`).
   - Do NOT alter `LoginScreen` / `SignUpScreen` form structure, `MmTextField` labels, `DayBaseline` palette hexes, or `SplashScreen` (`themes.xml` only supports solid color on Android 12+).
