package com.martorell.albert.meteomartocompose.ui.screens.favorites

import androidx.lifecycle.SavedStateHandle
import com.martorell.albert.meteomartocompose.domain.cityweather.CityWeatherDomain
import com.martorell.albert.meteomartocompose.domain.model.DomainError
import com.martorell.albert.meteomartocompose.domain.model.Result
import com.martorell.albert.meteomartocompose.testutil.MainDispatcherRule
import com.martorell.albert.meteomartocompose.testutil.fakes.FakeCityWeatherRepository
import com.martorell.albert.meteomartocompose.testutil.fakes.FakeNetworkMonitor
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.DayBaselinePalette
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.SunnyPalette
import com.martorell.albert.meteomartocompose.ui.mappers.CityForecastUiMapper
import com.martorell.albert.meteomartocompose.usecases.cityweather.LoadCityWeatherByNameUseCase
import com.martorell.albert.meteomartocompose.usecases.cityweather.ObserveNetworkConnectivityUseCase
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.util.Locale

class FavoritesDetailViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val cityWeatherRepository = FakeCityWeatherRepository()
    private val networkMonitor = FakeNetworkMonitor(initialOnline = true)
    private val cityForecastUiMapper = CityForecastUiMapper()

    private fun createViewModel(
        savedStateHandle: SavedStateHandle,
    ): FavoritesDetailViewModel = FavoritesDetailViewModel(
        savedStateHandle = savedStateHandle,
        loadCityWeatherByNameUseCase = LoadCityWeatherByNameUseCase(cityWeatherRepository),
        observeNetworkConnectivityUseCase = ObserveNetworkConnectivityUseCase(networkMonitor),
        cityForecastUiMapper = cityForecastUiMapper,
    )

    @Test
    fun `favorites detail is passive trims SavedStateHandle cityName resolves dynamic palette without ExtremeAlert re-formats on locale change and restores cold`() =
        runTest {
            val previousLocale = Locale.getDefault()
            Locale.setDefault(Locale.US)
            try {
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
                assertEquals(FavoritesDetailViewModel.DetailContent.Initial, viewModel.state.value.content)
                assertFalse(viewModel.state.value.isLoading)
                assertEquals(DayBaselinePalette, viewModel.state.value.palette)
                assertTrue(cityWeatherRepository.loadCityByNameCalls.isEmpty())

                viewModel.onStart()
                val success = viewModel.state.value.content as FavoritesDetailViewModel.DetailContent.Success
                assertFalse(viewModel.state.value.isLoading)
                assertEquals(listOf("Barcelona"), cityWeatherRepository.loadCityByNameCalls)
                assertEquals("Barcelona", success.forecast.cityName)
                assertEquals("40.0", success.forecast.temperature)
                assertFalse(success.forecast.isHighTempAlertActive)
                assertEquals(SunnyPalette, success.forecast.palette)
                assertEquals(SunnyPalette, viewModel.state.value.palette)

                viewModel.onStart()
                assertEquals(1, cityWeatherRepository.loadCityByNameCalls.size)

                Locale.setDefault(Locale.forLanguageTag("ca-ES"))
                viewModel.onStart()
                val remapped = viewModel.state.value.content as FavoritesDetailViewModel.DetailContent.Success
                assertEquals("40,0", remapped.forecast.temperature)
                assertEquals(1, cityWeatherRepository.loadCityByNameCalls.size)

                viewModel.onRefresh()
                assertEquals(listOf("Barcelona", "Barcelona"), cityWeatherRepository.loadCityByNameCalls)

                val restored = createViewModel(savedStateHandle)
                assertEquals(FavoritesDetailViewModel.DetailContent.Initial, restored.state.value.content)
                restored.onStart()
                val restoredSuccess = restored.state.value.content as FavoritesDetailViewModel.DetailContent.Success
                assertEquals("Barcelona", restoredSuccess.forecast.cityName)
                assertEquals(SunnyPalette, restoredSuccess.forecast.palette)
                assertFalse(restoredSuccess.forecast.isHighTempAlertActive)
                assertEquals(3, cityWeatherRepository.loadCityByNameCalls.size)
            } finally {
                Locale.setDefault(previousLocale)
            }
        }

    @Test
    fun `favorites detail emits Error under DayBaselinePalette for blank cityName or NotFound`() =
        runTest {
            val blankViewModel = createViewModel(SavedStateHandle(mapOf("cityName" to "   ")))
            blankViewModel.onStart()
            assertEquals(
                FavoritesDetailViewModel.DetailContent.Error(DomainError.Local.NotFound),
                blankViewModel.state.value.content,
            )
            assertEquals(DayBaselinePalette, blankViewModel.state.value.palette)
            assertFalse(blankViewModel.state.value.isLoading)
            assertTrue(cityWeatherRepository.loadCityByNameCalls.isEmpty())

            cityWeatherRepository.loadCityByNameResult = Result.Error(DomainError.Local.NotFound)
            val missingViewModel = createViewModel(SavedStateHandle(mapOf("cityName" to "Madrid")))
            missingViewModel.onStart()
            assertEquals(
                FavoritesDetailViewModel.DetailContent.Error(DomainError.Local.NotFound),
                missingViewModel.state.value.content,
            )
            assertEquals(DayBaselinePalette, missingViewModel.state.value.palette)
            assertFalse(missingViewModel.state.value.isLoading)
            assertEquals(listOf("Madrid"), cityWeatherRepository.loadCityByNameCalls)
        }

    @Test
    fun `favorites detail observes connectivity passively toggles offline staleness state and restores across recreation`() =
        runTest {
            val savedStateHandle = SavedStateHandle(mapOf("cityName" to "Barcelona"))
            val cachedFavorite = CityWeatherDomain(
                name = "Barcelona",
                weatherConditionId = 800,
                isNight = false,
                temperature = 23.0,
                temperatureMin = 18.0,
                temperatureMax = 26.0,
                pressure = 1014,
                favorite = true,
                lastUpdatedEpochMillis = 1_700_040_000_000L,
            )
            cityWeatherRepository.loadCityByNameResult = Result.Success(cachedFavorite)

            val viewModel = createViewModel(savedStateHandle)
            assertEquals(0, networkMonitor.observeAccessCount)
            assertFalse(viewModel.state.value.isOffline)

            viewModel.onStart()
            assertEquals(1, networkMonitor.observeAccessCount)
            val success = viewModel.state.value.content as FavoritesDetailViewModel.DetailContent.Success
            assertNotNull(success.forecast.lastUpdatedTimestamp)
            assertFalse(viewModel.state.value.isOffline)

            networkMonitor.isOnlineFlow.value = false
            assertTrue(viewModel.state.value.isOffline)

            networkMonitor.isOnlineFlow.value = true
            assertFalse(viewModel.state.value.isOffline)

            networkMonitor.isOnlineFlow.value = false
            val restored = createViewModel(savedStateHandle)
            assertEquals(1, networkMonitor.observeAccessCount)
            restored.onStart()
            assertEquals(2, networkMonitor.observeAccessCount)
            val restoredSuccess = restored.state.value.content as FavoritesDetailViewModel.DetailContent.Success
            assertEquals("Barcelona", restoredSuccess.forecast.cityName)
            assertNotNull(restoredSuccess.forecast.lastUpdatedTimestamp)
            assertTrue(restored.state.value.isOffline)
        }
}
