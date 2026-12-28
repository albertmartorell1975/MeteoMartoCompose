# Navigation Shell Architecture

This document explains the components that compose the Jetpack Navigation Compose shell in `MeteoMartoCompose`, how responsibilities are split across `ui/navigation/`, and how adaptive chrome, type-safe routing, and process-death restoration work together.

---

## 1. Component Map

All navigation contracts, state holders, sub-graphs, and shell chrome live under `com.martorell.albert.meteomartocompose.ui.navigation`:

```mermaid
flowchart TD
    MainActivity["MainActivity (installSplashScreen + Edge-to-Edge)"] --> MainViewModel["MainViewModel (Passive SharingStarted.Lazily)"]
    MainActivity --> Navigation["Navigation.kt (Single MeteoMartoComposeLayout + Hoisted AppState)"]
    Navigation --> NavigationShell["NavigationShell (Authenticated / Unauthenticated)"]
    NavigationShell --> AppState["AppState / rememberAppState()"]
    NavigationShell --> MmNavigation["MmNavigation (Adaptive BottomBar / Rail)"]
    NavigationShell --> TopAppBarCustom["TopAppBarCustom (Stateless)"]
    NavigationShell --> NavHost["NavHost"]

    AppState --> NavController["NavHostController"]
    AppState --> AppShellState["AppShellState (Pure Chrome Mapper)"]
    AppState --> WindowSizeClass["WindowSizeClass"]
    AppState --> SnackbarHostState["SnackbarHostState"]

    AppShellState --> AppShellConfig["AppShellConfig (@Immutable)"]
    AppShellState --> TopLevelRoute["TopLevelRoute (NAV_OPTIONS)"]

    NavHost --> AuthSubGraph["authSubGraph.kt (SubGraphs.Auth)"]
    NavHost --> HomeNavGraph["HomeNavGraph.kt (SubGraphs.Dashboard)"]
    AuthSubGraph --> Destinations["Destinations.kt (@Serializable Routes)"]
    HomeNavGraph --> Destinations
```

