package com.martorell.albert.meteomartocompose.ui.screens.favorites

import androidx.lifecycle.SavedStateHandle
import com.martorell.albert.meteomartocompose.domain.cityweather.CityWeatherDomain
import com.martorell.albert.meteomartocompose.domain.model.DomainError
import com.martorell.albert.meteomartocompose.testutil.MainDispatcherRule
import com.martorell.albert.meteomartocompose.testutil.fakes.FakeCityWeatherRepository
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.SunnyPalette
import com.martorell.albert.meteomartocompose.ui.mappers.CityForecastUiMapper
import com.martorell.albert.meteomartocompose.usecases.cityweather.GetAllCitiesUseCase
import com.martorell.albert.meteomartocompose.usecases.favorites.RemoveCityAsFavoriteUseCase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class FavoritesViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val cityWeatherRepository = FakeCityWeatherRepository(streamCitiesContinuously = true)
    private val cityForecastUiMapper = CityForecastUiMapper()

    @Test
    fun `passive state before collection filters favorite cities maps ui models and handles empty state`() = runTest {
        val barcelona = CityWeatherDomain(
            name = "Barcelona",
            favorite = true,
            temperature = 24.5,
            temperatureMin = 19.0,
            temperatureMax = 27.0,
            pressure = 1015,
            weatherDescription = "Clear sky",
            weatherConditionId = 800,
            isNight = false,
        )
        val madrid = CityWeatherDomain(
            name = "Madrid",
            favorite = false,
            temperature = 22.0,
            temperatureMin = 18.0,
            temperatureMax = 28.0,
            pressure = 1010,
        )
        cityWeatherRepository.setCities(listOf(barcelona, madrid))

        val viewModel = createViewModel()

        assertTrue(viewModel.state.value.content is FavoritesViewModel.FavoritesContent.Initial)
        assertTrue(viewModel.state.value.isLoading)
        assertNull(viewModel.state.value.pendingDeleteCityName)
        assertEquals(0, cityWeatherRepository.listOfCitiesAccessCount)

        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.state.collect()
        }

        assertEquals(1, cityWeatherRepository.listOfCitiesAccessCount)
        assertFalse(viewModel.state.value.isLoading)
        val success = viewModel.state.value.content as FavoritesViewModel.FavoritesContent.Success
        assertEquals(listOf("Barcelona"), success.cities.map { it.cityName })
        assertEquals("Clear sky", success.cities.single().weatherDescription)
        assertFalse(success.cities.single().isHighTempAlertActive)
        assertEquals(SunnyPalette, success.cities.single().palette)

        cityWeatherRepository.setCities(listOf(madrid))

        assertTrue(viewModel.state.value.content is FavoritesViewModel.FavoritesContent.Empty)
        assertFalse(viewModel.state.value.isLoading)

        collectJob.cancel()
    }

    @Test
    fun `delete target persists across process death reconciles stale targets and cleans SavedStateHandle on dismiss or confirm`() = runTest {
        val barcelona = CityWeatherDomain(
            name = "Barcelona",
            favorite = true,
            temperature = 20.0,
            temperatureMin = 15.0,
            temperatureMax = 25.0,
            pressure = 1012,
        )
        val london = CityWeatherDomain(
            name = "London",
            favorite = true,
            temperature = 14.0,
            temperatureMin = 11.0,
            temperatureMax = 16.0,
            pressure = 1008,
        )
        cityWeatherRepository.setCities(listOf(barcelona, london))

        val originalHandle = SavedStateHandle()
        val originalViewModel = createViewModel(originalHandle)
        val firstCollectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            originalViewModel.state.collect()
        }

        originalViewModel.onDeleteCityRequested("   ")
        assertNull(originalViewModel.state.value.pendingDeleteCityName)
        assertTrue(originalHandle.keys().isEmpty())

        originalViewModel.onDeleteCityRequested("  Barcelona  ")
        assertEquals("Barcelona", originalViewModel.state.value.pendingDeleteCityName)
        assertTrue(originalHandle.keys().isNotEmpty())
        firstCollectJob.cancel()

        val restoredHandle = SavedStateHandle(
            originalHandle.keys().associateWith { key -> originalHandle.get<Any?>(key) },
        )
        val restoredViewModel = createViewModel(restoredHandle)
        assertEquals("Barcelona", restoredViewModel.state.value.pendingDeleteCityName)

        val secondCollectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            restoredViewModel.state.collect()
        }
        assertEquals("Barcelona", restoredViewModel.state.value.pendingDeleteCityName)

        restoredViewModel.onDeleteDialogDismissed()
        assertNull(restoredViewModel.state.value.pendingDeleteCityName)
        assertTrue(restoredHandle.keys().isEmpty())

        restoredViewModel.onDeleteCityRequested("Barcelona")
        restoredViewModel.onConfirmDeleteFavorite()
        assertEquals(listOf("Barcelona"), cityWeatherRepository.removedFavoriteCityNames)
        assertNull(restoredViewModel.state.value.pendingDeleteCityName)
        assertTrue(restoredHandle.keys().isEmpty())
        val afterConfirm = restoredViewModel.state.value.content as FavoritesViewModel.FavoritesContent.Success
        assertEquals(listOf("London"), afterConfirm.cities.map { it.cityName })

        restoredViewModel.onDeleteCityRequested("London")
        assertEquals("London", restoredViewModel.state.value.pendingDeleteCityName)

        cityWeatherRepository.setCities(emptyList())
        assertNull(restoredViewModel.state.value.pendingDeleteCityName)
        assertTrue(restoredHandle.keys().isEmpty())
        assertTrue(restoredViewModel.state.value.content is FavoritesViewModel.FavoritesContent.Empty)

        secondCollectJob.cancel()
    }

    @Test
    fun `database stream failure emits DatabaseError and onRetry recovers into Success`() = runTest {
        cityWeatherRepository.listOfCitiesError = IllegalStateException("Room query failed")

        val viewModel = createViewModel()
        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.state.collect()
        }

        assertEquals(1, cityWeatherRepository.listOfCitiesAccessCount)
        assertFalse(viewModel.state.value.isLoading)
        assertEquals(
            FavoritesViewModel.FavoritesContent.Error(DomainError.Local.DatabaseError),
            viewModel.state.value.content,
        )

        cityWeatherRepository.listOfCitiesError = null
        cityWeatherRepository.setCities(
            listOf(
                CityWeatherDomain(
                    name = "Barcelona",
                    favorite = true,
                    temperature = 21.0,
                    temperatureMin = 17.0,
                    temperatureMax = 24.0,
                    pressure = 1013,
                ),
            ),
        )

        viewModel.onRetry()

        assertEquals(2, cityWeatherRepository.listOfCitiesAccessCount)
        assertFalse(viewModel.state.value.isLoading)
        val success = viewModel.state.value.content as FavoritesViewModel.FavoritesContent.Success
        assertEquals(listOf("Barcelona"), success.cities.map { it.cityName })

        collectJob.cancel()
    }

    private fun createViewModel(
        savedStateHandle: SavedStateHandle = SavedStateHandle(),
    ): FavoritesViewModel = FavoritesViewModel(
        savedStateHandle = savedStateHandle,
        getAllCitiesUseCase = GetAllCitiesUseCase(cityWeatherRepository),
        removeCityAsFavoriteUseCase = RemoveCityAsFavoriteUseCase(cityWeatherRepository),
        cityForecastUiMapper = cityForecastUiMapper,
    )
}
