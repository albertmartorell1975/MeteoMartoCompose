package com.martorell.albert.meteomartocompose

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import com.martorell.albert.meteomartocompose.di.ApplicationScope
import com.martorell.albert.meteomartocompose.framework.worker.WorkScheduler
import dagger.Lazy
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Application entry point that keeps `HiltWorkerFactory` eager for on-demand WorkManager
 * `Configuration.Provider` initialization while deferring `WorkScheduler` graph creation onto
 * `@ApplicationScope` off the main thread.
 */
@HiltAndroidApp
class MeteoMartoApp : Application(), Configuration.Provider {

    @Inject
    internal lateinit var workerFactory: HiltWorkerFactory

    @Inject
    @ApplicationScope
    internal lateinit var applicationScope: CoroutineScope

    @Inject
    internal lateinit var workScheduler: Lazy<WorkScheduler>

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()

    override fun onCreate() {
        super.onCreate()
        applicationScope.launch {
            workScheduler.get().schedulePeriodicTemperatureCheck()
        }
    }
}
