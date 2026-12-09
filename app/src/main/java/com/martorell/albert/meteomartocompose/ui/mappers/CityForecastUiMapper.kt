package com.martorell.albert.meteomartocompose.ui.mappers

import com.martorell.albert.meteomartocompose.domain.cityweather.CityWeatherDomain
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.resolveWeatherPalette
import com.martorell.albert.meteomartocompose.ui.model.CityForecastUiModel
import java.util.Locale
import javax.inject.Inject

/**
 * Maps [CityWeatherDomain] models into default-free [CityForecastUiModel] instances with unit-free,
 * `Locale.US`-formatted telemetry. Delegates palette selection to [resolveWeatherPalette] with
 * `ExtremeAlert > Night > Sunny > Rain > DayBaseline` precedence while restricting `ExtremeAlert` to current location.
 */
class CityForecastUiMapper @Inject constructor() {

    fun map(
        city: CityWeatherDomain,
        isCurrentLocation: Boolean,
        isHighTempAlertActive: Boolean,
    ): CityForecastUiModel {
        val isExtremeAlert = isCurrentLocation && isHighTempAlertActive
        return CityForecastUiModel(
            cityName = city.name.trim(),
            weatherDescription = city.weatherDescription?.trim().orEmpty(),
            weatherIconUrl = city.weatherIcon?.trim().orEmpty(),
            temperature = formatDecimal(city.temperature),
            temperatureMax = formatDecimal(city.temperatureMax),
            temperatureMin = formatDecimal(city.temperatureMin),
            pressure = city.pressure.toString(),
            rain = formatDecimal(city.rain ?: DEFAULT_RAIN_VALUE),
            isFavorite = city.favorite,
            isHighTempAlertActive = isExtremeAlert,
            palette = resolveWeatherPalette(
                condition = city.weatherCondition,
                isNight = city.isNight,
                isExtremeAlert = isExtremeAlert,
            ),
        )
    }

    private fun formatDecimal(value: Double): String {
        val normalized = if (value == 0.0) DEFAULT_RAIN_VALUE else value
        val formatted = String.format(Locale.US, DECIMAL_FORMAT, normalized)
        return if (formatted == NEGATIVE_ZERO_TEXT) ZERO_TEXT else formatted
    }

    companion object {
        private const val DECIMAL_FORMAT = "%.1f"
        private const val DEFAULT_RAIN_VALUE = 0.0
        private const val NEGATIVE_ZERO_TEXT = "-0.0"
        private const val ZERO_TEXT = "0.0"
    }
}
