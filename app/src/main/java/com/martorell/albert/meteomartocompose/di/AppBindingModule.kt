package com.martorell.albert.meteomartocompose.di

import com.martorell.albert.meteomartocompose.data.city.repositories.PermissionChecker
import com.martorell.albert.meteomartocompose.data.city.repositories.PermissionRepository
import com.martorell.albert.meteomartocompose.data.city.sources.NetworkMonitor
import com.martorell.albert.meteomartocompose.data.city.sources.SystemService
import com.martorell.albert.meteomartocompose.data.cityweather.PermissionRepositoryImpl
import com.martorell.albert.meteomartocompose.data.error.AndroidErrorMapper
import com.martorell.albert.meteomartocompose.data.preferences.UserPreferences
import com.martorell.albert.meteomartocompose.data.util.ErrorMapper
import com.martorell.albert.meteomartocompose.framework.preferences.UserPreferencesImpl
import com.martorell.albert.meteomartocompose.framework.system.AndroidNetworkMonitor
import com.martorell.albert.meteomartocompose.framework.system.AndroidSystemService
import com.martorell.albert.meteomartocompose.utils.AndroidAppLogger
import com.martorell.albert.meteomartocompose.utils.AndroidPermissionChecker
import com.martorell.albert.meteomartocompose.utils.AppLifecycleObserver
import com.martorell.albert.meteomartocompose.utils.AppLifecycleObserverImpl
import com.martorell.albert.meteomartocompose.utils.AppLogger
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AppBindingModule {

    @Binds
    @Singleton
    abstract fun bindPermissionRepository(
        impl: PermissionRepositoryImpl,
    ): PermissionRepository

    @Binds
    @Singleton
    abstract fun bindPermissionChecker(
        impl: AndroidPermissionChecker,
    ): PermissionChecker

    @Binds
    @Singleton
    abstract fun bindAppLifecycleObserver(
        impl: AppLifecycleObserverImpl,
    ): AppLifecycleObserver

    @Binds
    @Singleton
    abstract fun bindUserPreferences(
        impl: UserPreferencesImpl,
    ): UserPreferences

    @Binds
    @Singleton
    abstract fun bindSystemService(
        impl: AndroidSystemService,
    ): SystemService

    @Binds
    @Singleton
    abstract fun bindNetworkMonitor(
        impl: AndroidNetworkMonitor,
    ): NetworkMonitor

    @Binds
    @Singleton
    abstract fun bindAppLogger(
        impl: AndroidAppLogger,
    ): AppLogger

    @Binds
    @Singleton
    abstract fun bindErrorMapper(
        impl: AndroidErrorMapper,
    ): ErrorMapper
}