| File | Role | Owns State / Runtime? |
| :--- | :--- | :---: |
| `MainActivity.kt` | Single-activity (`launchMode="singleTop"`) entry point installing the native Android 12+ SplashScreen API (`installSplashScreen().setKeepOnScreenCondition { viewModel.state.value is MainUiState.Loading }`), configuring `enableEdgeToEdge()`, `window.isNavigationBarContrastEnforced = false`, `adjustResize` (`AndroidManifest.xml`), and sanitizing cold (`onCreate`, `savedInstanceState == null`) and warm (`onNewIntent`) alert deep links via `AlertDeepLinkValidator`, forwarding validated temperatures to `MainViewModel.onAlertDeepLinkReceived(...)` while uniformly neutralizing `activity.intent`. | Yes (Activity window boundary) |
| `ui/MainViewModel.kt` | Passive startup session resolver exposing `StateFlow<MainUiState>` (`Loading`, `Authenticated`, `Unauthenticated`) via `SharingStarted.Lazily` with zero artificial delay, plus a pure-Kotlin retained `Channel<Double>(Channel.CONFLATED)` (`pendingAlertTemperatures` / `onAlertDeepLinkReceived`) preserving pending alert deep links across Activity recreation during `Loading`. | Yes (ViewModel) |
| `ui/navigation/Navigation.kt` | Root composable hoisting `appState: AppState = rememberAppState()`, wrapping startup and `NavigationShell` inside a single `MeteoMartoComposeLayout`, applying dynamic 5-palette shell theming (`AppShellState.resolveShellPalette(...)` + `MeteoMartoTheme(palette = activeShellPalette)` + `SystemBarAppearanceEffect` + Draw-phase animated shell background + `AnimatedVisibility(visible = shellConfig.showAtmosphericBackdrop)` `MmAtmosphericBackdrop`), hoisting edge-to-edge `MmLoadingOverlay` above `MmNavigation` when `AppShellState.isShellLoading(...)` is true, exposing a stable `isTopBarCollapsed: () -> Boolean` lambda into `dashboardGraph`, collecting `mainViewModel.pendingAlertTemperatures` inside `repeatOnLifecycle(Lifecycle.State.STARTED)` -> `appState.handleAlertDeepLink(temperature)`, guarding `dashboardEntry` and `favoriteDetailEntry` against `Lifecycle.State.DESTROYED` before `hiltViewModel(...)`, and assembling transparent `MmNavigation(applyContentPadding = shellConfig.applyShellContentPadding)`, `TopAppBarCustom`, `ShellFavoriteFab`, IME-aware `MmSnackbarHost` (`ime.exclude(navigationBars)`), and `NavHost` with default `fadeThrough` transitions. | Yes (Compose lifecycle boundary) |
| `ui/navigation/AlertDeepLinkValidator.kt` | Pure-Kotlin allowlist parser (`parseAlertTemperature`) and intent sanitizer (`sanitizeIncomingIntent`, `neutralIntent`) validating `ACTION_VIEW` + `meteomarto://alert/high-temperature/{temperature}` within `-100.0..100.0` °C, normalizing `-0.0` -> `0.0`, and stripping untrusted extras/flags/URI grants into an explicit `MainActivity` intent. | **No** (pure Kotlin security guard) |
| `ui/navigation/SystemBarAppearanceEffect.kt` | `LocalInspectionMode`-safe `SideEffect` helper resolving `View.findTargetWindow()` (`DialogWindowProvider` or `ContextWrapper`-safe `findActivity()`), setting `window.isNavigationBarContrastEnforced = false`, and updating `WindowCompat.getInsetsController` status/navigation bar icon polarity from `MeteoMartoTheme.colors.isLight`. | Yes (Window boundary) |
| `ui/navigation/ShellFavoriteFab.kt` | Reactive squircle (`16dp` `RoundedCornerShape(spacing.medium)`) Favorite `FloatingActionButton` driven by `CityWeatherViewModel.UiState`. | **No** (stateless UI) |
| `ui/navigation/AppState.kt` | `@Stable` hoisted navigation state holder created by `rememberAppState()`. Owns `NavHostController`, `SnackbarHostState`, `CoroutineScope`, `WindowSizeClass`, and intent-driven navigation methods. | Yes (Compose/Navigation runtime) |
| `ui/navigation/AppShellState.kt` | Pure, stateless mapper translating `NavBackStackEntry?` into `@Immutable AppShellConfig` (including `ShellPaletteSource` and `showAtmosphericBackdrop`), resolving the active shell palette (`resolveShellPalette`), top-level tab selection (`isTopLevelRouteSelected`), shell loading isolation (`isShellLoading`), and directional dashboard transition classification (`NavTransitionKind` / `resolveDashboardTransitionKind`). Directly unit-tested on the JVM (`AppShellStateTest`). | **No** (pure Kotlin logic) |
| `ui/navigation/NavTransitions.kt` | Centralized RTL-aware `AnimatedContentTransitionScope<NavBackStackEntry>` builders ("Brisa i Boira" v2 motion: `FastOutSlowInEasing` rising/settling mist `fadeThroughEnter`/`Exit` and `30%`/`15%` `forwardSlide`/`popSlide`) powered by `FndMotion` tokens. | **No** (stateless transition specs) |
| `ui/navigation/Destinations.kt` | Type-safe Kotlinx Serialization route definitions (`SubGraphs`, `AuthScreens`, `DashboardScreens`) and tab-switching helper `navigatePoppingUpToStartDestination<T>`. | **No** (contracts only) |
| `ui/navigation/TopLevelRoute.kt` | `@Immutable` descriptor pairing a top-level route with `@StringRes titleRes` and `ImageVector icon`. | **No** (value descriptor) |
| `ui/navigation/HomeNavGraph.kt` | Authenticated `SubGraphs.Dashboard` graph routing `CityForecast(null)` (`SubGraphs.Dashboard`-scoped `CityWeatherViewModel` -> `CityWeatherScreen`) and `CityForecast(cityName)` (`backStackEntry`-scoped `FavoritesDetailViewModel` -> `FavoritesDetailScreen`) sharing `CityForecastUiModel`, `CityForecastUiMapper`, dynamic palettes, and `MmWeatherInfo`, alongside `Favorites` and the `HighTemperatureAlert` dialog + deep link. | No (graph wiring) |
| `ui/navigation/authSubGraph.kt` | Unauthenticated `SubGraphs.Auth` graph (`Login`, `SignUp`). | No (graph wiring) |
| `ui/navigation/shared/TopAppBarCustom.kt` | 100% stateless top app bar rendering `MmText.TitleLarge` with optional Back navigation and Logout actions. | **No** (stateless UI) |
| `ui/designsystem/components/MmNavigation.kt` | Design System adaptive navigation shell switching automatically between compact Bottom Navigation Bar (`< 600dp`), expanded Navigation Rail (`>= 600dp`), and `NavigationSuiteType.None` (when `items` is empty, keeping `NavHost` mounted continuously across chrome toggles), decoupled from `NavDestination` via `isItemSelected`. | **No** (stateless DS component) |

