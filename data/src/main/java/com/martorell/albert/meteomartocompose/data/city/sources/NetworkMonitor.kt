package com.martorell.albert.meteomartocompose.data.city.sources

import kotlinx.coroutines.flow.Flow

/**
 * Abstraction for observing device network connectivity from pure JVM layers.
 */
interface NetworkMonitor {

    /**
     * Emits the current validated internet connectivity state and subsequent transitions.
     */
    fun observeIsOnline(): Flow<Boolean>
}
