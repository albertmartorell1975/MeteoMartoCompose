package com.martorell.albert.meteomartocompose.ui.screens.favorites

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmDevicePreview
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmDialog
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmDialogPreviewLayout
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmErrorState
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmLoadingOverlay
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmPreview
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmScaffold
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmSecondaryButton
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmTertiaryButton
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmText
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.DayBaselinePalette
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.MeteoMartoTheme
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.NightPalette
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.RainPalette
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.SunnyPalette
import com.martorell.albert.meteomartocompose.ui.mappers.toUiText
import com.martorell.albert.meteomartocompose.ui.model.CityForecastUiModel
import com.martorell.albert.meteomartocompose.utils.previewAsyncImageCoil

/**
 * Stateful entry point for the Favorites list screen under neutral `DayBaselinePalette`.
 * Collects [FavoritesViewModel.state] lifecycle-aware and wires optional top-bar nested scrolling.
 */
@Composable
fun FavoritesScreen(
    goToDetail: (String) -> Unit,
    modifier: Modifier = Modifier,
    nestedScrollConnection: NestedScrollConnection? = null,
    viewModel: FavoritesViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    FavoritesContent(
        state = state,
        onCityClick = goToDetail,
        onRetry = viewModel::onRetry,
        onDeleteCityRequest = viewModel::onDeleteCityRequested,
        onDeleteDialogDismiss = viewModel::onDeleteDialogDismissed,
        onConfirmDeleteFavorite = viewModel::onConfirmDeleteFavorite,
        modifier = modifier.then(
            if (nestedScrollConnection != null) {
                Modifier.nestedScroll(nestedScrollConnection)
            } else {
                Modifier
            },
        ),
    )
}

/**
 * Stateless UI content for the Favorites list screen wrapped in `MeteoMartoTheme(palette = DayBaselinePalette)`.
 * Renders the centered `LazyColumn` of favorite cards, empty/error states, confirmation dialog, and additive loading overlay.
 */
@Composable
fun FavoritesContent(
    state: FavoritesViewModel.UiState,
    onCityClick: (String) -> Unit,
    onRetry: () -> Unit,
    onDeleteCityRequest: (String) -> Unit,
    onDeleteDialogDismiss: () -> Unit,
    onConfirmDeleteFavorite: () -> Unit,
    modifier: Modifier = Modifier,
) {
    MeteoMartoTheme(palette = DayBaselinePalette) {
        val spacing = MeteoMartoTheme.spacing
        val dimensions = MeteoMartoTheme.dimensions

        MmScaffold(modifier = modifier.fillMaxSize()) {
            when (val content = state.content) {
                is FavoritesViewModel.FavoritesContent.Initial -> Unit

                is FavoritesViewModel.FavoritesContent.Empty -> {
                    FavoriteEmptyState(
                        title = stringResource(R.string.no_favorites_cities),
                        description = stringResource(R.string.no_favorites_cities_description),
                        modifier = Modifier.fillMaxSize(),
                    )
                }

                is FavoritesViewModel.FavoritesContent.Success -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        contentPadding = PaddingValues(
                            horizontal = spacing.medium,
                            vertical = spacing.small,
                        ),
                        verticalArrangement = Arrangement.spacedBy(spacing.medium),
                    ) {
                        items(
                            items = content.cities,
                            key = { it.cityName },
                        ) { city ->
                            FavoriteItem(
                                city = city,
                                onClick = { onCityClick(city.cityName) },
                                onDeleteClick = { onDeleteCityRequest(city.cityName) },
                                modifier = Modifier
                                    .widthIn(max = dimensions.maxContentWidth)
                                    .fillMaxWidth(),
                            )
                        }
                    }
                }

                is FavoritesViewModel.FavoritesContent.Error -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        MmErrorState(
                            message = content.error.toUiText().asString(),
                            retryLabel = stringResource(R.string.retry_action),
                            onRetry = onRetry,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }

            state.pendingDeleteCityName?.let { cityName ->
                DeleteFavoriteConfirmationDialog(
                    cityName = cityName,
                    onConfirm = onConfirmDeleteFavorite,
                    onDismiss = onDeleteDialogDismiss,
                )
            }

            if (state.isLoading) {
                MmLoadingOverlay(modifier = Modifier.fillMaxSize())
            }
        }
    }
}

