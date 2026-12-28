package com.martorell.albert.meteomartocompose.ui.navigation

import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.window.core.layout.WindowSizeClass
import kotlinx.coroutines.CoroutineScope

/** Creates and remembers an [AppState] bound to the current Compose [NavHostController] and [WindowSizeClass]. */
@Composable
fun rememberAppState(
    navController: NavHostController = rememberNavController(),
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    coroutineScope: CoroutineScope = rememberCoroutineScope(),
    windowSizeClass: WindowSizeClass = currentWindowAdaptiveInfo().windowSizeClass,
): AppState {
    val shellState = remember { AppShellState() }

    return remember(
        navController,
        snackbarHostState,
        coroutineScope,
        windowSizeClass,
        shellState,
    ) {
        AppState(
            navController = navController,
            snackbarHostState = snackbarHostState,
            coroutineScope = coroutineScope,
            windowSizeClass = windowSizeClass,
            shellState = shellState,
        )
    }
}

/**
 * Hoisted navigation shell state holder owning intent-driven navigation, adaptive [windowSizeClass],
 * and [AppShellConfig] resolution.
 */
@Stable
class AppState(
    val navController: NavHostController,
    val snackbarHostState: SnackbarHostState,
    val coroutineScope: CoroutineScope,
    val windowSizeClass: WindowSizeClass,
    private val shellState: AppShellState,
) {

    val currentBackStackEntry: NavBackStackEntry?
        @Composable get() = navController.currentBackStackEntryAsState().value

    val shellConfig: AppShellConfig
        @Composable get() = shellState.resolveConfig(currentBackStackEntry)

    fun isTopLevelRouteSelected(entry: NavBackStackEntry?, route: Any): Boolean =
        shellState.isTopLevelRouteSelected(entry, route)

    fun dashboardBackStackEntryOrNull(currentEntry: NavBackStackEntry?): NavBackStackEntry? {
        val isDashboardInHierarchy = currentEntry?.destination?.hierarchy?.any {
            it.hasRoute<SubGraphs.Dashboard>()
        } == true

        return if (isDashboardInHierarchy) {
            navController.getBackStackEntry<SubGraphs.Dashboard>()
        } else {
            null
        }
    }

    fun onNavItemClick(screen: DashboardScreens) {
        navController.navigatePoppingUpToStartDestination<DashboardScreens.CityForecast>(screen)
    }

    fun navigateToDashboard() {
        navController.navigate(SubGraphs.Dashboard) {
            popUpTo<SubGraphs.Auth> {
                inclusive = true
            }
        }
    }

    fun navigateToAuth() {
        navController.navigate(SubGraphs.Auth) {
            popUpTo<SubGraphs.Dashboard> {
                inclusive = true
            }
        }
    }

    fun navigateToSignUp() {
        navController.navigate(AuthScreens.SignUp) {
            launchSingleTop = true
        }
    }

    fun navigateToCityForecast(cityName: String?) {
        navController.navigate(DashboardScreens.CityForecast.fromCityName(cityName)) {
            launchSingleTop = true
        }
    }

    fun navigateToHighTemperatureAlert(temperature: Double) {
        navController.navigate(DashboardScreens.HighTemperatureAlert(temperature)) {
            launchSingleTop = true
        }
    }

    /**
     * Routes a validated alert [temperature] in degrees Celsius to [DashboardScreens.HighTemperatureAlert]
     * only when [SubGraphs.Dashboard] is active, popping up to [DashboardScreens.CityForecast] with `launchSingleTop`.
     * Returns `false` without navigating when the user is unauthenticated.
     */
    fun handleAlertDeepLink(temperature: Double): Boolean {
        if (dashboardBackStackEntryOrNull(navController.currentBackStackEntry) == null) {
            return false
        }
        navController.navigate(DashboardScreens.HighTemperatureAlert(temperature)) {
            popUpTo(DashboardScreens.CityForecast()) {
                inclusive = false
            }
            launchSingleTop = true
        }
        return true
    }

    fun navigateUp() {
        navController.navigateUp()
    }

    companion object {
        val NAV_OPTIONS get() = AppShellState.NAV_OPTIONS
    }
}
