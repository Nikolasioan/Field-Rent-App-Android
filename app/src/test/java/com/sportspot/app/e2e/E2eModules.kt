package com.sportspot.app.e2e

import com.sportspot.app.core.di.ApiBaseUrl
import com.sportspot.app.core.di.ApiConfigModule
import com.sportspot.app.core.di.SessionModule
import com.sportspot.app.core.session.SessionCipher
import dagger.Module
import dagger.Provides
import dagger.hilt.components.SingletonComponent
import dagger.hilt.testing.TestInstallIn
import java.util.Base64
import javax.inject.Singleton

/** Points the app at the backend the end-to-end tests run against (see [E2eConfig]). */
@Module
@TestInstallIn(components = [SingletonComponent::class], replaces = [ApiConfigModule::class])
object E2eApiConfigModule {
    @Provides
    @ApiBaseUrl
    fun provideApiBaseUrl(): String = E2eConfig.apiBaseUrl
}

/** Robolectric has no Android Keystore: tests keep the session in plain (Base64) text. */
@Module
@TestInstallIn(components = [SingletonComponent::class], replaces = [SessionModule::class])
object E2eSessionModule {
    @Provides
    @Singleton
    fun provideSessionCipher(): SessionCipher = object : SessionCipher {
        override fun encrypt(plain: String): String = Base64.getEncoder().encodeToString(plain.toByteArray())
        override fun decrypt(encoded: String): String? = runCatching { String(Base64.getDecoder().decode(encoded)) }.getOrNull()
    }
}
