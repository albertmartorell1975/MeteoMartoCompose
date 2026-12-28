# PR Review Brief: city-forecast-state-and-palette

> 🟣 **Extracted by**: `[ORCHESTRATOR · workflow-orchestrator]`
> **Pull Request**: `#28` (`feature/city-forecast-state-and-palette` -> `feature/MM-02-design-system`)
> **Base Head SHA**: `9d5446c124387de38d8d8dc3572e6abf5e6e53d4`

---

## PR Review Round #1 (`2026-12-09`)

> **Developer-Approved Scope (Camí 1):** The developer reviewed all trusted `OWNER` comments plus all `@coderabbitai[bot]` comments (explicitly authorized via `--allow-authors=coderabbitai[bot]`) and explicitly approved amending `spec.md` for this round to separate the two ViewModels (SRP) while applying `Locale.getDefault()` and all 4 CodeRabbit concurrency fixes. No inline comments are to be added to `CityWeatherScreen.kt#L68` / `#L88` (answered directly in GitHub PR replies).

### Finding 1 — SRP Separation: Cohesive `CityWeatherViewModel` + Lean `FavoritesDetailViewModel` Sharing UI Model, Mapper, Palettes & `MmWeatherInfo`
- **Source:** `OWNER` review comment `id=4856159453` (`CityWeatherViewModel.kt#L35`) + explicit developer approval of **Camí 1** (with `spec.md` amended).
- **Action Required:**
  1. **`:usecases`**: Remove `loadCityWeatherByNameUseCase` from `CityWeatherInteractors.kt` (`FavoritesDetailViewModel` injects `LoadCityWeatherByNameUseCase` directly — keep `FavoriteDetailInteractors.kt` and `FavoriteDetailModule.kt` deleted).
  2. **`CityWeatherViewModel.kt` (Current Location only)**: Remove `KEY_CITY_NAME`, `targetCityName`, `isFavoriteDetail`, `loadFavoriteCity()`, and every `if (isFavoriteDetail)` guard; preserve direct `SavedStateHandle` injection for `KEY_LOGOUT_DIALOG_VISIBLE` with `savedStateHandle.remove<Boolean>(...)` teardown.
  3. **`FavoritesDetailViewModel.kt` (recreated cleanly under `ui/screens/favorites/`, `@HiltViewModel`)**: Inject `SavedStateHandle`, `LoadCityWeatherByNameUseCase`, and `CityForecastUiMapper` directly (zero DI module). Expose a lean `UiState(content: DetailContent = DetailContent.Initial, isLoading: Boolean = false)` with `sealed interface DetailContent { Initial; Success(val forecast: CityForecastUiModel); Error(val error: DomainError) }` and derived `val palette: SimpleWeatherPalette get() = (content as? DetailContent.Success)?.forecast?.palette ?: DayBaselinePalette`. Use passive init + Main-Thread `loadJob: Job?` guard (`onStart()`, `onRefresh()`) + `try/finally` `isLoading` reset; map via `cityForecastUiMapper.map(city = result.data, isCurrentLocation = false, isHighTempAlertActive = false)`; emit `DetailContent.Error(DomainError.Local.NotFound)` when `cityName` is blank or missing; keep `private const val KEY_CITY_NAME = "cityName"` in `companion object` at bottom; zero KDoc authored (deferred to Stage 4 Documenter).
  4. **`CityWeatherScreen.kt` (Current Location only)**: Remove all `if (!uiState.isFavoriteDetail)` / `state.isFavoriteDetail` conditionals while keeping dynamic `MeteoMartoTheme(palette = state.palette)`, `MmWeatherInfo(forecast = content.forecast)`, `rememberUpdatedState`, and `viewModel.onRefresh()` on permission grant. Do NOT add redundant inline comments at `#L68` / `#L88`.
  5. **`FavoritesDetailScreen.kt` (recreated cleanly under `ui/screens/favorites/`)**: Thin stateful `FavoritesDetailScreen(modifier, viewModel = hiltViewModel())` + stateless `FavoritesDetailContent(state, onRefresh, modifier)` wrapping `MmScaffold` in `MeteoMartoTheme(palette = state.palette)` and rendering `MmWeatherInfo(forecast = content.forecast, titleFontWeight = FontWeight.Bold)`, `Error` + Retry button under neutral `DayBaselinePalette`, `MmLoadingOverlay`, and `@MmPreview`/`@MmDevicePreview` (zero `LogoutDialog`, zero `GPSDialog`, zero Accompanist permissions, zero `setFabVisibility`, zero KDoc authored).
  6. **`HomeNavGraph.kt`**: Route `if (route.isFavoriteDetail)` to `FavoritesDetailScreen(modifier = modifier)` (scoped naturally to destination `backStackEntry`) and `else` to `CityWeatherScreen(viewModel = hiltViewModel(parentEntry), ...)` (`0` edits to `Navigation.kt`).
  7. **`FavoritesDetailViewModelTest.kt` (recreated cleanly under `app/src/test/.../ui/screens/favorites/`)**: `2` cohesive pure-JVM `@Test` methods (`<= 3`/class, Manual Fakes + `MainDispatcherRule`, `0` MockK, `0` Robolectric) verifying `SavedStateHandle("cityName")` trimming & cold restoration, hot sunny favorite (`40.0 > 30.0`) resolving `SunnyPalette` with `isHighTempAlertActive == false`, `onStart()` idempotency + `onRefresh()` reload, and blank/`NotFound` -> `DetailContent.Error` under `DayBaselinePalette`.

