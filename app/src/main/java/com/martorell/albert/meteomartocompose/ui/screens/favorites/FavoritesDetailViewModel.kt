package com.martorell.albert.meteomartocompose.ui.screens.favorites

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.martorell.albert.meteomartocompose.domain.cityweather.CityWeatherDomain
import com.martorell.albert.meteomartocompose.domain.model.DomainError
import com.martorell.albert.meteomartocompose.domain.model.Result
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.DayBaselinePalette
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.SimpleWeatherPalette
import com.martorell.albert.meteomartocompose.ui.mappers.CityForecastUiMapper
import com.martorell.albert.meteomartocompose.ui.model.CityForecastUiModel
import com.martorell.albert.meteomartocompose.usecases.cityweather.LoadCityWeatherByNameUseCase
import com.martorell.albert.meteomartocompose.usecases.cityweather.ObserveNetworkConnectivityUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Locale
import javax.inject.Inject

/**
 * ViewModel for the Favorite City Detail screen, passively loading the city named in `SavedStateHandle("cityName")`
 * and observing connectivity passively after `onStart()` for offline staleness state.
 * Guards single-flight reloads via `loadJob` and resolves non-`ExtremeAlert` dynamic weather palettes.
 */
@HiltViewModel
class FavoritesDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val loadCityWeatherByNameUseCase: LoadCityWeatherByNameUseCase,
    private val observeNetworkConnectivityUseCase: ObserveNetworkConnectivityUseCase,
    private val cityForecastUiMapper: CityForecastUiMapper,
) : ViewModel() {

    private val targetCityName: String? =
        savedStateHandle.get<String>(KEY_CITY_NAME)?.trim()?.takeIf { it.isNotEmpty() }

    private val _state = MutableStateFlow(UiState())
    val state = _state.asStateFlow()

    private var loadJob: Job? = null
    private var connectivityJob: Job? = null
    private var lastLoadedCity: CityWeatherDomain? = null
    private var lastMappedLocale: Locale? = null

    /** Favorite detail UI state exposing offline staleness and [palette] derived from [DetailContent.Success] or [DayBaselinePalette]. */
    data class UiState(
        val content: DetailContent = DetailContent.Initial,
        val isLoading: Boolean = false,
        val isOffline: Boolean = false,
    ) {
        val palette: SimpleWeatherPalette
            get() = (content as? DetailContent.Success)?.forecast?.palette ?: DayBaselinePalette
    }

    /** Mutually exclusive content phases rendered by the Favorite City Detail screen. */
    sealed interface DetailContent {
        data object Initial : DetailContent
        data class Success(val forecast: CityForecastUiModel) : DetailContent
        data class Error(val error: DomainError) : DetailContent
    }

    /**
     * Triggers initial favorite city loading and passive connectivity observation once from [DetailContent.Initial].
     * When already loaded, re-formats cached weather data if the active [Locale] changed without re-fetching.
     */
    fun onStart() {
        observeConnectivity()
        if (loadJob?.isActive == true) return
        if (_state.value.content is DetailContent.Success) {
            val currentLocale = Locale.getDefault()
            val cachedCity = lastLoadedCity
            if (cachedCity != null && currentLocale != lastMappedLocale) {
                val remapped = cityForecastUiMapper.map(
                    city = cachedCity,
                    isCurrentLocation = false,
                    isHighTempAlertActive = false,
                    locale = currentLocale,
                )
                lastMappedLocale = currentLocale
                _state.update { it.copy(content = DetailContent.Success(remapped)) }
            }
            return
        }
        if (_state.value.content !is DetailContent.Initial) return
        loadCityWeather()
    }

    /** Reloads the favorite city forecast unless a load is already in flight. */
    fun onRefresh() {
        if (loadJob?.isActive == true) return
        loadCityWeather()
    }

    private fun observeConnectivity() {
        if (connectivityJob?.isActive == true) return

        connectivityJob = viewModelScope.launch {
            observeNetworkConnectivityUseCase().collect { isOnline ->
                _state.update { it.copy(isOffline = !isOnline) }
            }
        }
    }

    private fun loadCityWeather() {
        val cityName = targetCityName
        if (cityName == null) {
            _state.update {
                it.copy(
                    content = DetailContent.Error(error = DomainError.Local.NotFound),
                    isLoading = false,
                )
            }
            return
        }

        loadJob = viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            try {
                when (val result = loadCityWeatherByNameUseCase(cityName)) {
                    is Result.Success -> {
                        val currentLocale = Locale.getDefault()
                        val forecast = cityForecastUiMapper.map(
                            city = result.data,
                            isCurrentLocation = false,
                            isHighTempAlertActive = false,
                            locale = currentLocale,
                        )
                        lastLoadedCity = result.data
                        lastMappedLocale = currentLocale
                        _state.update { stateUpdated ->
                            stateUpdated.copy(content = DetailContent.Success(forecast))
                        }
                    }

                    is Result.Error -> {
                        _state.update { stateUpdated ->
                            stateUpdated.copy(content = DetailContent.Error(error = result.error))
                        }
                    }
                }
            } finally {
                _state.update { it.copy(isLoading = false) }
            }
        }
    }

    companion object {
        private const val KEY_CITY_NAME = "cityName"
    }
}
