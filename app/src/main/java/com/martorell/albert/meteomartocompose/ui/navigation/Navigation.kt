package com.martorell.albert.meteomartocompose.ui.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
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
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmLoadingOverlay
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmNavigation
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmNavigationItem
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmSnackbarHost
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.FndMotion
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.MeteoMartoTheme
import com.martorell.albert.meteomartocompose.ui.navigation.shared.TopAppBarCustom
import com.martorell.albert.meteomartocompose.ui.screens.city.CityWeatherViewModel
import com.martorell.albert.meteomartocompose.ui.screens.favorites.FavoritesDetailViewModel
import com.martorell.albert.meteomartocompose.ui.screens.favorites.LocalSharedTransitionScope
import kotlinx.coroutines.flow.Flow

/**
 * Root Compose navigation entry point resolving [MainUiState] to the auth or dashboard graph and
 * forwarding [MainViewModel.pendingAlertTemperatures] into the navigation shell.
 */
@Composable
fun Navigation(
    mainViewModel: MainViewModel = hiltViewModel(),
    appState: AppState = rememberAppState(),
) {
    val rootState by mainViewModel.state.collectAsStateWithLifecycle()

    val startDestination: SubGraphs? = when (rootState) {
        MainUiState.Loading -> null
        MainUiState.Authenticated -> SubGraphs.Dashboard
        MainUiState.Unauthenticated -> SubGraphs.Auth
    }

    MeteoMartoComposeLayout {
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

@OptIn(ExperimentalMaterial3Api::class, ExperimentalSharedTransitionApi::class)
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
    val activeShellPalette = AppShellState.resolveShellPalette(
        paletteSource = shellConfig.paletteSource,
        currentLocationPalette = dashboardUiState?.palette,
        isCurrentLocationNight = dashboardUiState?.isNight == true,
        favoriteDetailPalette = favoriteDetailUiState
            ?.takeIf { it.content !is FavoritesDetailViewModel.DetailContent.Initial }
            ?.palette,
    )

    val scrollState = rememberTopAppBarState()
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(scrollState)
    val isTopBarCollapsedState = remember(scrollState) {
        derivedStateOf { scrollState.heightOffset < 0f }
    }
    val isTopBarCollapsed = remember(isTopBarCollapsedState) {
        { isTopBarCollapsedState.value }
    }
    val dashboardContentType = dashboardUiState?.content?.let { it::class }
    val favoriteDetailContentType = favoriteDetailUiState?.content?.let { it::class }

    LaunchedEffect(appState, pendingAlertTemperatures, lifecycleOwner) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            pendingAlertTemperatures.collect { temperature ->
                appState.handleAlertDeepLink(temperature)
            }
        }
    }

    LaunchedEffect(
        currentBackStackEntry?.id,
        dashboardContentType,
        favoriteDetailContentType,
    ) {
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

    val isShellLoading = AppShellState.isShellLoading(
        paletteSource = shellConfig.paletteSource,
        isCurrentLocationLoading = dashboardUiState?.isLoading == true,
        isFavoriteDetailLoading = favoriteDetailUiState?.isLoading == true,
    )
    val focusManager = LocalFocusManager.current

    LaunchedEffect(isShellLoading) {
        if (isShellLoading) {
            focusManager.clearFocus(force = true)
        }
    }

    MeteoMartoTheme(palette = activeShellPalette) {
        SystemBarAppearanceEffect(isLight = MeteoMartoTheme.colors.isLight)
        val animatedShellBackground = animateColorAsState(
            targetValue = MeteoMartoTheme.colors.background,
            animationSpec = FndMotion.SurfaceColorSpec,
            label = FndMotion.Labels.SHELL_BACKGROUND,
        )

        Box(
            modifier = modifier
                .fillMaxSize()
                .drawBehind { drawRect(animatedShellBackground.value) },
        ) {
            AnimatedVisibility(
                visible = shellConfig.showAtmosphericBackdrop,
                enter = fadeIn(animationSpec = FndMotion.SurfaceFadeSpec),
                exit = fadeOut(animationSpec = FndMotion.SurfaceFadeSpec),
                modifier = Modifier.matchParentSize(),
                label = FndMotion.Labels.SHELL_BACKDROP,
            ) {
                MmAtmosphericBackdrop(modifier = Modifier.fillMaxSize())
            }

            MmNavigation(
                items = navItems,
                isItemSelected = { item ->
                    appState.isTopLevelRouteSelected(currentBackStackEntry, item.route)
                },
                onItemClick = { route ->
                    if (!isShellLoading) {
                        (route as? DashboardScreens)?.let(appState::onNavItemClick)
                    }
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
                            onBackClick = {
                                if (!isShellLoading) appState.navigateUp()
                            },
                            showLogoutAction = shellConfig.showLogoutAction,
                            onLogoutClick = {
                                if (!isShellLoading) dashboardViewModel?.showLogOutDialog()
                            },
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
                            onClick = {
                                if (!isShellLoading) dashboardViewModel.onFavoriteClicked()
                            },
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
                SharedTransitionLayout(modifier = Modifier.fillMaxSize()) {
                    CompositionLocalProvider(LocalSharedTransitionScope provides this) {
                        NavHost(
                            navController = appState.navController,
                            startDestination = startDestination,
                            modifier = Modifier.fillMaxSize(),
                            enterTransition = { fadeThroughEnter() },
                            exitTransition = { fadeThroughExit() },
                            popEnterTransition = { fadeThroughEnter() },
                            popExitTransition = { fadeThroughExit() },
                        ) {
                            authSubGraph(
                                appState = appState,
                            )

                            dashboardGraph(
                                appState = appState,
                                nestedScrollConnection = scrollBehavior.nestedScrollConnection,
                                isTopBarCollapsed = isTopBarCollapsed,
                            )
                        }
                    }
                }
            }

            AnimatedVisibility(
                visible = isShellLoading,
                enter = fadeIn(animationSpec = FndMotion.SurfaceFadeSpec),
                exit = fadeOut(animationSpec = FndMotion.SurfaceFadeSpec),
                modifier = Modifier.fillMaxSize(),
                label = FndMotion.Labels.SHELL_LOADING_OVERLAY,
            ) {
                MmLoadingOverlay(modifier = Modifier.fillMaxSize())
            }
        }
    }
}
