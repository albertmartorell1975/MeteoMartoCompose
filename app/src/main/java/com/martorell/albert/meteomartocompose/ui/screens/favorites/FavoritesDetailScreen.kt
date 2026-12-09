package com.martorell.albert.meteomartocompose.ui.screens.favorites

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.annotation.ExperimentalCoilApi
import coil3.compose.LocalAsyncImagePreviewHandler
import com.martorell.albert.meteomartocompose.domain.model.DomainError
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmDevicePreview
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmErrorState
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmLoadingOverlay
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmPreview
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmScaffold
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmWeatherInfo
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.MeteoMartoTheme
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.SunnyPalette
import com.martorell.albert.meteomartocompose.ui.mappers.toUiText
import com.martorell.albert.meteomartocompose.ui.model.CityForecastUiModel
import com.martorell.albert.meteomartocompose.utils.previewAsyncImageCoil

/**
 * Stateful entry point for the Favorite City Detail screen.
 * Collects [FavoritesDetailViewModel.state] lifecycle-aware and triggers passive startup via [LaunchedEffect].
 */
@Composable
fun FavoritesDetailScreen(
    modifier: Modifier = Modifier,
    viewModel: FavoritesDetailViewModel = hiltViewModel(),
) {
    val uiState by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.onStart()
    }

    FavoritesDetailContent(
        state = uiState,
        onRefresh = viewModel::onRefresh,
        modifier = modifier,
    )
}

/**
 * Stateless UI content for the Favorite City Detail screen, wrapped in `MeteoMartoTheme(palette = state.palette)`.
 * Renders initial, loading, error retry, and forecast detail phases without internal side effects.
 */
@Composable
fun FavoritesDetailContent(
    state: FavoritesDetailViewModel.UiState,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
) {
    MeteoMartoTheme(palette = state.palette) {
        MmScaffold(modifier = modifier.fillMaxSize()) {
            when (val content = state.content) {
                is FavoritesDetailViewModel.DetailContent.Initial -> Unit

                is FavoritesDetailViewModel.DetailContent.Error -> {
                    MmErrorState(
                        message = content.error.toUiText().asString(),
                        onRetry = onRefresh,
                        modifier = Modifier.fillMaxSize(),
                    )
                }

                is FavoritesDetailViewModel.DetailContent.Success -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(
                            modifier = Modifier
                                .verticalScroll(rememberScrollState())
                                .padding(MeteoMartoTheme.spacing.medium),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            MmWeatherInfo(
                                forecast = content.forecast,
                                titleFontWeight = FontWeight.Bold,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }
            }

            if (state.isLoading) {
                MmLoadingOverlay(modifier = Modifier.fillMaxSize())
            }
        }
    }
}

@OptIn(ExperimentalCoilApi::class)
@MmPreview
@MmDevicePreview
@Composable
private fun FavoritesDetailScreenPreview() {
    val dummyState = FavoritesDetailViewModel.UiState(
        content = FavoritesDetailViewModel.DetailContent.Success(
            forecast = CityForecastUiModel(
                cityName = "Sabadell",
                weatherDescription = "Sunny",
                weatherIconUrl = "https://openweathermap.org/img/wn/01d@2x.png",
                temperature = "25.5",
                temperatureMax = "30.0",
                temperatureMin = "20.0",
                pressure = "1012",
                rain = "0.0",
                isFavorite = true,
                isHighTempAlertActive = false,
                palette = SunnyPalette,
            ),
        ),
    )

    MeteoMartoTheme {
        CompositionLocalProvider(LocalAsyncImagePreviewHandler provides previewAsyncImageCoil) {
            FavoritesDetailContent(
                state = dummyState,
                onRefresh = {},
            )
        }
    }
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
