package com.martorell.albert.meteomartocompose.framework.remoteconfig

import com.martorell.albert.meteomartocompose.data.error.AndroidErrorMapper
import com.martorell.albert.meteomartocompose.domain.model.DomainError
import com.martorell.albert.meteomartocompose.domain.model.Result
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Runnable
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestCoroutineScheduler
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.coroutines.CoroutineContext

@OptIn(ExperimentalCoroutinesApi::class)
class FirebaseRemoteConfigDataSourceImplTest {

    @Test
    fun `defers FirebaseRemoteConfig resolution until collection on ioDispatcher and emits error on synchronous failure`() =
        runTest {
            val ioDispatcher = TrackingDispatcher(testScheduler)
            val sentinel = IllegalStateException("stop after lazy resolution")
            var lazyGetCount = 0
            val ranOnIoDispatcher = mutableListOf<Boolean>()
            val dataSource = FirebaseRemoteConfigDataSourceImpl(
                remoteConfigProvider = {
                    lazyGetCount++
                    ranOnIoDispatcher += ioDispatcher.isActiveOnCurrentThread
                    throw sentinel
                },
                errorMapper = AndroidErrorMapper(),
                ioDispatcher = ioDispatcher,
            )

            assertEquals(0, lazyGetCount)
            assertEquals(0, ioDispatcher.dispatchCount)
            assertFalse(ioDispatcher.isActiveOnCurrentThread)

            val thresholdFlow = dataSource.getTemperatureThreshold()
            val intervalFlow = dataSource.getWeatherCheckInterval()
            assertEquals(0, lazyGetCount)
            assertEquals(0, ioDispatcher.dispatchCount)

            val thresholdResult = thresholdFlow.first()
            assertEquals(Result.Error(DomainError.Unknown), thresholdResult)
            assertEquals(1, lazyGetCount)
            assertEquals(listOf(true), ranOnIoDispatcher)
            assertTrue(ioDispatcher.dispatchCount > 0)
            assertFalse(ioDispatcher.isActiveOnCurrentThread)

            val intervalResult = intervalFlow.first()
            assertEquals(Result.Error(DomainError.Unknown), intervalResult)
            assertEquals(2, lazyGetCount)
            assertEquals(listOf(true, true), ranOnIoDispatcher)
            assertFalse(ioDispatcher.isActiveOnCurrentThread)
        }

    private class TrackingDispatcher(
        scheduler: TestCoroutineScheduler,
    ) : CoroutineDispatcher() {
        private val delegate = StandardTestDispatcher(scheduler)
        private val active = ThreadLocal.withInitial { false }

        var dispatchCount: Int = 0
            private set

        val isActiveOnCurrentThread: Boolean
            get() = active.get() == true

        override fun dispatch(context: CoroutineContext, block: Runnable) {
            dispatchCount++
            delegate.dispatch(context) {
                val previous = active.get()
                active.set(true)
                try {
                    block.run()
                } finally {
                    active.set(previous)
                }
            }
        }
    }
}
