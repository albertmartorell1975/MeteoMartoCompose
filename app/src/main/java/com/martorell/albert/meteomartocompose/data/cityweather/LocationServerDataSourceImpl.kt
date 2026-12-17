package com.martorell.albert.meteomartocompose.data.cityweather

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import androidx.core.content.ContextCompat
import com.google.android.gms.location.CurrentLocationRequest
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationToken
import com.google.android.gms.tasks.CancellationTokenSource
import com.google.android.gms.tasks.Task
import com.martorell.albert.meteomartocompose.data.city.sources.LocationServerDataSource
import com.martorell.albert.meteomartocompose.data.util.ErrorMapper
import com.martorell.albert.meteomartocompose.domain.cityweather.CurrentLocationDomain
import com.martorell.albert.meteomartocompose.domain.model.DomainError
import com.martorell.albert.meteomartocompose.domain.model.Result
import com.martorell.albert.meteomartocompose.utils.toDomain
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellableContinuation
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.suspendCancellableCoroutine
import javax.inject.Inject
import kotlin.coroutines.resume

// Caps indoor/cold-GPS wait at 10s (vs. Play Services' 30s default) before falling back to lastLocation.
private const val CURRENT_LOCATION_TIMEOUT_MS = 10_000L

// Reuses an immediate recent fix on rapid retries while forcing a fresh fix after stale cache or GPS toggle.
private const val MAX_LOCATION_AGE_MS = 30_000L

/** Callback bridge translating Play Services location task outcomes into [LocationServerDataSourceImpl] continuations. */
internal interface LocationFetchCallbacks {
    fun onSuccess(location: CurrentLocationDomain?)
    fun onFailure(exception: Exception?)
    fun onCanceled()
}

/** Internal Play Services boundary enabling deterministic pure-JVM testing of cancellation and fallback logic. */
internal interface LocationClientAdapter {
    fun hasFineLocationPermission(): Boolean
    fun hasCoarseLocationPermission(): Boolean
    fun fetchCurrentLocation(
        highAccuracy: Boolean,
        cancellationToken: CancellationToken,
        callbacks: LocationFetchCallbacks,
    )
    fun fetchLastLocation(callbacks: LocationFetchCallbacks)
}

private sealed interface LocationAttempt {
    data class Found(val location: CurrentLocationDomain) : LocationAttempt
    data object Empty : LocationAttempt
    data class Failed(val error: DomainError) : LocationAttempt
}

/**
 * Requests a fresh device location fix via Play Services `getCurrentLocation` with coroutine-scoped
 * `CancellationTokenSource` cancellation, falling back once to `lastLocation` when the fresh request yields `null`.
 * Missing coordinates and SDK failures are mapped to typed [DomainError] values while rethrowing cancellation.
 */
