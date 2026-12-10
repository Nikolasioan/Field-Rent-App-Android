package com.sportspot.app.core.di

import com.sportspot.app.BuildConfig
import com.sportspot.app.core.integrity.IntegrityInterceptor
import com.sportspot.app.core.network.AuthInterceptor
import com.sportspot.app.core.network.TokenAuthenticator
import com.sportspot.app.core.network.api.AuthApi
import com.sportspot.app.core.network.api.BookingApi
import com.sportspot.app.core.network.api.CompanyApi
import com.sportspot.app.core.network.api.LeagueApi
import com.sportspot.app.core.network.api.NotificationApi
import com.sportspot.app.core.network.api.OwnerApi
import com.sportspot.app.core.network.api.PromotionApi
import com.sportspot.app.core.network.api.RefreshApi
import com.sportspot.app.core.network.api.ReviewApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonNamingStrategy
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideJson(): Json = Json {
        ignoreUnknownKeys = true // forward compatible with newer API versions
        encodeDefaults = true
        coerceInputValues = true // unknown enum values fall back to defaults instead of crashing
        namingStrategy = JsonNamingStrategy.SnakeCase
    }

    private fun baseClient(): OkHttpClient.Builder = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .apply {
            if (BuildConfig.DEBUG) {
                addInterceptor(
                    HttpLoggingInterceptor().apply {
                        level = HttpLoggingInterceptor.Level.BASIC
                        redactHeader("Authorization")
                    },
                )
            }
        }

    @Provides
    @Singleton
    fun provideOkHttp(
        authInterceptor: AuthInterceptor,
        authenticator: TokenAuthenticator,
        integrityInterceptor: IntegrityInterceptor,
    ): OkHttpClient =
        baseClient()
            .addInterceptor(authInterceptor)
            .addNetworkInterceptor(integrityInterceptor)
            .authenticator(authenticator)
            .build()

    @Provides
    @Singleton
    fun provideRetrofit(client: OkHttpClient, json: Json, @ApiBaseUrl baseUrl: String): Retrofit = Retrofit.Builder()
        .baseUrl(baseUrl)
        .client(client)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()

    /** Plain client for the refresh call, so it can never recurse into the authenticator. */
    @Provides
    @Singleton
    @Named("refresh")
    fun provideRefreshRetrofit(json: Json, @ApiBaseUrl baseUrl: String): Retrofit = Retrofit.Builder()
        .baseUrl(baseUrl)
        .client(baseClient().build())
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()

    @Provides
    @Singleton
    fun provideRefreshApi(@Named("refresh") retrofit: Retrofit): RefreshApi = retrofit.create(RefreshApi::class.java)

    @Provides
    @Singleton
    fun provideAuthApi(retrofit: Retrofit): AuthApi = retrofit.create(AuthApi::class.java)

    @Provides
    @Singleton
    fun provideCompanyApi(retrofit: Retrofit): CompanyApi = retrofit.create(CompanyApi::class.java)

    @Provides
    @Singleton
    fun provideBookingApi(retrofit: Retrofit): BookingApi = retrofit.create(BookingApi::class.java)

    @Provides
    @Singleton
    fun provideReviewApi(retrofit: Retrofit): ReviewApi = retrofit.create(ReviewApi::class.java)

    @Provides
    @Singleton
    fun provideOwnerApi(retrofit: Retrofit): OwnerApi = retrofit.create(OwnerApi::class.java)

    @Provides
    @Singleton
    fun providePromotionApi(retrofit: Retrofit): PromotionApi = retrofit.create(PromotionApi::class.java)

    @Provides
    @Singleton
    fun provideLeagueApi(retrofit: Retrofit): LeagueApi = retrofit.create(LeagueApi::class.java)

    @Provides
    @Singleton
    fun provideNotificationApi(retrofit: Retrofit): NotificationApi = retrofit.create(NotificationApi::class.java)
}
