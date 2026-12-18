package com.martorell.albert.meteomartocompose.utils

import com.martorell.albert.meteomartocompose.BuildConfig
import com.martorell.albert.meteomartocompose.data.city.response.CityWeatherResponse
import com.martorell.albert.meteomartocompose.data.city.response.Clouds
import com.martorell.albert.meteomartocompose.data.city.response.Coordinates
import com.martorell.albert.meteomartocompose.data.city.response.Main
import com.martorell.albert.meteomartocompose.data.city.response.Rain
import com.martorell.albert.meteomartocompose.data.city.response.Sys
import com.martorell.albert.meteomartocompose.data.city.response.Weather
import com.martorell.albert.meteomartocompose.data.city.response.Wind
import com.martorell.albert.meteomartocompose.domain.cityweather.CityWeatherDomain
import com.martorell.albert.meteomartocompose.domain.cityweather.RainWindow
import com.martorell.albert.meteomartocompose.domain.cityweather.WeatherCondition
import com.martorell.albert.meteomartocompose.framework.db.model.CityWeather
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CityMapperTest {

    @Test
    fun `resolveIsNight prioritizes icon day and night suffixes and falls back to sunrise sunset timestamps`() {
        val sunrise = 1_700_020_000
        val midday = 1_700_040_000
        val sunset = 1_700_060_000
        val afterSunset = 1_700_070_000
        val beforeSunrise = 1_700_010_000

        assertTrue(resolveIsNight(iconCode = "01n", dt = midday, sunrise = sunrise, sunset = sunset))
        assertTrue(resolveIsNight(iconCode = " 02N ", dt = midday, sunrise = sunrise, sunset = sunset))
        assertFalse(resolveIsNight(iconCode = "10d", dt = afterSunset, sunrise = sunrise, sunset = sunset))
        assertFalse(resolveIsNight(iconCode = " 01D ", dt = beforeSunrise, sunrise = sunrise, sunset = sunset))

        assertTrue(resolveIsNight(iconCode = null, dt = beforeSunrise, sunrise = sunrise, sunset = sunset))
        assertTrue(resolveIsNight(iconCode = "", dt = afterSunset, sunrise = sunrise, sunset = sunset))
        assertTrue(resolveIsNight(iconCode = "   ", dt = afterSunset, sunrise = sunrise, sunset = sunset))
        assertTrue(resolveIsNight(iconCode = "01x", dt = beforeSunrise, sunrise = sunrise, sunset = sunset))
        assertFalse(resolveIsNight(iconCode = null, dt = midday, sunrise = sunrise, sunset = sunset))
        assertFalse(resolveIsNight(iconCode = "", dt = sunrise, sunrise = sunrise, sunset = sunset))
        assertFalse(resolveIsNight(iconCode = "", dt = sunset, sunrise = sunrise, sunset = sunset))

        assertFalse(resolveIsNight(iconCode = null, dt = 0, sunrise = sunrise, sunset = sunset))
        assertFalse(resolveIsNight(iconCode = null, dt = midday, sunrise = 0, sunset = sunset))
        assertFalse(resolveIsNight(iconCode = null, dt = midday, sunrise = sunrise, sunset = 0))
        assertFalse(resolveIsNight(iconCode = null, dt = afterSunset, sunrise = sunset, sunset = sunrise))
    }

    @Test
    fun `toRoom and toDomain preserve weatherConditionId isNight and fallback safely on empty weather list`() {
        val rainResponse = buildResponse(
            weather = listOf(Weather(description = "light rain", icon = "10n", id = 500, main = "Rain")),
            dt = 1_700_040_000,
            sunrise = 1_700_020_000,
            sunset = 1_700_060_000,
            rain = Rain(oneHour = 3.5, threeHours = null),
        )

        val entity = rainResponse.toRoom()
        assertEquals(500, entity.weatherConditionId)
        assertTrue(entity.isNight)
        assertEquals("light rain", entity.weatherDescription)
        assertEquals("${BuildConfig.OPEN_WEATHER_ICON_URL}10n@2x.png", entity.weatherIcon)
        assertEquals(3.5, entity.rain)
        assertEquals(1, entity.rainWindowHours)
        assertEquals(41.39, entity.latitude, 0.0)
        assertEquals(2.17, entity.longitude, 0.0)
        assertEquals(1_700_040_000_000L, entity.lastUpdatedEpochMillis)

        val domain = entity.toDomain()
        assertEquals(500, domain.weatherConditionId)
        assertTrue(domain.isNight)
        assertEquals(WeatherCondition.RAIN, domain.weatherCondition)
        assertEquals(RainWindow.LAST_HOUR, domain.rainWindow)
        assertEquals(41.39, domain.latitude, 0.0)
        assertEquals(2.17, domain.longitude, 0.0)
        assertEquals(1_700_040_000_000L, domain.lastUpdatedEpochMillis)

        val listed = listOf(entity).listToDomain()
        assertEquals(1, listed.size)
        assertEquals(500, listed.first().weatherConditionId)
        assertTrue(listed.first().isNight)
        assertEquals(RainWindow.LAST_HOUR, listed.first().rainWindow)
        assertEquals(1_700_040_000_000L, listed.first().lastUpdatedEpochMillis)

        val emptyWeatherResponse = buildResponse(
            weather = emptyList(),
            dt = 1_700_070_000,
            sunrise = 1_700_020_000,
            sunset = 1_700_060_000,
            rain = null,
        )
        val fallbackEntity = emptyWeatherResponse.toRoom()
        assertEquals(0, fallbackEntity.weatherConditionId)
        assertEquals("", fallbackEntity.weatherDescription)
        assertEquals("", fallbackEntity.weatherIcon)
        assertTrue(fallbackEntity.isNight)
        assertEquals(0.0, fallbackEntity.rain)
        assertNull(fallbackEntity.rainWindowHours)
        assertNull(fallbackEntity.toDomain().rainWindow)
        assertEquals(WeatherCondition.BASELINE, fallbackEntity.toDomain().weatherCondition)

        val zeroTimestampEntity = buildResponse(
            weather = emptyList(),
            dt = 0,
            sunrise = 1_700_020_000,
            sunset = 1_700_060_000,
            rain = null,
        ).toRoom()
        assertEquals(0L, zeroTimestampEntity.lastUpdatedEpochMillis)
        assertEquals(0L, zeroTimestampEntity.toDomain().lastUpdatedEpochMillis)

        val nullEntity: CityWeather? = null
        val emptyDomain = nullEntity.toDomain()
        assertEquals(CityWeatherDomain.EMPTY, emptyDomain)
        assertEquals(0, emptyDomain.weatherConditionId)
        assertFalse(emptyDomain.isNight)
        assertNull(emptyDomain.rainWindow)
        assertEquals(0L, emptyDomain.lastUpdatedEpochMillis)
        assertEquals(WeatherCondition.BASELINE, emptyDomain.weatherCondition)
    }

    @Test
    fun `toRoom preserves metric Celsius temperatures without scaling and resolves rain 1h 3h none windows`() {
        val weather = listOf(Weather(description = "rain", icon = "10d", id = 500, main = "Rain"))

        val negativeAndOneHourEntity = buildResponse(
            weather = weather,
            dt = 1_700_040_000,
            sunrise = 1_700_020_000,
            sunset = 1_700_060_000,
            rain = Rain(oneHour = 2.75, threeHours = 5.0),
            temp = -4.6,
            tempMin = 0.0,
            tempMax = 12.34,
        ).toRoom()
        assertEquals(-4.6, negativeAndOneHourEntity.temperature, 0.0)
        assertEquals(0.0, negativeAndOneHourEntity.temperatureMin, 0.0)
        assertEquals(12.34, negativeAndOneHourEntity.temperatureMax, 0.0)
        assertEquals(2.75, negativeAndOneHourEntity.rain)
        assertEquals(1, negativeAndOneHourEntity.rainWindowHours)
        assertEquals(RainWindow.LAST_HOUR, negativeAndOneHourEntity.toDomain().rainWindow)

        val explicitZeroOneHourEntity = buildResponse(
            weather = weather,
            dt = 1_700_040_000,
            sunrise = 1_700_020_000,
            sunset = 1_700_060_000,
            rain = Rain(oneHour = 0.0, threeHours = 3.6),
            temp = 36.8,
            tempMin = 24.5,
            tempMax = 38.2,
        ).toRoom()
        assertEquals(36.8, explicitZeroOneHourEntity.temperature, 0.0)
        assertEquals(24.5, explicitZeroOneHourEntity.temperatureMin, 0.0)
        assertEquals(38.2, explicitZeroOneHourEntity.temperatureMax, 0.0)
        assertEquals(0.0, explicitZeroOneHourEntity.rain)
        assertEquals(1, explicitZeroOneHourEntity.rainWindowHours)
        assertEquals(RainWindow.LAST_HOUR, explicitZeroOneHourEntity.toDomain().rainWindow)

        val threeHoursEntity = buildResponse(
            weather = weather,
            dt = 1_700_040_000,
            sunrise = 1_700_020_000,
            sunset = 1_700_060_000,
            rain = Rain(oneHour = null, threeHours = 4.2),
        ).toRoom()
        assertEquals(4.2, threeHoursEntity.rain)
        assertEquals(3, threeHoursEntity.rainWindowHours)
        assertEquals(RainWindow.LAST_3_HOURS, threeHoursEntity.toDomain().rainWindow)

        val emptyRainEntity = buildResponse(
            weather = weather,
            dt = 1_700_040_000,
            sunrise = 1_700_020_000,
            sunset = 1_700_060_000,
            rain = Rain(oneHour = null, threeHours = null),
        ).toRoom()
        assertEquals(0.0, emptyRainEntity.rain)
        assertNull(emptyRainEntity.rainWindowHours)
        assertNull(emptyRainEntity.toDomain().rainWindow)

        val missingRainEntity = buildResponse(
            weather = weather,
            dt = 1_700_040_000,
            sunrise = 1_700_020_000,
            sunset = 1_700_060_000,
            rain = null,
        ).toRoom()
        assertEquals(0.0, missingRainEntity.rain)
        assertNull(missingRainEntity.rainWindowHours)
        assertNull(missingRainEntity.toDomain().rainWindow)
    }

    private fun buildResponse(
        weather: List<Weather>,
        dt: Int,
        sunrise: Int,
        sunset: Int,
        rain: Rain?,
        temp: Double = 21.5,
        tempMin: Double = 18.0,
        tempMax: Double = 24.0,
    ): CityWeatherResponse = CityWeatherResponse(
        base = "stations",
        clouds = Clouds(all = 40),
        cod = 200,
        coordinates = Coordinates(lat = 41.39, lon = 2.17),
        dt = dt,
        id = 3128760,
        main = Main(
            feelsLike = 21.0,
            groundLevel = 1010,
            humidity = 70,
            pressure = 1015,
            seaLevel = 1015,
            temp = temp,
            tempMax = tempMax,
            tempMin = tempMin,
        ),
        name = "Barcelona",
        rain = rain,
        sys = Sys(country = "ES", id = 1, sunrise = sunrise, sunset = sunset, type = 1),
        timezone = 3600,
        visibility = 10000,
        weather = weather,
        wind = Wind(deg = 120, gust = 5.0, speed = 3.2),
    )
}
