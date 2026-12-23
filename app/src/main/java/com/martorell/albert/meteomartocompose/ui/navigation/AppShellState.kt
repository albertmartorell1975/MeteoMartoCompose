package com.martorell.albert.meteomartocompose.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.runtime.Immutable
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.toRoute
import com.martorell.albert.meteomartocompose.R
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.DayBaselinePalette
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.ExtremeAlertPalette
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.NightPalette
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.SimpleWeatherPalette

/**
 * Identifies which palette source owns the navigation shell theme for the active destination.
 * `AMBIENT_DAY_NIGHT` switches strictly between `NightPalette` (when current location is at night)
 * and `DayBaselinePalette` without atmospheric glow or `ExtremeAlert` leakage.
 */
enum class ShellPaletteSource {
    STATIC_DAY_BASELINE,
    AMBIENT_DAY_NIGHT,
    CURRENT_LOCATION,
    FAVORITE_DETAIL,
    EXTREME_ALERT,
}

/** Immutable shell visibility, action flags, and [ShellPaletteSource] resolved for the active navigation destination. */
@Immutable
data class AppShellConfig(
    val showBottomNavigation: Boolean = false,
    val showTopAppBar: Boolean = false,
    @param:StringRes val topAppBarTitleRes: Int? = null,
    val showBackButton: Boolean = false,
    val showLogoutAction: Boolean = false,
    val showFavoriteFab: Boolean = false,
    val paletteSource: ShellPaletteSource = ShellPaletteSource.STATIC_DAY_BASELINE,
) {
    /** Whether the shell applies scaffold `innerPadding` around content; `true` for routes with a top app bar, bottom navigation, or FAB (`CityForecast`, `FavoritesDetail`, `Favorites`), and `false` for full-bleed routes (`Login`, `SignUp`, `HighTemperatureAlert`). */
    val applyShellContentPadding: Boolean
        get() = showTopAppBar || showBottomNavigation || showFavoriteFab

    /** Whether the shell renders `MmAtmosphericBackdrop` behind the active destination; `false` for flat `STATIC_DAY_BASELINE` and `AMBIENT_DAY_NIGHT` canvases. */
    val showAtmosphericBackdrop: Boolean
        get() = when (paletteSource) {
            ShellPaletteSource.CURRENT_LOCATION,
            ShellPaletteSource.FAVORITE_DETAIL,
            ShellPaletteSource.EXTREME_ALERT,
            -> true

            ShellPaletteSource.STATIC_DAY_BASELINE,
            ShellPaletteSource.AMBIENT_DAY_NIGHT,
            -> false
        }
}

internal enum class NavTransitionKind {
    FADE_THROUGH,
    HIERARCHICAL_PUSH,
    HIERARCHICAL_POP,
}

internal sealed interface ShellDestination {
    data object CurrentLocationForecast : ShellDestination
    data object FavoriteCityDetail : ShellDestination
    data object FavoritesList : ShellDestination
    data object HighTemperatureAlert : ShellDestination
    data object Other : ShellDestination
}

/** Maps the active [NavBackStackEntry] to deterministic [AppShellConfig] and top-level tab selection state. */
class AppShellState {

    /** Resolves the [AppShellConfig] for the destination represented by [entry]. */
    fun resolveConfig(entry: NavBackStackEntry?): AppShellConfig =
        resolveConfig(classifyDestination(entry))

    internal fun resolveConfig(destination: ShellDestination): AppShellConfig = when (destination) {
        ShellDestination.CurrentLocationForecast -> AppShellConfig(
            showBottomNavigation = true,
            showTopAppBar = true,
            topAppBarTitleRes = R.string.city_top_bar_title,
            showBackButton = false,
            showLogoutAction = true,
            showFavoriteFab = true,
            paletteSource = ShellPaletteSource.CURRENT_LOCATION,
        )

        ShellDestination.FavoritesList -> AppShellConfig(
            showBottomNavigation = true,
            showTopAppBar = true,
            topAppBarTitleRes = R.string.favorite_top_bar_title,
            showBackButton = false,
            showLogoutAction = false,
            showFavoriteFab = false,
            paletteSource = ShellPaletteSource.AMBIENT_DAY_NIGHT,
        )

        ShellDestination.FavoriteCityDetail -> AppShellConfig(
            showBottomNavigation = false,
            showTopAppBar = true,
            topAppBarTitleRes = R.string.city_weather_detail,
            showBackButton = true,
            showLogoutAction = false,
            showFavoriteFab = false,
            paletteSource = ShellPaletteSource.FAVORITE_DETAIL,
        )

        ShellDestination.HighTemperatureAlert -> AppShellConfig(
            paletteSource = ShellPaletteSource.EXTREME_ALERT,
        )

        ShellDestination.Other -> AppShellConfig()
    }

