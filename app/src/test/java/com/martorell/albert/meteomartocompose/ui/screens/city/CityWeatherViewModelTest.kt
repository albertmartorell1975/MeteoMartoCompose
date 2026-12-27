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
import com.martorell.albert.meteomartocompose.testutil.fakes.FakeNetworkMonitor
import com.martorell.albert.meteomartocompose.testutil.fakes.FakePermissionRepository
import com.martorell.albert.meteomartocompose.testutil.fakes.FakeRemoteConfigRepository
import com.martorell.albert.meteomartocompose.testutil.fakes.FakeSystemService
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.DayBaselinePalette
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.ExtremeAlertPalette
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.NightPalette
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.SunnyPalette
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

class CityWeatherViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val authRepository = FakeAuthRepository()
    private val cityWeatherRepository = FakeCityWeatherRepository()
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
    fun `current location mode is passive preserves loading across Room emissions recovers from GPS and persists logout dialog`() =
        runTest {
            cityWeatherRepository.streamCitiesContinuously = true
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
            assertFalse(viewModel.state.value.isNight)
            assertEquals(DayBaselinePalette, viewModel.state.value.palette)
            assertEquals(0, locationRepository.loadCurrentLocationCallCount)
            assertEquals(0, cityWeatherRepository.listOfCitiesAccessCount)

            val initialLoadGate = CompletableDeferred<Unit>()
            cityWeatherRepository.onLoadCurrentWeather = { _, _ -> initialLoadGate.await() }

            viewModel.onStart()
            assertFalse(viewModel.state.value.isLoading)
            assertTrue(viewModel.state.value.isRefreshing)
            val cachedMidFlight = viewModel.state.value.content as CityWeatherViewModel.CityContent.Success
            assertEquals("Barcelona", cachedMidFlight.forecast.cityName)
            assertEquals(formatDefault(25.0), cachedMidFlight.forecast.temperature)
            assertEquals(SunnyPalette, cachedMidFlight.forecast.palette)
            assertEquals(1, locationRepository.loadCurrentLocationCallCount)
            assertEquals(listOf("41.38" to "2.17"), cityWeatherRepository.loadCurrentWeatherCalls)

            viewModel.onStart()
            viewModel.onRefresh()
            assertEquals(1, locationRepository.loadCurrentLocationCallCount)
            assertEquals(1, cityWeatherRepository.loadCurrentWeatherCalls.size)

            cityWeatherRepository.onLoadCurrentWeather = null
            initialLoadGate.complete(Unit)

            val loadedContent = viewModel.state.value.content as CityWeatherViewModel.CityContent.Success
            assertFalse(viewModel.state.value.isLoading)
            assertFalse(viewModel.state.value.isRefreshing)
            assertEquals("Barcelona", loadedContent.forecast.cityName)
            assertEquals(formatDefault(25.0), loadedContent.forecast.temperature)
            assertEquals(SunnyPalette, loadedContent.forecast.palette)
            assertEquals(SunnyPalette, viewModel.state.value.palette)
            assertFalse(viewModel.state.value.isNight)
            assertTrue(viewModel.state.value.showFab)

            viewModel.onStart()
            assertEquals(1, locationRepository.loadCurrentLocationCallCount)

            val refreshGate = CompletableDeferred<Unit>()
            cityWeatherRepository.onLoadCurrentWeather = { _, _ -> refreshGate.await() }
            viewModel.onRefresh()
            assertTrue(viewModel.state.value.isLoading)

            cityWeatherRepository.setCities(listOf(barcelona.copy(temperature = 26.5)))
            assertTrue(viewModel.state.value.isLoading)
            val refreshedMidFlight = viewModel.state.value.content as CityWeatherViewModel.CityContent.Success
            assertEquals(formatDefault(26.5), refreshedMidFlight.forecast.temperature)

            cityWeatherRepository.onLoadCurrentWeather = null
            refreshGate.complete(Unit)
            assertFalse(viewModel.state.value.isLoading)

            cityWeatherRepository.setCities(listOf(barcelona.copy(justAdded = false)))
            assertFalse(viewModel.state.value.showFab)
            cityWeatherRepository.setCities(listOf(barcelona))
            assertTrue(viewModel.state.value.showFab)

            permissionRepository.gpsEnabled = false
            viewModel.onRefresh()
            assertEquals(CityWeatherViewModel.CityContent.NeedsLocation, viewModel.state.value.content)
            assertTrue(viewModel.state.value.showGPSDialog)
            assertEquals(DayBaselinePalette, viewModel.state.value.palette)
            assertFalse(viewModel.state.value.isNight)
            assertFalse(viewModel.state.value.showFab)

            permissionRepository.gpsEnabled = true
            locationRepository.currentLocationResult = Result.Error(DomainError.Location.Unavailable)
            viewModel.onRefresh()
            assertEquals(
                CityWeatherViewModel.CityContent.Error(DomainError.Location.Unavailable),
                viewModel.state.value.content,
            )
            assertFalse(viewModel.state.value.showGPSDialog)
            assertTrue(viewModel.state.value.permissionsGranted)
            assertTrue(viewModel.state.value.locationChecked)
            assertFalse(viewModel.state.value.showFab)
            assertEquals(DayBaselinePalette, viewModel.state.value.palette)
            assertFalse(viewModel.state.value.isNight)

            locationRepository.currentLocationResult = Result.Error(DomainError.Location.Disabled)
            viewModel.onRefresh()
            assertEquals(CityWeatherViewModel.CityContent.NeedsLocation, viewModel.state.value.content)
            assertTrue(viewModel.state.value.showGPSDialog)
            assertTrue(viewModel.state.value.permissionsGranted)
            assertTrue(viewModel.state.value.locationChecked)
            assertFalse(viewModel.state.value.showFab)

            locationRepository.currentLocationResult = Result.Error(DomainError.Location.PermissionDenied)
            viewModel.onRefresh()
            assertEquals(CityWeatherViewModel.CityContent.NeedsLocation, viewModel.state.value.content)
            assertFalse(viewModel.state.value.showGPSDialog)
            assertFalse(viewModel.state.value.permissionsGranted)
            assertTrue(viewModel.state.value.locationChecked)
            assertFalse(viewModel.state.value.showFab)

            locationRepository.currentLocationResult = Result.Success(CurrentLocationDomain(41.38, 2.17))
            viewModel.onRefresh()
            assertTrue(viewModel.state.value.content is CityWeatherViewModel.CityContent.Success)
            assertFalse(viewModel.state.value.showGPSDialog)
            assertTrue(viewModel.state.value.showFab)
            assertEquals(6, locationRepository.loadCurrentLocationCallCount)

            viewModel.showLogOutDialog()
            assertTrue(viewModel.state.value.isLogoutDialogVisible)

            val recreated = createViewModel(savedStateHandle)
            assertEquals(CityWeatherViewModel.CityContent.Initial, recreated.state.value.content)
            assertTrue(recreated.state.value.isLogoutDialogVisible)
            assertFalse(recreated.state.value.isNight)
            assertEquals(6, locationRepository.loadCurrentLocationCallCount)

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
    fun `onFavoriteClicked preserves newer Room telemetry across suspension and is ignored while loadJob is active`() =
        runTest {
            cityWeatherRepository.streamCitiesContinuously = true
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
            cityWeatherRepository.setCities(listOf(barcelona))

            val viewModel = createViewModel()
            viewModel.onStart()
            val initialSuccess = viewModel.state.value.content as CityWeatherViewModel.CityContent.Success
            assertFalse(initialSuccess.forecast.isFavorite)

            val favoriteGate = CompletableDeferred<Unit>()
            cityWeatherRepository.onUpdateFavorite = { favoriteGate.await() }

            viewModel.onFavoriteClicked()
            assertEquals(listOf("Barcelona"), cityWeatherRepository.switchedFavoriteCities.map { it.name })

            cityWeatherRepository.setCities(listOf(barcelona.copy(temperature = 29.0, favorite = false)))
            val midToggleSuccess = viewModel.state.value.content as CityWeatherViewModel.CityContent.Success
            assertEquals(formatDefault(29.0), midToggleSuccess.forecast.temperature)
            assertFalse(midToggleSuccess.forecast.isFavorite)

            cityWeatherRepository.onUpdateFavorite = null
            favoriteGate.complete(Unit)

            val postToggleSuccess = viewModel.state.value.content as CityWeatherViewModel.CityContent.Success
            assertEquals(formatDefault(29.0), postToggleSuccess.forecast.temperature)
            assertTrue(postToggleSuccess.forecast.isFavorite)

            val loadGate = CompletableDeferred<Unit>()
            cityWeatherRepository.onLoadCurrentWeather = { _, _ -> loadGate.await() }

            viewModel.onRefresh()
            assertTrue(viewModel.state.value.isLoading)
            viewModel.onFavoriteClicked()
            assertEquals(1, cityWeatherRepository.switchedFavoriteCities.size)
            val loadingSuccess = viewModel.state.value.content as CityWeatherViewModel.CityContent.Success
            assertTrue(loadingSuccess.forecast.isFavorite)

            cityWeatherRepository.onLoadCurrentWeather = null
            loadGate.complete(Unit)
            assertFalse(viewModel.state.value.isLoading)
        }

    @Test
    fun `startMonitoring activates after load defers notified until delivery drains stale events and resets`() =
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
            val savedStateHandle = SavedStateHandle()
            val viewModel = createViewModel(savedStateHandle)

            permissionRepository.gpsEnabled = false
            viewModel.onStart()
            assertEquals(CityWeatherViewModel.CityContent.NeedsLocation, viewModel.state.value.content)
            assertFalse(viewModel.state.value.isHighTempAlertActive)
            assertFalse(viewModel.state.value.isNight)
            assertTrue(cityWeatherRepository.updatedAlertStatuses.isEmpty())
            assertTrue(appLogger.debugLogs.isEmpty())
            assertEquals(0, cityWeatherRepository.listOfCitiesAccessCount)

            permissionRepository.gpsEnabled = true
            val loadGate = CompletableDeferred<Unit>()
            cityWeatherRepository.onLoadCurrentWeather = { _, _ -> loadGate.await() }

            viewModel.onRefresh()
            assertTrue(viewModel.state.value.isLoading)
            assertFalse(viewModel.state.value.isHighTempAlertActive)
            assertTrue(cityWeatherRepository.updatedAlertStatuses.isEmpty())
            assertTrue(appLogger.debugLogs.isEmpty())
            assertEquals(0, cityWeatherRepository.listOfCitiesAccessCount)

            cityWeatherRepository.onLoadCurrentWeather = null
            loadGate.complete(Unit)

            assertTrue(viewModel.state.value.isHighTempAlertActive)
            val bufferedAlertSuccess = viewModel.state.value.content as CityWeatherViewModel.CityContent.Success
            assertTrue(bufferedAlertSuccess.forecast.isHighTempAlertActive)
            assertEquals(ExtremeAlertPalette, bufferedAlertSuccess.forecast.palette)
            assertEquals(ExtremeAlertPalette, viewModel.state.value.palette)
            assertFalse(viewModel.state.value.isNight)
            assertTrue(cityWeatherRepository.updatedAlertStatuses.isEmpty())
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
                        isAlertNotified = false,
                    ),
                ),
            )
            assertFalse(viewModel.state.value.isHighTempAlertActive)
            assertEquals(listOf("Barcelona" to false), cityWeatherRepository.updatedAlertStatuses)

            viewModel.events.test {
                expectNoEvents()

                cityWeatherRepository.setCities(
                    listOf(
                        hotCity.copy(
                            isNight = true,
                            temperature = 36.0,
                            isAlertNotified = false,
                        ),
                    ),
                )

                val event = awaitItem()
                assertTrue(event.showAlert)
                assertEquals("Barcelona", event.cityName)
                assertEquals(36.0, event.currentTemperature, 0.0)
                assertTrue(viewModel.state.value.isHighTempAlertActive)

                val alertSuccess = viewModel.state.value.content as CityWeatherViewModel.CityContent.Success
                assertTrue(alertSuccess.forecast.isHighTempAlertActive)
                assertTrue(alertSuccess.forecast.isNight)
                assertTrue(viewModel.state.value.isNight)
                assertEquals(ExtremeAlertPalette, alertSuccess.forecast.palette)
                assertEquals(ExtremeAlertPalette, viewModel.state.value.palette)
                assertEquals(listOf("Barcelona" to false), cityWeatherRepository.updatedAlertStatuses)

                val recreatedNightAlert = createViewModel(savedStateHandle)
                assertEquals(CityWeatherViewModel.CityContent.Initial, recreatedNightAlert.state.value.content)
                assertEquals(NightPalette, recreatedNightAlert.state.value.palette)
                assertTrue(recreatedNightAlert.state.value.isNight)

                viewModel.onHighTempAlertDelivered(event.cityName)
                assertEquals(
                    listOf("Barcelona" to false, "Barcelona" to true),
                    cityWeatherRepository.updatedAlertStatuses,
                )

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
                assertFalse(recoveredSuccess.forecast.isNight)
                assertFalse(viewModel.state.value.isNight)
                assertEquals(SunnyPalette, recoveredSuccess.forecast.palette)
                assertEquals(SunnyPalette, viewModel.state.value.palette)
                assertEquals("Barcelona" to false, cityWeatherRepository.updatedAlertStatuses.last())
                assertFalse(createViewModel(savedStateHandle).state.value.isNight)
                assertTrue(savedStateHandle.keys().isEmpty())
                expectNoEvents()
            }

            cityWeatherRepository.setCities(
                listOf(
                    hotCity.copy(
                        isNight = true,
                        temperature = 25.0,
                        isAlertNotified = true,
                    ),
                ),
            )
            assertTrue(viewModel.state.value.isNight)
            assertTrue(createViewModel(savedStateHandle).state.value.isNight)
            viewModel.onLogOutClicked()
            assertEquals(CityWeatherViewModel.CityContent.Initial, viewModel.state.value.content)
            assertFalse(viewModel.state.value.isNight)
            assertFalse(createViewModel(savedStateHandle).state.value.isNight)
            assertTrue(savedStateHandle.keys().isEmpty())

            cityWeatherRepository.setCities(
                listOf(
                    hotCity.copy(
                        isNight = true,
                        temperature = 24.0,
                        isAlertNotified = true,
                    ),
                ),
            )
            assertFalse(createViewModel(savedStateHandle).state.value.isNight)
            viewModel.onStart()
            assertTrue(createViewModel(savedStateHandle).state.value.isNight)
            permissionRepository.gpsEnabled = false
            viewModel.onRefresh()
            assertEquals(CityWeatherViewModel.CityContent.NeedsLocation, viewModel.state.value.content)
            assertFalse(viewModel.state.value.isNight)
            assertFalse(createViewModel(savedStateHandle).state.value.isNight)
            assertTrue(savedStateHandle.keys().isEmpty())
        }
}
