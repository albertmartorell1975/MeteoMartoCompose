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
 * ViewModel for the Current Location weather forecast screen.
 * Follows the Passive Initialization Mandate (zero coroutines in `init`), persists logout dialog visibility in
 * [SavedStateHandle], and uses Main-Thread `Job`/UDF concurrency guards (`loadJob`, `citiesObservationJob`,
 * `monitoringJob`, `favoriteToggleJob`) to isolate loads, Room observation, alert monitoring, and favorite toggles.
 */
@HiltViewModel
class CityWeatherViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val cityWeatherInteractors: CityWeatherInteractors,
    private val appLogger: AppLogger,
    private val cityForecastUiMapper: CityForecastUiMapper,
) : ViewModel() {

    private val _state = MutableStateFlow(createInitialState())
    val state = _state.asStateFlow()

    private val _events = Channel<TemperatureAlertResult>(Channel.CONFLATED)
    val events: Flow<TemperatureAlertResult> = _events.receiveAsFlow()

    private var loadJob: Job? = null
    private var citiesObservationJob: Job? = null
    private var monitoringJob: Job? = null
    private var favoriteToggleJob: Job? = null
    private var currentCityDomain: CityWeatherDomain? = null

    /** Current Location forecast UI state exposing [palette] derived from [CityContent.Success] or [DayBaselinePalette]. */
    data class UiState(
        val content: CityContent = CityContent.Initial,
        val isLoading: Boolean = false,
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

    /** Mutually exclusive content phases rendered by the Current Location forecast screen. */
    sealed interface CityContent {
        data object Initial : CityContent
        data object NeedsLocation : CityContent
        data class Success(val forecast: CityForecastUiModel) : CityContent
        data class Error(val error: DomainError) : CityContent
    }

    // --- Public Functions ---

    /** Triggers initial Current Location loading idempotently once from [CityContent.Initial]; alert monitoring starts after load succeeds. */
    fun onStart() {
        if (loadJob?.isActive == true || _state.value.content !is CityContent.Initial) return

        loadJob = viewModelScope.launch {
            performCurrentLocationLoad()
        }
    }

    /** Reloads the Current Location forecast unless a load is already in flight. */
    fun onRefresh() {
        if (loadJob?.isActive == true) return

        loadJob = viewModelScope.launch {
            performCurrentLocationLoad()
        }
    }

    fun onFavoriteClicked() {
        if (favoriteToggleJob?.isActive == true || loadJob?.isActive == true) return
        val city = currentCityDomain ?: return

        favoriteToggleJob = viewModelScope.launch {
            cityWeatherInteractors.switchFavoriteUseCase(city)
            val toggledFavorite = !city.favorite
            val latestCity = currentCityDomain
            if (latestCity?.name == city.name) {
                currentCityDomain = latestCity.copy(favorite = toggledFavorite)
            }
            val trimmedCityName = city.name.trim()
            _state.update { current ->
                val currentSuccess = current.content as? CityContent.Success
                if (currentSuccess != null && currentSuccess.forecast.cityName == trimmedCityName) {
                    current.copy(
                        content = CityContent.Success(
                            currentSuccess.forecast.copy(isFavorite = toggledFavorite),
                        ),
                    )
                } else {
                    current
                }
            }
        }
    }

    fun onLogOutClicked() {
        savedStateHandle.remove<Boolean>(KEY_LOGOUT_DIALOG_VISIBLE)
        _state.update { it.copy(isLogoutDialogVisible = false) }
        cityWeatherInteractors.logOutUseCase()
    }

    fun showLogOutDialog() {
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

    /** Starts collecting temperature threshold updates once after a current-location load succeeds, updating alert flags and palette atomically. */
    fun startMonitoring() {
        if (monitoringJob?.isActive == true) return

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
                        _events.send(result)
                    } else {
                        _events.tryReceive()
                        if (!result.isPersistentAlertActive && result.cityName.isNotEmpty()) {
                            cityWeatherInteractors.markCityAlertNotifiedUseCase(
                                cityName = result.cityName,
                                notified = false,
                            )
                        }
                    }
                }
        }
    }

    /** Marks the high-temperature alert as notified for [cityName] once the UI delivers the navigation event. */
    fun onHighTempAlertDelivered(cityName: String) {
        if (cityName.isEmpty()) return
        viewModelScope.launch {
            cityWeatherInteractors.markCityAlertNotifiedUseCase(
                cityName = cityName,
                notified = true,
            )
        }
    }

    fun getRequiredPermissions(): List<String> = cityWeatherInteractors.getWeatherPermissionsUseCase()

    // --- Private Functions ---

    private fun createInitialState(): UiState = UiState(
        isLogoutDialogVisible = savedStateHandle.get<Boolean>(KEY_LOGOUT_DIALOG_VISIBLE) == true,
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
                    when (currentLocation.error) {
                        DomainError.Location.PermissionDenied -> {
                            _state.update { updatedState ->
                                updatedState.copy(
                                    content = CityContent.NeedsLocation,
                                    showGPSDialog = false,
                                    locationChecked = true,
                                    permissionsGranted = false,
                                    showFab = false,
                                )
                            }
                        }

                        DomainError.Location.Disabled -> {
                            _state.update { updatedState ->
                                updatedState.copy(
                                    content = CityContent.NeedsLocation,
                                    showGPSDialog = true,
                                    locationChecked = true,
                                    permissionsGranted = true,
                                    showFab = false,
                                )
                            }
                        }

                        else -> {
                            _state.update { updatedState ->
                                updatedState.copy(
                                    content = CityContent.Error(error = currentLocation.error),
                                    showGPSDialog = false,
                                    locationChecked = true,
                                    permissionsGranted = true,
                                    showFab = false,
                                )
                            }
                        }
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
                startMonitoring()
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
                                showFab = true,
                            )
                        }
                    } else {
                        _state.update { stateUpdated ->
                            stateUpdated.copy(
                                showFab = false,
                            )
                        }
                    }
                }
        }
    }

    private fun clearCurrentCityObservation() {
        favoriteToggleJob?.cancel()
        favoriteToggleJob = null
        citiesObservationJob?.cancel()
        citiesObservationJob = null
        currentCityDomain = null
    }

    companion object {
        private const val KEY_LOGOUT_DIALOG_VISIBLE = "city_forecast_logout_dialog_visible"
        private const val TEMP_ALERT_TAG = "TempAlert"
    }
}
