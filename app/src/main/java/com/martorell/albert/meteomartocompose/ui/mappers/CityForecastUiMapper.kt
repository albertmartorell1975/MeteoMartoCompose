package com.martorell.albert.meteomartocompose.ui.mappers

import com.martorell.albert.meteomartocompose.domain.cityweather.CityWeatherDomain
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.resolveWeatherPalette
import com.martorell.albert.meteomartocompose.ui.model.CityForecastUiModel
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale
import javax.inject.Inject

/**
 * Maps [CityWeatherDomain] models into default-free [CityForecastUiModel] instances with locale-aware
 * (`Locale.getDefault()` by default), unit-free numeric formatting, locale/timezone-aware formatting
 * of `lastUpdatedEpochMillis` (`<= 0L` mapped to `null`), and locale-safe negative-zero normalization.
 * Delegates palette selection to [resolveWeatherPalette] with `ExtremeAlert > Night > Sunny > Rain > DayBaseline`
 * precedence while restricting `ExtremeAlert` to current location.
 */
class CityForecastUiMapper @Inject constructor() {

    fun map(
        city: CityWeatherDomain,
        isCurrentLocation: Boolean,
        isHighTempAlertActive: Boolean,
        locale: Locale = Locale.getDefault(),
        zoneId: ZoneId = ZoneId.systemDefault(),
    ): CityForecastUiModel {
        val isExtremeAlert = isCurrentLocation && isHighTempAlertActive
        return CityForecastUiModel(
            cityName = city.name.trim(),
            weatherDescription = city.weatherDescription?.trim().orEmpty(),
            weatherIconUrl = city.weatherIcon?.trim().orEmpty(),
            temperature = formatDecimal(city.temperature, locale),
            temperatureMax = formatDecimal(city.temperatureMax, locale),
            temperatureMin = formatDecimal(city.temperatureMin, locale),
            pressure = city.pressure.toString(),
            rain = formatDecimal(city.rain ?: DEFAULT_RAIN_VALUE, locale),
            rainWindow = city.rainWindow,
            isFavorite = city.favorite,
            isNight = city.isNight,
            isHighTempAlertActive = isExtremeAlert,
            palette = resolveWeatherPalette(
                condition = city.weatherCondition,
                isNight = city.isNight,
                isExtremeAlert = isExtremeAlert,
            ),
            lastUpdatedTimestamp = formatLastUpdated(
                epochMillis = city.lastUpdatedEpochMillis,
                locale = locale,
                zoneId = zoneId,
            ),
        )
    }

    private fun formatLastUpdated(
        epochMillis: Long,
        locale: Locale,
        zoneId: ZoneId,
    ): String? {
        if (epochMillis <= 0L) return null
        val formatter = DateTimeFormatter.ofLocalizedDateTime(FormatStyle.SHORT, FormatStyle.SHORT)
            .withLocale(locale)
        return Instant.ofEpochMilli(epochMillis).atZone(zoneId).format(formatter)
    }

    private fun formatDecimal(value: Double, locale: Locale): String {
        val normalized = if (value == ZERO_VALUE) ZERO_VALUE else value
        val formatted = String.format(locale, DECIMAL_FORMAT, normalized)
        val formattedZero = String.format(locale, DECIMAL_FORMAT, ZERO_VALUE)
        return if (formatted == "$NEGATIVE_SIGN$formattedZero") formattedZero else formatted
    }

    companion object {
        private const val DECIMAL_FORMAT = "%.1f"
        private const val DEFAULT_RAIN_VALUE = 0.0
        private const val ZERO_VALUE = 0.0
        private const val NEGATIVE_SIGN = "-"
    }
}
