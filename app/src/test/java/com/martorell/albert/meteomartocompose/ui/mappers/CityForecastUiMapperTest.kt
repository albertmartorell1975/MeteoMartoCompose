package com.martorell.albert.meteomartocompose.ui.mappers

import com.martorell.albert.meteomartocompose.domain.cityweather.CityWeatherDomain
import com.martorell.albert.meteomartocompose.domain.cityweather.RainWindow
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.DayBaselinePalette
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.ExtremeAlertPalette
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.NightPalette
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.RainPalette
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.SunnyPalette
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

class CityForecastUiMapperTest {

    private val mapper = CityForecastUiMapper()
    private val spanishLocale: Locale = Locale.forLanguageTag("es-ES")

    @Test
    fun `map formats unit-free localized telemetry and normalizes null or blank fields`() {
        val populatedUs = mapper.map(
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
                rainWindow = RainWindow.LAST_HOUR,
                pressure = 1013,
                favorite = true,
            ),
            isCurrentLocation = true,
            isHighTempAlertActive = false,
            locale = Locale.US,
        )

        assertEquals("Barcelona", populatedUs.cityName)
        assertEquals("Clear sky", populatedUs.weatherDescription)
        assertEquals("https://openweathermap.org/img/wn/01d@2x.png", populatedUs.weatherIconUrl)
        assertEquals("25.5", populatedUs.temperature)
        assertEquals("0.0", populatedUs.temperatureMin)
        assertEquals("30.0", populatedUs.temperatureMax)
        assertEquals("1013", populatedUs.pressure)
        assertEquals("1.3", populatedUs.rain)
        assertEquals(RainWindow.LAST_HOUR, populatedUs.rainWindow)
        assertTrue(populatedUs.isFavorite)

        val formattedUsTelemetry = listOf(
            populatedUs.temperature,
            populatedUs.temperatureMin,
            populatedUs.temperatureMax,
            populatedUs.pressure,
            populatedUs.rain,
        )
        formattedUsTelemetry.forEach { metric ->
            assertFalse(metric.contains("°C"))
            assertFalse(metric.contains("hPa"))
            assertFalse(metric.contains("mm"))
            assertFalse(metric.contains("%"))
        }

        val sparseUs = mapper.map(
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
            locale = Locale.US,
        )

        assertEquals("", sparseUs.weatherDescription)
        assertEquals("", sparseUs.weatherIconUrl)
        assertEquals("0.0", sparseUs.temperature)
        assertEquals("0.0", sparseUs.rain)
        assertNull(sparseUs.rainWindow)
        assertFalse(sparseUs.isFavorite)

        val localizedEs = mapper.map(
            city = CityWeatherDomain(
                name = "Girona",
                weatherDescription = "Soleado",
                weatherIcon = "https://openweathermap.org/img/wn/01d@2x.png",
                weatherConditionId = 800,
                isNight = false,
                temperature = 30.5,
                temperatureMin = -0.01,
                temperatureMax = -1.2,
                rain = 4.2,
                rainWindow = RainWindow.LAST_3_HOURS,
                pressure = 1012,
                favorite = true,
            ),
            isCurrentLocation = true,
            isHighTempAlertActive = false,
            locale = spanishLocale,
        )

