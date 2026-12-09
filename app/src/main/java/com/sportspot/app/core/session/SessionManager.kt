package com.sportspot.app.core.session

import com.sportspot.app.core.model.AuthTokens
import com.sportspot.app.core.model.User
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

sealed interface SessionState {
    data object Loading : SessionState
    data object SignedOut : SessionState
    data class SignedIn(val user: User) : SessionState
}

/** Single source of truth for "who is signed in". */
@Singleton
class SessionManager @Inject constructor(private val tokenStore: TokenStore) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val _state = MutableStateFlow<SessionState>(SessionState.Loading)
    val state: StateFlow<SessionState> = _state.asStateFlow()

    val currentUser: User? get() = (state.value as? SessionState.SignedIn)?.user

    private val _sessionStarts = MutableStateFlow(0)

    /** Counts sign-ins (including the new session after a password change), for push registration. */
    val sessionStarts: StateFlow<Int> = _sessionStarts.asStateFlow()

    init {
        scope.launch {
            val stored = tokenStore.load()
            _state.value = stored?.let { SessionState.SignedIn(it.user) } ?: SessionState.SignedOut
        }
    }

    suspend fun signIn(tokens: AuthTokens) {
        tokenStore.save(StoredSession(tokens.accessToken, tokens.refreshToken, tokens.user))
        _state.value = SessionState.SignedIn(tokens.user)
        _sessionStarts.value += 1
    }

    /** Called by the authenticator after a silent token refresh. */
    suspend fun updateTokens(tokens: AuthTokens) {
        tokenStore.save(StoredSession(tokens.accessToken, tokens.refreshToken, tokens.user))
        if (_state.value is SessionState.SignedIn) _state.value = SessionState.SignedIn(tokens.user)
    }

    suspend fun updateUser(user: User) {
        val stored = tokenStore.load() ?: return
        tokenStore.save(stored.copy(user = user))
        _state.value = SessionState.SignedIn(user)
    }

    suspend fun signOut() {
        tokenStore.clear()
        _state.value = SessionState.SignedOut
    }

    /** Session was revoked server-side (refresh failed): sign out without calling the API. */
    fun onSessionExpired() {
        scope.launch { signOut() }
    }
}
