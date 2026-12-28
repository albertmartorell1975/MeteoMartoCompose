# PR Review Log: city-forecast-screen-and-error-ui (PR #30)

## PR Review Round #1

- **PR:** `#30` (`feature/city-forecast-screen-and-error-ui` -> `feature/MM-02-design-system`)
- **Base Commit SHA:** `c4129c048afefac1602017c25af3f1dc8ea37c8d`
- **Sources:** GitHub PR `#30` review comments (`albertmartorell1975` OWNER + `coderabbitai[bot]` explicitly opted-in via `--allow-authors=coderabbitai[bot]`) + explicit developer approval of Option B visual adjustments from Pixel 7a live device review.

---

### Finding 1 — Rename `AppShellChrome` to `AppShellConfig` (`AppShellState.kt:22`)
- **Reviewer:** `@albertmartorell1975` (OWNER)
- **Request:** Remove the `Chrome` suffix (`AppShellChrome` sounds like the web browser).
- **Actionable Fix:**
  - Rename `AppShellChrome` -> `AppShellConfig`, `resolveChrome(...)` -> `resolveConfig(...)` in `AppShellState.kt`, `shellChrome` -> `shellConfig` in `AppState.kt` and `Navigation.kt`, and update `AppShellStateTest.kt` (`2 @Test` preserved, `0` net new `@Test`).
  - Keep existing KDoc structure intact (or update parameter/type names only if needed to compile cleanly; Stage 4 `workflow-documenter` will sync KDoc prose).

### Finding 2 — Decompose `Navigation.kt` to eliminate import bloat (`Navigation.kt:3`) & replace `!view.isInEditMode` (`Navigation.kt:221`)
- **Reviewer:** `@albertmartorell1975` (OWNER)
- **Request:** `Navigation.kt` has too many imports (41 — code smell), and clarify `if (!view.isInEditMode)`.
- **Actionable Fix:**
  - Extract `SystemBarAppearanceEffect` + `Context.findActivity()` into dedicated `app/src/main/java/com/martorell/albert/meteomartocompose/ui/navigation/SystemBarAppearanceEffect.kt` (`internal`), replacing `if (!view.isInEditMode)` with Compose-idiomatic `if (LocalInspectionMode.current) return`.
  - Extract the reactive Favorite `FloatingActionButton` into dedicated `app/src/main/java/com/martorell/albert/meteomartocompose/ui/navigation/ShellFavoriteFab.kt` (`internal`) using squircle shape `RoundedCornerShape(MeteoMartoTheme.spacing.medium)` (`16.dp`, matching Stitch `rounded-2xl` — see Finding 5).
  - Keep `Navigation.kt` lean, cohesive, and drastically lower in imports.

### Finding 3 — Split `CityForecastSupport.kt` into one file per UI design (`CityForecastSupport.kt:51, 97`)
- **Reviewer:** `@albertmartorell1975` (OWNER)
- **Request:** Separate `CityForecastSupport.kt` into dedicated files per layout design (`ForecastAtmosphericBackdrop`, `ForecastSuccessBody`, `ForecastErrorContent`, `LogoutConfirmationDialog`).
- **Actionable Fix:**
  - Delete `app/src/main/java/com/martorell/albert/meteomartocompose/ui/screens/city/CityForecastSupport.kt`.
  - Create 4 single-responsibility files under `app/src/main/java/com/martorell/albert/meteomartocompose/ui/screens/city/` (leaving them KDoc-free for Stage 4 `workflow-documenter`):
    - `ForecastAtmosphericBackdrop.kt`
    - `ForecastSuccessBody.kt`
    - `ForecastErrorContent.kt`
    - `LogoutConfirmationDialog.kt`
  - Also clean up the 2 non-blocking validator observations while touching these files: use `Modifier.matchParentSize()` on `ForecastAtmosphericBackdrop` inside `ForecastErrorContent` when drawing its own backdrop, and wrap `LogoutDialogPalettesPreview`'s outer `Column` in `MeteoMartoTheme`.

### Finding 4 — Fix CodeRabbit Alert Delivery / `notified` Persistence Timing (`CityWeatherViewModel.kt#L220-L225` & `CityWeatherScreen.kt`)
- **Reviewer:** `@coderabbitai[bot]` (opted-in by OWNER)
- **Request:** Stopping in-app alert collection below `STARTED` does not stop `CityWeatherViewModel.startMonitoring()` from marking `notified = true` in Room before the foreground screen actually consumes `_events`, which can suppress WorkManager (`TemperatureCheckCoordinator`) system notifications while backgrounded or lose the one-shot warning if the ViewModel is cleared before resuming.
- **Actionable Fix:**
  - In `CityWeatherViewModel.kt`:
    - Change `_events` from `Channel(Channel.BUFFERED)` to `Channel(Channel.CONFLATED)` so at most one latest pending alert waits while backgrounded without duplicating events.
    - Inside `startMonitoring()`: when `result.showAlert == true`, emit `_events.send(result)` **without** calling `markCityAlertNotifiedUseCase(notified = true)` eagerly. When `!result.showAlert`, drain any stale buffered event via `_events.tryReceive()` (and if `!result.isPersistentAlertActive && result.cityName.isNotEmpty()`, reset `markCityAlertNotifiedUseCase(cityName = result.cityName, notified = false)` as before).
    - Add `fun onHighTempAlertDelivered(cityName: String)` launching in `viewModelScope` to call `cityWeatherInteractors.markCityAlertNotifiedUseCase(cityName = cityName, notified = true)`.
  - In `CityWeatherScreen.kt`: inside `lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) { viewModel.events.collect { alert -> ... } }`, call `viewModel.onHighTempAlertDelivered(alert.cityName)` right alongside `latestGoToHighTempAlert(alert.currentTemperature)` so `notified = true` is persisted ONLY when the `STARTED` UI actually delivers the in-app alert.
  - Strengthen existing `CityWeatherViewModelTest` `@Test` #3 (`3 @Test` preserved, `0` net new `@Test`) to assert that `startMonitoring()` emits the alert without prematurely marking `notified = true` in Room, and calling `onHighTempAlertDelivered(...)` persists `notified = true` (plus draining stale event when `showAlert` turns `false`).