---

## 2. `AppState` vs. `AppShellState`

Separating `AppState` from `AppShellState` keeps Compose/Navigation infrastructure cleanly decoupled from deterministic shell-chrome business rules:

* **`AppShellState` (Pure Decision Engine)**
  * Holds **zero** `NavHostController`, `CoroutineScope`, or Compose runtime state.
  * Classifies the active `NavBackStackEntry?` into an internal exhaustive `ShellDestination` (`CurrentLocationForecast`, `FavoriteCityDetail`, `FavoritesList`, `HighTemperatureAlert`, `Other`) using proactive `hasRoute<T>()` checks (no `try-catch` control flow).
  * Maps each `ShellDestination` deterministically via `resolveConfig(...)` to an `@Immutable AppShellConfig` (visibility of bottom navigation, top bar, title resource, back button, logout action, favorite FAB, and `ShellPaletteSource`) and computes `isTopLevelRouteSelected(...)`.
  * Because it has no Android runtime dependencies, all routing configuration combinations are tested directly in pure JVM unit tests (`AppShellStateTest`).

* **`AppState` (Hoisted Compose Orchestrator)**
  * Annotated `@Stable` and instantiated once via `rememberAppState()`.
  * Owns live UI infrastructure: `navController`, `snackbarHostState`, `coroutineScope`, and `windowSizeClass` (`currentWindowAdaptiveInfo().windowSizeClass`).
  * **Delegates** shell config and tab-selection queries to `AppShellState` (`shellConfig`, `isTopLevelRouteSelected(entry, route)`).
  * Exposes **intent-driven navigation actions** (`onNavItemClick`, `navigateToDashboard`, `navigateToAuth`, `navigateToSignUp`, `navigateToCityForecast`, `navigateToHighTemperatureAlert`, `navigateUp`, auth-gated `handleAlertDeepLink`) plus `dashboardBackStackEntryOrNull(currentEntry)` so sub-graphs never manipulate raw `NavOptionsBuilder` flags directly.

---

## 3. Type-Safe Routes & Unified `CityForecast` Contract

`Destinations.kt` defines two sub-graphs (`SubGraphs.Auth` and `SubGraphs.Dashboard`) with primitive, process-death-safe arguments only:

