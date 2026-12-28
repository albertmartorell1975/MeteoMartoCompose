package com.martorell.albert.meteomartocompose.data.city

import kotlinx.coroutines.test.runTest
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class CityWeatherServerDataSourceTest {

    @Test
    fun `getWeather sends units metric lang and coordinates and deserializes Celsius temperatures and rain 1h`() = runTest {
        var capturedRequest: Request? = null
        val dataSource = createDataSource(
            jsonPayload = weatherPayload(rainJson = """"rain": { "1h": 2.75 },"""),
            onRequest = { capturedRequest = it },
        )

        val response = dataSource.getWeather(lat = "41.39", lon = "2.17", lang = "ca")

        val requestUrl = requireNotNull(capturedRequest).url
        assertEquals("/data/2.5/weather", requestUrl.encodedPath)
        assertEquals("metric", requestUrl.queryParameter("units"))
        assertEquals("41.39", requestUrl.queryParameter("lat"))
        assertEquals("2.17", requestUrl.queryParameter("lon"))
        assertEquals("ca", requestUrl.queryParameter("lang"))

        assertEquals(41.39, response.coordinates.lat, 0.0)
        assertEquals(2.17, response.coordinates.lon, 0.0)
        assertEquals(12.34, response.main.temp, 0.0)
        assertEquals(-1.5, response.main.tempMin, 0.0)
        assertEquals(16.8, response.main.tempMax, 0.0)
        assertEquals(11.9, response.main.feelsLike, 0.0)
        assertEquals(1009, response.main.groundLevel)
        assertEquals(1014, response.main.seaLevel)
        assertEquals(2.75, response.rain?.oneHour)
        assertNull(response.rain?.threeHours)
    }

    @Test
    fun `getWeather deserializes rain 3h both windows empty object and missing rain safely`() = runTest {
        var capturedRequest: Request? = null
        val threeHoursResponse = createDataSource(
            jsonPayload = weatherPayload(rainJson = """"rain": { "3h": 4.2 },"""),
            onRequest = { capturedRequest = it },
        ).getWeather(lat = "41.39", lon = "2.17", lang = "en")
        assertEquals("en", requireNotNull(capturedRequest).url.queryParameter("lang"))
        assertNull(threeHoursResponse.rain?.oneHour)
        assertEquals(4.2, threeHoursResponse.rain?.threeHours)

        val bothWindowsResponse = createDataSource(
            jsonPayload = weatherPayload(rainJson = """"rain": { "1h": 0.0, "3h": 3.6 },"""),
        ).getWeather(lat = "41.39", lon = "2.17", lang = "en")
        assertEquals(0.0, bothWindowsResponse.rain?.oneHour)
        assertEquals(3.6, bothWindowsResponse.rain?.threeHours)

        val emptyRainResponse = createDataSource(
            jsonPayload = weatherPayload(rainJson = """"rain": {},"""),
        ).getWeather(lat = "41.39", lon = "2.17", lang = "en")
        assertNotNull(emptyRainResponse.rain)
        assertNull(emptyRainResponse.rain?.oneHour)
        assertNull(emptyRainResponse.rain?.threeHours)

        val missingRainResponse = createDataSource(
            jsonPayload = weatherPayload(rainJson = ""),
        ).getWeather(lat = "41.39", lon = "2.17", lang = "en")
        assertNull(missingRainResponse.rain)
    }

    private fun createDataSource(
        jsonPayload: String,
        onRequest: (Request) -> Unit = {},
    ): CityWeatherServerDataSource {
        val client = OkHttpClient.Builder()
            .addInterceptor { chain ->
                val request = chain.request()
                onRequest(request)
                Response.Builder()
                    .request(request)
                    .protocol(Protocol.HTTP_1_1)
                    .code(200)
                    .message("OK")
                    .body(jsonPayload.toResponseBody("application/json".toMediaType()))
                    .build()
            }
            .build()

        return Retrofit.Builder()
            .baseUrl("https://api.openweathermap.org/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(CityWeatherServerDataSource::class.java)
    }

    private fun weatherPayload(rainJson: String): String =
        """
        {
          "base": "stations",
          "clouds": { "all": 75 },
          "cod": 200,
          "coord": { "lat": 41.39, "lon": 2.17 },
          "dt": 1700040000,
          "id": 3128760,
          "main": {
            "feels_like": 11.9,
            "grnd_level": 1009,
            "humidity": 82,
            "pressure": 1014,
            "sea_level": 1014,
            "temp": 12.34,
            "temp_max": 16.8,
            "temp_min": -1.5
          },
          "name": "Barcelona",
          $rainJson
          "sys": { "country": "ES", "id": 1, "sunrise": 1700020000, "sunset": 1700060000, "type": 1 },
          "timezone": 3600,
          "visibility": 10000,
          "weather": [{ "description": "light rain", "icon": "10d", "id": 500, "main": "Rain" }],
          "wind": { "deg": 120, "gust": 5.0, "speed": 3.2 }
        }
        """.trimIndent()
}
