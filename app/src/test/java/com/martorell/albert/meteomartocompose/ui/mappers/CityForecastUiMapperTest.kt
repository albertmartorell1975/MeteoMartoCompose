package com.martorell.albert.meteomartocompose.ui.mappers

import com.martorell.albert.meteomartocompose.domain.cityweather.CityWeatherDomain
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.DayBaselinePalette
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.ExtremeAlertPalette
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.NightPalette
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.RainPalette
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.SunnyPalette
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CityForecastUiMapperTest {

    private val mapper = CityForecastUiMapper()

    @Test
    fun `map formats unit-free telemetry and normalizes null or blank fields`() {
        val populated = mapper.map(
            city = CityWeatherDomain(
                name = "  Barcelona  ",
                weatherDescription = "  Clear sky  ",
                weatherIcon = "  https://openweathermap.org/img/wn/01d@2x.png  ",
                weatherConditionId = 800,
                isNight = false,
                temperature = 25.46,
                temperatureMin = -0.0,
                temperatureMax = 30.0,
                rain = 1.25,
                pressure = 1013,
                favorite = true,
            ),
            isCurrentLocation = true,
            isHighTempAlertActive = false,
        )

        assertEquals("Barcelona", populated.cityName)
        assertEquals("Clear sky", populated.weatherDescription)
        assertEquals("https://openweathermap.org/img/wn/01d@2x.png", populated.weatherIconUrl)
        assertEquals("25.5", populated.temperature)
        assertEquals("0.0", populated.temperatureMin)
        assertEquals("30.0", populated.temperatureMax)
        assertEquals("1013", populated.pressure)
        assertEquals("1.3", populated.rain)
        assertTrue(populated.isFavorite)

        val formattedTelemetry = listOf(
            populated.temperature,
            populated.temperatureMin,
            populated.temperatureMax,
            populated.pressure,
            populated.rain,
        )
        formattedTelemetry.forEach { metric ->
            assertFalse(metric.contains("°C"))
            assertFalse(metric.contains("hPa"))
            assertFalse(metric.contains("mm"))
            assertFalse(metric.contains("%"))
        }

        val sparse = mapper.map(
            city = CityWeatherDomain(
                name = "Sabadell",
                weatherDescription = null,
                weatherIcon = "   ",
                weatherConditionId = 803,
                isNight = false,
                temperature = -0.01,
                temperatureMin = 0.0,
                temperatureMax = 10.0,
                rain = null,
                pressure = 1008,
                favorite = false,
            ),
            isCurrentLocation = false,
            isHighTempAlertActive = false,
        )

        assertEquals("", sparse.weatherDescription)
        assertEquals("", sparse.weatherIconUrl)
        assertEquals("0.0", sparse.temperature)
        assertEquals("0.0", sparse.rain)
        assertFalse(sparse.isFavorite)
    }

    @Test
    fun `map enforces palette precedence and restricts ExtremeAlert strictly to current location`() {
        val currentExtremeAtNight = mapper.map(
            city = sampleCity(weatherConditionId = 800, isNight = true),
            isCurrentLocation = true,
            isHighTempAlertActive = true,
        )
        assertEquals(ExtremeAlertPalette, currentExtremeAtNight.palette)
        assertTrue(currentExtremeAtNight.isHighTempAlertActive)

        val currentNightOverSunny = mapper.map(
            city = sampleCity(weatherConditionId = 800, isNight = true),
            isCurrentLocation = true,
            isHighTempAlertActive = false,
        )
        assertEquals(NightPalette, currentNightOverSunny.palette)
        assertFalse(currentNightOverSunny.isHighTempAlertActive)

        assertEquals(
            SunnyPalette,
            mapper.map(
                city = sampleCity(weatherConditionId = 800, isNight = false),
                isCurrentLocation = true,
                isHighTempAlertActive = false,
            ).palette,
        )
        assertEquals(
            RainPalette,
            mapper.map(
                city = sampleCity(weatherConditionId = 500, isNight = false),
                isCurrentLocation = true,
                isHighTempAlertActive = false,
            ).palette,
        )
        assertEquals(
            DayBaselinePalette,
            mapper.map(
                city = sampleCity(weatherConditionId = 803, isNight = false),
                isCurrentLocation = true,
                isHighTempAlertActive = false,
            ).palette,
        )

        val favoriteNightWithAlertFlag = mapper.map(
            city = sampleCity(weatherConditionId = 800, isNight = true),
            isCurrentLocation = false,
            isHighTempAlertActive = true,
        )
        assertEquals(NightPalette, favoriteNightWithAlertFlag.palette)
        assertFalse(favoriteNightWithAlertFlag.isHighTempAlertActive)

        val favoriteSunnyWithAlertFlag = mapper.map(
            city = sampleCity(weatherConditionId = 800, isNight = false),
            isCurrentLocation = false,
            isHighTempAlertActive = true,
        )
        assertEquals(SunnyPalette, favoriteSunnyWithAlertFlag.palette)
        assertFalse(favoriteSunnyWithAlertFlag.isHighTempAlertActive)

        val favoriteRainWithAlertFlag = mapper.map(
            city = sampleCity(weatherConditionId = 500, isNight = false),
            isCurrentLocation = false,
            isHighTempAlertActive = true,
        )
        assertEquals(RainPalette, favoriteRainWithAlertFlag.palette)
        assertFalse(favoriteRainWithAlertFlag.isHighTempAlertActive)

        val favoriteBaselineWithAlertFlag = mapper.map(
            city = sampleCity(weatherConditionId = 803, isNight = false),
            isCurrentLocation = false,
            isHighTempAlertActive = true,
        )
        assertEquals(DayBaselinePalette, favoriteBaselineWithAlertFlag.palette)
        assertFalse(favoriteBaselineWithAlertFlag.isHighTempAlertActive)
    }

    private fun sampleCity(
        weatherConditionId: Int,
        isNight: Boolean,
    ): CityWeatherDomain = CityWeatherDomain(
        name = "Barcelona",
        weatherConditionId = weatherConditionId,
        isNight = isNight,
        temperature = 38.0,
        temperatureMin = 28.0,
        temperatureMax = 40.0,
        pressure = 1012,
    )
}
