package com.sportspot.app.core.di

import com.sportspot.app.BuildConfig
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Qualifier

/** Root of the REST API, ending in `/` (for example `https://api.sportspot.app/api/v1/`). */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class ApiBaseUrl

/** Where the API lives. Its own module so end-to-end tests can point the app at a local backend. */
@Module
@InstallIn(SingletonComponent::class)
object ApiConfigModule {
    @Provides
    @ApiBaseUrl
    fun provideApiBaseUrl(): String = BuildConfig.API_BASE_URL
}
