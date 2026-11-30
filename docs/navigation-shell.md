# Navigation Shell Architecture

This document explains the components that compose the Jetpack Navigation Compose shell in `MeteoMartoCompose`, how responsibilities are split across `ui/navigation/`, and how adaptive chrome, type-safe routing, and process-death restoration work together.

---

## 1. Component Map

All navigation contracts, state holders, sub-graphs, and shell chrome live under `com.martorell.albert.meteomartocompose.ui.navigation`:

```mermaid
flowchart TD
    MainActivity["MainActivity (Edge-to-Edge + Scheme Check)"] --> MainViewModel["MainViewModel (Passive SharingStarted.Lazily + SavedStateHandle)"]
    MainActivity --> Navigation["Navigation.kt (Single MeteoMartoComposeLayout + Hoisted AppState)"]
    Navigation --> SplashScreen["SplashScreen (MainUiState.Loading)"]
    Navigation --> NavigationShell["NavigationShell (Authenticated / Unauthenticated)"]
    NavigationShell --> AppState["AppState / rememberAppState()"]
    NavigationShell --> MmNavigation["MmNavigation (Adaptive BottomBar / Rail)"]
    NavigationShell --> TopAppBarCustom["TopAppBarCustom (Stateless)"]
    NavigationShell --> NavHost["NavHost"]

    AppState --> NavController["NavHostController"]
    AppState --> AppShellState["AppShellState (Pure Chrome Mapper)"]
    AppState --> WindowSizeClass["WindowSizeClass"]
    AppState --> SnackbarHostState["SnackbarHostState"]

    AppShellState --> AppShellChrome["AppShellChrome (@Immutable)"]
    AppShellState --> TopLevelRoute["TopLevelRoute (NAV_OPTIONS)"]

    NavHost --> AuthSubGraph["authSubGraph.kt (SubGraphs.Auth)"]
    NavHost --> HomeNavGraph["HomeNavGraph.kt (SubGraphs.Dashboard)"]
    AuthSubGraph --> Destinations["Destinations.kt (@Serializable Routes)"]
    HomeNavGraph --> Destinations
```

| File | Role | Owns State / Runtime? |
| :--- | :--- | :---: |
| `MainActivity.kt` | Single-activity entry point configuring `enableEdgeToEdge()`, `window.isNavigationBarContrastEnforced = false`, `adjustResize` (`AndroidManifest.xml`), and scheme-validated cold deep-link splash bypass (`AppConstants.DEEP_LINK_SCHEME`). | Yes (Activity window/intent boundary) |
| `ui/MainViewModel.kt` | Passive startup session resolver exposing `StateFlow<MainUiState>` (`Loading`, `Authenticated`, `Unauthenticated`) via `SharingStarted.Lazily` and `SavedStateHandle` flags (`KEY_SKIP_SPLASH_DELAY`, `KEY_STARTUP_RESOLVED`). | Yes (ViewModel / `SavedStateHandle`) |
| `ui/screens/splash/SplashScreen.kt` | Stateful `SplashScreen` (guarded halo pulse) + stateless `SplashContent` welcome UI rendered under static `DayBaselinePalette` while `MainUiState.Loading` resolves. | Minimal (local animation outside inspection) |
| `ui/navigation/Navigation.kt` | Root composable hoisting `appState: AppState = rememberAppState()`, wrapping both `SplashScreen` and `NavigationShell` inside a single `MeteoMartoComposeLayout(fontScale = fontScale)`, and assembling `MmNavigation`, `TopAppBarCustom`, `FloatingActionButton`, `MmSnackbarHost`, and `NavHost`. | Yes (Compose lifecycle boundary) |
| `ui/navigation/AppState.kt` | `@Stable` hoisted navigation state holder created by `rememberAppState()`. Owns `NavHostController`, `SnackbarHostState`, `CoroutineScope`, `WindowSizeClass`, and intent-driven navigation methods. | Yes (Compose/Navigation runtime) |
| `ui/navigation/AppShellState.kt` | Pure, stateless mapper translating `NavBackStackEntry?` into `@Immutable AppShellChrome` and top-level tab selection (`isTopLevelRouteSelected`). Directly unit-tested on the JVM (`AppShellStateTest`). | **No** (pure Kotlin logic) |
| `ui/navigation/Destinations.kt` | Type-safe Kotlinx Serialization route definitions (`SubGraphs`, `AuthScreens`, `DashboardScreens`) and tab-switching helper `navigatePoppingUpToStartDestination<T>`. | **No** (contracts only) |
| `ui/navigation/TopLevelRoute.kt` | `@Immutable` descriptor pairing a top-level route with `@StringRes titleRes` and `ImageVector icon`. | **No** (value descriptor) |
| `ui/navigation/HomeNavGraph.kt` | Authenticated `SubGraphs.Dashboard` graph (`CityForecast`, `Favorites`, `HighTemperatureAlert` dialog + deep link). | No (graph wiring) |
| `ui/navigation/authSubGraph.kt` | Unauthenticated `SubGraphs.Auth` graph (`Login`, `SignUp`, `Terms`). | No (graph wiring) |
| `ui/navigation/shared/TopAppBarCustom.kt` | 100% stateless top app bar rendering `MmText.TitleLarge` with optional Back navigation and Logout actions. | **No** (stateless UI) |
| `ui/designsystem/components/MmNavigation.kt` | Design System adaptive navigation shell switching automatically between compact Bottom Navigation Bar (`< 600dp`) and expanded Navigation Rail (`>= 600dp`), decoupled from `NavDestination` via `isItemSelected`. | **No** (stateless DS component) |

