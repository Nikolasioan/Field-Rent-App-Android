package com.sportspot.app.core.notifications

import android.util.Log
import com.google.firebase.messaging.FirebaseMessaging
import com.sportspot.app.BuildConfig
import com.sportspot.app.core.network.ApiResult
import com.sportspot.app.core.network.apiCall
import com.sportspot.app.core.network.api.NotificationApi
import com.sportspot.app.core.network.api.PushDeviceRequest
import com.sportspot.app.core.session.SessionManager
import com.sportspot.app.core.session.SessionState
import com.sportspot.app.core.util.await
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Keeps the API told which account this install's push token belongs to.
 *
 * - Signed in (every app start, every new sign-in session, every token rotation): register.
 * - Signed out: delete the Firebase token, so this phone stops receiving the previous account's
 *   notifications even if it was offline when the server ended the session.
 */
@Singleton
class PushRegistrar @Inject constructor(
    private val session: SessionManager,
    private val api: NotificationApi,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val mutex = Mutex()
    private var started = false

    fun start() {
        if (started || !PushConfig.configured) return
        started = true
        scope.launch {
            var wasSignedIn = false
            combine(session.state, session.sessionStarts) { state, generation -> state to generation }
                .distinctUntilChanged { old, new -> old.first.userId() == new.first.userId() && old.second == new.second }
                .collect { (state, _) ->
                    when (state) {
                        is SessionState.SignedIn -> {
                            wasSignedIn = true
                            register(null)
                        }
                        SessionState.SignedOut -> if (wasSignedIn) {
                            wasSignedIn = false
                            forgetToken()
                        }
                        SessionState.Loading -> Unit
                    }
                }
        }
    }

    /** Firebase rotated the token (or issued the first one). */
    fun onNewToken(token: String) {
        if (session.currentUser != null) scope.launch { register(token) }
    }

    private suspend fun register(knownToken: String?) = mutex.withLock {
        val token = knownToken ?: runCatching { FirebaseMessaging.getInstance().token.await() }
            .onFailure { Log.w(TAG, "No push token yet", it) }
            .getOrNull() ?: return@withLock
        val result = apiCall {
            api.registerDevice(
                PushDeviceRequest(token = token, appVersion = BuildConfig.VERSION_NAME, timezone = ZoneId.systemDefault().id),
            )
        }
        if (result is ApiResult.Failure) Log.w(TAG, "Push registration failed: ${result.error}")
    }

    private suspend fun forgetToken() = mutex.withLock {
        runCatching { FirebaseMessaging.getInstance().deleteToken().await() }
    }

    private fun SessionState.userId(): String? = (this as? SessionState.SignedIn)?.user?.id

    private companion object {
        const val TAG = "PushRegistrar"
    }
}
