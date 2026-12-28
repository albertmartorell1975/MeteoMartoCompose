package com.martorell.albert.meteomartocompose.ui.screens.auth

import androidx.lifecycle.SavedStateHandle
import javax.inject.Inject

/** Non-secret authentication draft restored across process death. */
data class AuthEmailDraft(
    val email: String,
    val showEmailError: Boolean,
)

/**
 * [SavedStateHandle]-backed store that persists only non-secret authentication email drafts
 * across process death and explicitly removes saved bundle keys on [clear].
 */
class SavedStateAuthEmailDraftStore @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
) {

    fun restore(): AuthEmailDraft = AuthEmailDraft(
        email = savedStateHandle.get<String>(KEY_EMAIL).orEmpty(),
        showEmailError = savedStateHandle.get<Boolean>(KEY_SHOW_EMAIL_ERROR) ?: false,
    )

    fun saveEmail(email: String) {
        savedStateHandle[KEY_EMAIL] = email
        savedStateHandle[KEY_SHOW_EMAIL_ERROR] = false
    }

    fun saveShowEmailError(showError: Boolean) {
        savedStateHandle[KEY_SHOW_EMAIL_ERROR] = showError
    }

    fun clear() {
        savedStateHandle.remove<String>(KEY_EMAIL)
        savedStateHandle.remove<Boolean>(KEY_SHOW_EMAIL_ERROR)
    }

    companion object {
        private const val KEY_EMAIL = "auth_email_draft"
        private const val KEY_SHOW_EMAIL_ERROR = "auth_show_email_error"
    }
}
