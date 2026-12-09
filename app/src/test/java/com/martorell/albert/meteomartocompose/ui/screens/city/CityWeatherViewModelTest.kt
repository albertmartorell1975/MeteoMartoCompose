package com.martorell.albert.meteomartocompose.ui.screens.city

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.martorell.albert.meteomartocompose.domain.cityweather.CityWeatherDomain
import com.martorell.albert.meteomartocompose.domain.cityweather.CurrentLocationDomain
import com.martorell.albert.meteomartocompose.domain.model.DomainError
import com.martorell.albert.meteomartocompose.domain.model.Result
import com.martorell.albert.meteomartocompose.testutil.MainDispatcherRule
import com.martorell.albert.meteomartocompose.testutil.fakes.FakeAppLogger
import com.martorell.albert.meteomartocompose.testutil.fakes.FakeAuthRepository
import com.martorell.albert.meteomartocompose.testutil.fakes.FakeCityWeatherRepository
import com.martorell.albert.meteomartocompose.testutil.fakes.FakeLocationRepository
import com.martorell.albert.meteomartocompose.testutil.fakes.FakePermissionRepository
import com.martorell.albert.meteomartocompose.testutil.fakes.FakeRemoteConfigRepository
import com.martorell.albert.meteomartocompose.testutil.fakes.FakeSystemService
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.DayBaselinePalette
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.ExtremeAlertPalette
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
import com.martorell.albert.meteomartocompose.usecases.cityweather.LoadCityWeatherByNameUseCase
import com.martorell.albert.meteomartocompose.usecases.cityweather.LogOutUseCase
import com.martorell.albert.meteomartocompose.usecases.cityweather.MarkCityAlertNotifiedUseCase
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

class CityWeatherViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val authRepository = FakeAuthRepository()
    private val cityWeatherRepository = FakeCityWeatherRepository()
    private val locationRepository = FakeLocationRepository()
    private val permissionRepository = FakePermissionRepository()
    private val remoteConfigRepository = FakeRemoteConfigRepository(initialThreshold = 30.0)
    private val systemService = FakeSystemService()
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
            loadCityWeatherByNameUseCase = LoadCityWeatherByNameUseCase(cityWeatherRepository),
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
        ),
        appLogger = appLogger,
        cityForecastUiMapper = cityForecastUiMapper,
    )

    @Test
    fun `current location mode is passive loads idempotently guards in-flight refresh toggles favorite and persists logout dialog across recreation`() =
        runTest {
            val savedStateHandle = SavedStateHandle()
            val barcelona = CityWeatherDomain(
                name = "Barcelona",
                justAdded = true,
                weatherConditionId = 800,
                isNight = false,
                temperature = 25.0,
                temperatureMin = 20.0,
                temperatureMax = 30.0,
                pressure = 1013,
                favorite = false,
            )
            locationRepository.currentLocationResult = Result.Success(CurrentLocationDomain(41.38, 2.17))
            cityWeatherRepository.setCities(listOf(barcelona))

            val viewModel = createViewModel(savedStateHandle)
            assertEquals(CityWeatherViewModel.CityContent.Initial, viewModel.state.value.content)
            assertFalse(viewModel.state.value.isLoading)
            assertFalse(viewModel.state.value.isFavoriteDetail)
            assertEquals(DayBaselinePalette, viewModel.state.value.palette)
            assertEquals(0, locationRepository.loadCurrentLocationCallCount)
            assertEquals(0, cityWeatherRepository.listOfCitiesAccessCount)

            val loadGate = CompletableDeferred<Unit>()
            cityWeatherRepository.onLoadCurrentWeather = { _, _ -> loadGate.await() }

            viewModel.onStart()
            assertTrue(viewModel.state.value.isLoading)
            assertEquals(1, locationRepository.loadCurrentLocationCallCount)
            assertEquals(listOf("41.38" to "2.17"), cityWeatherRepository.loadCurrentWeatherCalls)

            viewModel.onStart()
            viewModel.onRefresh()
            assertEquals(1, locationRepository.loadCurrentLocationCallCount)
            assertEquals(1, cityWeatherRepository.loadCurrentWeatherCalls.size)

            cityWeatherRepository.onLoadCurrentWeather = null
            loadGate.complete(Unit)

            val loadedContent = viewModel.state.value.content as CityWeatherViewModel.CityContent.Success
            assertFalse(viewModel.state.value.isLoading)
            assertEquals("Barcelona", loadedContent.forecast.cityName)
            assertEquals("25.0", loadedContent.forecast.temperature)
            assertEquals(SunnyPalette, loadedContent.forecast.palette)
            assertEquals(SunnyPalette, viewModel.state.value.palette)
            assertTrue(viewModel.state.value.showFab)

            viewModel.onStart()
            assertEquals(1, locationRepository.loadCurrentLocationCallCount)

            assertFalse(viewModel.isCityFavorite())
            viewModel.onFavoriteClicked()
            assertTrue(viewModel.isCityFavorite())
            assertEquals(listOf("Barcelona"), cityWeatherRepository.switchedFavoriteCities.map { it.name })

            permissionRepository.gpsEnabled = false
            viewModel.onRefresh()
            assertEquals(CityWeatherViewModel.CityContent.NeedsLocation, viewModel.state.value.content)
            assertTrue(viewModel.state.value.showGPSDialog)
            assertEquals(DayBaselinePalette, viewModel.state.value.palette)
            assertFalse(viewModel.state.value.showFab)

            permissionRepository.gpsEnabled = true
            viewModel.onRefresh()
            assertTrue(viewModel.state.value.content is CityWeatherViewModel.CityContent.Success)
            assertEquals(2, locationRepository.loadCurrentLocationCallCount)

            viewModel.showLogOutDialog()
            assertTrue(viewModel.state.value.isLogoutDialogVisible)

            val recreated = createViewModel(savedStateHandle)
            assertEquals(CityWeatherViewModel.CityContent.Initial, recreated.state.value.content)
            assertTrue(recreated.state.value.isLogoutDialogVisible)
            assertEquals(2, locationRepository.loadCurrentLocationCallCount)

            recreated.hideLogOutDialog()
            assertFalse(recreated.state.value.isLogoutDialogVisible)
            assertTrue(savedStateHandle.keys().isEmpty())

            recreated.showLogOutDialog()
            assertTrue(recreated.state.value.isLogoutDialogVisible)
            recreated.onLogOutClicked()
            assertFalse(recreated.state.value.isLogoutDialogVisible)
            assertTrue(savedStateHandle.keys().isEmpty())
            assertEquals(1, authRepository.logOutCallCount)
        }

    @Test
    fun `favorite detail mode restores cityName from SavedStateHandle loads dynamic palette without ExtremeAlert and surfaces errors`() =
        runTest {
            val savedStateHandle = SavedStateHandle(mapOf("cityName" to "  Barcelona  "))
            val hotFavorite = CityWeatherDomain(
                name = "Barcelona",
                weatherConditionId = 800,
                isNight = false,
                temperature = 40.0,
                temperatureMin = 30.0,
                temperatureMax = 42.0,
                pressure = 1015,
                favorite = true,
            )
            cityWeatherRepository.loadCityByNameResult = Result.Success(hotFavorite)

            val viewModel = createViewModel(savedStateHandle)
            assertEquals(CityWeatherViewModel.CityContent.Initial, viewModel.state.value.content)
            assertTrue(viewModel.state.value.isFavoriteDetail)
            assertFalse(viewModel.state.value.isLoading)
            assertEquals(DayBaselinePalette, viewModel.state.value.palette)
            assertTrue(cityWeatherRepository.loadCityByNameCalls.isEmpty())
            assertEquals(0, locationRepository.loadCurrentLocationCallCount)
            assertEquals(0, cityWeatherRepository.listOfCitiesAccessCount)

            viewModel.showLogOutDialog()
            assertFalse(viewModel.state.value.isLogoutDialogVisible)
            viewModel.startMonitoring()
            assertEquals(0, cityWeatherRepository.listOfCitiesAccessCount)

            viewModel.onStart()
            val success = viewModel.state.value.content as CityWeatherViewModel.CityContent.Success
            assertEquals(listOf("Barcelona"), cityWeatherRepository.loadCityByNameCalls)
            assertEquals("Barcelona", success.forecast.cityName)
            assertEquals("40.0", success.forecast.temperature)
            assertFalse(success.forecast.isHighTempAlertActive)
            assertFalse(viewModel.state.value.isHighTempAlertActive)
            assertEquals(SunnyPalette, success.forecast.palette)
            assertEquals(SunnyPalette, viewModel.state.value.palette)
            assertFalse(viewModel.state.value.showFab)
            assertEquals(0, locationRepository.loadCurrentLocationCallCount)
            assertEquals(0, cityWeatherRepository.listOfCitiesAccessCount)

            viewModel.onStart()
            assertEquals(1, cityWeatherRepository.loadCityByNameCalls.size)

            cityWeatherRepository.loadCityByNameResult = Result.Error(DomainError.Local.NotFound)
            viewModel.onRefresh()
            assertEquals(
                CityWeatherViewModel.CityContent.Error(DomainError.Local.NotFound),
                viewModel.state.value.content,
            )
            assertEquals(DayBaselinePalette, viewModel.state.value.palette)
            assertFalse(viewModel.state.value.showFab)
            assertEquals(listOf("Barcelona", "Barcelona"), cityWeatherRepository.loadCityByNameCalls)

            cityWeatherRepository.loadCityByNameResult = Result.Success(hotFavorite)
            val restored = createViewModel(savedStateHandle)
            assertTrue(restored.state.value.isFavoriteDetail)
            assertEquals(CityWeatherViewModel.CityContent.Initial, restored.state.value.content)

            restored.onStart()
            val restoredSuccess = restored.state.value.content as CityWeatherViewModel.CityContent.Success
            assertEquals("Barcelona", restoredSuccess.forecast.cityName)
            assertEquals(SunnyPalette, restoredSuccess.forecast.palette)
            assertFalse(restoredSuccess.forecast.isHighTempAlertActive)
            assertEquals(3, cityWeatherRepository.loadCityByNameCalls.size)
        }

    @Test
    fun `startMonitoring updates ExtremeAlert palette atomically on current location marks city notified and logs threshold`() =
        runTest {
            cityWeatherRepository.streamCitiesContinuously = true
            val hotCity = CityWeatherDomain(
                name = "Barcelona",
                justAdded = true,
                weatherConditionId = 800,
                isNight = false,
                temperature = 35.0,
                temperatureMin = 28.0,
                temperatureMax = 37.0,
                pressure = 1012,
                isAlertNotified = false,
            )
            cityWeatherRepository.setCities(listOf(hotCity))
            val viewModel = createViewModel()

            viewModel.events.test {
                viewModel.onStart()

                val event = awaitItem()
                assertTrue(event.showAlert)
                assertEquals("Barcelona", event.cityName)
                assertEquals(35.0, event.currentTemperature, 0.0)
                assertTrue(viewModel.state.value.isHighTempAlertActive)

                val alertSuccess = viewModel.state.value.content as CityWeatherViewModel.CityContent.Success
                assertTrue(alertSuccess.forecast.isHighTempAlertActive)
                assertEquals(ExtremeAlertPalette, alertSuccess.forecast.palette)
                assertEquals(ExtremeAlertPalette, viewModel.state.value.palette)
                assertEquals(listOf("Barcelona" to true), cityWeatherRepository.updatedAlertStatuses)
                assertTrue(
                    appLogger.debugLogs.contains(
                        FakeAppLogger.LogEntry(
                            tag = "TempAlert",
                            message = "Current Temperature: 35.0°C  High Alert Threshold: 30.0°C",
                        ),
                    ),
                )

                val accessCountBeforeDuplicateStart = cityWeatherRepository.listOfCitiesAccessCount
                viewModel.startMonitoring()
                assertEquals(accessCountBeforeDuplicateStart, cityWeatherRepository.listOfCitiesAccessCount)

                cityWeatherRepository.setCities(
                    listOf(
                        hotCity.copy(
                            temperature = 30.0,
                            isAlertNotified = true,
                        ),
                    ),
                )

                assertFalse(viewModel.state.value.isHighTempAlertActive)
                val recoveredSuccess = viewModel.state.value.content as CityWeatherViewModel.CityContent.Success
                assertFalse(recoveredSuccess.forecast.isHighTempAlertActive)
                assertEquals(SunnyPalette, recoveredSuccess.forecast.palette)
                assertEquals(SunnyPalette, viewModel.state.value.palette)
                assertEquals("Barcelona" to false, cityWeatherRepository.updatedAlertStatuses.last())
                expectNoEvents()
            }
        }
}
