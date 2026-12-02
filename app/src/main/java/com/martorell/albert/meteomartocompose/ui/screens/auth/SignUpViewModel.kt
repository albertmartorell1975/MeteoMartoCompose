package com.martorell.albert.meteomartocompose.ui.screens.auth

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.martorell.albert.meteomartocompose.domain.model.DomainError
import com.martorell.albert.meteomartocompose.domain.model.Result
import com.martorell.albert.meteomartocompose.usecases.signup.SignUpInteractors
import dagger.hilt.android.lifecycle.HiltViewModel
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
 * Immutable UI state for the sign-up screen form, inline validation feedback, and submission progress.
 *
 * Non-secret email draft state is restored across process death, whereas password and visibility reset cleanly.
 */
data class SignUpUiState(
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

/** Single-consumer one-shot navigation and error events emitted by [SignUpViewModel]. */
sealed interface SignUpEvent {
    data object SignUpSuccess : SignUpEvent
    data class SignUpError(val error: DomainError) : SignUpEvent
}

/**
 * Manages sign-up credential validation, account registration submission, and process-death-safe draft restoration.
 *
 * Persists only the email draft and email error visibility in [SavedStateHandle], keeping raw passwords
 * strictly in memory and guarding against duplicate in-flight registration submissions.
 */
@HiltViewModel
class SignUpViewModel @Inject constructor(
    private val signUpInteractors: SignUpInteractors,
    private val savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val _state = MutableStateFlow(createInitialState())
    val state: StateFlow<SignUpUiState> = _state.asStateFlow()

    private val _events = Channel<SignUpEvent>(Channel.BUFFERED)
    val events: Flow<SignUpEvent> = _events.receiveAsFlow()

    fun onEmailChange(email: String) {
        savedStateHandle[KEY_EMAIL] = email
        savedStateHandle[KEY_SHOW_EMAIL_ERROR] = false
        _state.update { current ->
            current.copy(
                email = email,
                showEmailError = false,
                isSubmitEnabled = areCredentialsValid(email, current.password),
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

        val showError = !signUpInteractors.validateEmailUseCase(currentEmail)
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
                isSubmitEnabled = areCredentialsValid(current.email, password),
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

        val showError = !signUpInteractors.validatePasswordUseCase(currentPassword)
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

    fun onSignUpClick() {
        val snapshot = _state.value
        if (snapshot.isLoading) return

        val isEmailValid = signUpInteractors.validateEmailUseCase(snapshot.email)
        val isPasswordValid = signUpInteractors.validatePasswordUseCase(snapshot.password)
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
                signUpInteractors.signUpUseCase(
                    email = snapshot.email,
                    password = snapshot.password,
                )
            } finally {
                _state.update { current -> current.copy(isLoading = false) }
            }

            when (result) {
                is Result.Success -> {
                    savedStateHandle[KEY_EMAIL] = ""
                    savedStateHandle[KEY_SHOW_EMAIL_ERROR] = false
                    _events.send(SignUpEvent.SignUpSuccess)
                }

                is Result.Error -> {
                    _events.send(SignUpEvent.SignUpError(result.error))
                }
            }
        }
    }

    private fun createInitialState(): SignUpUiState {
        val restoredEmail = savedStateHandle.get<String>(KEY_EMAIL).orEmpty()
        val savedShowEmailError = savedStateHandle.get<Boolean>(KEY_SHOW_EMAIL_ERROR) ?: false
        val restoredShowEmailError = savedShowEmailError &&
            restoredEmail.isNotEmpty() &&
            !signUpInteractors.validateEmailUseCase(restoredEmail)
        return SignUpUiState(
            email = restoredEmail,
            showEmailError = restoredShowEmailError,
        )
    }

    private fun areCredentialsValid(email: String, password: String): Boolean {
        return signUpInteractors.validateEmailUseCase(email) &&
            signUpInteractors.validatePasswordUseCase(password)
    }

    companion object {
        private const val KEY_EMAIL = "sign_up_email"
        private const val KEY_SHOW_EMAIL_ERROR = "sign_up_show_email_error"
    }
}
