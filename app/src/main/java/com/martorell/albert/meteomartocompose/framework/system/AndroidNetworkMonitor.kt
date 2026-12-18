package com.martorell.albert.meteomartocompose.framework.system

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import com.martorell.albert.meteomartocompose.data.city.sources.NetworkMonitor
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import javax.inject.Inject

/**
 * Android implementation of [NetworkMonitor] observing validated internet connectivity
 * via `ConnectivityManager.registerDefaultNetworkCallback` with `awaitClose` cleanup.
 */
class AndroidNetworkMonitor @Inject constructor(
    @param:ApplicationContext private val context: Context,
) : NetworkMonitor {

    override fun observeIsOnline(): Flow<Boolean> = callbackFlow {
        val connectivityManager =
            context.applicationContext.getSystemService(ConnectivityManager::class.java)
        if (connectivityManager == null) {
            trySend(false)
            close()
            return@callbackFlow
        }

        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                trySend(isNetworkValidated(connectivityManager, network))
            }

            override fun onCapabilitiesChanged(
                network: Network,
                networkCapabilities: NetworkCapabilities,
            ) {
                trySend(hasValidatedInternet(networkCapabilities))
            }

            override fun onLost(network: Network) {
                val activeNetwork = connectivityManager.activeNetwork
                if (activeNetwork == null || activeNetwork == network) {
                    trySend(false)
                } else {
                    trySend(isNetworkValidated(connectivityManager, activeNetwork))
                }
            }

            override fun onUnavailable() {
                trySend(false)
            }
        }

        trySend(isCurrentNetworkOnline(connectivityManager))
        var registered = false
        try {
            connectivityManager.registerDefaultNetworkCallback(callback)
            registered = true
        } catch (e: CancellationException) {
            throw e
        } catch (_: RuntimeException) {
            trySend(false)
        }

        awaitClose {
            if (registered) {
                try {
                    connectivityManager.unregisterNetworkCallback(callback)
                } catch (_: IllegalArgumentException) {
                    // Callback was already unregistered by the system.
                }
            }
        }
    }.distinctUntilChanged()

    private fun isCurrentNetworkOnline(connectivityManager: ConnectivityManager): Boolean {
        val activeNetwork = connectivityManager.activeNetwork ?: return false
        return isNetworkValidated(connectivityManager, activeNetwork)
    }

    private fun isNetworkValidated(
        connectivityManager: ConnectivityManager,
        network: Network,
    ): Boolean {
        val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return false
        return hasValidatedInternet(capabilities)
    }

    private fun hasValidatedInternet(capabilities: NetworkCapabilities): Boolean =
        capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
            capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
}
