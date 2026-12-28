package com.martorell.albert.meteomartocompose.ui.screens.city

import androidx.lifecycle.SavedStateHandle
import com.martorell.albert.meteomartocompose.domain.cityweather.CityWeatherDomain
import com.martorell.albert.meteomartocompose.domain.model.DomainError
import com.martorell.albert.meteomartocompose.domain.model.Result
import com.martorell.albert.meteomartocompose.testutil.MainDispatcherRule
import com.martorell.albert.meteomartocompose.testutil.fakes.FakeAppLogger
import com.martorell.albert.meteomartocompose.testutil.fakes.FakeAuthRepository
import com.martorell.albert.meteomartocompose.testutil.fakes.FakeCityWeatherRepository
import com.martorell.albert.meteomartocompose.testutil.fakes.FakeLocationRepository
import com.martorell.albert.meteomartocompose.testutil.fakes.FakeNetworkMonitor
import com.martorell.albert.meteomartocompose.testutil.fakes.FakePermissionRepository
import com.martorell.albert.meteomartocompose.testutil.fakes.FakeRemoteConfigRepository
import com.martorell.albert.meteomartocompose.testutil.fakes.FakeSystemService
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.DayBaselinePalette
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.ExtremeAlertPalette
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.NightPalette
import com.martorell.albert.meteomartocompose.ui.mappers.CityForecastUiMapper
import com.martorell.albert.meteomartocompose.usecases.cityweather.CheckLocationPermissionsUseCase
import com.martorell.albert.meteomartocompose.usecases.cityweather.CheckNotificationPermissionUseCase
import com.martorell.albert.meteomartocompose.usecases.cityweather.CheckTemperatureThresholdUseCase
import com.martorell.albert.meteomartocompose.usecases.cityweather.CityWeatherInteractors
import com.martorell.albert.meteomartocompose.usecases.cityweather.CurrentLocationUseCase
import com.martorell.albert.meteomartocompose.usecases.cityweather.GetAllCitiesUseCase
import com.martorell.albert.meteomartocompose.usecases.cityweather.GetWeatherPermissionsUseCase
import com.martorell.albert.meteomartocompose.usecases.cityweather.IsGPSEnableUseCase
import com.martorell.albert.meteomartocompose.usecases.cityweather.LoadCityWeatherByCoordinatesUseCase
import com.martorell.albert.meteomartocompose.usecases.cityweather.LogOutUseCase
import com.martorell.albert.meteomartocompose.usecases.cityweather.MarkCityAlertNotifiedUseCase
import com.martorell.albert.meteomartocompose.usecases.cityweather.ObserveNetworkConnectivityUseCase
import com.martorell.albert.meteomartocompose.usecases.cityweather.OpenAppSettingsUseCase
import com.martorell.albert.meteomartocompose.usecases.cityweather.OpenLocationSettingsUseCase
import com.martorell.albert.meteomartocompose.usecases.cityweather.SaveLocationUseCase
import com.martorell.albert.meteomartocompose.usecases.cityweather.SwitchFavoriteUseCase
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.util.Locale

class CityWeatherStartupCacheTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val authRepository = FakeAuthRepository()
    private val cityWeatherRepository = FakeCityWeatherRepository(streamCitiesContinuously = true)
    private val locationRepository = FakeLocationRepository()
    private val permissionRepository = FakePermissionRepository()
    private val remoteConfigRepository = FakeRemoteConfigRepository(initialThreshold = 30.0)
    private val systemService = FakeSystemService()
    private val networkMonitor = FakeNetworkMonitor(initialOnline = true)
    private val appLogger = FakeAppLogger()
    private val cityForecastUiMapper = CityForecastUiMapper()

    private fun createViewModel(
        savedStateHandle: SavedStateHandle = SavedStateHandle(),
    ): CityWeatherViewModel = CityWeatherViewModel(
        savedStateHandle = savedStateHandle,
        cityWeatherInteractors = CityWeatherInteractors(
            checkLocationPermissionsUseCase = CheckLocationPermissionsUseCase(permissionRepository),
            checkNotificationPermissionUseCase = CheckNotificationPermissionUseCase(permissionRepository),
            currentLocationUseCase = CurrentLocationUseCase(locationRepository),
            isGPSEnableUseCase = IsGPSEnableUseCase(permissionRepository),
            loadCityWeatherByCoordinatesUseCase = LoadCityWeatherByCoordinatesUseCase(cityWeatherRepository),
            switchFavoriteUseCase = SwitchFavoriteUseCase(cityWeatherRepository),
            getAllCitiesUseCase = GetAllCitiesUseCase(cityWeatherRepository),
            logOutUseCase = LogOutUseCase(authRepository),
            saveLocationUseCase = SaveLocationUseCase(locationRepository),
            checkTemperatureThresholdUseCase = CheckTemperatureThresholdUseCase(
                cityWeatherRepository,
                remoteConfigRepository,
            ),
            markCityAlertNotifiedUseCase = MarkCityAlertNotifiedUseCase(cityWeatherRepository),
            getWeatherPermissionsUseCase = GetWeatherPermissionsUseCase(permissionRepository),
            openAppSettingsUseCase = OpenAppSettingsUseCase(systemService),
            openLocationSettingsUseCase = OpenLocationSettingsUseCase(systemService),
            observeNetworkConnectivityUseCase = ObserveNetworkConnectivityUseCase(networkMonitor),
        ),
        appLogger = appLogger,
        cityForecastUiMapper = cityForecastUiMapper,
    )

    private fun formatDefault(value: Double): String = String.format(Locale.getDefault(), "%.1f", value)

    @Test
    fun `onStart renders cached nocturnal city immediately with non-blocking refresh defers extreme alert and updates on fresh fetch`() =
        runTest {
            val savedStateHandle = SavedStateHandle(mapOf(KEY_IS_NIGHT to true))
            val cachedHotNightCity = CityWeatherDomain(
                name = "Sabadell",
                justAdded = true,
                weatherConditionId = 800,
                isNight = true,
                temperature = 38.0,
                temperatureMin = 29.0,
                temperatureMax = 39.0,
                pressure = 1011,
                favorite = false,
                isAlertNotified = false,
            )
            cityWeatherRepository.setCities(listOf(cachedHotNightCity))

            val viewModel = createViewModel(savedStateHandle)
            assertEquals(CityWeatherViewModel.CityContent.Initial, viewModel.state.value.content)
            assertEquals(NightPalette, viewModel.state.value.palette)
            assertTrue(viewModel.state.value.isNight)

            val loadGate = CompletableDeferred<Unit>()
            cityWeatherRepository.onLoadCurrentWeather = { _, _ -> loadGate.await() }

            viewModel.onStart()
            assertFalse(viewModel.state.value.isLoading)
            assertTrue(viewModel.state.value.isRefreshing)
            assertTrue(viewModel.state.value.showFab)
            assertTrue(viewModel.state.value.isNight)
            assertEquals(NightPalette, viewModel.state.value.palette)
            assertFalse(viewModel.state.value.isHighTempAlertActive)
            assertEquals(true, savedStateHandle.get<Boolean>(KEY_IS_NIGHT))
            assertTrue(cityWeatherRepository.updatedAlertStatuses.isEmpty())
            assertTrue(appLogger.debugLogs.isEmpty())

            val cachedSuccess = viewModel.state.value.content as CityWeatherViewModel.CityContent.Success
            assertEquals("Sabadell", cachedSuccess.forecast.cityName)
            assertEquals(formatDefault(38.0), cachedSuccess.forecast.temperature)
            assertFalse(cachedSuccess.forecast.isHighTempAlertActive)
            assertFalse(cachedSuccess.forecast.isFavorite)

            viewModel.onFavoriteClicked()
            assertEquals(listOf("Sabadell"), cityWeatherRepository.switchedFavoriteCities.map { it.name })
            val toggledSuccess = viewModel.state.value.content as CityWeatherViewModel.CityContent.Success
            assertTrue(toggledSuccess.forecast.isFavorite)

            cityWeatherRepository.removeCityAsFavorite("Sabadell")
            val externallyUnfavoritedSuccess =
                viewModel.state.value.content as CityWeatherViewModel.CityContent.Success
            assertFalse(externallyUnfavoritedSuccess.forecast.isFavorite)
            assertFalse(viewModel.state.value.isLoading)
            assertTrue(viewModel.state.value.isRefreshing)
            assertFalse(viewModel.state.value.isHighTempAlertActive)
            assertTrue(cityWeatherRepository.updatedAlertStatuses.isEmpty())
            assertTrue(appLogger.debugLogs.isEmpty())

            cityWeatherRepository.setCities(
                listOf(
                    cachedHotNightCity.copy(
                        temperature = 39.0,
                        favorite = true,
                    ),
                ),
            )
            cityWeatherRepository.onLoadCurrentWeather = null
            loadGate.complete(Unit)

            assertFalse(viewModel.state.value.isLoading)
            assertFalse(viewModel.state.value.isRefreshing)
            assertTrue(viewModel.state.value.isHighTempAlertActive)
            assertEquals(ExtremeAlertPalette, viewModel.state.value.palette)
            val refreshedSuccess = viewModel.state.value.content as CityWeatherViewModel.CityContent.Success
            assertEquals(formatDefault(39.0), refreshedSuccess.forecast.temperature)
            assertTrue(refreshedSuccess.forecast.isFavorite)
            assertTrue(refreshedSuccess.forecast.isHighTempAlertActive)
            assertTrue(
                appLogger.debugLogs.contains(
                    FakeAppLogger.LogEntry(
                        tag = "TempAlert",
                        message = "Current Temperature: 39.0°C  High Alert Threshold: 30.0°C",
                    ),
                ),
            )
        }

    @Test
    fun `onStart with empty cache shows blocking loading overlay and mid-refresh logout cancels in-flight jobs cleanly`() =
        runTest {
            cityWeatherRepository.setCities(emptyList())
            val emptyCacheViewModel = createViewModel()

            val emptyLoadGate = CompletableDeferred<Unit>()
            val freshCity = CityWeatherDomain(
                name = "Sabadell",
                justAdded = true,
                weatherConditionId = 800,
                isNight = true,
                temperature = 19.0,
                temperatureMin = 15.0,
                temperatureMax = 22.0,
                pressure = 1018,
            )
            cityWeatherRepository.onLoadCurrentWeather = { _, _ ->
                emptyLoadGate.await()
                cityWeatherRepository.setCities(listOf(freshCity))
            }

            emptyCacheViewModel.onStart()
            assertEquals(CityWeatherViewModel.CityContent.Initial, emptyCacheViewModel.state.value.content)
            assertTrue(emptyCacheViewModel.state.value.isLoading)
            assertFalse(emptyCacheViewModel.state.value.isRefreshing)
            assertEquals(DayBaselinePalette, emptyCacheViewModel.state.value.palette)
            assertFalse(emptyCacheViewModel.state.value.isNight)

            emptyLoadGate.complete(Unit)
            assertFalse(emptyCacheViewModel.state.value.isLoading)
            assertFalse(emptyCacheViewModel.state.value.isRefreshing)
            assertTrue(emptyCacheViewModel.state.value.content is CityWeatherViewModel.CityContent.Success)

            val logoutSavedStateHandle = SavedStateHandle()
            val logoutViewModel = createViewModel(logoutSavedStateHandle)
            val logoutLoadGate = CompletableDeferred<Unit>()
            cityWeatherRepository.onLoadCurrentWeather = { _, _ -> logoutLoadGate.await() }

            logoutViewModel.onStart()
            assertFalse(logoutViewModel.state.value.isLoading)
            assertTrue(logoutViewModel.state.value.isRefreshing)
            assertTrue(logoutViewModel.state.value.content is CityWeatherViewModel.CityContent.Success)
            assertTrue(logoutViewModel.state.value.showFab)
            assertTrue(logoutViewModel.state.value.isNight)

            logoutViewModel.showLogOutDialog()
            assertTrue(logoutViewModel.state.value.isLogoutDialogVisible)

            logoutViewModel.onLogOutClicked()
            assertEquals(CityWeatherViewModel.CityContent.Initial, logoutViewModel.state.value.content)
            assertFalse(logoutViewModel.state.value.isLoading)
            assertFalse(logoutViewModel.state.value.isRefreshing)
            assertFalse(logoutViewModel.state.value.showFab)
            assertFalse(logoutViewModel.state.value.isLogoutDialogVisible)
            assertFalse(logoutViewModel.state.value.isHighTempAlertActive)
            assertFalse(logoutViewModel.state.value.isOffline)
            assertFalse(logoutViewModel.state.value.isNight)
            assertEquals(DayBaselinePalette, logoutViewModel.state.value.palette)
            assertTrue(logoutSavedStateHandle.keys().isEmpty())
            assertEquals(1, authRepository.logOutCallCount)

            cityWeatherRepository.onLoadCurrentWeather = null
            logoutLoadGate.complete(Unit)
            cityWeatherRepository.setCities(listOf(freshCity.copy(temperature = 25.0)))

            assertEquals(CityWeatherViewModel.CityContent.Initial, logoutViewModel.state.value.content)
            assertFalse(logoutViewModel.state.value.isLoading)
            assertFalse(logoutViewModel.state.value.isRefreshing)
            assertFalse(logoutViewModel.state.value.showFab)
            assertFalse(logoutViewModel.state.value.isNight)
        }

    @Test
    fun `onStart cached startup falls back to offline staleness on timeout and clears cache on non-connectivity error`() =
        runTest {
            val cachedNightCity = CityWeatherDomain(
                name = "Sabadell",
                justAdded = true,
                weatherConditionId = 800,
                isNight = true,
                temperature = 21.0,
                temperatureMin = 17.0,
                temperatureMax = 24.0,
                pressure = 1015,
                lastUpdatedEpochMillis = 1_700_040_000_000L,
            )
            cityWeatherRepository.setCities(listOf(cachedNightCity))

            val timeoutGate = CompletableDeferred<Unit>()
            cityWeatherRepository.loadCurrentWeatherResult = Result.Error(DomainError.Network.Timeout)
            cityWeatherRepository.onLoadCurrentWeather = { _, _ -> timeoutGate.await() }

            val timeoutViewModel = createViewModel()
            timeoutViewModel.onStart()
            assertFalse(timeoutViewModel.state.value.isLoading)
            assertTrue(timeoutViewModel.state.value.isRefreshing)
            assertEquals(NightPalette, timeoutViewModel.state.value.palette)
            assertTrue(timeoutViewModel.state.value.content is CityWeatherViewModel.CityContent.Success)

            timeoutGate.complete(Unit)
            assertFalse(timeoutViewModel.state.value.isLoading)
            assertFalse(timeoutViewModel.state.value.isRefreshing)
            assertTrue(timeoutViewModel.state.value.isOffline)
            assertTrue(timeoutViewModel.state.value.showFab)
            assertTrue(timeoutViewModel.state.value.isNight)
            assertEquals(NightPalette, timeoutViewModel.state.value.palette)
            assertTrue(timeoutViewModel.state.value.content is CityWeatherViewModel.CityContent.Success)

            cityWeatherRepository.onLoadCurrentWeather = null
            cityWeatherRepository.loadCurrentWeatherResult = Result.Error(DomainError.Network.Unauthorized)
            val unauthorizedViewModel = createViewModel()
            unauthorizedViewModel.onStart()

            assertEquals(
                CityWeatherViewModel.CityContent.Error(DomainError.Network.Unauthorized),
                unauthorizedViewModel.state.value.content,
            )
            assertEquals(DayBaselinePalette, unauthorizedViewModel.state.value.palette)
            assertFalse(unauthorizedViewModel.state.value.isNight)
            assertFalse(unauthorizedViewModel.state.value.showFab)
            assertFalse(unauthorizedViewModel.state.value.isOffline)
            assertFalse(unauthorizedViewModel.state.value.isLoading)
            assertFalse(unauthorizedViewModel.state.value.isRefreshing)
        }

    companion object {
        private const val KEY_IS_NIGHT = "city_forecast_is_night"
    }
}
