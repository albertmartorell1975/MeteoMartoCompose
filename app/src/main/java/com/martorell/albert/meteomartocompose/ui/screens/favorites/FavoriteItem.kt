package com.martorell.albert.meteomartocompose.ui.screens.favorites

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import coil3.annotation.ExperimentalCoilApi
import coil3.compose.AsyncImage
import coil3.compose.LocalAsyncImagePreviewHandler
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.martorell.albert.meteomartocompose.R
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmCard
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmDevicePreview
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmPreview
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmText
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.DayBaselinePalette
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.FndColors
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.MeteoMartoTheme
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.NightPalette
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.SimpleWeatherPalette
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.SunnyPalette
import com.martorell.albert.meteomartocompose.ui.model.CityForecastUiModel
import com.martorell.albert.meteomartocompose.utils.previewAsyncImageCoil

/**
 * Weather-themed atmospheric diagonal gradient `MmCard` scoped to `city.palette`, displaying a favorite city's
 * name, weather condition, temperature, and accessible delete action. Elevates `NightPalette` cards via
 * `surfaceContainerHigh` to `primaryContainer` so they remain distinct over the nocturnal shell, and attaches
 * shared-element hero anchors when `heroKey` is provided.
 */
@Composable
fun FavoriteItem(
    city: CityForecastUiModel,
    onClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier,
    heroKey: String? = null,
) {
    val isInspectionMode = LocalInspectionMode.current

    MeteoMartoTheme(palette = city.palette) {
        val spacing = MeteoMartoTheme.spacing
        val colors = MeteoMartoTheme.colors
        val shapes = MeteoMartoTheme.shapes

        MmCard(
            onClick = onClick,
            modifier = modifier
                .favoriteHeroContainer(
                    cityKey = heroKey,
                    shape = shapes.card,
                )
                .shadow(
                    elevation = spacing.extraSmall,
                    shape = shapes.card,
                    ambientColor = colors.outline,
                    spotColor = colors.outline,
                )
                .background(
                    brush = favoriteCardGradientBrush(
                        palette = city.palette,
                        colors = colors,
                    ),
                    shape = shapes.card,
                ),
            containerColor = Color.Transparent,
            contentColor = colors.onSurface,
            contentPadding = PaddingValues(spacing.medium),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    MmText.TitleLarge(
                        text = city.cityName,
                        color = colors.onSurface,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.favoriteHeroTitle(heroKey),
                    )
                }

                IconButton(onClick = onDeleteClick) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = stringResource(
                            R.string.delete_favorite_city_content_description,
                            city.cityName,
                        ),
                        tint = colors.onSurfaceVariant,
                    )
                }
            }

            Spacer(modifier = Modifier.height(spacing.small))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(spacing.small),
            ) {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(city.weatherIconUrl.ifEmpty { null })
                        .crossfade(enable = !isInspectionMode)
                        .build(),
                    contentDescription = stringResource(R.string.weather_icon_description),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .favoriteHeroIcon(heroKey)
                        .size(spacing.extraLarge + spacing.medium),
                )

                MmText.BodyMedium(
                    text = city.weatherDescription.ifEmpty {
                        stringResource(R.string.weather_not_available)
                    },
                    color = colors.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )

                MmText.TitleLarge(
                    text = stringResource(R.string.favorite_item_temperature, city.temperature),
                    color = colors.onSurface,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    modifier = Modifier.favoriteHeroTemperature(heroKey),
                )
            }
        }
    }
}

private fun favoriteCardGradientBrush(
    palette: SimpleWeatherPalette,
    colors: FndColors,
): Brush {
    val startColor = when (palette) {
        SunnyPalette -> colors.background
        NightPalette -> colors.surfaceContainerHigh
        else -> colors.surface
    }
    val endColor = if (palette == DayBaselinePalette) {
        colors.surfaceContainerHigh
    } else {
        colors.primaryContainer
    }
    return Brush.linearGradient(
        colors = listOf(startColor, endColor),
    )
}

@OptIn(ExperimentalCoilApi::class)
@MmPreview
@MmDevicePreview
@Composable
private fun FavoriteItemPreview() {
    MeteoMartoTheme(palette = DayBaselinePalette) {
        Surface(color = MeteoMartoTheme.colors.background) {
            CompositionLocalProvider(
                LocalInspectionMode provides true,
                LocalAsyncImagePreviewHandler provides previewAsyncImageCoil,
            ) {
                FavoriteItem(
                    city = CityForecastUiModel(
                        cityName = "Barcelona",
                        weatherDescription = "Clear sky",
                        weatherIconUrl = "https://openweathermap.org/img/wn/01d@2x.png",
                        temperature = "24.5",
                        temperatureMax = "27.0",
                        temperatureMin = "19.0",
                        pressure = "1015",
                        rain = "0.0",
                        rainWindow = null,
                        isFavorite = true,
                        isNight = false,
                        isHighTempAlertActive = false,
                        palette = SunnyPalette,
                        lastUpdatedTimestamp = null,
                    ),
                    onClick = {},
                    onDeleteClick = {},
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(MeteoMartoTheme.spacing.medium),
                )
            }
        }
    }
}

@OptIn(ExperimentalCoilApi::class)
@MmPreview
@Composable
private fun FavoriteItemNightPreview() {
    MeteoMartoTheme(palette = NightPalette) {
        Surface(color = MeteoMartoTheme.colors.background) {
            CompositionLocalProvider(
                LocalInspectionMode provides true,
                LocalAsyncImagePreviewHandler provides previewAsyncImageCoil,
            ) {
                FavoriteItem(
                    city = CityForecastUiModel(
                        cityName = "Sabadell",
                        weatherDescription = "Few clouds",
                        weatherIconUrl = "https://openweathermap.org/img/wn/02n@2x.png",
                        temperature = "18.0",
                        temperatureMax = "22.0",
                        temperatureMin = "15.0",
                        pressure = "1014",
                        rain = "0.0",
                        rainWindow = null,
                        isFavorite = true,
                        isNight = true,
                        isHighTempAlertActive = false,
                        palette = NightPalette,
                        lastUpdatedTimestamp = null,
                    ),
                    onClick = {},
                    onDeleteClick = {},
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(MeteoMartoTheme.spacing.medium),
                )
            }
        }
    }
}