* **`SubGraphs.Auth`** (`startDestination = AuthScreens.Login`): `Login`, `SignUp`.
* **`SubGraphs.Dashboard`** (`startDestination = DashboardScreens.CityForecast()`):
  * **`DashboardScreens.CityForecast(val cityName: String? = null)`**: Unified route contract wired in `HomeNavGraph.kt` to two cohesive SRP ViewModels (`CityWeatherViewModel` & lean `FavoritesDetailViewModel`) sharing `CityForecastUiModel`, `CityForecastUiMapper`, dynamic palettes, and `MmWeatherInfo`:
    * `cityName == null` (or blank, normalized via `CityForecast.fromCityName(...)`) -> **Current Location** mode (`isFavoriteDetail == false`), scoping `CityWeatherViewModel` to `SubGraphs.Dashboard` (`parentEntry`) so `Navigation.kt` TopAppBar logout & Favorite FAB stay synchronized.
    * Non-blank `cityName` -> **Favorite City Detail** mode (`isFavoriteDetail == true`), routing to `FavoritesDetailScreen` with `FavoritesDetailViewModel` naturally scoped to its destination `backStackEntry` (zero `FavoriteDetailModule`, zero `isFavoriteDetail` branching, zero `ExtremeAlert`).
    * The `cityName` parameter name matches the `SavedStateHandle["cityName"]` key so non-root favorite details survive Activity recreation and OS LMK process death without passing heavy domain objects through Binder `Bundle`s.
  * **`DashboardScreens.Favorites`**: Single unique Favorites list route (zero duplicate registrations).
  * **`DashboardScreens.HighTemperatureAlert(val temperature: Double)`**: Full-screen `dialog` destination wired to the `meteomarto://alert/high-temperature/{temperature}` deep link (`AppConstants.DEEP_LINK_BASE`).

### Tab-Switching Backstack Hygiene (`navigatePoppingUpToStartDestination<T>`)

When an app launches logged out (`startDestination = SubGraphs.Auth`) and then clears `SubGraphs.Auth` after login, `graph.findStartDestination().id` still refers to `AuthScreens.Login` (no longer on the backstack). Parameterizing `NavHostController.navigatePoppingUpToStartDestination<DashboardScreens.CityForecast>(route)` anchors `popUpTo<T> { saveState = true }` explicitly on the authenticated dashboard root with `launchSingleTop = true` and `restoreState = true`, preventing backstack accumulation across both cold-start logged-in and post-login sessions.

---

## 4. Shell Configuration Matrix (`AppShellState` -> `AppShellConfig`)

| `ShellDestination` | Bottom Bar / Rail | TopAppBar | Title Resource | Back Arrow | Logout Action | Favorite FAB | `ShellPaletteSource` | Selected Tab |
| :--- | :---: | :---: | :--- | :---: | :---: | :---: | :--- | :--- |
| `CurrentLocationForecast` (`CityForecast(null)`) | Yes | Yes | `R.string.city_top_bar_title` | No | Yes | Yes | `CURRENT_LOCATION` | `City` |
| `FavoritesList` (`Favorites`) | Yes | Yes | `R.string.favorite_top_bar_title` | No | No | No | `AMBIENT_DAY_NIGHT` (`showAtmosphericBackdrop = false`) | `Favorites` |
| `FavoriteCityDetail` (`CityForecast("Barcelona")`) | No | Yes | `R.string.city_weather_detail` | Yes | No | No | `FAVORITE_DETAIL` | None |
| `HighTemperatureAlert` (`HighTemperatureAlert(temp)`) | No | No | `null` | No | No | No | `EXTREME_ALERT` | None |
| `Other` (`Auth*`, `null`) | No | No | `null` | No | No | No | `STATIC_DAY_BASELINE` | None |

---

## 5. Key Shell Patterns

### Stateless `TopAppBarCustom` (Decoupled from `AppState` & Hilt)
`TopAppBarCustom` accepts only plain UI state and callbacks (`title`, `showBackButton`, `onBackClick`, `showLogoutAction`, `onLogoutClick`, `scrollBehavior`). Removing `AppState`, `NavDestination`, and `hiltViewModel<CityWeatherViewModel>()` from the bar ensures:
* Unidirectional Data Flow (state flows down from `Navigation.kt`, events bubble up via lambdas).
* Full `@MmPreview` and `@MmDevicePreview` support without Hilt runtime crashes (wrapped in `Surface(color = MeteoMartoTheme.colors.background)` because the bar uses `containerColor = Color.Transparent` to sit cleanly over atmospheric backgrounds).
* Zero coupling to a specific screen's `ViewModel` when forecast ViewModels are unified downstream.

