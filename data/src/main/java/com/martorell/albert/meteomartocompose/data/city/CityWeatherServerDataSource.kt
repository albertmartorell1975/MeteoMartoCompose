package com.martorell.albert.meteomartocompose.data.city

import com.martorell.albert.meteomartocompose.data.city.response.CityWeatherResponse
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Retrofit contract for querying OpenWeather's current weather endpoint in metric (Celsius) units.
 */
interface CityWeatherServerDataSource {

    @GET("data/2.5/weather?units=metric")
    suspend fun getWeather(@Query("lat") lat: String, @Query("lon") lon: String): CityWeatherResponse

}