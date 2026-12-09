package com.sportspot.app.core.session

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.sportspot.app.core.model.User
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

private val Context.sessionDataStore by preferencesDataStore(name = "session")

@Serializable
data class StoredSession(val accessToken: String, val refreshToken: String, val user: User)

/**
 * Persists the session encrypted with [SessionCipher] (the Android Keystore in the app). Keeps an in-memory copy so the OkHttp
 * interceptor can read the access token synchronously without touching disk on every request.
 */
@Singleton
class TokenStore @Inject constructor(
    @ApplicationContext private val context: Context,
    private val cipher: SessionCipher,
    private val json: Json,
) {
    @Volatile
    private var cached: StoredSession? = null

    @Volatile
    private var loaded = false

    suspend fun load(): StoredSession? {
        if (loaded) return cached
        val encrypted = context.sessionDataStore.data.first()[KEY]
        cached = encrypted?.let { cipher.decrypt(it) }?.let { runCatching { json.decodeFromString(StoredSession.serializer(), it) }.getOrNull() }
        loaded = true
        return cached
    }

    /** Synchronous access for OkHttp threads (never called on the main thread). */
    fun current(): StoredSession? = if (loaded) cached else runBlocking { load() }

    suspend fun save(session: StoredSession) {
        cached = session
        loaded = true
        val encrypted = cipher.encrypt(json.encodeToString(StoredSession.serializer(), session))
        context.sessionDataStore.edit { it[KEY] = encrypted }
    }

    suspend fun clear() {
        cached = null
        loaded = true
        context.sessionDataStore.edit { it.remove(KEY) }
    }

    private companion object {
        val KEY = stringPreferencesKey("session_v1")
    }
}
