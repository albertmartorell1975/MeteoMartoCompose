package com.martorell.albert.meteomartocompose.ui.screens.city

import androidx.lifecycle.SavedStateHandle
import com.martorell.albert.meteomartocompose.domain.cityweather.CityWeatherDomain
import com.martorell.albert.meteomartocompose.domain.cityweather.CurrentLocationDomain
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
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.SunnyPalette
import com.martorell.albert.meteomartocompose.ui.mappers.CityForecastUiMapper
import com.martorell.albert.meteomartocompose.usecases.cityweather.CheckLocationPermissionsUseCase
import com.martorell.albert.meteomartocompose.usecases.cityweather.CheckNotificationPermissionUseCase
import com.martorell.albert.meteomartocompose.usecases.cityweather.CheckTemperatureThresholdUseCase
import com.martorell.albert.meteomartocompose.usecases.cityweather.CityWeatherInteractors
import com.martorell.albert.meteomartocompose.usecases.cityweather.CurrentLocationUseCase
import com.martorell.albert.meteomartocompose.usecases.cityweather.GetAllCitiesUseCase
import com.martorell.albert.meteomartocompose.usecases.cityweather.GetWeatherPermissionsUseCase
import com.martorell.albert.meteomartocompose.usecases.cityweather.IsCurrentCityFavoriteUseCase
import com.martorell.albert.meteomartocompose.usecases.cityweather.IsGPSEnableUseCase
import com.martorell.albert.meteomartocompose.usecases.cityweather.LoadCityWeatherByCoordinatesUseCase
import com.martorell.albert.meteomartocompose.usecases.cityweather.LogOutUseCase
import com.martorell.albert.meteomartocompose.usecases.cityweather.MarkCityAlertNotifiedUseCase
import com.martorell.albert.meteomartocompose.usecases.cityweather.ObserveNetworkConnectivityUseCase
import com.martorell.albert.meteomartocompose.usecases.cityweather.OpenAppSettingsUseCase
import com.martorell.albert.meteomartocompose.usecases.cityweather.OpenLocationSettingsUseCase
import com.martorell.albert.meteomartocompose.usecases.cityweather.SaveLocationUseCase
import com.martorell.albert.meteomartocompose.usecases.cityweather.SwitchFavoriteUseCase
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class CityWeatherOfflineFallbackTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val authRepository = FakeAuthRepository()
    private val cityWeatherRepository = FakeCityWeatherRepository(streamCitiesContinuously = true)
    private val locationRepository = FakeLocationRepository()
    private val permissionRepository = FakePermissionRepository()
    private val remoteConfigRepository = FakeRemoteConfigRepository(initialThreshold = 30.0)
    private val systemService = FakeSystemService()
    private val networkMonitor = FakeNetworkMonitor(initialOnline = false)
    private val appLogger = FakeAppLogger()
    private val cityForecastUiMapper = CityForecastUiMapper()

    private fun createViewModel(): CityWeatherViewModel = CityWeatherViewModel(
        savedStateHandle = SavedStateHandle(),
        cityWeatherInteractors = CityWeatherInteractors(
            checkLocationPermissionsUseCase = CheckLocationPermissionsUseCase(permissionRepository),
            checkNotificationPermissionUseCase = CheckNotificationPermissionUseCase(permissionRepository),
            currentLocationUseCase = CurrentLocationUseCase(locationRepository),
            isGPSEnableUseCase = IsGPSEnableUseCase(permissionRepository),
            loadCityWeatherByCoordinatesUseCase = LoadCityWeatherByCoordinatesUseCase(cityWeatherRepository),
            switchFavoriteUseCase = SwitchFavoriteUseCase(cityWeatherRepository),
            getAllCitiesUseCase = GetAllCitiesUseCase(cityWeatherRepository),
            isCurrentCityFavoriteUseCase = IsCurrentCityFavoriteUseCase(cityWeatherRepository),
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

    @Test
    fun `offline startup and connectivity errors fall back to cached Room city with offline state and recover on online refresh`() =
        runTest {
            val cachedCity = CityWeatherDomain(
                name = "Barcelona",
                justAdded = true,
                weatherConditionId = 800,
                isNight = false,
                temperature = 24.0,
                temperatureMin = 19.0,
                temperatureMax = 27.0,
                pressure = 1015,
                lastUpdatedEpochMillis = 1_700_040_000_000L,
            )
            cityWeatherRepository.setCities(listOf(cachedCity))

            val viewModel = createViewModel()
            assertEquals(0, networkMonitor.observeAccessCount)
            assertFalse(viewModel.state.value.isOffline)

            viewModel.onStart()
            val offlineSuccess = viewModel.state.value.content as CityWeatherViewModel.CityContent.Success
            assertEquals("Barcelona", offlineSuccess.forecast.cityName)
            assertNotNull(offlineSuccess.forecast.lastUpdatedTimestamp)
            assertEquals(SunnyPalette, viewModel.state.value.palette)
            assertTrue(viewModel.state.value.isOffline)
            assertTrue(viewModel.state.value.showFab)
            assertEquals(0, locationRepository.loadCurrentLocationCallCount)

            networkMonitor.isOnlineFlow.value = true
            assertTrue(viewModel.state.value.isOffline)

            locationRepository.currentLocationResult = Result.Success(CurrentLocationDomain(41.38, 2.17))
            cityWeatherRepository.loadCurrentWeatherResult = Result.Error(DomainError.Network.NoInternet)
            viewModel.onRefresh()
            assertTrue(viewModel.state.value.content is CityWeatherViewModel.CityContent.Success)
            assertTrue(viewModel.state.value.isOffline)
            assertTrue(viewModel.state.value.showFab)

            cityWeatherRepository.loadCurrentWeatherResult = Result.Error(DomainError.Network.Timeout)
            viewModel.onRefresh()
            assertTrue(viewModel.state.value.content is CityWeatherViewModel.CityContent.Success)
            assertTrue(viewModel.state.value.isOffline)

            val refreshedCity = cachedCity.copy(
                temperature = 26.5,
                lastUpdatedEpochMillis = 1_700_050_000_000L,
            )
            cityWeatherRepository.loadCurrentWeatherResult = Result.Success(Unit)
            cityWeatherRepository.onLoadCurrentWeather = { _, _ ->
                cityWeatherRepository.setCities(listOf(refreshedCity))
            }
            viewModel.onRefresh()
            val onlineSuccess = viewModel.state.value.content as CityWeatherViewModel.CityContent.Success
            assertFalse(viewModel.state.value.isOffline)
            assertEquals(
                cityForecastUiMapper.map(refreshedCity, isCurrentLocation = true, isHighTempAlertActive = false).lastUpdatedTimestamp,
                onlineSuccess.forecast.lastUpdatedTimestamp,
            )

            networkMonitor.isOnlineFlow.value = false
            assertTrue(viewModel.state.value.isOffline)
            networkMonitor.isOnlineFlow.value = true
            assertFalse(viewModel.state.value.isOffline)
        }

    @Test
    fun `offline startup and network error show error state when cache is empty and do not mask non-connectivity errors`() =
        runTest {
            cityWeatherRepository.setCities(emptyList())
            val viewModel = createViewModel()

            viewModel.onStart()
            assertEquals(
                CityWeatherViewModel.CityContent.Error(DomainError.Network.NoInternet),
                viewModel.state.value.content,
            )
            assertTrue(viewModel.state.value.locationChecked)
            assertTrue(viewModel.state.value.permissionsGranted)
            assertFalse(viewModel.state.value.showFab)
            assertFalse(viewModel.state.value.isOffline)
            assertEquals(DayBaselinePalette, viewModel.state.value.palette)
            assertEquals(1, cityWeatherRepository.listOfCitiesAccessCount)
            assertTrue(cityWeatherRepository.loadCurrentWeatherCalls.isEmpty())

            networkMonitor.isOnlineFlow.value = true
            cityWeatherRepository.loadCurrentWeatherResult = Result.Error(DomainError.Network.Timeout)
            viewModel.onRefresh()
            assertEquals(
                CityWeatherViewModel.CityContent.Error(DomainError.Network.Timeout),
                viewModel.state.value.content,
            )
            assertTrue(viewModel.state.value.locationChecked)
            assertTrue(viewModel.state.value.permissionsGranted)
            assertFalse(viewModel.state.value.showFab)
            assertFalse(viewModel.state.value.isOffline)
            assertEquals(2, cityWeatherRepository.listOfCitiesAccessCount)
            assertEquals(1, cityWeatherRepository.loadCurrentWeatherCalls.size)

            val cachedCity = CityWeatherDomain(
                name = "Barcelona",
                justAdded = true,
                weatherConditionId = 800,
                temperature = 22.0,
                temperatureMin = 18.0,
                temperatureMax = 25.0,
                pressure = 1012,
                lastUpdatedEpochMillis = 1_700_040_000_000L,
            )
            cityWeatherRepository.setCities(listOf(cachedCity))
            cityWeatherRepository.loadCurrentWeatherResult = Result.Error(DomainError.Network.Unauthorized)
            viewModel.onRefresh()
            assertEquals(
                CityWeatherViewModel.CityContent.Error(DomainError.Network.Unauthorized),
                viewModel.state.value.content,
            )
            assertFalse(viewModel.state.value.showFab)
            assertFalse(viewModel.state.value.isOffline)
            assertEquals(2, cityWeatherRepository.listOfCitiesAccessCount)
            assertEquals(2, cityWeatherRepository.loadCurrentWeatherCalls.size)
        }
}
