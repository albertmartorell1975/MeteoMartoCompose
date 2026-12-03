package com.martorell.albert.meteomartocompose.ui.screens.auth

import androidx.lifecycle.SavedStateHandle
import javax.inject.Inject

/**
 * [SavedStateHandle]-backed [AuthEmailDraftStore] that persists only email draft state and
 * explicitly removes saved bundle keys on [clear].
 */
internal class SavedStateAuthEmailDraftStore @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
) : AuthEmailDraftStore {

    override fun restore(): AuthEmailDraft = AuthEmailDraft(
        email = savedStateHandle.get<String>(KEY_EMAIL).orEmpty(),
        showEmailError = savedStateHandle.get<Boolean>(KEY_SHOW_EMAIL_ERROR) ?: false,
    )

    override fun saveEmail(email: String) {
        savedStateHandle[KEY_EMAIL] = email
        savedStateHandle[KEY_SHOW_EMAIL_ERROR] = false
    }

    override fun saveShowEmailError(showError: Boolean) {
        savedStateHandle[KEY_SHOW_EMAIL_ERROR] = showError
    }

    override fun clear() {
        savedStateHandle.remove<String>(KEY_EMAIL)
        savedStateHandle.remove<Boolean>(KEY_SHOW_EMAIL_ERROR)
    }

    companion object {
        private const val KEY_EMAIL = "auth_email_draft"
        private const val KEY_SHOW_EMAIL_ERROR = "auth_show_email_error"
    }
}
