package com.sportspot.app.core.integrity

import android.content.Context
import android.util.Log
import com.google.android.play.core.integrity.IntegrityManagerFactory
import com.google.android.play.core.integrity.StandardIntegrityException
import com.google.android.play.core.integrity.StandardIntegrityManager.PrepareIntegrityTokenRequest
import com.google.android.play.core.integrity.StandardIntegrityManager.StandardIntegrityTokenProvider
import com.google.android.play.core.integrity.StandardIntegrityManager.StandardIntegrityTokenRequest
import com.google.android.play.core.integrity.model.StandardIntegrityErrorCode
import com.sportspot.app.BuildConfig
import com.sportspot.app.core.util.await
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Play Integrity *standard* requests: the token provider is prepared once (warm-up at app start,
 * it takes a moment), after which each token takes a few hundred milliseconds.
 *
 * Without a Cloud project number (development builds) no tokens are requested; the server runs
 * with integrity checks off in development. Failures return null: the server decides what a
 * request without a token may do.
 */
@Singleton
class IntegrityTokenProvider @Inject constructor(@ApplicationContext private val context: Context) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val manager by lazy { IntegrityManagerFactory.createStandard(context) }
    private val mutex = Mutex()
    @Volatile private var provider: StandardIntegrityTokenProvider? = null

    val enabled: Boolean get() = BuildConfig.CLOUD_PROJECT_NUMBER != 0L

    fun warmUp() {
        if (enabled) scope.launch { provider() }
    }

    private suspend fun provider(): StandardIntegrityTokenProvider? = mutex.withLock {
        provider ?: runCatching {
            manager.prepareIntegrityToken(
                PrepareIntegrityTokenRequest.builder().setCloudProjectNumber(BuildConfig.CLOUD_PROJECT_NUMBER).build(),
            ).await()
        }.onFailure { Log.w(TAG, "Play Integrity unavailable", it) }.getOrNull()?.also { provider = it }
    }

    /** A token whose requestHash is [requestHash], or null if Play can't provide one right now. */
    suspend fun token(requestHash: String): String? {
        if (!enabled) return null
        repeat(2) {
            val current = provider() ?: return null
            try {
                return current.request(StandardIntegrityTokenRequest.builder().setRequestHash(requestHash).build())
                    .await()
                    .token()
            } catch (e: StandardIntegrityException) {
                // A provider expires after a while: prepare a new one and try once more.
                if (e.errorCode == StandardIntegrityErrorCode.INTEGRITY_TOKEN_PROVIDER_INVALID) {
                    provider = null
                } else {
                    Log.w(TAG, "Integrity token failed: ${e.errorCode}")
                    return null
                }
            } catch (e: Exception) {
                Log.w(TAG, "Integrity token failed", e)
                return null
            }
        }
        return null
    }

    private companion object {
        const val TAG = "Integrity"
    }
}
