package com.martorell.albert.meteomartocompose.di

import javax.inject.Qualifier

/** Qualifier for the application-scoped coroutine scope running background orchestration on `SupervisorJob() + Dispatchers.Default`. */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class ApplicationScope

/** Qualifier for the injected `CoroutineDispatcher` reserved for blocking or non-main-safe I/O calls. */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class IoDispatcher
