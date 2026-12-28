package com.martorell.albert.meteomartocompose.ui.screens.favorites

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.martorell.albert.meteomartocompose.domain.model.DomainError
import com.martorell.albert.meteomartocompose.ui.mappers.CityForecastUiMapper
import com.martorell.albert.meteomartocompose.ui.model.CityForecastUiModel
import com.martorell.albert.meteomartocompose.usecases.cityweather.GetAllCitiesUseCase
import com.martorell.albert.meteomartocompose.usecases.favorites.RemoveCityAsFavoriteUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for the Favorites list screen, passively observing favorite cities from Room via `WhileSubscribed`.
 * Persists the pending delete confirmation target via [SavedStateHandle] across Process Death and guards single-flight removal via `removeJob`.
 */
@HiltViewModel
class FavoritesViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val getAllCitiesUseCase: GetAllCitiesUseCase,
    private val removeCityAsFavoriteUseCase: RemoveCityAsFavoriteUseCase,
    private val cityForecastUiMapper: CityForecastUiMapper,
) : ViewModel() {

    private val retryRequests = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    private val _pendingDeleteCity = MutableStateFlow(restorePendingDeleteCity())
    private var hasLoadedOnce = false
    private var pendingRetryLoading = false
    private var removeJob: Job? = null

    @OptIn(ExperimentalCoroutinesApi::class)
    val state: StateFlow<UiState> = combine(
        retryRequests
            .onStart { emit(Unit) }
            .flatMapLatest { observeFavoritesStream() },
        _pendingDeleteCity,
    ) { streamState, pendingCityKey ->
        UiState(
            content = streamState.content,
            isLoading = streamState.isLoading,
            pendingDeleteCityName = resolvePendingDeleteCityName(
                content = streamState.content,
                pendingCityKey = pendingCityKey,
            ),
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = createInitialState(),
    )

    /** Favorites list UI state combining [content], an additive [isLoading] overlay flag, and the Process-Death-safe [pendingDeleteCityName]. */
    data class UiState(
        val content: FavoritesContent = FavoritesContent.Initial,
        val isLoading: Boolean = true,
        val pendingDeleteCityName: String? = null,
    )

    /** Pairs the exact Room [cityKey] with the formatted [CityForecastUiModel] for display and Room-keyed actions. */
    data class FavoriteCityItem(
        val cityKey: String,
        val forecast: CityForecastUiModel,
    )

    /** Mutually exclusive content phases rendered by the Favorites list screen. */
    sealed interface FavoritesContent {
        data object Initial : FavoritesContent
        data object Empty : FavoritesContent
        data class Success(val cities: List<FavoriteCityItem>) : FavoritesContent
        data class Error(val error: DomainError) : FavoritesContent
    }

    /** Re-subscribes to the favorites Room stream to recover from a local database error. */
    fun onRetry() {
        pendingRetryLoading = true
        retryRequests.tryEmit(Unit)
    }

    /** Opens the delete confirmation dialog for [cityName] and persists the non-blank target via [SavedStateHandle]. */
    fun onDeleteCityRequested(cityName: String) {
        if (cityName.isBlank()) return
        savedStateHandle[KEY_PENDING_DELETE_CITY] = cityName
        _pendingDeleteCity.value = cityName
    }

    /** Dismisses the delete confirmation dialog and removes the persisted target via [SavedStateHandle]. */
    fun onDeleteDialogDismissed() {
        clearPendingDeleteTarget()
    }

    /** Removes the pending favorite city from Room (guarded against concurrent taps) and clears [SavedStateHandle]. */
    fun onConfirmDeleteFavorite() {
        if (removeJob?.isActive == true) return
        val cityName = _pendingDeleteCity.value ?: return
        removeJob = viewModelScope.launch {
            try {
                removeCityAsFavoriteUseCase(cityName)
            } finally {
                clearPendingDeleteTarget()
            }
        }
    }

    private fun observeFavoritesStream(): Flow<StreamState> =
        getAllCitiesUseCase()
            .map { cities ->
                cities
                    .filter { it.favorite && it.name.isNotBlank() }
                    .map { city ->
                        FavoriteCityItem(
                            cityKey = city.name,
                            forecast = cityForecastUiMapper.map(
                                city = city,
                                isCurrentLocation = false,
                                isHighTempAlertActive = false,
                            ),
                        )
                    }
            }
            .onEach { favorites ->
                hasLoadedOnce = true
                val pendingCity = _pendingDeleteCity.value
                if (pendingCity != null && favorites.none { it.cityKey == pendingCity }) {
                    clearPendingDeleteTarget()
                }
            }
            .map { favorites ->
                val content = if (favorites.isEmpty()) {
                    FavoritesContent.Empty
                } else {
                    FavoritesContent.Success(favorites)
                }
                StreamState(content = content, isLoading = false)
            }
            .onStart {
                if (!hasLoadedOnce || pendingRetryLoading) {
                    pendingRetryLoading = false
                    emit(StreamState(content = FavoritesContent.Initial, isLoading = true))
                }
            }
            .catch {
                hasLoadedOnce = true
                emit(
                    StreamState(
                        content = FavoritesContent.Error(error = DomainError.Local.DatabaseError),
                        isLoading = false,
                    )
                )
            }

    private fun resolvePendingDeleteCityName(
        content: FavoritesContent,
        pendingCityKey: String?,
    ): String? {
        if (pendingCityKey == null) return null
        if (content is FavoritesContent.Success) {
            val matchingItem = content.cities.firstOrNull { it.cityKey == pendingCityKey }
            if (matchingItem != null) {
                return matchingItem.forecast.cityName
            }
        }
        return pendingCityKey
    }

    private fun restorePendingDeleteCity(): String? =
        savedStateHandle.get<String>(KEY_PENDING_DELETE_CITY)?.takeIf { it.isNotBlank() }

    private fun clearPendingDeleteTarget() {
        savedStateHandle.remove<String>(KEY_PENDING_DELETE_CITY)
        _pendingDeleteCity.value = null
    }

    private fun createInitialState(): UiState =
        UiState(
            content = FavoritesContent.Initial,
            isLoading = true,
            pendingDeleteCityName = _pendingDeleteCity.value,
        )

    private data class StreamState(
        val content: FavoritesContent,
        val isLoading: Boolean,
    )

    companion object {
        private const val KEY_PENDING_DELETE_CITY = "favorites_pending_delete_city"
        private const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
