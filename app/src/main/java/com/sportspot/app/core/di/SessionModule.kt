package com.sportspot.app.core.di

import com.sportspot.app.core.session.KeystoreCipher
import com.sportspot.app.core.session.SessionCipher
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
interface SessionModule {
    @Binds
    fun bindSessionCipher(cipher: KeystoreCipher): SessionCipher
}
