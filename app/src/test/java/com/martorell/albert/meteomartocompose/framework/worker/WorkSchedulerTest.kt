package com.martorell.albert.meteomartocompose.framework.worker

import com.martorell.albert.meteomartocompose.testutil.fakes.FakeAuthRepository
import com.martorell.albert.meteomartocompose.testutil.fakes.FakeRemoteConfigRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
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
            val remoteConfigRepository = FakeRemoteConfigRepository(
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

            remoteConfigRepository.intervalFlow.value = 60L
            runCurrent()
            assertEquals(1, workClient.periodicCalls.size)

            remoteConfigRepository.intervalFlow.value = 30L
            remoteConfigRepository.thresholdFlow.value = 35.0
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
            val remoteConfigRepository = FakeRemoteConfigRepository(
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

            remoteConfigRepository.intervalFlow.value = 45L
            remoteConfigRepository.thresholdFlow.value = 40.0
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

            remoteConfigRepository.intervalFlow.value = 20L
            remoteConfigRepository.thresholdFlow.value = 33.0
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
