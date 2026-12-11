package com.martorell.albert.meteomartocompose.ui.screens.favorites

import androidx.lifecycle.SavedStateHandle
import javax.inject.Inject

/**
 * [SavedStateHandle]-backed [PendingFavoriteDeleteStore] that persists only a non-blank city name
 * and explicitly removes the saved bundle key on [clear].
 */
internal class SavedStatePendingFavoriteDeleteStore @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
) : PendingFavoriteDeleteStore {

    override fun restore(): String? {
        val saved = savedStateHandle.get<String>(KEY_PENDING_DELETE_CITY)
        if (saved.isNullOrBlank()) return null
        return saved
    }

    override fun save(cityName: String) {
        if (cityName.isBlank()) return
        savedStateHandle[KEY_PENDING_DELETE_CITY] = cityName
    }

    override fun clear() {
        savedStateHandle.remove<String>(KEY_PENDING_DELETE_CITY)
    }

    companion object {
        private const val KEY_PENDING_DELETE_CITY = "favorites_pending_delete_city"
    }
}
