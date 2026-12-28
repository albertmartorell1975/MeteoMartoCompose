package com.martorell.albert.meteomartocompose.data.city.sources

import com.martorell.albert.meteomartocompose.data.city.response.CityWeatherResponse
import com.martorell.albert.meteomartocompose.domain.cityweather.CityWeatherDomain
import com.martorell.albert.meteomartocompose.domain.model.DomainError
import com.martorell.albert.meteomartocompose.domain.model.Result
import kotlinx.coroutines.flow.Flow

interface CityWeatherLocalDataSource {

    suspend fun refreshCity(cityServer: CityWeatherResponse)
    suspend fun loadCity(name: String): Result<CityWeatherDomain, DomainError>
    suspend fun updateFavorite(cityWeatherDomain: CityWeatherDomain)
    fun getAll(): Flow<List<CityWeatherDomain>>
    suspend fun removeCityAsFavorite(cityName: String)
    suspend fun updateAlertStatus(name: String, isNotified: Boolean)

}