        assertEquals("30,5", localizedEs.temperature)
        assertEquals("0,0", localizedEs.temperatureMin)
        assertEquals("-1,2", localizedEs.temperatureMax)
        assertEquals("1012", localizedEs.pressure)
        assertEquals("4,2", localizedEs.rain)
        assertEquals(RainWindow.LAST_3_HOURS, localizedEs.rainWindow)
    }

    @Test
    fun `map enforces palette precedence and restricts ExtremeAlert strictly to current location`() {
        val currentExtremeAtNight = mapper.map(
            city = sampleCity(weatherConditionId = 800, isNight = true),
            isCurrentLocation = true,
            isHighTempAlertActive = true,
            locale = Locale.US,
        )
        assertEquals(ExtremeAlertPalette, currentExtremeAtNight.palette)
        assertTrue(currentExtremeAtNight.isHighTempAlertActive)
        assertTrue(currentExtremeAtNight.isNight)

        val currentNightOverSunny = mapper.map(
            city = sampleCity(weatherConditionId = 800, isNight = true),
            isCurrentLocation = true,
            isHighTempAlertActive = false,
            locale = Locale.US,
        )
        assertEquals(NightPalette, currentNightOverSunny.palette)
        assertFalse(currentNightOverSunny.isHighTempAlertActive)
        assertTrue(currentNightOverSunny.isNight)

        val currentSunnyDay = mapper.map(
            city = sampleCity(weatherConditionId = 800, isNight = false),
            isCurrentLocation = true,
            isHighTempAlertActive = false,
            locale = Locale.US,
        )
        assertEquals(SunnyPalette, currentSunnyDay.palette)
        assertFalse(currentSunnyDay.isNight)

        val currentRainDay = mapper.map(
            city = sampleCity(weatherConditionId = 500, isNight = false),
            isCurrentLocation = true,
            isHighTempAlertActive = false,
            locale = Locale.US,
        )
        assertEquals(RainPalette, currentRainDay.palette)
        assertFalse(currentRainDay.isNight)

        val currentBaselineDay = mapper.map(
            city = sampleCity(weatherConditionId = 803, isNight = false),
            isCurrentLocation = true,
            isHighTempAlertActive = false,
            locale = Locale.US,
        )
        assertEquals(DayBaselinePalette, currentBaselineDay.palette)
        assertFalse(currentBaselineDay.isNight)

        val favoriteNightWithAlertFlag = mapper.map(
            city = sampleCity(weatherConditionId = 800, isNight = true),
            isCurrentLocation = false,
            isHighTempAlertActive = true,
            locale = spanishLocale,
        )
        assertEquals(NightPalette, favoriteNightWithAlertFlag.palette)
        assertFalse(favoriteNightWithAlertFlag.isHighTempAlertActive)
        assertTrue(favoriteNightWithAlertFlag.isNight)

        val favoriteSunnyWithAlertFlag = mapper.map(
            city = sampleCity(weatherConditionId = 800, isNight = false),
            isCurrentLocation = false,
            isHighTempAlertActive = true,
            locale = spanishLocale,
        )
        assertEquals(SunnyPalette, favoriteSunnyWithAlertFlag.palette)
        assertFalse(favoriteSunnyWithAlertFlag.isHighTempAlertActive)
        assertFalse(favoriteSunnyWithAlertFlag.isNight)

        val favoriteRainWithAlertFlag = mapper.map(
            city = sampleCity(weatherConditionId = 500, isNight = false),
            isCurrentLocation = false,
            isHighTempAlertActive = true,
            locale = spanishLocale,
        )
        assertEquals(RainPalette, favoriteRainWithAlertFlag.palette)
        assertFalse(favoriteRainWithAlertFlag.isHighTempAlertActive)
        assertFalse(favoriteRainWithAlertFlag.isNight)

        val favoriteBaselineWithAlertFlag = mapper.map(
            city = sampleCity(weatherConditionId = 803, isNight = false),
            isCurrentLocation = false,
            isHighTempAlertActive = true,
            locale = spanishLocale,
        )
        assertEquals(DayBaselinePalette, favoriteBaselineWithAlertFlag.palette)
        assertFalse(favoriteBaselineWithAlertFlag.isHighTempAlertActive)
        assertFalse(favoriteBaselineWithAlertFlag.isNight)
    }

    @Test
    fun `map formats positive lastUpdatedEpochMillis with locale and timezone and returns null for non-positive timestamps`() {
        val epochMillis = 1_700_040_000_000L
        val utcZone = ZoneId.of("UTC")
        val madridZone = ZoneId.of("Europe/Madrid")

        val expectedUsUtc = Instant.ofEpochMilli(epochMillis)
            .atZone(utcZone)
            .format(DateTimeFormatter.ofLocalizedDateTime(FormatStyle.SHORT, FormatStyle.SHORT).withLocale(Locale.US))
        val expectedEsMadrid = Instant.ofEpochMilli(epochMillis)
            .atZone(madridZone)
            .format(DateTimeFormatter.ofLocalizedDateTime(FormatStyle.SHORT, FormatStyle.SHORT).withLocale(spanishLocale))

        val usUtcModel = mapper.map(
            city = sampleCity(weatherConditionId = 800, isNight = false).copy(lastUpdatedEpochMillis = epochMillis),
            isCurrentLocation = true,
            isHighTempAlertActive = false,
            locale = Locale.US,
            zoneId = utcZone,
        )
        val esMadridModel = mapper.map(
            city = sampleCity(weatherConditionId = 800, isNight = false).copy(lastUpdatedEpochMillis = epochMillis),
            isCurrentLocation = true,
            isHighTempAlertActive = false,
            locale = spanishLocale,
            zoneId = madridZone,
        )

        assertEquals(expectedUsUtc, usUtcModel.lastUpdatedTimestamp)
        assertEquals(expectedEsMadrid, esMadridModel.lastUpdatedTimestamp)
        assertNotEquals(usUtcModel.lastUpdatedTimestamp, esMadridModel.lastUpdatedTimestamp)

        val zeroTimestampModel = mapper.map(
            city = sampleCity(weatherConditionId = 800, isNight = false).copy(lastUpdatedEpochMillis = 0L),
            isCurrentLocation = true,
            isHighTempAlertActive = false,
            locale = Locale.US,
            zoneId = utcZone,
        )
        val negativeTimestampModel = mapper.map(
            city = sampleCity(weatherConditionId = 800, isNight = false).copy(lastUpdatedEpochMillis = -1L),
            isCurrentLocation = true,
            isHighTempAlertActive = false,
            locale = Locale.US,
            zoneId = utcZone,
        )

        assertNull(zeroTimestampModel.lastUpdatedTimestamp)
        assertNull(negativeTimestampModel.lastUpdatedTimestamp)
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
