package com.martorell.albert.meteomartocompose.ui.navigation

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.core.view.WindowCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.currentStateAsState
import androidx.navigation.compose.NavHost
import com.martorell.albert.meteomartocompose.R
import com.martorell.albert.meteomartocompose.ui.MainUiState
import com.martorell.albert.meteomartocompose.ui.MainViewModel
import com.martorell.albert.meteomartocompose.ui.MeteoMartoComposeLayout
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmNavigation
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmNavigationItem
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmSnackbarHost
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.DayBaselinePalette
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.FndDesignSystemViewModel
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.MeteoMartoTheme
import com.martorell.albert.meteomartocompose.ui.navigation.shared.TopAppBarCustom
import com.martorell.albert.meteomartocompose.ui.screens.city.CityWeatherViewModel
import com.martorell.albert.meteomartocompose.ui.screens.favorites.FavoritesDetailViewModel

@Composable
fun Navigation(
    mainViewModel: MainViewModel = hiltViewModel(),
    designSystemViewModel: FndDesignSystemViewModel = hiltViewModel(),
    appState: AppState = rememberAppState(),
) {
    val rootState by mainViewModel.state.collectAsStateWithLifecycle()
    val fontScale by designSystemViewModel.fontScale.collectAsStateWithLifecycle()

    val startDestination: SubGraphs? = when (rootState) {
        MainUiState.Loading -> null
        MainUiState.Authenticated -> SubGraphs.Dashboard
        MainUiState.Unauthenticated -> SubGraphs.Auth
    }

    MeteoMartoComposeLayout(fontScale = fontScale) {
        if (startDestination == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MeteoMartoTheme.colors.background),
            )
        } else {
            NavigationShell(
                appState = appState,
                startDestination = startDestination,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NavigationShell(
    appState: AppState,
    startDestination: SubGraphs,
    modifier: Modifier = Modifier,
) {
    val currentBackStackEntry = appState.currentBackStackEntry
    val shellChrome = appState.shellChrome
    val dashboardEntry = remember(currentBackStackEntry) {
        appState.dashboardBackStackEntryOrNull(currentBackStackEntry)
    }
    val dashboardViewModel: CityWeatherViewModel? = if (dashboardEntry != null) {
        hiltViewModel(dashboardEntry)
    } else {
        null
    }
    val currentEntryLifecycleState = currentBackStackEntry?.lifecycle?.currentStateAsState()?.value
    val favoriteDetailEntry = if (
        currentBackStackEntry != null &&
        shellChrome.paletteSource == ShellPaletteSource.FAVORITE_DETAIL &&
        currentEntryLifecycleState != null &&
        currentEntryLifecycleState != Lifecycle.State.DESTROYED
    ) {
        currentBackStackEntry
    } else {
        null
    }
    val favoriteDetailViewModel: FavoritesDetailViewModel? = if (favoriteDetailEntry != null) {
        hiltViewModel(favoriteDetailEntry)
    } else {
        null
    }
    val dashboardUiState = dashboardViewModel?.state?.collectAsStateWithLifecycle()?.value
    val favoriteDetailUiState = favoriteDetailViewModel?.state?.collectAsStateWithLifecycle()?.value
    val activeShellPalette = when (shellChrome.paletteSource) {
        ShellPaletteSource.CURRENT_LOCATION -> dashboardUiState?.palette ?: DayBaselinePalette
        ShellPaletteSource.FAVORITE_DETAIL -> favoriteDetailUiState?.palette ?: DayBaselinePalette
        ShellPaletteSource.STATIC_DAY_BASELINE -> DayBaselinePalette
    }

    val scrollState = rememberTopAppBarState()
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(scrollState)

    LaunchedEffect(currentBackStackEntry?.id) {
        scrollState.heightOffset = 0f
        scrollState.contentOffset = 0f
    }

    val navItems = if (shellChrome.showBottomNavigation) {
        AppState.NAV_OPTIONS.map { topLevelRoute ->
            MmNavigationItem(
                route = topLevelRoute.route,
                icon = topLevelRoute.icon,
                label = stringResource(topLevelRoute.titleRes),
            )
        }
    } else {
        emptyList()
    }

    MeteoMartoTheme(palette = activeShellPalette) {
        SystemBarAppearanceEffect(isLight = MeteoMartoTheme.colors.isLight)

        MmNavigation(
            items = navItems,
            isItemSelected = { item ->
                appState.isTopLevelRouteSelected(currentBackStackEntry, item.route)
            },
            onItemClick = { route ->
                (route as? DashboardScreens)?.let(appState::onNavItemClick)
            },
            modifier = modifier.background(MeteoMartoTheme.colors.background),
            topBar = {
                if (shellChrome.showTopAppBar) {
                    val title = shellChrome.topAppBarTitleRes
                        ?.let { stringResource(it) }
                        .orEmpty()
                    TopAppBarCustom(
                        title = title,
                        showBackButton = shellChrome.showBackButton,
                        onBackClick = appState::navigateUp,
                        showLogoutAction = shellChrome.showLogoutAction,
                        onLogoutClick = { dashboardViewModel?.showLogOutDialog() },
                        scrollBehavior = scrollBehavior,
                    )
                }
            },
            floatingActionButton = {
                val currentForecast =
                    (dashboardUiState?.content as? CityWeatherViewModel.CityContent.Success)?.forecast
                if (
                    shellChrome.showFavoriteFab &&
                    dashboardViewModel != null &&
                    dashboardUiState?.showFab == true &&
                    currentForecast != null
                ) {
                    FloatingActionButton(
                        onClick = dashboardViewModel::onFavoriteClicked,
                        containerColor = MeteoMartoTheme.colors.primaryContainer,
                        contentColor = MeteoMartoTheme.colors.onPrimaryContainer,
                    ) {
                        Icon(
                            imageVector = if (currentForecast.isFavorite) {
                                Icons.Default.Favorite
                            } else {
                                Icons.Default.FavoriteBorder
                            },
                            contentDescription = stringResource(
                                if (currentForecast.isFavorite) {
                                    R.string.remove_from_favorites
                                } else {
                                    R.string.add_to_favorites
                                },
                            ),
                        )
                    }
                }
            },
            snackbarHost = {
                MmSnackbarHost(hostState = appState.snackbarHostState)
            },
        ) {
            NavHost(
                navController = appState.navController,
                startDestination = startDestination,
                modifier = Modifier.fillMaxSize(),
            ) {
                authSubGraph(
                    appState = appState,
                )

                dashboardGraph(
                    appState = appState,
                    nestedScrollConnection = scrollBehavior.nestedScrollConnection,
                )
            }
        }
    }
}

@Composable
private fun SystemBarAppearanceEffect(isLight: Boolean) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = view.context.findActivity()?.window ?: return@SideEffect
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = isLight
                isAppearanceLightNavigationBars = isLight
            }
        }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
