package com.martorell.albert.meteomartocompose.di

import android.app.Application
import android.content.Context
import androidx.room.Room
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.martorell.albert.meteomartocompose.BuildConfig
import com.martorell.albert.meteomartocompose.data.city.CityWeatherServerDataSource
import com.martorell.albert.meteomartocompose.data.server.APIKeyInterceptor
import com.martorell.albert.meteomartocompose.framework.db.MIGRATION_2_3
import com.martorell.albert.meteomartocompose.framework.db.MIGRATION_3_4
import com.martorell.albert.meteomartocompose.framework.db.MIGRATION_4_5
import com.martorell.albert.meteomartocompose.framework.db.MeteoMartoDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import javax.inject.Qualifier
import javax.inject.Singleton

/** Qualifier for the application-scoped coroutine scope running background orchestration on `SupervisorJob() + Dispatchers.Default`. */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class ApplicationScope

/** Qualifier for the injected [CoroutineDispatcher] reserved for blocking or non-main-safe I/O calls. */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class IoDispatcher

@Module
@InstallIn(SingletonComponent::class)
object AppProvideModule {

    private const val ROOM_DATABASE = "MeteoMartoDatabase"

    @Provides
    @Singleton
    fun providesDatabase(app: Application): MeteoMartoDatabase = Room.databaseBuilder(
        app,
        MeteoMartoDatabase::class.java,
        ROOM_DATABASE,
    ).addMigrations(MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5)
        .build()

    @Provides
    @Singleton
    fun provideFusedLocationProviderClient(
        @ApplicationContext context: Context
    ): FusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(context)

    @Singleton
    @Provides
    fun providesHttpLoggingInterceptor(): HttpLoggingInterceptor = HttpLoggingInterceptor()
        .apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

    @Singleton
    @Provides
    fun providesOkHttpClient(
        httpLoggingInterceptor: HttpLoggingInterceptor,
        apiKeyInterceptor: APIKeyInterceptor
    ): OkHttpClient =
        OkHttpClient
            .Builder()
            .addInterceptor(httpLoggingInterceptor)
            .addInterceptor(apiKeyInterceptor)
            .build()

    @Singleton
    @Provides
    fun provideRetrofit(okHttpClient: OkHttpClient): Retrofit = Retrofit.Builder()
        .addConverterFactory(GsonConverterFactory.create())
        .baseUrl(BuildConfig.API_WB_BASE)
        .client(okHttpClient)
        .build()

    @Singleton
    @Provides
    fun providesCityWeatherServerDataSource(retrofit: Retrofit): CityWeatherServerDataSource =
        retrofit.create(CityWeatherServerDataSource::class.java)

    @Provides
    @Singleton
    @IoDispatcher
    fun provideIoDispatcher(): CoroutineDispatcher = Dispatchers.IO

    @Provides
    @Singleton
    @ApplicationScope
    fun provideApplicationScope(): CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
}
