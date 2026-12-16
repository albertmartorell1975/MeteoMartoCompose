package com.martorell.albert.meteomartocompose.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.exclude
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.currentStateAsState
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.compose.NavHost
import com.martorell.albert.meteomartocompose.ui.MainUiState
import com.martorell.albert.meteomartocompose.ui.MainViewModel
import com.martorell.albert.meteomartocompose.ui.MeteoMartoComposeLayout
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmAtmosphericBackdrop
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmNavigation
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmAtmosphericBackdrop
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmNavigationItem
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmSnackbarHost
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.DayBaselinePalette
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.ExtremeAlertPalette
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.FndDesignSystemViewModel
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.MeteoMartoTheme
import com.martorell.albert.meteomartocompose.ui.navigation.shared.TopAppBarCustom
import com.martorell.albert.meteomartocompose.ui.screens.city.CityWeatherViewModel
import com.martorell.albert.meteomartocompose.ui.screens.favorites.FavoritesDetailViewModel
import kotlinx.coroutines.flow.Flow

/**
 * Root Compose navigation entry point resolving [MainUiState] to the auth or dashboard graph.
 * Applies [FndDesignSystemViewModel.fontScale] and forwards [MainViewModel.pendingAlertTemperatures] into the navigation shell.
 */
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
                pendingAlertTemperatures = mainViewModel.pendingAlertTemperatures,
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
    pendingAlertTemperatures: Flow<Double>,
    modifier: Modifier = Modifier,
) {
    val currentBackStackEntry = appState.currentBackStackEntry
    val shellConfig = appState.shellConfig
    val lifecycleOwner = LocalLifecycleOwner.current
    val dashboardEntry = remember(currentBackStackEntry) {
        appState.dashboardBackStackEntryOrNull(currentBackStackEntry)
    }
    val dashboardEntryLifecycleState = dashboardEntry?.lifecycle?.currentStateAsState()?.value
    val dashboardViewModel: CityWeatherViewModel? = if (
        dashboardEntry != null &&
        dashboardEntryLifecycleState != null &&
        dashboardEntryLifecycleState != Lifecycle.State.DESTROYED
    ) {
        hiltViewModel(dashboardEntry)
    } else {
        null
    }
    val currentEntryLifecycleState = currentBackStackEntry?.lifecycle?.currentStateAsState()?.value
    val favoriteDetailEntry = if (
        currentBackStackEntry != null &&
        shellConfig.paletteSource == ShellPaletteSource.FAVORITE_DETAIL &&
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
    val activeShellPalette = when (shellConfig.paletteSource) {
        ShellPaletteSource.CURRENT_LOCATION -> dashboardUiState?.palette ?: DayBaselinePalette
        ShellPaletteSource.FAVORITE_DETAIL -> favoriteDetailUiState?.palette ?: DayBaselinePalette
        ShellPaletteSource.EXTREME_ALERT -> ExtremeAlertPalette
        ShellPaletteSource.STATIC_DAY_BASELINE -> DayBaselinePalette
    }

    val scrollState = rememberTopAppBarState()
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(scrollState)

    LaunchedEffect(appState, pendingAlertTemperatures, lifecycleOwner) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            pendingAlertTemperatures.collect { temperature ->
                appState.handleAlertDeepLink(temperature)
            }
        }
    }

    LaunchedEffect(currentBackStackEntry?.id) {
        scrollState.heightOffset = 0f
        scrollState.contentOffset = 0f
    }

    val navItems = if (shellConfig.showBottomNavigation) {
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

        Box(
            modifier = modifier
                .fillMaxSize()
                .background(MeteoMartoTheme.colors.background),
        ) {
            if (shellConfig.paletteSource != ShellPaletteSource.STATIC_DAY_BASELINE) {
                MmAtmosphericBackdrop(modifier = Modifier.matchParentSize())
            }

            MmNavigation(
                items = navItems,
                isItemSelected = { item ->
                    appState.isTopLevelRouteSelected(currentBackStackEntry, item.route)
                },
                onItemClick = { route ->
                    (route as? DashboardScreens)?.let(appState::onNavItemClick)
                },
                modifier = Modifier.fillMaxSize(),
                containerColor = Color.Transparent,
                applyContentPadding = shellConfig.applyShellContentPadding,
                topBar = {
                    if (shellConfig.showTopAppBar) {
                        val title = shellConfig.topAppBarTitleRes
                            ?.let { stringResource(it) }
                            .orEmpty()
                        TopAppBarCustom(
                            title = title,
                            showBackButton = shellConfig.showBackButton,
                            onBackClick = appState::navigateUp,
                            showLogoutAction = shellConfig.showLogoutAction,
                            onLogoutClick = { dashboardViewModel?.showLogOutDialog() },
                            scrollBehavior = scrollBehavior,
                        )
                    }
                },
                floatingActionButton = {
                    val currentForecast =
                        (dashboardUiState?.content as? CityWeatherViewModel.CityContent.Success)?.forecast
                    if (
                        shellConfig.showFavoriteFab &&
                        dashboardViewModel != null &&
                        dashboardUiState?.showFab == true &&
                        currentForecast != null
                    ) {
                        ShellFavoriteFab(
                            isFavorite = currentForecast.isFavorite,
                            onClick = dashboardViewModel::onFavoriteClicked,
                        )
                    }
                },
                snackbarHost = {
                    MmSnackbarHost(
                        hostState = appState.snackbarHostState,
                        modifier = Modifier.windowInsetsPadding(
                            WindowInsets.ime.exclude(WindowInsets.navigationBars),
                        ),
                    )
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
}