### Shared `TopAppBarState` Scroll Reset & Forecast Scroll Gating
`Navigation.kt` shares a single `TopAppBarDefaults.enterAlwaysScrollBehavior(scrollState)` across destinations. A `LaunchedEffect(currentBackStackEntry?.id, dashboardContentType, favoriteDetailContentType)` resets `scrollState.heightOffset = 0f` and `scrollState.contentOffset = 0f` on every destination transition and forecast content-phase change (`Initial`/`Success`/`Error`/`NeedsLocation`) so collapsing the top bar never strands it off-screen. To prevent spurious overscroll or top-bar collapse when forecast content fits, `ForecastSuccessBody` and `ForecastErrorContent` gate `Modifier.verticalScroll(state, enabled = canScroll)` on `derivedStateOf { isTopBarCollapsed() || scrollState.maxValue in 1 until Int.MAX_VALUE }`, receiving a stable deferred `isTopBarCollapsed: () -> Boolean` lambda from `NavigationShell` (avoiding `NavHost` builder invalidation while preserving full scrolling on small viewports and `200%` font scale).

### Shell-Level Loading Overlay, `NavigationSuiteType.None` & `FndMotion` Screen Transitions
* **Continuous `NavHost` Mounting (`MmNavigation.kt`)**: `MmNavigation` unconditionally renders `NavigationSuiteScaffold` using `layoutType = NavigationSuiteType.None` when `items.isEmpty()`, preventing `NavHost` disposal/remount when bottom navigation toggles (`Auth <-> Dashboard`, `Favorites <-> FavoritesDetail`).
* **Full-Screen Loading Overlay vs. Non-Blocking Startup Refresh (`Navigation.kt` + `AppShellState.isShellLoading` + `CityWeatherScreen.kt`)**: `NavigationShell` renders `AnimatedVisibility` hosting edge-to-edge `MmLoadingOverlay(Modifier.fillMaxSize())` above `MmNavigation` when the active `ShellPaletteSource` (`CURRENT_LOCATION` or `FAVORITE_DETAIL`) has blocking `isLoading == true` (empty-DB cold start or manual "Update forecast" `onRefresh()`), covering `TopAppBarCustom`, `ShellFavoriteFab`, and bottom navigation while clearing active focus (`clearFocus(force = true)`) and guarding all shell callbacks (`!isShellLoading`) and `LogoutConfirmationDialog` confirmation (`!state.isLoading`) against hardware keyboard/dialog races; `CityWeatherScreen` and `FavoritesDetailScreen` pass `showLoadingOverlay = false` (keeping `true` as default for standalone `@Preview`s). On cached startup (Stale-While-Revalidate), `CityWeatherViewModel` emits `CityContent.Success(cachedForecast)` with `isRefreshing == true` and `isLoading == false` so `isShellLoading` remains `false`, `CityWeatherScreen` overlays a non-blocking top `LinearProgressIndicator` (`0.dp` layout shift, disabling only "Update forecast" while keeping navigation and `ShellFavoriteFab` responsive), and `onLogOutClicked()` deterministically cancels in-flight refresh/monitoring jobs.
* **RTL-Aware "Brisa i Boira" v2 Transitions (`NavTransitions.kt` + `FndMotion.kt`)**: All navigation and surface tweens use `FastOutSlowInEasing`. `NavHost` defaults to rising/settling mist fade-through (`220ms` fade + `4%` downward drift exit -> `80ms`-delayed `360ms` fade + `5%` upward drift enter for `Auth <-> Dashboard` and `City <-> Favorites` tabs); `authSubGraph` (`Login <-> SignUp`) and `HomeNavGraph` (`Favorites <-> FavoritesDetail` via `AppShellState.resolveDashboardTransitionKind`) use RTL-aware `SlideDirection.Start`/`End` horizontal shared-axis glides (`forwardSlide`: `30%` enter / `15%` exit; `popSlide`: inverted `15%` enter / `30%` exit; `420ms` offset, `360ms` enter fade, `300ms` exit fade); `NavigationShell` animates background color strictly in the Draw phase (`.drawBehind { drawRect(animatedShellBackground.value) }`, `480ms`) with `AnimatedVisibility(visible = shellConfig.showAtmosphericBackdrop)` (`340ms`) on `MmAtmosphericBackdrop`; `HighTemperatureAlertScreen` uses a `rememberSaveable` `hasEntered` guard so fresh opens animate fade + scale (`340ms`) while Activity recreation restores immediately settled.

