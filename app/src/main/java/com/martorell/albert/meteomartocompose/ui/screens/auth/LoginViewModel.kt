package com.martorell.albert.meteomartocompose.ui.screens.auth

import androidx.compose.runtime.Immutable
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.martorell.albert.meteomartocompose.domain.model.DomainError
import com.martorell.albert.meteomartocompose.domain.model.Result
import com.martorell.albert.meteomartocompose.usecases.login.LoginInteractors
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Immutable UI state for the login screen form, inline validation feedback, and submission progress.
 *
 * Non-secret email draft state is restored across process death, whereas password and visibility reset cleanly.
 */
@Immutable
data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val showEmailError: Boolean = false,
    val showPasswordError: Boolean = false,
    val isPasswordVisible: Boolean = false,
    val isLoading: Boolean = false,
    val isSubmitEnabled: Boolean = false,
) {
    val canSubmit: Boolean
        get() = isSubmitEnabled && !isLoading
}

/** Single-consumer one-shot navigation and error events emitted by [LoginViewModel]. */
@Immutable
sealed interface LoginEvent {
    data object LoginSuccess : LoginEvent
    data class LoginError(val error: DomainError) : LoginEvent
}

/**
 * Manages login credential validation, authentication submission, and process-death-safe draft restoration.
 *
 * Persists only the email draft and email error visibility in [SavedStateHandle], keeping raw passwords
 * strictly in memory and guarding against duplicate in-flight login submissions.
 */
@HiltViewModel
class LoginViewModel @Inject constructor(
    private val loginInteractors: LoginInteractors,
    private val savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val _state = MutableStateFlow(createInitialState())
    val state: StateFlow<LoginUiState> = _state.asStateFlow()

    private val _events = Channel<LoginEvent>(Channel.BUFFERED)
    val events: Flow<LoginEvent> = _events.receiveAsFlow()

    fun onEmailChange(email: String) {
        savedStateHandle[KEY_EMAIL] = email
        savedStateHandle[KEY_SHOW_EMAIL_ERROR] = false
        _state.update { current ->
            current.copy(
                email = email,
                showEmailError = false,
                isSubmitEnabled = loginInteractors.validateLoginUseCase(email, current.password),
            )
        }
    }

    fun onEmailFocus() {
        savedStateHandle[KEY_SHOW_EMAIL_ERROR] = false
        _state.update { current ->
            current.copy(showEmailError = false)
        }
    }

    fun onEmailBlur() {
        val currentEmail = _state.value.email
        if (currentEmail.isEmpty()) return

        val showError = !loginInteractors.validateEmailUseCase(currentEmail)
        savedStateHandle[KEY_SHOW_EMAIL_ERROR] = showError
        _state.update { current ->
            if (current.email == currentEmail) {
                current.copy(showEmailError = showError)
            } else {
                current
            }
        }
    }

    fun onPasswordChange(password: String) {
        _state.update { current ->
            current.copy(
                password = password,
                showPasswordError = false,
                isSubmitEnabled = loginInteractors.validateLoginUseCase(current.email, password),
            )
        }
    }

    fun onPasswordFocus() {
        _state.update { current ->
            current.copy(showPasswordError = false)
        }
    }

    fun onPasswordBlur() {
        val currentPassword = _state.value.password
        if (currentPassword.isEmpty()) return

        val showError = !loginInteractors.validatePasswordUseCase(currentPassword)
        _state.update { current ->
            if (current.password == currentPassword) {
                current.copy(showPasswordError = showError)
            } else {
                current
            }
        }
    }

    fun onPasswordVisibilityChange(isVisible: Boolean) {
        _state.update { current ->
            current.copy(isPasswordVisible = isVisible)
        }
    }

    fun onLoginClick() {
        val snapshot = _state.value
        if (snapshot.isLoading) return

        val isEmailValid = loginInteractors.validateEmailUseCase(snapshot.email)
        val isPasswordValid = loginInteractors.validatePasswordUseCase(snapshot.password)
        if (!isEmailValid || !isPasswordValid) {
            val showEmailError = !isEmailValid
            savedStateHandle[KEY_SHOW_EMAIL_ERROR] = showEmailError
            _state.update { current ->
                current.copy(
                    showEmailError = showEmailError,
                    showPasswordError = !isPasswordValid,
                )
            }
            return
        }

        savedStateHandle[KEY_SHOW_EMAIL_ERROR] = false
        _state.update { current ->
            current.copy(
                isLoading = true,
                showEmailError = false,
                showPasswordError = false,
            )
        }

        viewModelScope.launch {
            val result = try {
                loginInteractors.logInUseCase(
                    email = snapshot.email,
                    password = snapshot.password,
                )
            } catch (cancellation: CancellationException) {
                _state.update { current -> current.copy(isLoading = false) }
                throw cancellation
            }

            when (result) {
                is Result.Success -> {
                    savedStateHandle[KEY_EMAIL] = ""
                    savedStateHandle[KEY_SHOW_EMAIL_ERROR] = false
                    _state.update { current -> current.copy(isLoading = false) }
                    _events.send(LoginEvent.LoginSuccess)
                }

                is Result.Error -> {
                    _state.update { current -> current.copy(isLoading = false) }
                    _events.send(LoginEvent.LoginError(result.error))
                }
            }
        }
    }

    private fun createInitialState(): LoginUiState {
        val restoredEmail = savedStateHandle.get<String>(KEY_EMAIL).orEmpty()
        val savedShowEmailError = savedStateHandle.get<Boolean>(KEY_SHOW_EMAIL_ERROR) ?: false
        val restoredShowEmailError = savedShowEmailError &&
            restoredEmail.isNotEmpty() &&
            !loginInteractors.validateEmailUseCase(restoredEmail)
        return LoginUiState(
            email = restoredEmail,
            showEmailError = restoredShowEmailError,
        )
    }

    companion object {
        internal const val KEY_EMAIL = "login_email"
        internal const val KEY_SHOW_EMAIL_ERROR = "login_show_email_error"
    }
}
