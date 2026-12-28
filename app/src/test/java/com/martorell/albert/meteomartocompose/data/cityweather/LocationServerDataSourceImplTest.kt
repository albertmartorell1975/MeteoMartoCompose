package com.martorell.albert.meteomartocompose.data.cityweather

import com.google.android.gms.common.api.ApiException
import com.google.android.gms.common.api.CommonStatusCodes
import com.google.android.gms.common.api.ResolvableApiException
import com.google.android.gms.common.api.Status
import com.google.android.gms.tasks.CancellationToken
import com.martorell.albert.meteomartocompose.data.error.AndroidErrorMapper
import com.martorell.albert.meteomartocompose.domain.cityweather.CurrentLocationDomain
import com.martorell.albert.meteomartocompose.domain.model.DomainError
import com.martorell.albert.meteomartocompose.domain.model.Result
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.async
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LocationServerDataSourceImplTest {

    private val errorMapper = AndroidErrorMapper()

    @Test
    fun `loadCurrentLocation acquires fresh fix when lastLocation is null falls back to lastLocation and maps errors`() =
        runTest {
            val freshLocation = CurrentLocationDomain(latitude = 41.38, longitude = 2.17)
            val cachedLocation = CurrentLocationDomain(latitude = 40.42, longitude = -3.70)
            val fakeClient = FakeLocationClientAdapter()
            val dataSource = LocationServerDataSourceImpl(
                locationClient = fakeClient,
                errorMapper = errorMapper,
            )

            fakeClient.fineGranted = true
            fakeClient.coarseGranted = true
            fakeClient.onFetchCurrentLocation = { _, _, callbacks -> callbacks.onSuccess(freshLocation) }
            fakeClient.onFetchLastLocation = { callbacks -> callbacks.onSuccess(null) }

            val fineResult = dataSource.loadCurrentLocation()
            assertEquals(Result.Success(freshLocation), fineResult)
            assertEquals(listOf(true), fakeClient.requestedHighAccuracy)
            assertEquals(0, fakeClient.fetchLastLocationCalls)

            fakeClient.fineGranted = false
            fakeClient.coarseGranted = true
            val coarseResult = dataSource.loadCurrentLocation()
            assertEquals(Result.Success(freshLocation), coarseResult)
            assertEquals(listOf(true, false), fakeClient.requestedHighAccuracy)
            assertEquals(0, fakeClient.fetchLastLocationCalls)

            fakeClient.onFetchCurrentLocation = { _, _, callbacks -> callbacks.onSuccess(null) }
            fakeClient.onFetchLastLocation = { callbacks -> callbacks.onSuccess(cachedLocation) }
            val fallbackResult = dataSource.loadCurrentLocation()
            assertEquals(Result.Success(cachedLocation), fallbackResult)
            assertEquals(1, fakeClient.fetchLastLocationCalls)

            fakeClient.onFetchLastLocation = { callbacks -> callbacks.onSuccess(null) }
            val unavailableResult = dataSource.loadCurrentLocation()
            assertEquals(Result.Error(DomainError.Location.Unavailable), unavailableResult)
            assertEquals(2, fakeClient.fetchLastLocationCalls)

            fakeClient.fineGranted = false
            fakeClient.coarseGranted = false
            val currentCallsBeforeDenied = fakeClient.fetchCurrentLocationCalls
            val lastCallsBeforeDenied = fakeClient.fetchLastLocationCalls
            val permissionDeniedResult = dataSource.loadCurrentLocation()
            assertEquals(Result.Error(DomainError.Location.PermissionDenied), permissionDeniedResult)
            assertEquals(currentCallsBeforeDenied, fakeClient.fetchCurrentLocationCalls)
            assertEquals(lastCallsBeforeDenied, fakeClient.fetchLastLocationCalls)

            fakeClient.fineGranted = true
            fakeClient.onFetchCurrentLocation = { _, _, callbacks ->
                callbacks.onFailure(ResolvableApiException(Status(CommonStatusCodes.RESOLUTION_REQUIRED)))
            }
            fakeClient.onFetchLastLocation = { callbacks -> callbacks.onSuccess(cachedLocation) }
            val disabledResult = dataSource.loadCurrentLocation()
            assertEquals(Result.Error(DomainError.Location.Disabled), disabledResult)
            assertEquals(lastCallsBeforeDenied, fakeClient.fetchLastLocationCalls)

            fakeClient.onFetchCurrentLocation = { _, _, callbacks ->
                callbacks.onFailure(ApiException(Status(CommonStatusCodes.INTERNAL_ERROR)))
            }
            val apiErrorResult = dataSource.loadCurrentLocation()
            assertEquals(Result.Error(DomainError.Location.Unavailable), apiErrorResult)
            assertEquals(lastCallsBeforeDenied, fakeClient.fetchLastLocationCalls)
        }

    @Test
    fun `loadCurrentLocation cancels CancellationTokenSource and propagates CancellationException on cancellation`() =
        runTest {
            val fakeClient = FakeLocationClientAdapter(fineGranted = true, coarseGranted = true)
            val dataSource = LocationServerDataSourceImpl(
                locationClient = fakeClient,
                errorMapper = errorMapper,
            )

            var capturedToken: CancellationToken? = null
            var caughtCancellation = false
            fakeClient.onFetchCurrentLocation = { _, token, _ ->
                capturedToken = token
            }

            val inFlightJob = launch(start = CoroutineStart.UNDISPATCHED) {
                try {
                    dataSource.loadCurrentLocation()
                } catch (e: CancellationException) {
                    caughtCancellation = true
                    throw e
                }
            }

            val token = capturedToken
            assertNotNull(token)
            assertFalse(token!!.isCancellationRequested)

            inFlightJob.cancelAndJoin()

            assertTrue(token.isCancellationRequested)
            assertTrue(caughtCancellation)
            assertEquals(0, fakeClient.fetchLastLocationCalls)

            fakeClient.onFetchCurrentLocation = { _, _, callbacks ->
                callbacks.onCanceled()
            }

            val canceledDeferred = async { dataSource.loadCurrentLocation() }
            val cancelOutcome = runCatching { canceledDeferred.await() }
            assertTrue(cancelOutcome.isFailure)
            assertTrue(cancelOutcome.exceptionOrNull() is CancellationException)
            assertTrue(canceledDeferred.isCancelled)
            assertEquals(0, fakeClient.fetchLastLocationCalls)
        }

    private class FakeLocationClientAdapter(
        var fineGranted: Boolean = true,
        var coarseGranted: Boolean = true,
    ) : LocationClientAdapter {
        var fetchCurrentLocationCalls = 0
        var fetchLastLocationCalls = 0
        val requestedHighAccuracy = mutableListOf<Boolean>()
        var onFetchCurrentLocation: (Boolean, CancellationToken, LocationFetchCallbacks) -> Unit =
            { _, _, callbacks -> callbacks.onSuccess(null) }
        var onFetchLastLocation: (LocationFetchCallbacks) -> Unit =
            { callbacks -> callbacks.onSuccess(null) }

        override fun hasFineLocationPermission(): Boolean = fineGranted

        override fun hasCoarseLocationPermission(): Boolean = coarseGranted

        override fun fetchCurrentLocation(
            highAccuracy: Boolean,
            cancellationToken: CancellationToken,
            callbacks: LocationFetchCallbacks,
        ) {
            fetchCurrentLocationCalls++
            requestedHighAccuracy += highAccuracy
            onFetchCurrentLocation(highAccuracy, cancellationToken, callbacks)
        }

        override fun fetchLastLocation(callbacks: LocationFetchCallbacks) {
            fetchLastLocationCalls++
            onFetchLastLocation(callbacks)
        }
    }
}
