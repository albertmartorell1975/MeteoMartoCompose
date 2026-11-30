package com.martorell.albert.meteomartocompose.ui

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.martorell.albert.meteomartocompose.usecases.splash.SplashInteractors
import dagger.hilt.android.lifecycle.HiltViewModel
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
 * Passively resolves the startup authentication session via [state] using `SharingStarted.Lazily`.
 * Backs `installSplashScreen().setKeepOnScreenCondition` so the system splash remains visible only while [state] is [MainUiState.Loading].
 */
@HiltViewModel
class MainViewModel @Inject constructor(
    private val splashInteractors: SplashInteractors,
) : ViewModel() {

    val state: StateFlow<MainUiState> = flow {
        val isLoggedIn = splashInteractors.userLoggedUseCase()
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
}
