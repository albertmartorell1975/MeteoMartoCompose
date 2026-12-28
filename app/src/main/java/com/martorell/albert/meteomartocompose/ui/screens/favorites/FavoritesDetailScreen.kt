package com.martorell.albert.meteomartocompose.ui.screens.favorites

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.annotation.ExperimentalCoilApi
import coil3.compose.LocalAsyncImagePreviewHandler
import com.martorell.albert.meteomartocompose.R
import com.martorell.albert.meteomartocompose.domain.model.DomainError
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmAtmosphericBackdrop
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmDevicePreview
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmLoadingOverlay
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmPreview
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmScaffold
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.MeteoMartoTheme
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.NightPalette
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.SimpleWeatherPalette
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.SunnyPalette
import com.martorell.albert.meteomartocompose.ui.mappers.toUiText
import com.martorell.albert.meteomartocompose.ui.model.CityForecastUiModel
import com.martorell.albert.meteomartocompose.ui.screens.city.ForecastErrorContent
import com.martorell.albert.meteomartocompose.ui.screens.city.ForecastSuccessBody
import com.martorell.albert.meteomartocompose.utils.previewAsyncImageCoil

/**
 * Stateful entry point for the Favorite City Detail screen.
 * Collects [FavoritesDetailViewModel.state] lifecycle-aware, wires optional top-bar nested scrolling and shared-element hero anchoring via `heroCityKey`, and triggers passive startup via [LaunchedEffect].
 */
@Composable
fun FavoritesDetailScreen(
    modifier: Modifier = Modifier,
    nestedScrollConnection: NestedScrollConnection? = null,
    isTopBarCollapsed: () -> Boolean = { false },
    heroCityKey: String? = null,
    viewModel: FavoritesDetailViewModel = hiltViewModel(),
) {
    val uiState by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.onStart()
    }

    FavoritesDetailContent(
        state = uiState,
        onRefresh = viewModel::onRefresh,
        modifier = modifier.then(
            if (nestedScrollConnection != null) Modifier.nestedScroll(nestedScrollConnection) else Modifier,
        ),
        drawOwnBackdrop = false,
        showLoadingOverlay = false,
        isTopBarCollapsed = isTopBarCollapsed,
        heroCityKey = heroCityKey,
    )
}

/**
 * Stateless UI content for the Favorite City Detail screen, wrapped in `MeteoMartoTheme(palette = state.palette)`.
 * Renders the shared atmospheric forecast detail layout and neutral `DayBaselinePalette` error retry,
 * drawing its own backdrop and loading scrim when `drawOwnBackdrop` and `showLoadingOverlay` are enabled outside the shared navigation shell,
 * and attaching shared-element hero anchors when `heroCityKey` is provided.
 */
@Composable
fun FavoritesDetailContent(
    state: FavoritesDetailViewModel.UiState,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    drawOwnBackdrop: Boolean = true,
    showLoadingOverlay: Boolean = true,
    isTopBarCollapsed: () -> Boolean = { false },
    heroCityKey: String? = null,
) {
    MeteoMartoTheme(palette = state.palette) {
        MmScaffold(
            modifier = modifier
                .fillMaxSize()
                .favoriteHeroContainer(
                    cityKey = heroCityKey,
                    shape = MeteoMartoTheme.shapes.card,
                ),
            containerColor = if (drawOwnBackdrop) {
                MeteoMartoTheme.colors.background
            } else {
                Color.Transparent
            },
        ) {
            when (val content = state.content) {
                is FavoritesDetailViewModel.DetailContent.Initial -> Unit

                is FavoritesDetailViewModel.DetailContent.Error -> {
                    ForecastErrorContent(
                        title = stringResource(R.string.forecast_error_title),
                        description = content.error.toUiText().asString(),
                        retryLabel = stringResource(R.string.retry_action),
                        onRetry = onRefresh,
                        modifier = Modifier.fillMaxSize(),
                        drawOwnBackdrop = drawOwnBackdrop,
                        isTopBarCollapsed = isTopBarCollapsed,
                    )
                }

                is FavoritesDetailViewModel.DetailContent.Success -> {
                    Box(modifier = Modifier.fillMaxSize()) {
                        if (drawOwnBackdrop) {
                            MmAtmosphericBackdrop(modifier = Modifier.matchParentSize())
                        }

                        ForecastSuccessBody(
                            forecast = content.forecast,
                            isOffline = state.isOffline,
                            titleFontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .fillMaxSize()
                                .favoriteHeroContentSkipLookahead(),
                            isTopBarCollapsed = isTopBarCollapsed,
                            titleModifier = Modifier.favoriteHeroTitle(heroCityKey),
                            iconModifier = Modifier.favoriteHeroIcon(heroCityKey),
                            temperatureModifier = Modifier.favoriteHeroTemperature(heroCityKey),
                        )
                    }
                }
            }

            if (showLoadingOverlay && state.isLoading) {
                MmLoadingOverlay(modifier = Modifier.fillMaxSize())
            }
        }
    }
}

@OptIn(ExperimentalCoilApi::class)
@Composable
private fun PreviewFavoritesDetailSuccess(
    palette: SimpleWeatherPalette,
    description: String,
    isOffline: Boolean = false,
    lastUpdatedTimestamp: String? = null,
) {
    val dummyState = FavoritesDetailViewModel.UiState(
        content = FavoritesDetailViewModel.DetailContent.Success(
            forecast = CityForecastUiModel(
                cityName = "Sabadell",
                weatherDescription = description,
                weatherIconUrl = "https://openweathermap.org/img/wn/01d@2x.png",
                temperature = "25.5",
                temperatureMax = "30.0",
                temperatureMin = "20.0",
                pressure = "1012",
                rain = "0.0",
                rainWindow = null,
                isFavorite = true,
                isNight = palette == NightPalette,
                isHighTempAlertActive = false,
                palette = palette,
                lastUpdatedTimestamp = lastUpdatedTimestamp,
            ),
        ),
        isOffline = isOffline,
    )

    MeteoMartoTheme(palette = palette) {
        CompositionLocalProvider(
            LocalInspectionMode provides true,
            LocalAsyncImagePreviewHandler provides previewAsyncImageCoil,
        ) {
            FavoritesDetailContent(
                state = dummyState,
                onRefresh = {},
            )
        }
    }
}

@MmPreview
@MmDevicePreview
@Composable
private fun FavoritesDetailSunnyPreview() {
    PreviewFavoritesDetailSuccess(
        palette = SunnyPalette,
        description = "clear sky",
    )
}

@MmPreview
@MmDevicePreview
@Composable
private fun FavoritesDetailNightPreview() {
    PreviewFavoritesDetailSuccess(
        palette = NightPalette,
        description = "clear night",
    )
}

@MmPreview
@Composable
private fun FavoritesDetailOfflinePreview() {
    PreviewFavoritesDetailSuccess(
        palette = SunnyPalette,
        description = "clear sky",
        isOffline = true,
        lastUpdatedTimestamp = "11/14/23, 10:13 AM",
    )
}

@MmPreview
@Composable
private fun FavoritesDetailErrorPreview() {
    MeteoMartoTheme {
        FavoritesDetailContent(
            state = FavoritesDetailViewModel.UiState(
                content = FavoritesDetailViewModel.DetailContent.Error(DomainError.Local.NotFound),
            ),
            onRefresh = {},
        )
    }
}

@MmPreview
@Composable
private fun FavoritesDetailLoadingPreview() {
    MeteoMartoTheme {
        FavoritesDetailContent(
            state = FavoritesDetailViewModel.UiState(isLoading = true),
            onRefresh = {},
        )
    }
}