### Native Android 12+ Splash, Passive Startup Routing & Edge-to-Edge Hardening
* **`MainActivity`, `Theme.MeteoMartoCompose.Starting` & `AndroidManifest.xml`**: `MainActivity` launches with `Theme.MeteoMartoCompose.Starting` (`parent="Theme.SplashScreen"`, `#F8F9FA` background, `@drawable/ic_logo_splash` `17%` inset, `postSplashScreenTheme="@style/Theme.MeteoMartoCompose"`), declares `android:windowSoftInputMode="adjustResize"`, calls `installSplashScreen()` before `super.onCreate(...)`, configures `enableEdgeToEdge()` followed immediately by `window.isNavigationBarContrastEnforced = false`, holds the native system splash on screen via `splashScreen.setKeepOnScreenCondition { viewModel.state.value is MainUiState.Loading }` until the passive session resolves — eliminating any duplicate Compose splash screen or artificial delay — and registers a guarded `setOnExitAnimationListener` (`Build.VERSION.SDK_INT >= Build.VERSION_CODES.S || savedInstanceState == null`, preventing API 30 compat splash replay on config changes) running a `200 ms` `View.ALPHA` fade-out (`1f -> 0f`) with single-fire `splashScreenView.remove()` cleanup and `onDestroy()` animator cancellation.
* **Passive `MainViewModel` (`SharingStarted.Lazily`)**: Resolves startup authentication passively once `Navigation.kt` subscribes via `collectAsStateWithLifecycle()`. Using `SharingStarted.Lazily` avoids re-executing the one-shot startup flow after >5 seconds in the background (preventing mid-session auth changes from mutating `NavHost.startDestination` and wiping the backstack).
* **Single `MeteoMartoComposeLayout` & Hoisted `rememberAppState()`**: `Navigation(mainViewModel, appState = rememberAppState())` wraps startup and private `NavigationShell` (`MainUiState.Authenticated` / `Unauthenticated`) inside a single root `MeteoMartoComposeLayout` — pinning `DayBaselinePalette`, delegating font scaling natively to Android `sp` + `LocalDensity`, and keeping `rememberNavController()` at an invariant root composition slot across startup transitions and process-death restoration.

### Lifecycle-Aware State Collection (`collectAsStateWithLifecycle`)
`Navigation.kt` collects `mainViewModel.state`, `dashboardViewModel.state`, and active `favoriteDetailViewModel.state` (guarded via `lifecycle.currentStateAsState()` against `DESTROYED` pop transitions) with `collectAsStateWithLifecycle()` instead of `collectAsState()`. Unlike `collectAsState()`, which keeps collecting upstream `Flow`s even while the app is backgrounded (`Lifecycle.State.STOPPED`), `collectAsStateWithLifecycle()` automatically cancels upstream collection below `STARTED` and resumes seamlessly on foreground return, saving resources and pairing cleanly with both `SharingStarted.WhileSubscribed(5_000)` (continuous streams) and `SharingStarted.Lazily` (one-shot passive startup in `MainViewModel`).