@Composable
private fun DeleteFavoriteConfirmationDialog(
    cityName: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    MmDialog(
        onDismissRequest = onDismiss,
        modifier = modifier,
        title = {
            MmText.HeadlineSmall(
                text = stringResource(R.string.delete_favority_city_title),
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            MmText.BodyMedium(
                text = stringResource(R.string.delete_favority_city_explanation, cityName),
            )
        },
        confirmButton = {
            MmSecondaryButton(onClick = onConfirm) {
                MmText.LabelLarge(text = stringResource(R.string.delete_favority_city_action))
            }
        },
        dismissButton = {
            MmTertiaryButton(onClick = onDismiss) {
                MmText.LabelLarge(text = stringResource(R.string.delete_favority_city_cancel))
            }
        },
    )
}

@OptIn(ExperimentalCoilApi::class)
@MmPreview
@MmDevicePreview
@Composable
private fun FavoritesScreenSuccessPreview() {
    val previewCities = listOf(
        CityForecastUiModel(
            cityName = "Barcelona",
            weatherDescription = "Clear sky",
            weatherIconUrl = "https://openweathermap.org/img/wn/01d@2x.png",
            temperature = "24.5",
            temperatureMax = "27.0",
            temperatureMin = "19.0",
            pressure = "1015",
            rain = "0.0",
            isFavorite = true,
            isHighTempAlertActive = false,
            palette = SunnyPalette,
        ),
        CityForecastUiModel(
            cityName = "London",
            weatherDescription = "Light rain",
            weatherIconUrl = "https://openweathermap.org/img/wn/10d@2x.png",
            temperature = "14.2",
            temperatureMax = "16.0",
            temperatureMin = "11.0",
            pressure = "1008",
            rain = "2.4",
            isFavorite = true,
            isHighTempAlertActive = false,
            palette = RainPalette,
        ),
        CityForecastUiModel(
            cityName = "Sabadell",
            weatherDescription = "Few clouds",
            weatherIconUrl = "https://openweathermap.org/img/wn/02n@2x.png",
            temperature = "18.0",
            temperatureMax = "22.0",
            temperatureMin = "15.0",
            pressure = "1014",
            rain = "0.0",
            isFavorite = true,
            isHighTempAlertActive = false,
            palette = NightPalette,
        ),
    )

    CompositionLocalProvider(
        LocalInspectionMode provides true,
        LocalAsyncImagePreviewHandler provides previewAsyncImageCoil,
    ) {
        FavoritesContent(
            state = FavoritesViewModel.UiState(
                content = FavoritesViewModel.FavoritesContent.Success(cities = previewCities),
                isLoading = false,
            ),
            onCityClick = {},
            onRetry = {},
            onDeleteCityRequest = {},
            onDeleteDialogDismiss = {},
            onConfirmDeleteFavorite = {},
        )
    }
}

@MmPreview
@MmDevicePreview
@Composable
private fun FavoritesScreenEmptyPreview() {
    FavoritesContent(
        state = FavoritesViewModel.UiState(
            content = FavoritesViewModel.FavoritesContent.Empty,
            isLoading = false,
        ),
        onCityClick = {},
        onRetry = {},
        onDeleteCityRequest = {},
        onDeleteDialogDismiss = {},
        onConfirmDeleteFavorite = {},
    )
}

@MmPreview
@Composable
private fun FavoritesScreenErrorPreview() {
    FavoritesContent(
        state = FavoritesViewModel.UiState(
            content = FavoritesViewModel.FavoritesContent.Error(
                error = DomainError.Local.DatabaseError,
            ),
            isLoading = false,
        ),
        onCityClick = {},
        onRetry = {},
        onDeleteCityRequest = {},
        onDeleteDialogDismiss = {},
        onConfirmDeleteFavorite = {},
    )
}

@MmPreview
@Composable
private fun FavoritesScreenLoadingPreview() {
    FavoritesContent(
        state = FavoritesViewModel.UiState(
            content = FavoritesViewModel.FavoritesContent.Initial,
            isLoading = true,
        ),
        onCityClick = {},
        onRetry = {},
        onDeleteCityRequest = {},
        onDeleteDialogDismiss = {},
        onConfirmDeleteFavorite = {},
    )
}

@MmPreview
@Composable
private fun DeleteFavoriteConfirmationDialogPreview() {
    MeteoMartoTheme(palette = DayBaselinePalette) {
        Surface(color = MeteoMartoTheme.colors.background) {
            Surface(
                shape = MeteoMartoTheme.shapes.dialog,
                color = MeteoMartoTheme.colors.surface,
                modifier = Modifier.padding(MeteoMartoTheme.spacing.medium),
            ) {
                MmDialogPreviewLayout(
                    modifier = Modifier.padding(MeteoMartoTheme.spacing.large),
                    title = {
                        MmText.HeadlineSmall(
                            text = stringResource(R.string.delete_favority_city_title),
                            fontWeight = FontWeight.Bold,
                        )
                    },
                    text = {
                        MmText.BodyMedium(
                            text = stringResource(
                                R.string.delete_favority_city_explanation,
                                "Barcelona",
                            ),
                        )
                    },
                    confirmButton = {
                        MmSecondaryButton(onClick = {}) {
                            MmText.LabelLarge(
                                text = stringResource(R.string.delete_favority_city_action),
                            )
                        }
                    },
                    dismissButton = {
                        MmTertiaryButton(onClick = {}) {
                            MmText.LabelLarge(
                                text = stringResource(R.string.delete_favority_city_cancel),
                            )
                        }
                    },
                )
            }
        }
    }
}
