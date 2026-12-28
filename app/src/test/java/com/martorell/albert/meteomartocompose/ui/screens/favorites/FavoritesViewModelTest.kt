package com.martorell.albert.meteomartocompose.ui.screens.favorites

import androidx.lifecycle.SavedStateHandle
import com.martorell.albert.meteomartocompose.data.city.repositories.CityWeatherRepository
import com.martorell.albert.meteomartocompose.domain.cityweather.CityWeatherDomain
import com.martorell.albert.meteomartocompose.domain.model.DomainError
import com.martorell.albert.meteomartocompose.testutil.MainDispatcherRule
import com.martorell.albert.meteomartocompose.testutil.fakes.FakeCityWeatherRepository
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.SunnyPalette
import com.martorell.albert.meteomartocompose.ui.mappers.CityForecastUiMapper
import com.martorell.albert.meteomartocompose.usecases.cityweather.GetAllCitiesUseCase
import com.martorell.albert.meteomartocompose.usecases.favorites.RemoveCityAsFavoriteUseCase
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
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
        val blankFavorite = CityWeatherDomain(
            name = "   ",
            favorite = true,
            temperature = 19.0,
            temperatureMin = 15.0,
            temperatureMax = 23.0,
            pressure = 1011,
        )
        cityWeatherRepository.setCities(listOf(barcelona, madrid, blankFavorite))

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
        assertEquals(listOf("Barcelona"), success.cities.map { it.cityKey })
        assertEquals(listOf("Barcelona"), success.cities.map { it.forecast.cityName })
        assertEquals("Clear sky", success.cities.single().forecast.weatherDescription)
        assertFalse(success.cities.single().forecast.isHighTempAlertActive)
        assertEquals(SunnyPalette, success.cities.single().forecast.palette)

        cityWeatherRepository.setCities(listOf(madrid, blankFavorite))

        assertTrue(viewModel.state.value.content is FavoritesViewModel.FavoritesContent.Empty)
        assertFalse(viewModel.state.value.isLoading)

        collectJob.cancel()
    }

    @Test
    fun `delete target preserves exact key across process death dismisses before first emission reconciles stale targets and cleans SavedStateHandle`() = runTest {
        val barcelona = CityWeatherDomain(
            name = " Barcelona ",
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

        val initialSuccess = originalViewModel.state.value.content as FavoritesViewModel.FavoritesContent.Success
        val barcelonaItem = initialSuccess.cities.first()
        assertEquals(" Barcelona ", barcelonaItem.cityKey)
        assertEquals("Barcelona", barcelonaItem.forecast.cityName)

        originalViewModel.onDeleteCityRequested("   ")
        assertNull(originalViewModel.state.value.pendingDeleteCityName)
        assertTrue(originalHandle.keys().isEmpty())
        val blankSeededViewModel = createViewModel(
            SavedStateHandle(mapOf("favorites_pending_delete_city" to "   ")),
        )
        assertNull(blankSeededViewModel.state.value.pendingDeleteCityName)

        originalViewModel.onDeleteCityRequested(barcelonaItem.cityKey)
        assertEquals("Barcelona", originalViewModel.state.value.pendingDeleteCityName)
        assertTrue(originalHandle.keys().isNotEmpty())
        firstCollectJob.cancel()

        val restoredHandle = SavedStateHandle(
            originalHandle.keys().associateWith { key -> originalHandle.get<Any?>(key) },
        )
        val pendingEmission = CompletableDeferred<Unit>()
        val gatedRepository = object : CityWeatherRepository by cityWeatherRepository {
            override val listOfCities: Flow<List<CityWeatherDomain>>
                get() {
                    val upstream = cityWeatherRepository.listOfCities
                    return flow {
                        pendingEmission.await()
                        emitAll(upstream)
                    }
                }
        }
        val restoredViewModel = createViewModel(restoredHandle, repository = gatedRepository)
        assertEquals(" Barcelona ", restoredViewModel.state.value.pendingDeleteCityName)

        val secondCollectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            restoredViewModel.state.collect()
        }
        assertTrue(restoredViewModel.state.value.content is FavoritesViewModel.FavoritesContent.Initial)
        assertTrue(restoredViewModel.state.value.isLoading)
        assertEquals(" Barcelona ", restoredViewModel.state.value.pendingDeleteCityName)

        pendingEmission.complete(Unit)
        assertFalse(restoredViewModel.state.value.isLoading)
        val loaded = restoredViewModel.state.value.content as FavoritesViewModel.FavoritesContent.Success
        assertEquals(listOf(" Barcelona ", "London"), loaded.cities.map { it.cityKey })
        assertEquals(listOf("Barcelona", "London"), loaded.cities.map { it.forecast.cityName })
        assertEquals("Barcelona", restoredViewModel.state.value.pendingDeleteCityName)
        assertTrue(restoredHandle.keys().isNotEmpty())

        restoredViewModel.onConfirmDeleteFavorite()
        assertEquals(listOf(" Barcelona "), cityWeatherRepository.removedFavoriteCityNames)
        assertNull(restoredViewModel.state.value.pendingDeleteCityName)
        assertTrue(restoredHandle.keys().isEmpty())
        val afterConfirm = restoredViewModel.state.value.content as FavoritesViewModel.FavoritesContent.Success
        assertEquals(listOf("London"), afterConfirm.cities.map { it.cityKey })

        restoredViewModel.onDeleteCityRequested("London")
        assertEquals("London", restoredViewModel.state.value.pendingDeleteCityName)

        val dismissHandle = SavedStateHandle(
            restoredHandle.keys().associateWith { key -> restoredHandle.get<Any?>(key) },
        )
        val dismissGate = CompletableDeferred<Unit>()
        val dismissGatedRepository = object : CityWeatherRepository by cityWeatherRepository {
            override val listOfCities: Flow<List<CityWeatherDomain>>
                get() {
                    val upstream = cityWeatherRepository.listOfCities
                    return flow {
                        dismissGate.await()
                        emitAll(upstream)
                    }
                }
        }
        val dismissViewModel = createViewModel(dismissHandle, repository = dismissGatedRepository)
        val dismissCollectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            dismissViewModel.state.collect()
        }
        assertTrue(dismissViewModel.state.value.content is FavoritesViewModel.FavoritesContent.Initial)
        assertTrue(dismissViewModel.state.value.isLoading)
        assertEquals("London", dismissViewModel.state.value.pendingDeleteCityName)

        dismissViewModel.onDeleteDialogDismissed()
        assertNull(dismissViewModel.state.value.pendingDeleteCityName)
        assertTrue(dismissHandle.keys().isEmpty())
        assertTrue(dismissViewModel.state.value.content is FavoritesViewModel.FavoritesContent.Initial)
        assertTrue(dismissViewModel.state.value.isLoading)
        dismissCollectJob.cancel()

        cityWeatherRepository.setCities(emptyList())
        assertNull(restoredViewModel.state.value.pendingDeleteCityName)
        assertTrue(restoredHandle.keys().isEmpty())
        assertTrue(restoredViewModel.state.value.content is FavoritesViewModel.FavoritesContent.Empty)

        secondCollectJob.cancel()
    }

    @Test
    fun `database stream failure recovers via onRetry and does not flicker on WhileSubscribed resubscription`() = runTest {
        var emissionGate: CompletableDeferred<Unit>? = null
        val gatedRepository = object : CityWeatherRepository by cityWeatherRepository {
            override val listOfCities: Flow<List<CityWeatherDomain>>
                get() {
                    val upstream = cityWeatherRepository.listOfCities
                    val gate = emissionGate
                    return if (gate == null) {
                        upstream
                    } else {
                        flow {
                            gate.await()
                            emitAll(upstream)
                        }
                    }
                }
        }
        cityWeatherRepository.listOfCitiesError = IllegalStateException("Room query failed")

        val viewModel = createViewModel(repository = gatedRepository)
        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.state.collect()
        }

        assertEquals(1, cityWeatherRepository.listOfCitiesAccessCount)
        assertFalse(viewModel.state.value.isLoading)
        assertEquals(
            FavoritesViewModel.FavoritesContent.Error(DomainError.Local.DatabaseError),
            viewModel.state.value.content,
        )

        val retryGate = CompletableDeferred<Unit>()
        emissionGate = retryGate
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
        assertTrue(viewModel.state.value.isLoading)
        assertTrue(viewModel.state.value.content is FavoritesViewModel.FavoritesContent.Initial)

        retryGate.complete(Unit)
        assertFalse(viewModel.state.value.isLoading)
        val success = viewModel.state.value.content as FavoritesViewModel.FavoritesContent.Success
        assertEquals(listOf("Barcelona"), success.cities.map { it.forecast.cityName })

        collectJob.cancel()
        advanceTimeBy(6_000L)
        runCurrent()

        val resubscribeGate = CompletableDeferred<Unit>()
        emissionGate = resubscribeGate
        val resubscribedStates = mutableListOf<FavoritesViewModel.UiState>()
        val resubscribeJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.state.collect { resubscribedStates += it }
        }

        assertEquals(3, cityWeatherRepository.listOfCitiesAccessCount)
        assertFalse(viewModel.state.value.isLoading)
        assertTrue(viewModel.state.value.content is FavoritesViewModel.FavoritesContent.Success)
        assertTrue(
            resubscribedStates.none {
                it.isLoading || it.content is FavoritesViewModel.FavoritesContent.Initial
            },
        )

        resubscribeGate.complete(Unit)
        runCurrent()
        assertFalse(viewModel.state.value.isLoading)
        val refreshed = viewModel.state.value.content as FavoritesViewModel.FavoritesContent.Success
        assertEquals(listOf("Barcelona"), refreshed.cities.map { it.forecast.cityName })
        assertTrue(
            resubscribedStates.none {
                it.isLoading || it.content is FavoritesViewModel.FavoritesContent.Initial
            },
        )

        resubscribeJob.cancel()
    }

    private fun createViewModel(
        savedStateHandle: SavedStateHandle = SavedStateHandle(),
        repository: CityWeatherRepository = cityWeatherRepository,
    ): FavoritesViewModel = FavoritesViewModel(
        savedStateHandle = savedStateHandle,
        getAllCitiesUseCase = GetAllCitiesUseCase(repository),
        removeCityAsFavoriteUseCase = RemoveCityAsFavoriteUseCase(repository),
        cityForecastUiMapper = cityForecastUiMapper,
    )
}
