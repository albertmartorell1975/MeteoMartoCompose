package com.martorell.albert.meteomartocompose.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.window.DialogProperties
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.compose.dialog
import androidx.navigation.navDeepLink
import androidx.navigation.navigation
import androidx.navigation.toRoute
import com.martorell.albert.meteomartocompose.ui.screens.city.CityWeatherScreen
import com.martorell.albert.meteomartocompose.ui.screens.city.CityWeatherViewModel
import com.martorell.albert.meteomartocompose.ui.screens.city.HighTemperatureAlertScreen
import com.martorell.albert.meteomartocompose.ui.screens.favorites.FavoritesDetailScreen
import com.martorell.albert.meteomartocompose.ui.screens.favorites.FavoritesScreen
import com.martorell.albert.meteomartocompose.ui.screens.favorites.LocalNavAnimatedVisibilityScope
import com.martorell.albert.meteomartocompose.utils.AppConstants

fun NavGraphBuilder.dashboardGraph(
    appState: AppState,
    nestedScrollConnection: NestedScrollConnection,
    modifier: Modifier = Modifier,
    isTopBarCollapsed: () -> Boolean = { false },
) {
    navigation<SubGraphs.Dashboard>(
        startDestination = DashboardScreens.CityForecast(),
    ) {
        composable<DashboardScreens.CityForecast>(
            enterTransition = { dashboardEnterTransition() },
            exitTransition = { dashboardExitTransition() },
            popEnterTransition = { dashboardEnterTransition() },
            popExitTransition = { dashboardExitTransition() },
        ) { backStackEntry ->
            val route = backStackEntry.toRoute<DashboardScreens.CityForecast>()
            if (route.isFavoriteDetail) {
                CompositionLocalProvider(LocalNavAnimatedVisibilityScope provides this) {
                    FavoritesDetailScreen(
                        modifier = modifier,
                        nestedScrollConnection = nestedScrollConnection,
                        isTopBarCollapsed = isTopBarCollapsed,
                        heroCityKey = route.cityName,
                    )
                }
            } else {
                val parentEntry = remember(backStackEntry) {
                    appState.dashboardBackStackEntryOrNull(backStackEntry) ?: backStackEntry
                }
                val viewModel: CityWeatherViewModel = hiltViewModel(parentEntry)

                CityWeatherScreen(
                    viewModel = viewModel,
                    modifier = modifier,
                    nestedScrollConnection = nestedScrollConnection,
                    isTopBarCollapsed = isTopBarCollapsed,
                    goToLogin = appState::navigateToAuth,
                    goToHighTempAlert = appState::navigateToHighTemperatureAlert,
                )
            }
        }

        composable<DashboardScreens.Favorites>(
            enterTransition = { dashboardEnterTransition() },
            exitTransition = { dashboardExitTransition() },
            popEnterTransition = { dashboardEnterTransition() },
            popExitTransition = { dashboardExitTransition() },
        ) { backStackEntry ->
            CompositionLocalProvider(LocalNavAnimatedVisibilityScope provides this) {
                FavoritesScreen(
                    goToDetail = { cityName ->
                        if (
                            cityName.isNotBlank() &&
                            backStackEntry.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)
                        ) {
                            appState.navigateToCityForecast(cityName)
                        }
                    },
                    modifier = modifier,
                    nestedScrollConnection = nestedScrollConnection,
                )
            }
        }

        dialog<DashboardScreens.HighTemperatureAlert>(
            deepLinks = listOf(
                navDeepLink<DashboardScreens.HighTemperatureAlert>(
                    basePath = AppConstants.DEEP_LINK_BASE,
                ),
            ),
            dialogProperties = DialogProperties(
                usePlatformDefaultWidth = false,
                decorFitsSystemWindows = false,
            ),
        ) { backStackEntry ->
            val route = backStackEntry.toRoute<DashboardScreens.HighTemperatureAlert>()
            HighTemperatureAlertScreen(
                temperature = route.temperature,
                onDismiss = appState::navigateUp,
            )
        }
    }
}

private fun AnimatedContentTransitionScope<NavBackStackEntry>.dashboardEnterTransition(): EnterTransition =
    when (AppShellState.resolveDashboardTransitionKind(initialState, targetState)) {
        NavTransitionKind.HIERARCHICAL_PUSH -> heroContainerEnter()
        NavTransitionKind.HIERARCHICAL_POP -> heroContainerEnter()
        NavTransitionKind.FADE_THROUGH -> fadeThroughEnter()
    }

private fun AnimatedContentTransitionScope<NavBackStackEntry>.dashboardExitTransition(): ExitTransition =
    when (AppShellState.resolveDashboardTransitionKind(initialState, targetState)) {
        NavTransitionKind.HIERARCHICAL_PUSH -> heroContainerExit()
        NavTransitionKind.HIERARCHICAL_POP -> heroContainerExit()
        NavTransitionKind.FADE_THROUGH -> fadeThroughExit()
    }