### Dynamic 5-Palette Shell Chrome, System Bar Polarity, Deep-Link Hardening & Reactive Favorite FAB
* **Dynamic Shell Theming (`ShellPaletteSource`) & Seamless Atmospheric Backdrop**: `NavigationShell` delegates palette selection to `AppShellState.resolveShellPalette(...)` (`CURRENT_LOCATION` -> `dashboardUiState.palette`, `FAVORITE_DETAIL` -> `favoriteDetailUiState.palette` on `Success`/`Error` or ambient `NightPalette`/`DayBaselinePalette` while `DetailContent.Initial`, `EXTREME_ALERT` -> `ExtremeAlertPalette`, `AMBIENT_DAY_NIGHT` -> `NightPalette` when `dashboardUiState?.isNight == true` — persisted across Process Death via `CityWeatherViewModel`'s `SavedStateHandle[KEY_IS_NIGHT]` and decoupled from `ExtremeAlert` — else `DayBaselinePalette`, `STATIC_DAY_BASELINE` -> `DayBaselinePalette`) into `MeteoMartoTheme(palette = activeShellPalette)`. A full-bleed `Box` paints `animatedShellBackground` plus `MmAtmosphericBackdrop` (gated on `shellConfig.showAtmosphericBackdrop`, so `FavoritesScreen` and `Auth` stay flat glare-free canvases) behind `MmNavigation(..., containerColor = Color.Transparent)`, while `CityWeatherScreen`, `FavoritesScreen`, and `FavoritesDetailScreen` pass `drawOwnBackdrop = false` so backgrounds and transitions flow continuously behind `TopAppBarCustom` with zero seam or bright-white flash (pinning `DayBaselinePalette` on `ErrorForecast` and `Auth`, keeping `ExtremeAlert` strictly scoped to current-location forecast / `HighTemperatureAlert`).
* **System Bar Appearance (`SystemBarAppearanceEffect.kt`)**: Guarded via `if (LocalInspectionMode.current) return`, this `SideEffect` resolves `View.findTargetWindow()` (`(parent as? DialogWindowProvider)?.window ?: context.findActivity()?.window`), sets `window.isNavigationBarContrastEnforced = false`, and updates `WindowCompat.getInsetsController(window, view)` (`isAppearanceLightStatusBars` and `isAppearanceLightNavigationBars`) from `MeteoMartoTheme.colors.isLight`.
* **Cold & Warm `singleTop` Deep-Link Security & Auth Gate (`AlertDeepLinkValidator`, `MainActivity`, `MainViewModel`, `AppState.handleAlertDeepLink`, `NotificationServiceImpl`)**: `NotificationServiceImpl` builds explicit `PendingIntent.getActivity(..., FLAG_UPDATE_CURRENT or FLAG_IMMUTABLE)` with `Intent.FLAG_ACTIVITY_SINGLE_TOP` (avoiding `TaskStackBuilder`'s `FLAG_ACTIVITY_CLEAR_TASK`). `MainActivity` sanitizes incoming intents in both `onCreate` (queued only when `savedInstanceState == null` to prevent resurrection on process death) and `onNewIntent` via `AlertDeepLinkValidator.sanitizeIncomingIntent`, forwards validated temperatures into retained pure-Kotlin `MainViewModel.onAlertDeepLinkReceived(temperature)` (`Channel<Double>(Channel.CONFLATED)`, surviving Activity recreation during `MainUiState.Loading`), and uniformly neutralizes `activity.intent`. `NavigationShell` collects `mainViewModel.pendingAlertTemperatures` under `repeatOnLifecycle(Lifecycle.State.STARTED)` and delegates to `AppState.handleAlertDeepLink(temperature)`, which requires an active `SubGraphs.Dashboard` backstack entry (consuming and discarding unauthenticated alerts on `SubGraphs.Auth`) and routes validated alert temperatures in-place via `navController.navigate(DashboardScreens.HighTemperatureAlert(temperature)) { popUpTo(DashboardScreens.CityForecast()) { inclusive = false }; launchSingleTop = true }` so `"Understood"`, Close (`X`), and System Back (`KEYCODE_BACK`) all return cleanly to current-location `CityForecast(null)` — even when triggered from `FavoritesDetail` — without tearing down `SubGraphs.Dashboard` or stacking duplicate dialogs.
* **Reactive Squircle Favorite FAB (`ShellFavoriteFab.kt`)**: Legacy `FabState` (`userClickedCount` `produceState`) and `FabCustom` are retired; `ShellFavoriteFab` renders a squircle (`RoundedCornerShape(MeteoMartoTheme.spacing.medium)` = `16.dp`) `FloatingActionButton` (`primaryContainer`/`onPrimaryContainer`) driven directly by `dashboardUiState.showFab` and `(dashboardUiState.content as? CityContent.Success)?.forecast?.isFavorite`, keeping cross-tab favorite changes synchronized automatically.