### Finding 2 — Localize Numeric Formatting via `Locale.getDefault()` with Locale-Safe Negative-Zero Normalization
- **Source:** `OWNER` review comment `id=4856022879` (`CityForecastUiMapper.kt#L43`).
- **Action Required:**
  1. Update `CityForecastUiMapper.map(...)` to accept `locale: Locale = Locale.getDefault()` (default parameter keeps DI and production call sites unchanged).
  2. Update `formatDecimal(value: Double, locale: Locale)` to replace `ZERO_VALUE = 0.0` cleanly and normalize negative zero independently of locale decimal separator (`val formattedZero = String.format(locale, DECIMAL_FORMAT, ZERO_VALUE); return if (formatted == "$NEGATIVE_SIGN$formattedZero") formattedZero else formatted`), so both `"-0.0"` (`Locale.US`) and `"-0,0"` (`Locale("es", "ES")`) normalize cleanly to `"0.0"` / `"0,0"`.
  3. Update `CityForecastUiMapperTest.kt` (keeping strictly `2 @Test`) to explicitly pass `Locale.US` AND `Locale("es", "ES")` verifying localized decimal separator (`"30,5"`, `"0,0"` for `-0.01` & `null` rain) without depending on the host JVM's default locale.

### Finding 3 — Prevent `onFavoriteClicked()` from Overwriting Newer Room Data or Racing Active `loadJob`
- **Source:** `OWNER` endorsements `id=4856186243` + `@coderabbitai[bot]` inline finding `id=4856113842` & architecture finding #4 (`CityWeatherViewModel.kt#L127-L128`).
- **Action Required:**
  1. Guard `onFavoriteClicked()` with `if (favoriteToggleJob?.isActive == true || loadJob?.isActive == true) return` and cancel `favoriteToggleJob?.cancel()` inside `clearCurrentCityObservation()`.
  2. After `cityWeatherInteractors.switchFavoriteUseCase(city)` resumes, do NOT overwrite `currentCityDomain` or `CityContent.Success` with the pre-suspension `city` snapshot: only update `favorite = !city.favorite` on the latest `currentCityDomain` if `currentCityDomain?.name == city.name`, and inside `_state.update` only update `forecast.copy(isFavorite = !city.favorite)` when `current.content is CityContent.Success && current.content.forecast.cityName == city.name.trim()`, preserving any fresher temperatures/metrics emitted by `observeCurrentCity()` during suspension.
  3. Add an optional `var onUpdateFavorite: (suspend (CityWeatherDomain) -> Unit)? = null` hook in `FakeCityWeatherLocalDataSource` (`FakeCityWeatherDependencies.kt`) and verify in `CityWeatherViewModelTest.kt` that suspending `switchFavorite` while Room emits a newer temperature preserves the newer temperature and toggles `isFavorite`, and that `onFavoriteClicked()` is ignored while `loadJob` is active.

### Finding 4 — Reserve `isLoading` Exclusively for `performCurrentLocationLoad()`
- **Source:** `OWNER` endorsement `id=4856189584` + `@coderabbitai[bot]` inline finding `id=4856113853` (`CityWeatherViewModel.kt#L383, #L400, #L407`).
- **Action Required:**
  1. Remove all `isLoading = false` assignments from `observeCurrentCity()` (`catch`, `city != null`, and `else` branches) so `performCurrentLocationLoad()`'s `try / finally` is the single owner of `isLoading`.
  2. Also tighten the `else` branch of `observeCurrentCity()` (when no city has `justAdded`) to `showFab = false`.
  3. Verify in `CityWeatherViewModelTest.kt` that a Room `citiesFlow` emission arriving while `onRefresh()` (`loadJob`) is suspended leaves `state.value.isLoading == true` until `loadJob` completes.

### Finding 5 — Start `startMonitoring()` Only After Current Location Load Succeeds
- **Source:** `@coderabbitai[bot]` architecture finding #3 (`CityWeatherViewModel.kt#L95, #L114`).
- **Action Required:**
  1. Remove eager `startMonitoring()` calls from the top of `onStart()` and `onRefresh()` (before permissions/GPS/weather refresh resolve).
  2. Invoke `startMonitoring()` inside `loadCityWeather()` upon `Result.Success` alongside `observeCurrentCity()` so a stale cached `justAdded` row in Room cannot trigger a premature high-temperature alert or mark itself notified before the current location resolves.
  3. Verify in `CityWeatherViewModelTest.kt` (still strictly `3 @Test` total!) that `startMonitoring()` does not fire before `loadCityWeather` succeeds (e.g., while `loadJob` is suspended or when permissions/GPS are missing) and starts cleanly once current-location load succeeds.
