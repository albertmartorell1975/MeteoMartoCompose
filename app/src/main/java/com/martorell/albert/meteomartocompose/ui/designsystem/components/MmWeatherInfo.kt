package com.martorell.albert.meteomartocompose.ui.designsystem.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import coil3.annotation.ExperimentalCoilApi
import coil3.compose.AsyncImage
import coil3.compose.LocalAsyncImagePreviewHandler
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.martorell.albert.meteomartocompose.R
import com.martorell.albert.meteomartocompose.domain.cityweather.RainWindow
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.ExtremeAlertPalette
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.MeteoMartoTheme
import com.martorell.albert.meteomartocompose.ui.model.CityForecastUiModel
import com.martorell.albert.meteomartocompose.utils.previewAsyncImageCoil

/**
 * Displays city weather header details (city title, remote weather condition icon with a subtle
 * radial halo on dark palettes, and condition description) above a borderless centered column of
 * thermal and atmospheric telemetry with an optional high-temperature alert indicator.
 *
 * @param forecast Formatted, unit-free forecast model providing display metrics, icon URL, and alert state.
 * @param modifier Modifier applied to the root vertical layout.
 * @param titleFontWeight Font weight override applied to the city display heading.
 * @param titleModifier Modifier applied first to the city display heading.
 * @param iconModifier Modifier applied first to the weather condition icon.
 * @param temperatureModifier Modifier applied first to the current temperature label.
 */
@Composable
fun MmWeatherInfo(
    forecast: CityForecastUiModel,
    modifier: Modifier = Modifier,
    titleFontWeight: FontWeight = FontWeight.Normal,
    titleModifier: Modifier = Modifier,
    iconModifier: Modifier = Modifier,
    temperatureModifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        MmText.DisplayLarge(
            text = forecast.cityName,
            textAlign = TextAlign.Center,
            fontWeight = titleFontWeight,
            modifier = titleModifier,
        )

        Spacer(Modifier.height(MeteoMartoTheme.spacing.medium))

        val isInspectionMode = LocalInspectionMode.current
        val isDarkPalette = !MeteoMartoTheme.colors.isLight
        val haloColor = MeteoMartoTheme.colors.onSurface
        val resolvedIconModifier = iconModifier
            .size(MeteoMartoTheme.dimensions.weatherIconSize)
            .then(
                if (isDarkPalette) {
                    Modifier.drawWithCache {
                        val haloRadius = size.minDimension * DARK_ICON_HALO_RADIUS_FRACTION
                        val haloBrush = Brush.radialGradient(
                            colorStops = arrayOf(
                                0f to haloColor.copy(alpha = DARK_ICON_HALO_CENTER_ALPHA),
                                DARK_ICON_HALO_MID_STOP to haloColor.copy(alpha = DARK_ICON_HALO_MID_ALPHA),
                                1f to Color.Transparent,
                            ),
                            radius = haloRadius,
                        )
                        onDrawBehind {
                            drawCircle(
                                brush = haloBrush,
                                radius = haloRadius,
                            )
                        }
                    }
                } else {
                    Modifier
                },
            )

        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(forecast.weatherIconUrl.ifEmpty { null })
                .crossfade(enable = !isInspectionMode)
                .build(),
            contentDescription = stringResource(R.string.weather_icon_description),
            modifier = resolvedIconModifier,
            contentScale = ContentScale.Crop,
        )

        if (forecast.weatherDescription.isNotEmpty()) {
            MmText.HeadlineMedium(
                text = forecast.weatherDescription,
                textAlign = TextAlign.Center,
            )
        }

        Spacer(Modifier.height(MeteoMartoTheme.spacing.large))

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(MeteoMartoTheme.spacing.small),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                MmText.BodyLarge(
                    text = stringResource(
                        R.string.city_current_temperature,
                        forecast.temperature,
                    ),
                    textAlign = TextAlign.Center,
                    modifier = temperatureModifier,
                )
                if (forecast.isHighTempAlertActive) {
                    Spacer(Modifier.width(MeteoMartoTheme.spacing.small))
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = stringResource(R.string.high_temp_alert_icon_description),
                        tint = MeteoMartoTheme.colors.hot,
                        modifier = Modifier.size(MeteoMartoTheme.spacing.large),
                    )
                }
            }
            MmText.BodyMedium(
                text = stringResource(R.string.city_max_temperature, forecast.temperatureMax),
                color = MeteoMartoTheme.colors.hot,
                textAlign = TextAlign.Center,
            )
            MmText.BodyMedium(
                text = stringResource(R.string.city_min_temperature, forecast.temperatureMin),
                color = MeteoMartoTheme.colors.cold,
                textAlign = TextAlign.Center,
            )
            MmText.BodyMedium(
                text = stringResource(R.string.city_pressure, forecast.pressure),
                textAlign = TextAlign.Center,
            )
            MmText.BodyMedium(
                text = when (forecast.rainWindow) {
                    RainWindow.LAST_HOUR -> stringResource(R.string.city_rain_last_hour, forecast.rain)
                    RainWindow.LAST_3_HOURS -> stringResource(R.string.city_rain_last_3_hours, forecast.rain)
                    null -> stringResource(R.string.city_rain_none)
                },
                color = MeteoMartoTheme.colors.cold,
                textAlign = TextAlign.Center,
            )
        }

        Spacer(Modifier.height(MeteoMartoTheme.spacing.medium))
    }
}

private const val DARK_ICON_HALO_CENTER_ALPHA = 0.42f
private const val DARK_ICON_HALO_MID_ALPHA = 0.20f
private const val DARK_ICON_HALO_MID_STOP = 0.55f
private const val DARK_ICON_HALO_RADIUS_FRACTION = 0.62f
private const val DYNAMIC_PALETTES_PREVIEW_HEIGHT_DP = 1600

private val PreviewCityForecast = CityForecastUiModel(
    cityName = "Sabadell",
    weatherDescription = "Sunny",
    weatherIconUrl = "https://openweathermap.org/img/wn/01d@2x.png",
    temperature = "30.5",
    temperatureMax = "32.0",
    temperatureMin = "22.0",
    pressure = "1012",
    rain = "0.0",
    rainWindow = null,
    isFavorite = false,
    isNight = false,
    isHighTempAlertActive = true,
    palette = ExtremeAlertPalette,
    lastUpdatedTimestamp = null,
)

@OptIn(ExperimentalCoilApi::class)
@MmPreview
@MmDevicePreview
@Composable
private fun MmWeatherInfoPreview() {
    MeteoMartoTheme {
        Surface(color = MeteoMartoTheme.colors.background) {
            CompositionLocalProvider(
                LocalInspectionMode provides true,
                LocalAsyncImagePreviewHandler provides previewAsyncImageCoil,
            ) {
                MmWeatherInfo(
                    forecast = PreviewCityForecast,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(MeteoMartoTheme.spacing.medium),
                )
            }
        }
    }
}

@OptIn(ExperimentalCoilApi::class)
@Preview(
    name = "Dynamic Palettes",
    group = "Palettes",
    showBackground = true,
    heightDp = DYNAMIC_PALETTES_PREVIEW_HEIGHT_DP,
)
@Composable
private fun MmWeatherInfoPalettesPreview() {
    MmDynamicPalettesShowcase {
        CompositionLocalProvider(
            LocalInspectionMode provides true,
            LocalAsyncImagePreviewHandler provides previewAsyncImageCoil,
        ) {
            MmWeatherInfo(
                forecast = PreviewCityForecast,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(MeteoMartoTheme.spacing.medium),
            )
        }
    }
}
