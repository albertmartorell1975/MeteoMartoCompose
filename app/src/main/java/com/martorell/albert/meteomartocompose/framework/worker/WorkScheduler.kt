package com.martorell.albert.meteomartocompose.framework.worker

import android.content.Context
import android.util.Log
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.OutOfQuotaPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.martorell.albert.meteomartocompose.data.auth.repositories.AuthRepository
import com.martorell.albert.meteomartocompose.data.remoteconfig.RemoteConfigRepository
import com.martorell.albert.meteomartocompose.di.ApplicationScope
import com.martorell.albert.meteomartocompose.utils.AppConstants
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

/** Internal WorkManager boundary enabling pure-JVM testing of scheduling and logout cancellation. */
internal interface TemperatureWorkClient {
    fun enqueueUniquePeriodic(workName: String, intervalMinutes: Long)
    fun enqueueExpeditedThresholdCheck(tag: String)
    fun cancelAll(workName: String, tag: String)
}

/**
 * [WorkScheduler] is a specialized infrastructure component responsible for orchestrating background tasks.
 * Following Clean Architecture and Reactive patterns, it observes the application state to ensure
 * synchronization between User Session (Auth) and Background Execution (WorkManager).
 */
@Singleton
class WorkScheduler internal constructor(
    private val remoteConfigRepository: RemoteConfigRepository,
    private val authRepository: AuthRepository,
    private val scope: CoroutineScope,
    private val workClient: TemperatureWorkClient,
) {

    @Inject
    constructor(
        @ApplicationContext context: Context,
        remoteConfigRepository: RemoteConfigRepository,
        authRepository: AuthRepository,
        @ApplicationScope scope: CoroutineScope,
    ) : this(
        remoteConfigRepository = remoteConfigRepository,
        authRepository = authRepository,
        scope = scope,
        workClient = AndroidWorkManagerClient(context),
    )

    /**
     * Entry point to initiate the reactive observation of the background check.
     * It manages the lifecycle of the Worker based on the user's authentication status (SSOT).
     */
    fun schedulePeriodicTemperatureCheck() {
        Log.d(TAG, "[WorkScheduler] Initializing monitoring...")
        scope.launch {
            // Observe the authentication state flow.
            // This ensures that background work ONLY happens during an active session.
            authRepository.isUserLoggedIn
                .distinctUntilChanged()
                .collectLatest { isLoggedIn ->
                    Log.d(TAG, "[WorkScheduler] Auth state changed: isLoggedIn=$isLoggedIn")
                    if (isLoggedIn) {
                        coroutineScope {
                            // User is logged in: Start dynamic interval observation
                            launch { observeIntervalAndSchedule() }
                            // Start threshold observation for reactive approach
                            launch { observeThresholdAndTrigger() }
                        }
                    } else {
                        // User logged out: Tear down all background activities to preserve privacy and battery
                        cancelAllWork()
                    }
                }
        }
    }

    /**
     * Explicitly cancels both the unique periodic work and any tagged one-time threshold checks.
     * Used when the domain state changes to 'Not Authenticated'.
     */
    fun cancelAllWork() {
        workClient.cancelAll(TemperatureCheckWorker.WORK_NAME, THRESHOLD_CHECK_TAG)
    }

    private suspend fun observeIntervalAndSchedule() {
        remoteConfigRepository.getWeatherCheckInterval()
            .distinctUntilChanged()
            .collect { intervalMinutes ->
                Log.d(TAG, "[WorkScheduler] Interval update: $intervalMinutes min")
                workClient.enqueueUniquePeriodic(TemperatureCheckWorker.WORK_NAME, intervalMinutes)
            }
    }

    private suspend fun observeThresholdAndTrigger() {
        Log.d(TAG, "[WorkScheduler] Subscribing to Threshold changes...")
        remoteConfigRepository.getTemperatureThreshold()
            .collect { threshold ->
                Log.d(TAG, "[WorkScheduler] THRESHOLD EMITTED from Flow: $threshold. Triggering Worker.")
                workClient.enqueueExpeditedThresholdCheck(THRESHOLD_CHECK_TAG)
            }
    }

    companion object {
        private const val TAG = AppConstants.DEBUG_TAG
        const val THRESHOLD_CHECK_TAG = "TemperatureThresholdCheck"
    }
}

private class AndroidWorkManagerClient(
    private val context: Context,
) : TemperatureWorkClient {

    override fun enqueueUniquePeriodic(workName: String, intervalMinutes: Long) {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        // PeriodicWorkRequestBuilder ensures that the check is repeated over time.
        val workRequest = PeriodicWorkRequestBuilder<TemperatureCheckWorker>(
            intervalMinutes, TimeUnit.MINUTES,
        ).setConstraints(constraints)
            .build()

        // UPDATE policy refreshes the interval without losing scheduled work progress.
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            workName,
            ExistingPeriodicWorkPolicy.UPDATE,
            workRequest,
        )
    }

    override fun enqueueExpeditedThresholdCheck(tag: String) {
        // Trigger an EXPEDITED check. This tells Android to ignore standard background delays.
        val request = OneTimeWorkRequestBuilder<TemperatureCheckWorker>()
            .addTag(tag)
            .setExpedited(OutOfQuotaPolicy.RUN_AS_NON_EXPEDITED_WORK_REQUEST)
            .build()
        WorkManager.getInstance(context).enqueue(request)
    }

    override fun cancelAll(workName: String, tag: String) {
        val workManager = WorkManager.getInstance(context)
        workManager.cancelUniqueWork(workName)
        workManager.cancelAllWorkByTag(tag)
    }
}
