package com.martorell.albert.meteomartocompose.ui.screens.city

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.martorell.albert.meteomartocompose.domain.cityweather.CityWeatherDomain
import com.martorell.albert.meteomartocompose.domain.cityweather.CurrentLocationDomain
import com.martorell.albert.meteomartocompose.domain.cityweather.TemperatureAlertResult
import com.martorell.albert.meteomartocompose.domain.model.DomainError
import com.martorell.albert.meteomartocompose.domain.model.Result
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.DayBaselinePalette
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.SimpleWeatherPalette
import com.martorell.albert.meteomartocompose.ui.mappers.CityForecastUiMapper
import com.martorell.albert.meteomartocompose.ui.model.CityForecastUiModel
import com.martorell.albert.meteomartocompose.usecases.cityweather.CityWeatherInteractors
import com.martorell.albert.meteomartocompose.utils.AppLogger
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Unified ViewModel for Current Location and Favorite City Detail forecast modes, routed via [SavedStateHandle].
 * Follows the Passive Initialization Mandate (zero coroutines in `init`), persists logout dialog visibility in
 * [SavedStateHandle], and uses Main-Thread `Job`/UDF concurrency guards to isolate one-shot loads, Room observation, and alert monitoring.
 */
@HiltViewModel
class CityWeatherViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val cityWeatherInteractors: CityWeatherInteractors,
    private val appLogger: AppLogger,
    private val cityForecastUiMapper: CityForecastUiMapper,
) : ViewModel() {

    private val targetCityName: String? =
        savedStateHandle.get<String>(KEY_CITY_NAME)?.trim()?.takeIf { it.isNotEmpty() }

    private val isFavoriteDetail: Boolean = targetCityName != null

    private val _state = MutableStateFlow(createInitialState())
    val state = _state.asStateFlow()

    private val _events = Channel<TemperatureAlertResult>(Channel.BUFFERED)
    val events: Flow<TemperatureAlertResult> = _events.receiveAsFlow()

    private var loadJob: Job? = null
    private var citiesObservationJob: Job? = null
    private var monitoringJob: Job? = null
    private var favoriteToggleJob: Job? = null
    private var currentCityDomain: CityWeatherDomain? = null

    /** Unified forecast UI state exposing [palette] derived from [CityContent.Success] or [DayBaselinePalette]. */
    data class UiState(
        val content: CityContent = CityContent.Initial,
        val isLoading: Boolean = false,
        val isFavoriteDetail: Boolean = false,
        val showGPSDialog: Boolean = false,
        val locationChecked: Boolean = false,
        val showRationale: Boolean = false,
        val permissionsGranted: Boolean = false,
        val coordinates: CurrentLocationDomain = CurrentLocationDomain(),
        val isLogoutDialogVisible: Boolean = false,
        val showFab: Boolean = false,
        val isHighTempAlertActive: Boolean = false,
    ) {
        val palette: SimpleWeatherPalette
            get() = (content as? CityContent.Success)?.forecast?.palette ?: DayBaselinePalette
    }

    /** Mutually exclusive content phases rendered by the unified City Forecast screen. */
    sealed interface CityContent {
        data object Initial : CityContent
        data object NeedsLocation : CityContent
        data class Success(val forecast: CityForecastUiModel) : CityContent
        data class Error(val error: DomainError) : CityContent
    }

    // --- Public Functions ---

    /** Triggers initial weather loading idempotently once from [CityContent.Initial], starting alert monitoring only in Current Location mode. */
    fun onStart() {
        if (loadJob?.isActive == true || _state.value.content !is CityContent.Initial) return

        val favoriteCityName = targetCityName
        if (favoriteCityName != null) {
            loadJob = viewModelScope.launch {
                loadFavoriteCity(favoriteCityName)
            }
        } else {
            startMonitoring()
            loadJob = viewModelScope.launch {
                performCurrentLocationLoad()
            }
        }
    }

    /** Reloads the current location or favorite city forecast unless a load is already in flight. */
    fun onRefresh() {
        if (loadJob?.isActive == true) return

        val favoriteCityName = targetCityName
        if (favoriteCityName != null) {
            loadJob = viewModelScope.launch {
                loadFavoriteCity(favoriteCityName)
            }
        } else {
            startMonitoring()
            loadJob = viewModelScope.launch {
                performCurrentLocationLoad()
            }
        }
    }

    fun onFavoriteClicked() {
        if (isFavoriteDetail || favoriteToggleJob?.isActive == true) return
        val city = currentCityDomain ?: return

        favoriteToggleJob = viewModelScope.launch {
            cityWeatherInteractors.switchFavoriteUseCase(city)
            val updatedCity = city.copy(favorite = !city.favorite)
            currentCityDomain = updatedCity
            val updatedForecast = cityForecastUiMapper.map(
                city = updatedCity,
                isCurrentLocation = true,
                isHighTempAlertActive = _state.value.isHighTempAlertActive,
            )
            _state.update { current ->
                if (current.content is CityContent.Success) {
                    current.copy(content = CityContent.Success(updatedForecast))
                } else {
                    current
                }
            }
        }
    }

    fun isCityFavorite(): Boolean =
        (_state.value.content as? CityContent.Success)?.forecast?.isFavorite ?: false

    fun onLogOutClicked() {
        savedStateHandle.remove<Boolean>(KEY_LOGOUT_DIALOG_VISIBLE)
        _state.update { it.copy(isLogoutDialogVisible = false) }
        cityWeatherInteractors.logOutUseCase()
    }

    fun showLogOutDialog() {
        if (isFavoriteDetail) return
        savedStateHandle[KEY_LOGOUT_DIALOG_VISIBLE] = true
        _state.update { stateUpdated ->
            stateUpdated.copy(
                isLogoutDialogVisible = true,
            )
        }
    }

    fun hideLogOutDialog() {
        savedStateHandle.remove<Boolean>(KEY_LOGOUT_DIALOG_VISIBLE)
        _state.update { stateUpdated ->
            stateUpdated.copy(
                isLogoutDialogVisible = false,
            )
        }
    }

    fun gpsDialogHid() {
        _state.update {
            it.copy(
                content = CityContent.NeedsLocation,
                isLoading = false,
                showGPSDialog = false,
                coordinates = CurrentLocationDomain(),
            )
        }
    }

    fun rationaleDialogShowed() {
        _state.update {
            it.copy(
                locationChecked = true,
                showRationale = true,
            )
        }
    }

    fun rationaleDialogHid() {
        _state.update {
            it.copy(
                content = CityContent.NeedsLocation,
                isLoading = false,
                locationChecked = false,
                showRationale = false,
            )
        }
    }

    fun onOpenAppSettingsClicked() {
        cityWeatherInteractors.openAppSettingsUseCase()
    }

    fun onOpenLocationSettingsClicked() {
        cityWeatherInteractors.openLocationSettingsUseCase()
    }

    /** Starts collecting temperature threshold updates once in Current Location mode, updating alert flags and palette atomically. */
    fun startMonitoring() {
        if (isFavoriteDetail || monitoringJob?.isActive == true) return

        monitoringJob = viewModelScope.launch {
            cityWeatherInteractors.checkTemperatureThresholdUseCase()
                .collect { result ->
                    val updatedForecast = currentCityDomain?.let { city ->
                        cityForecastUiMapper.map(
                            city = city,
                            isCurrentLocation = true,
                            isHighTempAlertActive = result.isPersistentAlertActive,
                        )
                    }
                    _state.update { current ->
                        current.copy(
                            isHighTempAlertActive = result.isPersistentAlertActive,
                            content = if (updatedForecast != null && current.content is CityContent.Success) {
                                CityContent.Success(updatedForecast)
                            } else {
                                current.content
                            },
                        )
                    }

                    appLogger.debug(
                        TEMP_ALERT_TAG,
                        "Current Temperature: ${result.currentTemperature}°C  High Alert Threshold: ${result.threshold}°C",
                    )

                    if (result.showAlert) {
                        cityWeatherInteractors.markCityAlertNotifiedUseCase(
                            cityName = result.cityName,
                            notified = true,
                        )
                        _events.send(result)
                    } else if (!result.isPersistentAlertActive && result.cityName.isNotEmpty()) {
                        cityWeatherInteractors.markCityAlertNotifiedUseCase(
                            cityName = result.cityName,
                            notified = false,
                        )
                    }
                }
        }
    }

    fun getRequiredPermissions(): List<String> = cityWeatherInteractors.getWeatherPermissionsUseCase()

    // --- Private Functions ---

    private fun createInitialState(): UiState = UiState(
        isFavoriteDetail = isFavoriteDetail,
        isLogoutDialogVisible = !isFavoriteDetail &&
            savedStateHandle.get<Boolean>(KEY_LOGOUT_DIALOG_VISIBLE) == true,
    )

    private suspend fun performCurrentLocationLoad() {
        _state.update {
            it.copy(
                isLoading = true,
                locationChecked = false,
                showGPSDialog = false,
                showRationale = false,
            )
        }

        try {
            val locationGranted = cityWeatherInteractors.checkLocationPermissionsUseCase()
            val notificationsGranted = cityWeatherInteractors.checkNotificationPermissionUseCase()
            val allPermissionsGranted = locationGranted && notificationsGranted

            if (!allPermissionsGranted) {
                clearCurrentCityObservation()
                _state.update { updatedState ->
                    updatedState.copy(
                        content = CityContent.NeedsLocation,
                        permissionsGranted = false,
                        locationChecked = true,
                        showFab = false,
                    )
                }
                return
            }

            if (!cityWeatherInteractors.isGPSEnableUseCase()) {
                clearCurrentCityObservation()
                _state.update { updatedState ->
                    updatedState.copy(
                        content = CityContent.NeedsLocation,
                        permissionsGranted = true,
                        locationChecked = true,
                        showGPSDialog = true,
                        showFab = false,
                    )
                }
                return
            }

            when (val currentLocation = cityWeatherInteractors.currentLocationUseCase()) {
                is Result.Error -> {
                    clearCurrentCityObservation()
                    val permissionsGranted =
                        currentLocation.error !is DomainError.Location.PermissionDenied
                    _state.update { updatedState ->
                        updatedState.copy(
                            content = CityContent.NeedsLocation,
                            showGPSDialog = permissionsGranted,
                            locationChecked = true,
                            permissionsGranted = permissionsGranted,
                            showFab = false,
                        )
                    }
                }

                is Result.Success -> {
                    val location = currentLocation.data
                    cityWeatherInteractors.saveLocationUseCase(
                        latitude = location.latitude,
                        longitude = location.longitude,
                    )

                    _state.update { updatedState ->
                        updatedState.copy(
                            coordinates = location,
                            showGPSDialog = false,
                            locationChecked = true,
                            permissionsGranted = true,
                        )
                    }

                    loadCityWeather(location)
                }
            }
        } finally {
            _state.update { it.copy(isLoading = false) }
        }
    }

    private suspend fun loadCityWeather(location: CurrentLocationDomain) {
        val loadResult = cityWeatherInteractors.loadCityWeatherByCoordinatesUseCase(
            latitude = location.latitude.toString(),
            longitude = location.longitude.toString(),
        )

        when (loadResult) {
            is Result.Error -> {
                clearCurrentCityObservation()
                _state.update { stateUpdated ->
                    stateUpdated.copy(
                        content = CityContent.Error(error = loadResult.error),
                        locationChecked = true,
                        showFab = false,
                    )
                }
            }

            is Result.Success -> {
                observeCurrentCity()
            }
        }
    }

    private fun observeCurrentCity() {
        if (citiesObservationJob?.isActive == true) return

        citiesObservationJob = viewModelScope.launch {
            cityWeatherInteractors.getAllCitiesUseCase()
                .catch {
                    currentCityDomain = null
                    _state.update { stateUpdated ->
                        stateUpdated.copy(
                            content = CityContent.Error(error = DomainError.Local.DatabaseError),
                            isLoading = false,
                            showFab = false,
                        )
                    }
                }
                .collect { listOfCities ->
                    val city = listOfCities.find { it.justAdded }
                    if (city != null) {
                        currentCityDomain = city
                        val forecast = cityForecastUiMapper.map(
                            city = city,
                            isCurrentLocation = true,
                            isHighTempAlertActive = _state.value.isHighTempAlertActive,
                        )
                        _state.update { stateUpdated ->
                            stateUpdated.copy(
                                content = CityContent.Success(forecast),
                                isLoading = false,
                                showFab = true,
                            )
                        }
                    } else {
                        _state.update { stateUpdated ->
                            stateUpdated.copy(
                                isLoading = false,
                                showFab = listOfCities.isNotEmpty(),
                            )
                        }
                    }
                }
        }
    }

    private suspend fun loadFavoriteCity(cityName: String) {
        _state.update { it.copy(isLoading = true) }
        try {
            when (val result = cityWeatherInteractors.loadCityWeatherByNameUseCase(cityName)) {
                is Result.Success -> {
                    currentCityDomain = result.data
                    val forecast = cityForecastUiMapper.map(
                        city = result.data,
                        isCurrentLocation = false,
                        isHighTempAlertActive = false,
                    )
                    _state.update { stateUpdated ->
                        stateUpdated.copy(
                            content = CityContent.Success(forecast),
                            showFab = false,
                            isHighTempAlertActive = false,
                        )
                    }
                }

                is Result.Error -> {
                    currentCityDomain = null
                    _state.update { stateUpdated ->
                        stateUpdated.copy(
                            content = CityContent.Error(error = result.error),
                            showFab = false,
                            isHighTempAlertActive = false,
                        )
                    }
                }
            }
        } finally {
            _state.update { it.copy(isLoading = false) }
        }
    }

    private fun clearCurrentCityObservation() {
        citiesObservationJob?.cancel()
        citiesObservationJob = null
        currentCityDomain = null
    }

    companion object {
        private const val KEY_CITY_NAME = "cityName"
        private const val KEY_LOGOUT_DIALOG_VISIBLE = "city_forecast_logout_dialog_visible"
        private const val TEMP_ALERT_TAG = "TempAlert"
    }
}
