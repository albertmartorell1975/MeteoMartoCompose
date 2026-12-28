package com.martorell.albert.meteomartocompose.data.remoteconfig

import com.martorell.albert.meteomartocompose.data.remoteconfig.mappers.RemoteConfigMapper
import com.martorell.albert.meteomartocompose.data.remoteconfig.sources.RemoteConfigDataSource
import com.martorell.albert.meteomartocompose.domain.model.DomainError
import com.martorell.albert.meteomartocompose.domain.model.Result
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.onSubscription
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class RemoteConfigRepositoryImplTest {

    private val mapper = RemoteConfigMapper(
        defaultThreshold = RemoteConfigMapper.DEFAULT_THRESHOLD,
        minLimit = RemoteConfigMapper.MIN_TEMP_LIMIT,
        maxLimit = RemoteConfigMapper.MAX_TEMP_LIMIT,
        defaultInterval = RemoteConfigMapper.DEFAULT_INTERVAL,
        minInterval = RemoteConfigMapper.MIN_INTERVAL,
    )

    @Test
    fun `thresholdFlow stays lazy until first subscriber then shares mapped updates with replay across subscribers`() =
        runTest {
            val fakeDataSource = FakeRemoteConfigDataSource()
            val repository = RemoteConfigRepositoryImpl(
                remoteConfigDataSource = fakeDataSource,
                mapper = mapper,
                scope = backgroundScope,
            )

            runCurrent()
            assertEquals(0, fakeDataSource.thresholdFlowAccessCount)
            assertEquals(0, fakeDataSource.thresholdCollectionCount)

            val sharedFlow = repository.getTemperatureThreshold()
            runCurrent()
            assertEquals(1, fakeDataSource.thresholdFlowAccessCount)
            assertEquals(0, fakeDataSource.thresholdCollectionCount)

            val firstEmissions = mutableListOf<Double>()
            val firstJob = launch {
                sharedFlow.collect { firstEmissions += it }
            }
            runCurrent()
            assertEquals(1, fakeDataSource.thresholdCollectionCount)

            fakeDataSource.emitThreshold(Result.Success(34.5))
            fakeDataSource.emitThreshold(Result.Error(DomainError.Network.NoInternet))
            fakeDataSource.emitThreshold(Result.Success(28.0))
            runCurrent()
            assertEquals(
                listOf(34.5, RemoteConfigMapper.DEFAULT_THRESHOLD, 28.0),
                firstEmissions,
            )

            firstJob.cancel()
            runCurrent()
            fakeDataSource.emitThreshold(Result.Success(26.5))
            runCurrent()

            val secondEmissions = mutableListOf<Double>()
            val secondJob = launch {
                repository.getTemperatureThreshold().collect { secondEmissions += it }
            }
            runCurrent()
            assertEquals(1, fakeDataSource.thresholdFlowAccessCount)
            assertEquals(1, fakeDataSource.thresholdCollectionCount)
            assertEquals(listOf(26.5), secondEmissions)

            secondJob.cancel()
        }

    private class FakeRemoteConfigDataSource : RemoteConfigDataSource {
        private val thresholdEvents = MutableSharedFlow<Result<Double, DomainError>>()

        var thresholdFlowAccessCount: Int = 0
            private set

        var thresholdCollectionCount: Int = 0
            private set

        suspend fun emitThreshold(result: Result<Double, DomainError>) {
            thresholdEvents.emit(result)
        }

        override fun getTemperatureThreshold(): Flow<Result<Double, DomainError>> {
            thresholdFlowAccessCount++
            return thresholdEvents.onSubscription {
                thresholdCollectionCount++
            }
        }

        override fun getWeatherCheckInterval(): Flow<Result<Long, DomainError>> = flow { }
    }
}