class LocationServerDataSourceImpl internal constructor(
    private val locationClient: LocationClientAdapter,
    private val errorMapper: ErrorMapper,
) : LocationServerDataSource {

    @Inject
    constructor(
        @ApplicationContext context: Context,
        fusedLocationProviderManager: FusedLocationProviderClient,
        errorMapper: ErrorMapper,
    ) : this(
        locationClient = PlayServicesLocationClientAdapter(
            context = context,
            fusedLocationProviderClient = fusedLocationProviderManager,
        ),
        errorMapper = errorMapper,
    )

    override suspend fun loadCurrentLocation(): Result<CurrentLocationDomain, DomainError> {
        val hasFine = locationClient.hasFineLocationPermission()
        val hasCoarse = locationClient.hasCoarseLocationPermission()
        if (!hasFine && !hasCoarse) {
            return Result.Error(DomainError.Location.PermissionDenied)
        }

        return try {
            when (val freshAttempt = requestCurrentLocation(highAccuracy = hasFine)) {
                is LocationAttempt.Found -> Result.Success(freshAttempt.location)
                is LocationAttempt.Failed -> Result.Error(freshAttempt.error)
                LocationAttempt.Empty -> when (val lastAttempt = requestLastLocation()) {
                    is LocationAttempt.Found -> Result.Success(lastAttempt.location)
                    is LocationAttempt.Failed -> Result.Error(lastAttempt.error)
                    LocationAttempt.Empty -> Result.Error(DomainError.Location.Unavailable)
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.Error(errorMapper.map(e))
        }
    }

    private suspend fun requestCurrentLocation(highAccuracy: Boolean): LocationAttempt =
        suspendCancellableCoroutine { continuation ->
            val cancellationTokenSource = CancellationTokenSource()
            continuation.invokeOnCancellation {
                cancellationTokenSource.cancel()
            }

            locationClient.fetchCurrentLocation(
                highAccuracy = highAccuracy,
                cancellationToken = cancellationTokenSource.token,
                callbacks = createCallbacks(continuation),
            )
        }

    private suspend fun requestLastLocation(): LocationAttempt =
        suspendCancellableCoroutine { continuation ->
            locationClient.fetchLastLocation(callbacks = createCallbacks(continuation))
        }

    private fun createCallbacks(
        continuation: CancellableContinuation<LocationAttempt>,
    ): LocationFetchCallbacks = object : LocationFetchCallbacks {
        override fun onSuccess(location: CurrentLocationDomain?) {
            if (!continuation.isActive) return
            val attempt = if (location != null) {
                LocationAttempt.Found(location)
            } else {
                LocationAttempt.Empty
            }
            continuation.resume(attempt)
        }

        override fun onFailure(exception: Exception?) {
            if (!continuation.isActive) return
            if (exception is CancellationException) {
                continuation.cancel(exception)
                return
            }
            val error = try {
                exception?.let(errorMapper::map) ?: DomainError.Location.Unavailable
            } catch (e: CancellationException) {
                continuation.cancel(e)
                return
            }
            continuation.resume(LocationAttempt.Failed(error))
        }

        override fun onCanceled() {
            if (continuation.isActive) {
                continuation.cancel()
            }
        }
    }
}

private class PlayServicesLocationClientAdapter(
    context: Context,
    private val fusedLocationProviderClient: FusedLocationProviderClient,
) : LocationClientAdapter {

    private val appContext: Context = context.applicationContext ?: context

    override fun hasFineLocationPermission(): Boolean =
        ContextCompat.checkSelfPermission(
            appContext,
            Manifest.permission.ACCESS_FINE_LOCATION,
        ) == PackageManager.PERMISSION_GRANTED

    override fun hasCoarseLocationPermission(): Boolean =
        ContextCompat.checkSelfPermission(
            appContext,
            Manifest.permission.ACCESS_COARSE_LOCATION,
        ) == PackageManager.PERMISSION_GRANTED

    override fun fetchCurrentLocation(
        highAccuracy: Boolean,
        cancellationToken: CancellationToken,
        callbacks: LocationFetchCallbacks,
    ) {
        if (ContextCompat.checkSelfPermission(
                appContext,
                Manifest.permission.ACCESS_FINE_LOCATION,
            ) != PackageManager.PERMISSION_GRANTED &&
            ContextCompat.checkSelfPermission(
                appContext,
                Manifest.permission.ACCESS_COARSE_LOCATION,
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            callbacks.onFailure(SecurityException("Location permission missing"))
            return
        }

        val priority = if (highAccuracy) {
            Priority.PRIORITY_HIGH_ACCURACY
        } else {
            Priority.PRIORITY_BALANCED_POWER_ACCURACY
        }
        val request = CurrentLocationRequest.Builder()
            .setPriority(priority)
            .setDurationMillis(CURRENT_LOCATION_TIMEOUT_MS)
            .setMaxUpdateAgeMillis(MAX_LOCATION_AGE_MS)
            .build()

        attachTaskListeners(
            task = fusedLocationProviderClient.getCurrentLocation(request, cancellationToken),
            callbacks = callbacks,
        )
    }

    override fun fetchLastLocation(callbacks: LocationFetchCallbacks) {
        if (ContextCompat.checkSelfPermission(
                appContext,
                Manifest.permission.ACCESS_FINE_LOCATION,
            ) != PackageManager.PERMISSION_GRANTED &&
            ContextCompat.checkSelfPermission(
                appContext,
                Manifest.permission.ACCESS_COARSE_LOCATION,
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            callbacks.onFailure(SecurityException("Location permission missing"))
            return
        }

        attachTaskListeners(
            task = fusedLocationProviderClient.lastLocation,
            callbacks = callbacks,
        )
    }

    private fun attachTaskListeners(
        task: Task<Location>,
        callbacks: LocationFetchCallbacks,
    ) {
        if (task.isComplete) {
            when {
                task.isSuccessful -> callbacks.onSuccess(task.result?.toDomain())
                task.isCanceled -> callbacks.onCanceled()
                else -> callbacks.onFailure(task.exception)
            }
            return
        }

        task.addOnSuccessListener { location ->
            callbacks.onSuccess(location?.toDomain())
        }
        task.addOnFailureListener { exception ->
            callbacks.onFailure(exception)
        }
        task.addOnCanceledListener {
            callbacks.onCanceled()
        }
    }
}
