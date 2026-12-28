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
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.NightPalette
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.SimpleWeatherPalette
import com.martorell.albert.meteomartocompose.ui.mappers.CityForecastUiMapper
import com.martorell.albert.meteomartocompose.ui.model.CityForecastUiModel
import com.martorell.albert.meteomartocompose.usecases.cityweather.CityWeatherInteractors
import com.martorell.albert.meteomartocompose.utils.AppLogger
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for the Current Location weather forecast screen.
 * Follows the Passive Initialization Mandate (zero coroutines in `init`), performs cache-first Stale-While-Revalidate
 * startup (`isRefreshing` vs. blocking `isLoading`), persists night continuity and logout dialog visibility in
 * [SavedStateHandle], falls back to cached Room data on offline/connectivity errors, and cancels in-flight load,
 * observation, connectivity, favorite, and alert-monitoring jobs deterministically on logout.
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
    private var connectivityJob: Job? = null
    private var favoriteToggleJob: Job? = null
    private var currentCityDomain: CityWeatherDomain? = null
    private var isNetworkOffline: Boolean = false
    private var hasOfflineFallback: Boolean = false

    /**
     * Current Location forecast UI state separating blocking [isLoading] from non-blocking background [isRefreshing]
     * during cache-first startup. Derives [palette] from [CityContent.Success], [NightPalette] on [CityContent.Initial]
     * when [persistedIsNight] is restored from `SavedStateHandle`, and [DayBaselinePalette] otherwise.
     */
    data class UiState(
        val content: CityContent = CityContent.Initial,
        val isLoading: Boolean = false,
        val isRefreshing: Boolean = false,
        val showGPSDialog: Boolean = false,
        val locationChecked: Boolean = false,
        val showRationale: Boolean = false,
        val permissionsGranted: Boolean = false,
        val coordinates: CurrentLocationDomain = CurrentLocationDomain(),
        val isLogoutDialogVisible: Boolean = false,
        val showFab: Boolean = false,
        val isHighTempAlertActive: Boolean = false,
        val isOffline: Boolean = false,
        val persistedIsNight: Boolean = false,
    ) {
        val palette: SimpleWeatherPalette
            get() = when (content) {
                is CityContent.Success -> content.forecast.palette
                is CityContent.Initial -> if (persistedIsNight) NightPalette else DayBaselinePalette
                is CityContent.NeedsLocation,
                is CityContent.Error,
                -> DayBaselinePalette
            }

        val isNight: Boolean
            get() = when (content) {
                is CityContent.Success -> content.forecast.isNight
                is CityContent.Initial -> persistedIsNight
                is CityContent.NeedsLocation,
                is CityContent.Error,
                -> false
            }
    }

    /** Mutually exclusive content phases rendered by the Current Location forecast screen. */
    sealed interface CityContent {
        data object Initial : CityContent
        data object NeedsLocation : CityContent
        data class Success(val forecast: CityForecastUiModel) : CityContent
        data class Error(val error: DomainError) : CityContent
    }

    // --- Public Functions ---

    /**
     * Triggers idempotent cache-first startup loading once from [CityContent.Initial].
     * Seeds cached Room data with [UiState.isRefreshing] when available while deferring temperature alert monitoring
     * until fresh telemetry succeeds, falling back to blocking [UiState.isLoading] only when the cache is empty.
     */
    fun onStart() {
        if (loadJob?.isActive == true || _state.value.content !is CityContent.Initial) return

        loadJob = viewModelScope.launch {
            performCurrentLocationLoad(isStartup = true)
        }
    }

    /** Reloads the Current Location forecast unless a load is already in flight. */
    fun onRefresh() {
        if (loadJob?.isActive == true) return

        loadJob = viewModelScope.launch {
            performCurrentLocationLoad(isStartup = false)
        }
    }

    fun onFavoriteClicked() {
        if (favoriteToggleJob?.isActive == true || (loadJob?.isActive == true && !_state.value.isRefreshing)) return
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
        loadJob?.cancel()
        loadJob = null
        monitoringJob?.cancel()
        monitoringJob = null
        clearCurrentCityObservation()
        savedStateHandle.remove<Boolean>(KEY_LOGOUT_DIALOG_VISIBLE)
        _state.update {
            it.copy(
                content = CityContent.Initial,
                isLoading = false,
                isRefreshing = false,
                showFab = false,
                isLogoutDialogVisible = false,
                isHighTempAlertActive = false,
                isOffline = false,
                persistedIsNight = false,
            )
        }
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
        persistIsNight(false)
        _state.update {
            it.copy(
                content = CityContent.NeedsLocation,
                isLoading = false,
                showGPSDialog = false,
                coordinates = CurrentLocationDomain(),
                persistedIsNight = false,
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
        persistIsNight(false)
        _state.update {
            it.copy(
                content = CityContent.NeedsLocation,
                isLoading = false,
                locationChecked = false,
                showRationale = false,
                persistedIsNight = false,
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
                    var nextIsNight: Boolean? = null
                    _state.update { current ->
                        val shouldUpdateSuccess = updatedForecast != null && current.content is CityContent.Success
                        nextIsNight = if (shouldUpdateSuccess) updatedForecast.isNight else null
                        current.copy(
                            isHighTempAlertActive = result.isPersistentAlertActive,
                            content = if (shouldUpdateSuccess) {
                                CityContent.Success(updatedForecast)
                            } else {
                                current.content
                            },
                            persistedIsNight = if (shouldUpdateSuccess) {
                                updatedForecast.isNight
                            } else {
                                current.persistedIsNight
                            },
                        )
                    }
                    nextIsNight?.let(::persistIsNight)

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
        persistedIsNight = savedStateHandle.get<Boolean>(KEY_IS_NIGHT) == true,
    )

    private fun persistIsNight(isNight: Boolean) {
        if (isNight) {
            savedStateHandle[KEY_IS_NIGHT] = true
        } else {
            savedStateHandle.remove<Boolean>(KEY_IS_NIGHT)
        }
    }

    private suspend fun performCurrentLocationLoad(isStartup: Boolean) {
        if (isStartup) {
            _state.update {
                it.copy(
                    locationChecked = false,
                    showGPSDialog = false,
                    showRationale = false,
                )
            }
        } else {
            _state.update {
                it.copy(
                    isLoading = true,
                    isRefreshing = false,
                    locationChecked = false,
                    showGPSDialog = false,
                    showRationale = false,
                )
            }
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
                        isOffline = false,
                        persistedIsNight = false,
                    )
                }
                return
            }

            val isOnline = readCurrentConnectivity()
            isNetworkOffline = !isOnline
            if (!isOnline) {
                fallbackToCachedCity(DomainError.Network.NoInternet)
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
                        isOffline = false,
                        persistedIsNight = false,
                    )
                }
                return
            }

            if (isStartup && _state.value.content is CityContent.Initial) {
                seedCachedCurrentCityIfInitial()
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
                                    isOffline = false,
                                    persistedIsNight = false,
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
                                    isOffline = false,
                                    persistedIsNight = false,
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
                                    isOffline = false,
                                    persistedIsNight = false,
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
            _state.update { it.copy(isLoading = false, isRefreshing = false) }
        }
    }

    private suspend fun loadCityWeather(location: CurrentLocationDomain) {
        val loadResult = cityWeatherInteractors.loadCityWeatherByCoordinatesUseCase(
            latitude = location.latitude.toString(),
            longitude = location.longitude.toString(),
        )

        when (loadResult) {
            is Result.Error -> {
                if (loadResult.error == DomainError.Network.NoInternet ||
                    loadResult.error == DomainError.Network.Timeout
                ) {
                    fallbackToCachedCity(loadResult.error)
                } else {
                    clearCurrentCityObservation()
                    _state.update { stateUpdated ->
                        stateUpdated.copy(
                            content = CityContent.Error(error = loadResult.error),
                            locationChecked = true,
                            showFab = false,
                            isOffline = false,
                            persistedIsNight = false,
                        )
                    }
                }
            }

            is Result.Success -> {
                hasOfflineFallback = false
                _state.update { it.copy(isOffline = isNetworkOffline) }
                observeCurrentCity()
                startMonitoring()
                observeConnectivity()
            }
        }
    }

    private suspend fun readCurrentConnectivity(): Boolean = try {
        cityWeatherInteractors.observeNetworkConnectivityUseCase().firstOrNull() ?: false
    } catch (e: CancellationException) {
        throw e
    } catch (_: Exception) {
        false
    }

    private suspend fun readCachedCurrentCity(): CityWeatherDomain? = try {
        cityWeatherInteractors.getAllCitiesUseCase().firstOrNull()?.find { it.justAdded }
    } catch (e: CancellationException) {
        throw e
    } catch (_: Exception) {
        null
    }

    private suspend fun seedCachedCurrentCityIfInitial() {
        val cachedCity = readCachedCurrentCity()
        if (cachedCity != null) {
            currentCityDomain = cachedCity
            val forecast = cityForecastUiMapper.map(
                city = cachedCity,
                isCurrentLocation = true,
                isHighTempAlertActive = false,
            )
            persistIsNight(forecast.isNight)
            _state.update { current ->
                current.copy(
                    content = CityContent.Success(forecast),
                    isLoading = false,
                    isRefreshing = true,
                    showFab = true,
                    persistedIsNight = forecast.isNight,
                )
            }
            observeCurrentCity()
        } else {
            _state.update { current ->
                current.copy(
                    isLoading = true,
                    isRefreshing = false,
                )
            }
        }
    }

    private suspend fun fallbackToCachedCity(fallbackError: DomainError) {
        val cachedCity = readCachedCurrentCity()
        if (cachedCity != null) {
            hasOfflineFallback = true
            currentCityDomain = cachedCity
            val forecast = cityForecastUiMapper.map(
                city = cachedCity,
                isCurrentLocation = true,
                isHighTempAlertActive = _state.value.isHighTempAlertActive,
            )
            persistIsNight(forecast.isNight)
            _state.update { stateUpdated ->
                stateUpdated.copy(
                    content = CityContent.Success(forecast),
                    isOffline = true,
                    showFab = true,
                    locationChecked = true,
                    permissionsGranted = true,
                    showGPSDialog = false,
                    persistedIsNight = forecast.isNight,
                )
            }
            observeCurrentCity()
            startMonitoring()
            observeConnectivity()
        } else {
            clearCurrentCityObservation()
            _state.update { stateUpdated ->
                stateUpdated.copy(
                    content = CityContent.Error(error = fallbackError),
                    isOffline = false,
                    locationChecked = true,
                    permissionsGranted = true,
                    showFab = false,
                    persistedIsNight = false,
                )
            }
        }
    }

    private fun observeConnectivity() {
        if (connectivityJob?.isActive == true) return

        connectivityJob = viewModelScope.launch {
            cityWeatherInteractors.observeNetworkConnectivityUseCase()
                .collect { isOnline ->
                    isNetworkOffline = !isOnline
                    _state.update { it.copy(isOffline = isNetworkOffline || hasOfflineFallback) }
                }
        }
    }

    private fun observeCurrentCity() {
        if (citiesObservationJob?.isActive == true) return

        citiesObservationJob = viewModelScope.launch {
            cityWeatherInteractors.getAllCitiesUseCase()
                .catch {
                    currentCityDomain = null
                    persistIsNight(false)
                    _state.update { stateUpdated ->
                        stateUpdated.copy(
                            content = CityContent.Error(error = DomainError.Local.DatabaseError),
                            showFab = false,
                            persistedIsNight = false,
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
                        persistIsNight(forecast.isNight)
                        _state.update { stateUpdated ->
                            stateUpdated.copy(
                                content = CityContent.Success(forecast),
                                showFab = true,
                                persistedIsNight = forecast.isNight,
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
        persistIsNight(false)
        favoriteToggleJob?.cancel()
        favoriteToggleJob = null
        citiesObservationJob?.cancel()
        citiesObservationJob = null
        connectivityJob?.cancel()
        connectivityJob = null
        hasOfflineFallback = false
        isNetworkOffline = false
        currentCityDomain = null
    }

    companion object {
        private const val KEY_LOGOUT_DIALOG_VISIBLE = "city_forecast_logout_dialog_visible"
        private const val KEY_IS_NIGHT = "city_forecast_is_night"
        private const val TEMP_ALERT_TAG = "TempAlert"
    }
}