---

## 2. `AppState` vs. `AppShellState`

Separating `AppState` from `AppShellState` keeps Compose/Navigation infrastructure cleanly decoupled from deterministic shell-chrome business rules:

* **`AppShellState` (Pure Decision Engine)**
  * Holds **zero** `NavHostController`, `CoroutineScope`, or Compose runtime state.
  * Classifies the active `NavBackStackEntry?` into an internal exhaustive `ShellDestination` (`CurrentLocationForecast`, `FavoriteCityDetail`, `FavoritesList`, `Other`) using proactive `hasRoute<T>()` checks (no `try-catch` control flow).
  * Maps each `ShellDestination` deterministically to an `@Immutable AppShellChrome` (visibility of bottom navigation, top bar, title resource, back button, logout action, and favorite FAB) and computes `isTopLevelRouteSelected(...)`.
  * Because it has no Android runtime dependencies, all routing chrome combinations are tested directly in pure JVM unit tests (`AppShellStateTest`).

* **`AppState` (Hoisted Compose Orchestrator)**
  * Annotated `@Stable` and instantiated once via `rememberAppState()`.
  * Owns live UI infrastructure: `navController`, `snackbarHostState`, `coroutineScope`, `windowSizeClass` (`currentWindowAdaptiveInfo().windowSizeClass`), and `fabState`.
  * **Delegates** chrome and tab-selection queries to `AppShellState` (`shellChrome`, `isTopLevelRouteSelected(entry, route)`).
  * Exposes **intent-driven navigation actions** (`onNavItemClick`, `navigateToDashboard`, `navigateToAuth`, `navigateToSignUp`, `navigateToTerms`, `navigateToCityForecast`, `navigateToHighTemperatureAlert`, `navigateUp`) plus `dashboardBackStackEntryOrNull(currentEntry)` so sub-graphs never manipulate raw `NavOptionsBuilder` flags directly.

---

## 3. Type-Safe Routes & Unified `CityForecast` Contract

`Destinations.kt` defines two sub-graphs (`SubGraphs.Auth` and `SubGraphs.Dashboard`) with primitive, process-death-safe arguments only:

* **`SubGraphs.Auth`** (`startDestination = AuthScreens.Login`): `Login`, `SignUp`, `Terms`.
* **`SubGraphs.Dashboard`** (`startDestination = DashboardScreens.CityForecast()`):
  * **`DashboardScreens.CityForecast(val cityName: String? = null)`**: Unified forecast destination serving both modes:
    * `cityName == null` (or blank, normalized via `CityForecast.fromCityName(...)`) -> **Current Location** mode (`isFavoriteDetail == false`).
    * Non-blank `cityName` -> **Favorite City Detail** mode (`isFavoriteDetail == true`).
    * The `cityName` parameter name matches the `SavedStateHandle["cityName"]` key so non-root favorite details survive Activity recreation and OS LMK process death without passing heavy domain objects through Binder `Bundle`s.
  * **`DashboardScreens.Favorites`**: Single unique Favorites list route (zero duplicate registrations).
  * **`DashboardScreens.HighTemperatureAlert(val temperature: Double)`**: Full-screen `dialog` destination wired to the `meteomarto://alert/high-temperature/{temperature}` deep link (`AppConstants.DEEP_LINK_BASE`).

### Tab-Switching Backstack Hygiene (`navigatePoppingUpToStartDestination<T>`)

When an app launches logged out (`startDestination = SubGraphs.Auth`) and then clears `SubGraphs.Auth` after login, `graph.findStartDestination().id` still refers to `AuthScreens.Login` (no longer on the backstack). Parameterizing `NavHostController.navigatePoppingUpToStartDestination<DashboardScreens.CityForecast>(route)` anchors `popUpTo<T> { saveState = true }` explicitly on the authenticated dashboard root with `launchSingleTop = true` and `restoreState = true`, preventing backstack accumulation across both cold-start logged-in and post-login sessions.

---

