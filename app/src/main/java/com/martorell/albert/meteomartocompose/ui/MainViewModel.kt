package com.martorell.albert.meteomartocompose.ui

import androidx.compose.runtime.Immutable
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.martorell.albert.meteomartocompose.usecases.splash.SplashInteractors
import com.martorell.albert.meteomartocompose.utils.AppConstants
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

/** Represents the startup session resolution state used to select the root navigation graph. */
@Immutable
sealed interface MainUiState {
    data object Loading : MainUiState
    data object Authenticated : MainUiState
    data object Unauthenticated : MainUiState
}

/**
 * Resolves the startup authentication session passively via [state] using `SharingStarted.Lazily`.
 * Persists startup resolution in [SavedStateHandle] so Activity recreation and process-death restoration bypass the splash delay.
 */
@HiltViewModel
class MainViewModel @Inject constructor(
    private val splashInteractors: SplashInteractors,
    private val savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val shouldSkipDelay: Boolean
        get() = savedStateHandle.get<Boolean>(KEY_SKIP_SPLASH_DELAY) == true ||
            savedStateHandle.get<Boolean>(KEY_STARTUP_RESOLVED) == true

    val state: StateFlow<MainUiState> = flow {
        val isLoggedIn = splashInteractors.userLoggedUseCase()
        if (!shouldSkipDelay) {
            delay(AppConstants.SPLASH_DISPLAY_DURATION_MS)
        }
        savedStateHandle[KEY_STARTUP_RESOLVED] = true
        emit(
            if (isLoggedIn) {
                MainUiState.Authenticated
            } else {
                MainUiState.Unauthenticated
            },
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Lazily,
        initialValue = MainUiState.Loading,
    )

    /** Marks the startup splash delay to be bypassed on the next passive session resolution, such as for cold deep links. */
    fun skipSplashDelay() {
        savedStateHandle[KEY_SKIP_SPLASH_DELAY] = true
    }

    companion object {
        internal const val KEY_SKIP_SPLASH_DELAY = "skip_splash_delay"
        internal const val KEY_STARTUP_RESOLVED = "startup_resolved"
    }
}
