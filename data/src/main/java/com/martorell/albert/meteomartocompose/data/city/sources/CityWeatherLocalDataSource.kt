package com.martorell.albert.meteomartocompose.data.city.sources

import com.martorell.albert.meteomartocompose.data.city.response.CityWeatherResponse
import com.martorell.albert.meteomartocompose.domain.cityweather.CityWeatherDomain
import com.martorell.albert.meteomartocompose.domain.model.DomainError
import com.martorell.albert.meteomartocompose.domain.model.Result
import kotlinx.coroutines.flow.Flow

interface CityWeatherLocalDataSource {

    suspend fun isEmpty(): Boolean
    suspend fun addCity(cityServer: CityWeatherResponse)
    suspend fun refreshCity(cityServer: CityWeatherResponse)
    suspend fun updateCity(
        cityName: String,
        weatherDescription: String?,
        weatherIcon: String?,
        weatherConditionId: Int,
        isNight: Boolean,
        rain: Double?,
        rainWindowHours: Int?,
        pressure: Int,
        temperatureMax: Double,
        temperatureMin: Double,
        temperature: Double,
        lastUpdatedEpochMillis: Long,
    )

    suspend fun loadCity(name: String): Result<CityWeatherDomain, DomainError>
    suspend fun updateFavorite(cityWeatherDomain: CityWeatherDomain)
    suspend fun makeAllCitiesAsNotJustAdded()
    fun getAll(): Flow<List<CityWeatherDomain>>
    suspend fun isCurrentCityFavorite(): Boolean
    suspend fun removeCityAsFavorite(cityName: String)
    suspend fun updateAlertStatus(name: String, isNotified: Boolean)

}