## 4. Shell Chrome Matrix (`AppShellState` -> `AppShellChrome`)

| `ShellDestination` | Bottom Bar / Rail | TopAppBar | Title Resource | Back Arrow | Logout Action | Favorite FAB | Selected Tab |
| :--- | :---: | :---: | :--- | :---: | :---: | :---: | :--- |
| `CurrentLocationForecast` (`CityForecast(null)`) | Yes | Yes | `R.string.city_top_bar_title` | No | Yes | Yes | `City` |
| `FavoritesList` (`Favorites`) | Yes | Yes | `R.string.favorite_top_bar_title` | No | No | No | `Favorites` |
| `FavoriteCityDetail` (`CityForecast("Barcelona")`) | No | Yes | `R.string.city_weather_detail` | Yes | No | No | None |
| `Other` (`Auth*`, `HighTemperatureAlert`, `null`) | No | No | `null` | No | No | No | None |

---

## 5. Key Shell Patterns

### Stateless `TopAppBarCustom` (Decoupled from `AppState` & Hilt)
`TopAppBarCustom` accepts only plain UI state and callbacks (`title`, `showBackButton`, `onBackClick`, `showLogoutAction`, `onLogoutClick`, `scrollBehavior`). Removing `AppState`, `NavDestination`, and `hiltViewModel<CityWeatherViewModel>()` from the bar ensures:
* Unidirectional Data Flow (state flows down from `Navigation.kt`, events bubble up via lambdas).
* Full `@MmPreview` and `@MmDevicePreview` support without Hilt runtime crashes (wrapped in `Surface(color = MeteoMartoTheme.colors.background)` because the bar uses `containerColor = Color.Transparent` to sit cleanly over atmospheric backgrounds).
* Zero coupling to a specific screen's `ViewModel` when forecast ViewModels are unified downstream.

### Shared `TopAppBarState` Scroll Reset
`Navigation.kt` shares a single `TopAppBarDefaults.enterAlwaysScrollBehavior(scrollState)` across destinations. A `LaunchedEffect(currentBackStackEntry?.id)` resets `scrollState.heightOffset = 0f` and `scrollState.contentOffset = 0f` on every destination transition so that collapsing the top bar by scrolling on one screen (e.g., `Favorites`) never leaves the top bar collapsed or hidden upon navigating to another screen (e.g., `CityForecast`).

### Passive Startup Routing, Unified Root Theme & Edge-to-Edge Hardening
* **`MainActivity` & `AndroidManifest.xml`**: `MainActivity` declares `android:windowSoftInputMode="adjustResize"`, calls `enableEdgeToEdge()` followed immediately by `window.isNavigationBarContrastEnforced = false`, and validates `intent?.data?.scheme == AppConstants.DEEP_LINK_SCHEME` before calling synchronous `mainViewModel.skipSplashDelay()`.
* **Passive `MainViewModel` (`SharingStarted.Lazily` + `SavedStateHandle`)**: Resolves startup authentication passively once `Navigation.kt` subscribes via `collectAsStateWithLifecycle()`. Using `SharingStarted.Lazily` avoids re-executing the one-shot startup flow after >5 seconds in the background (preventing mid-session auth changes from mutating `NavHost.startDestination` and wiping the backstack). Once resolved, `MainViewModel` writes `SavedStateHandle[KEY_STARTUP_RESOLVED] = true`, so OS LMK process-death restoration bypasses `AppConstants.SPLASH_DISPLAY_DURATION_MS` (`2_000L`) while still re-verifying the live session.
* **Single `MeteoMartoComposeLayout` & Hoisted `rememberAppState()`**: `Navigation(mainViewModel, designSystemViewModel, appState = rememberAppState())` wraps both `SplashScreen` (`MainUiState.Loading`) and private `NavigationShell` (`MainUiState.Authenticated` / `Unauthenticated`) inside a single root `MeteoMartoComposeLayout(fontScale = fontScale)` — pinning `DayBaselinePalette`, preventing double `FndDensityProvider` scaling, and keeping `rememberNavController()` at an invariant root composition slot across startup transitions and process-death restoration.

### Lifecycle-Aware State Collection (`collectAsStateWithLifecycle`)
`Navigation.kt` collects `mainViewModel.state` and `designSystemViewModel.fontScale` with `collectAsStateWithLifecycle()` instead of `collectAsState()`. Unlike `collectAsState()`, which keeps collecting upstream `Flow`s even while the app is backgrounded (`Lifecycle.State.STOPPED`), `collectAsStateWithLifecycle()` automatically cancels upstream collection below `STARTED` and resumes seamlessly on foreground return, saving resources and pairing cleanly with both `SharingStarted.WhileSubscribed(5_000)` (continuous streams like `fontScale`) and `SharingStarted.Lazily` (one-shot passive startup in `MainViewModel`).