    fun isTopLevelRouteSelected(entry: NavBackStackEntry?, route: Any): Boolean =
        isTopLevelRouteSelected(classifyDestination(entry), route)

    internal fun isTopLevelRouteSelected(destination: ShellDestination, route: Any): Boolean =
        when (destination) {
            ShellDestination.CurrentLocationForecast ->
                route is DashboardScreens.CityForecast && !route.isFavoriteDetail

            ShellDestination.FavoritesList -> route is DashboardScreens.Favorites
            ShellDestination.FavoriteCityDetail,
            ShellDestination.HighTemperatureAlert,
            ShellDestination.Other -> false
        }

    companion object {
        val NAV_OPTIONS: List<TopLevelRoute<DashboardScreens>> = listOf(
            TopLevelRoute(
                titleRes = R.string.city_tab,
                route = DashboardScreens.CityForecast(),
                icon = Icons.Default.LocationCity,
            ),
            TopLevelRoute(
                titleRes = R.string.favorite_tab,
                route = DashboardScreens.Favorites,
                icon = Icons.Default.Favorite,
            ),
        )

        /** Resolves the active navigation shell palette for [paletteSource]; `AMBIENT_DAY_NIGHT` (and `FAVORITE_DETAIL` while [favoriteDetailPalette] is `null`) uses [NightPalette] at night and [DayBaselinePalette] otherwise. */
        fun resolveShellPalette(
            paletteSource: ShellPaletteSource,
            currentLocationPalette: SimpleWeatherPalette?,
            isCurrentLocationNight: Boolean,
            favoriteDetailPalette: SimpleWeatherPalette?,
        ): SimpleWeatherPalette = when (paletteSource) {
            ShellPaletteSource.CURRENT_LOCATION -> currentLocationPalette ?: DayBaselinePalette
            ShellPaletteSource.AMBIENT_DAY_NIGHT -> if (isCurrentLocationNight) NightPalette else DayBaselinePalette
            ShellPaletteSource.FAVORITE_DETAIL ->
                favoriteDetailPalette ?: if (isCurrentLocationNight) NightPalette else DayBaselinePalette
            ShellPaletteSource.EXTREME_ALERT -> ExtremeAlertPalette
            ShellPaletteSource.STATIC_DAY_BASELINE -> DayBaselinePalette
        }

        /** Returns true only when the active shell palette source owns an in-flight forecast load. */
        fun isShellLoading(
            paletteSource: ShellPaletteSource,
            isCurrentLocationLoading: Boolean,
            isFavoriteDetailLoading: Boolean,
        ): Boolean = when (paletteSource) {
            ShellPaletteSource.CURRENT_LOCATION -> isCurrentLocationLoading
            ShellPaletteSource.FAVORITE_DETAIL -> isFavoriteDetailLoading
            ShellPaletteSource.STATIC_DAY_BASELINE,
            ShellPaletteSource.AMBIENT_DAY_NIGHT,
            ShellPaletteSource.EXTREME_ALERT,
            -> false
        }

        /** Classifies a dashboard transition between [initial] and [target] as push, pop, or fade-through. */
        internal fun resolveDashboardTransitionKind(
            initial: ShellDestination,
            target: ShellDestination,
        ): NavTransitionKind = when {
            initial == ShellDestination.FavoritesList &&
                target == ShellDestination.FavoriteCityDetail -> NavTransitionKind.HIERARCHICAL_PUSH

            initial == ShellDestination.FavoriteCityDetail &&
                target == ShellDestination.FavoritesList -> NavTransitionKind.HIERARCHICAL_POP

            else -> NavTransitionKind.FADE_THROUGH
        }

        /** Classifies a dashboard transition from [NavBackStackEntry] destinations as push, pop, or fade-through. */
        internal fun resolveDashboardTransitionKind(
            initial: NavBackStackEntry?,
            target: NavBackStackEntry?,
        ): NavTransitionKind = resolveDashboardTransitionKind(
            initial = classifyDestination(initial),
            target = classifyDestination(target),
        )

        private fun classifyDestination(entry: NavBackStackEntry?): ShellDestination {
            val destination = entry?.destination ?: return ShellDestination.Other
            return when {
                destination.hasRoute<DashboardScreens.CityForecast>() -> {
                    val route = entry.toRoute<DashboardScreens.CityForecast>()
                    if (route.isFavoriteDetail) {
                        ShellDestination.FavoriteCityDetail
                    } else {
                        ShellDestination.CurrentLocationForecast
                    }
                }

                destination.hasRoute<DashboardScreens.Favorites>() -> ShellDestination.FavoritesList
                destination.hasRoute<DashboardScreens.HighTemperatureAlert>() -> ShellDestination.HighTemperatureAlert
                else -> ShellDestination.Other
            }
        }
    }
}
