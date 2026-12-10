package com.martorell.albert.meteomartocompose.ui.screens.favorites

/**
 * Persists the pending favorite-city deletion target across process death.
 *
 * [save] ignores blank city names, and [clear] removes the persisted bundle entry.
 */
interface PendingFavoriteDeleteStore {
    fun restore(): String?

    fun save(cityName: String)

    fun clear()
}
