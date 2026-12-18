package com.martorell.albert.meteomartocompose.ui.model

import androidx.compose.runtime.Immutable
import com.martorell.albert.meteomartocompose.domain.cityweather.RainWindow
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.SimpleWeatherPalette

/**
 * Immutable UI contract representing a city's formatted weather forecast and resolved [SimpleWeatherPalette].
 * Telemetry fields are default-free, non-nullable, and unit-free (with nullable [rainWindow] capturing the
 * reported rainfall measurement window and nullable [lastUpdatedTimestamp] holding the locale-formatted
 * observation date/time when known) so localized formatting stays at the UI boundary.
 */
@Immutable
data class CityForecastUiModel(
    val cityName: String,
    val weatherDescription: String,
    val weatherIconUrl: String,
    val temperature: String,
    val temperatureMax: String,
    val temperatureMin: String,
    val pressure: String,
    val rain: String,
    val rainWindow: RainWindow?,
    val isFavorite: Boolean,
    val isHighTempAlertActive: Boolean,
    val palette: SimpleWeatherPalette,
    val lastUpdatedTimestamp: String?,
)
