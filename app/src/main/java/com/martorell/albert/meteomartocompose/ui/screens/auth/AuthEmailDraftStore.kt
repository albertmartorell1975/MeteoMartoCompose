package com.martorell.albert.meteomartocompose.ui.screens.auth

/** Non-secret authentication draft restored across process death. */
data class AuthEmailDraft(
    val email: String,
    val showEmailError: Boolean,
)

/**
 * Stores non-secret authentication email drafts across process death without persisting passwords.
 *
 * [saveEmail] also clears the stored email error flag, and [clear] removes all persisted draft entries.
 */
interface AuthEmailDraftStore {
    fun restore(): AuthEmailDraft

    fun saveEmail(email: String)

    fun saveShowEmailError(showError: Boolean)

    fun clear()
}
