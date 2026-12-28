package com.martorell.albert.meteomartocompose.ui.screens.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.martorell.albert.meteomartocompose.domain.model.DomainError
import com.martorell.albert.meteomartocompose.domain.model.Result
import com.martorell.albert.meteomartocompose.usecases.signup.SignUpUseCase
import com.martorell.albert.meteomartocompose.usecases.utils.ValidateEmailUseCase
import com.martorell.albert.meteomartocompose.usecases.utils.ValidatePasswordUseCase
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
 * Persists only the email draft and email error visibility via [SavedStateAuthEmailDraftStore], keeping raw passwords
 * strictly in memory and guarding against duplicate in-flight registration submissions.
 */
@HiltViewModel
class SignUpViewModel @Inject constructor(
    private val validateEmailUseCase: ValidateEmailUseCase,
    private val validatePasswordUseCase: ValidatePasswordUseCase,
    private val signUpUseCase: SignUpUseCase,
    private val emailDraftStore: SavedStateAuthEmailDraftStore,
) : ViewModel() {

    private val _state = MutableStateFlow(createInitialState())
    val state: StateFlow<SignUpUiState> = _state.asStateFlow()

    private val _events = Channel<SignUpEvent>(Channel.BUFFERED)
    val events: Flow<SignUpEvent> = _events.receiveAsFlow()

    fun onEmailChange(email: String) {
        emailDraftStore.saveEmail(email)
        _state.update { current ->
            current.copy(
                email = email,
                showEmailError = false,
                isSubmitEnabled = areCredentialsValid(email, current.password),
            )
        }
    }

    fun onEmailFocus() {
        emailDraftStore.saveShowEmailError(false)
        _state.update { current ->
            current.copy(showEmailError = false)
        }
    }

    fun onEmailBlur() {
        val currentEmail = _state.value.email
        if (currentEmail.isEmpty()) return

        val showError = !validateEmailUseCase(currentEmail)
        emailDraftStore.saveShowEmailError(showError)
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

        val showError = !validatePasswordUseCase(currentPassword)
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

        val isEmailValid = validateEmailUseCase(snapshot.email)
        val isPasswordValid = validatePasswordUseCase(snapshot.password)
        if (!isEmailValid || !isPasswordValid) {
            val showEmailError = !isEmailValid
            emailDraftStore.saveShowEmailError(showEmailError)
            _state.update { current ->
                current.copy(
                    showEmailError = showEmailError,
                    showPasswordError = !isPasswordValid,
                )
            }
            return
        }

        emailDraftStore.saveShowEmailError(false)
        _state.update { current ->
            current.copy(
                isLoading = true,
                showEmailError = false,
                showPasswordError = false,
            )
        }

        viewModelScope.launch {
            val result = try {
                signUpUseCase(
                    email = snapshot.email,
                    password = snapshot.password,
                )
            } finally {
                _state.update { current -> current.copy(isLoading = false) }
            }

            when (result) {
                is Result.Success -> {
                    emailDraftStore.clear()
                    _events.send(SignUpEvent.SignUpSuccess)
                }

                is Result.Error -> {
                    _events.send(SignUpEvent.SignUpError(result.error))
                }
            }
        }
    }

    private fun createInitialState(): SignUpUiState {
        val draft = emailDraftStore.restore()
        val restoredShowEmailError = draft.showEmailError &&
            draft.email.isNotEmpty() &&
            !validateEmailUseCase(draft.email)
        return SignUpUiState(
            email = draft.email,
            showEmailError = restoredShowEmailError,
        )
    }

    private fun areCredentialsValid(email: String, password: String): Boolean {
        return validateEmailUseCase(email) &&
            validatePasswordUseCase(password)
    }
}
