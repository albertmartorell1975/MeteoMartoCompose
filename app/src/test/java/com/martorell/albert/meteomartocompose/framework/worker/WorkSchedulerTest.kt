package com.martorell.albert.meteomartocompose.framework.worker

import com.martorell.albert.meteomartocompose.data.remoteconfig.RemoteConfigRepository
import com.martorell.albert.meteomartocompose.testutil.fakes.FakeAuthRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class WorkSchedulerTest {

    @Test
    fun `authenticated session schedules unique periodic work and tagged expedited threshold checks while deduplicating intervals`() =
        runTest {
            val authRepository = FakeAuthRepository()
            val remoteConfigRepository = ReplayableRemoteConfigRepository(
                initialThreshold = 30.0,
                initialInterval = 60L,
            )
            val workClient = FakeTemperatureWorkClient()
            val scheduler = WorkScheduler(
                remoteConfigRepository = remoteConfigRepository,
                authRepository = authRepository,
                scope = backgroundScope,
                workClient = workClient,
            )

            scheduler.schedulePeriodicTemperatureCheck()
            runCurrent()
            assertEquals(
                listOf(TemperatureCheckWorker.WORK_NAME to WorkScheduler.THRESHOLD_CHECK_TAG),
                workClient.cancelCalls,
            )
            assertTrue(workClient.periodicCalls.isEmpty())
            assertTrue(workClient.expeditedTags.isEmpty())

            authRepository.isUserLoggedInFlow.value = true
            runCurrent()
            assertEquals(
                listOf(TemperatureCheckWorker.WORK_NAME to 60L),
                workClient.periodicCalls,
            )
            assertEquals(
                listOf(WorkScheduler.THRESHOLD_CHECK_TAG),
                workClient.expeditedTags,
            )

            remoteConfigRepository.emitInterval(60L)
            runCurrent()
            assertEquals(1, workClient.periodicCalls.size)

            remoteConfigRepository.emitInterval(30L)
            remoteConfigRepository.emitThreshold(35.0)
            runCurrent()
            assertEquals(
                listOf(
                    TemperatureCheckWorker.WORK_NAME to 60L,
                    TemperatureCheckWorker.WORK_NAME to 30L,
                ),
                workClient.periodicCalls,
            )
            assertEquals(
                listOf(
                    WorkScheduler.THRESHOLD_CHECK_TAG,
                    WorkScheduler.THRESHOLD_CHECK_TAG,
                ),
                workClient.expeditedTags,
            )
        }

    @Test
    fun `logout cancels structured collectors and cancels both unique periodic work and tagged threshold checks without leaks across re-login`() =
        runTest {
            val authRepository = FakeAuthRepository()
            val remoteConfigRepository = ReplayableRemoteConfigRepository(
                initialThreshold = 30.0,
                initialInterval = 60L,
            )
            val workClient = FakeTemperatureWorkClient()
            val scheduler = WorkScheduler(
                remoteConfigRepository = remoteConfigRepository,
                authRepository = authRepository,
                scope = backgroundScope,
                workClient = workClient,
            )

            authRepository.isUserLoggedInFlow.value = true
            scheduler.schedulePeriodicTemperatureCheck()
            runCurrent()
            assertEquals(1, workClient.periodicCalls.size)
            assertEquals(1, workClient.expeditedTags.size)
            assertTrue(workClient.cancelCalls.isEmpty())

            authRepository.isUserLoggedInFlow.value = false
            runCurrent()
            assertEquals(
                listOf(TemperatureCheckWorker.WORK_NAME to WorkScheduler.THRESHOLD_CHECK_TAG),
                workClient.cancelCalls,
            )

            remoteConfigRepository.emitInterval(45L)
            remoteConfigRepository.emitThreshold(40.0)
            runCurrent()
            assertEquals(1, workClient.periodicCalls.size)
            assertEquals(1, workClient.expeditedTags.size)

            authRepository.isUserLoggedInFlow.value = true
            runCurrent()
            assertEquals(
                listOf(
                    TemperatureCheckWorker.WORK_NAME to 60L,
                    TemperatureCheckWorker.WORK_NAME to 45L,
                ),
                workClient.periodicCalls,
            )
            assertEquals(
                listOf(
                    WorkScheduler.THRESHOLD_CHECK_TAG,
                    WorkScheduler.THRESHOLD_CHECK_TAG,
                ),
                workClient.expeditedTags,
            )

            remoteConfigRepository.emitInterval(20L)
            remoteConfigRepository.emitThreshold(33.0)
            runCurrent()
            assertEquals(
                listOf(
                    TemperatureCheckWorker.WORK_NAME to 60L,
                    TemperatureCheckWorker.WORK_NAME to 45L,
                    TemperatureCheckWorker.WORK_NAME to 20L,
                ),
                workClient.periodicCalls,
            )
            assertEquals(
                listOf(
                    WorkScheduler.THRESHOLD_CHECK_TAG,
                    WorkScheduler.THRESHOLD_CHECK_TAG,
                    WorkScheduler.THRESHOLD_CHECK_TAG,
                ),
                workClient.expeditedTags,
            )
        }

    private class ReplayableRemoteConfigRepository(
        initialThreshold: Double,
        initialInterval: Long,
    ) : RemoteConfigRepository {
        private val thresholdFlow = MutableSharedFlow<Double>(replay = 1).apply {
            tryEmit(initialThreshold)
        }
        private val intervalFlow = MutableSharedFlow<Long>(replay = 1).apply {
            tryEmit(initialInterval)
        }

        override fun getTemperatureThreshold(): Flow<Double> = thresholdFlow

        override fun getWeatherCheckInterval(): Flow<Long> = intervalFlow

        suspend fun emitThreshold(value: Double) {
            thresholdFlow.emit(value)
        }

        suspend fun emitInterval(value: Long) {
            intervalFlow.emit(value)
        }
    }

    private class FakeTemperatureWorkClient : TemperatureWorkClient {
        val periodicCalls = mutableListOf<Pair<String, Long>>()
        val expeditedTags = mutableListOf<String>()
        val cancelCalls = mutableListOf<Pair<String, String>>()

        override fun enqueueUniquePeriodic(workName: String, intervalMinutes: Long) {
            periodicCalls += workName to intervalMinutes
        }

        override fun enqueueExpeditedThresholdCheck(tag: String) {
            expeditedTags += tag
        }

        override fun cancelAll(workName: String, tag: String) {
            cancelCalls += workName to tag
        }
    }
}