### Finding 5 — Option B Visual Alignment from Pixel 7a Live Review (Explicit Developer Scope Extension)
- **Reviewer:** `@albertmartorell1975` (OWNER — explicit Option B approval)
- **Fixes:**
  1. **Eliminate hard horizontal seam below `TopAppBarCustom`:**
     - Add optional parameter `containerColor: Color = MeteoMartoTheme.colors.background` to `MmNavigation` in `app/src/main/java/com/martorell/albert/meteomartocompose/ui/designsystem/components/MmNavigation.kt` (default preserves `MmNavigationPreview` 100% pixel-identical -> `0` diffs on `MmNavigation` Roborazzi PNGs) and pass `containerColor = containerColor` to `NavigationSuiteScaffold`.
     - In `Navigation.kt`, paint `Box(modifier.fillMaxSize().background(MeteoMartoTheme.colors.background))` behind `MmNavigation(..., containerColor = Color.Transparent)` and render `ForecastAtmosphericBackdrop(modifier = Modifier.fillMaxSize())` at shell level whenever `shellConfig.paletteSource != ShellPaletteSource.STATIC_DAY_BASELINE` (covering both `CityWeatherScreen` and `FavoritesDetailScreen`, including seamless `DayBaseline` glow on `ErrorForecast`), so the radial atmospheric glow flows continuously behind `TopAppBarCustom` down to the bottom bar with ZERO horizontal seam.
     - Add optional `drawOwnBackdrop: Boolean = true` to `CityWeatherContent` and `FavoritesDetailContent` (passing `drawOwnBackdrop = false` from `CityWeatherScreen` and `FavoritesDetailScreen` so `MmScaffold(containerColor = Color.Transparent)` reveals the seamless shell backdrop without double-drawing glow, while standalone `@MmPreview`s keep `drawOwnBackdrop = true`).
  2. **Squircle Favorite FAB (`rounded-2xl`):**
     - In `ShellFavoriteFab.kt`, set `shape = RoundedCornerShape(MeteoMartoTheme.spacing.medium)` (`16.dp`, matching Stitch `rounded-2xl`) instead of Material 3's default `large` (`28.dp` circle).
  3. **Align `MmWeatherInfo.kt` with Stitch atmospheric layout & dark-palette icon legibility (+ Roborazzi snapshot refresh):**
     - In `app/src/main/java/com/martorell/albert/meteomartocompose/ui/designsystem/components/MmWeatherInfo.kt`:
       - Remove the narrow bordered `MmCard` box around the 5 telemetry rows so `Temperature`, `Max`, `Min`, `Pressure`, and `Rain` render cleanly centered directly on the atmospheric canvas matching `docs/ui/screens/meteomarto_previsi_ciutat_atmospheric/screen.png` & `code.html#L121-L137` (`Arrangement.spacedBy(MeteoMartoTheme.spacing.small)`).
       - Improve weather icon legibility on dark palettes (`!MeteoMartoTheme.colors.isLight`, e.g., OpenWeather's dark grey `01n` icon on `NightPalette` `#0E1419`) by drawing a subtle soft radial halo (`Modifier.drawWithCache` using `MeteoMartoTheme.colors.onSurface.copy(alpha = ...)` fading smoothly to `Color.Transparent`) directly behind `AsyncImage` when `!MeteoMartoTheme.colors.isLight`, while keeping light palettes crisp and clean.
       - Preserve existing KDoc verbatim (Stage 4 `workflow-documenter` will sync `MmWeatherInfo` and `MmNavigation` KDoc after validation).
     - Re-record Roborazzi golden snapshots via `.\gradlew.bat :app:recordRoborazziPreDebug --no-daemon` and verify via `.\gradlew.bat :app:verifyRoborazziPreDebug --no-daemon` that **ONLY** the `MmWeatherInfo*` PNGs changed (`0` churn on all other Design System PNGs, total `60` PNGs intact).

---

### Constraints & Boundaries for Round #1
- Do NOT edit `docs/features/city-forecast-screen-and-error-ui/spec.md` (No Planner Rule).
- Do NOT author or edit KDoc comments in Stage 2 (preserve existing KDoc verbatim; leave newly created files KDoc-free for Stage 4 `workflow-documenter`).
- Preserve strict pure JVM test budget (`0` net new `@Test` methods; `0` MockK; `0` Robolectric unit tests).
- Never modify protected harness paths (`.agents/**`, `.github/workflows/**`, `AGENTS.md`, `CONSTRAINTS.md`).
