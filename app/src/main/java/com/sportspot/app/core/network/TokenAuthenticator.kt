package com.sportspot.app.core.network

import com.sportspot.app.core.network.api.RefreshApi
import com.sportspot.app.core.network.api.RefreshRequest
import com.sportspot.app.core.session.SessionManager
import com.sportspot.app.core.session.TokenStore
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import javax.inject.Inject
import javax.inject.Provider

/**
 * On a 401, exchanges the refresh token for a new token pair (once, even if many requests fail at
 * the same time) and retries the request. If the refresh token is rejected, the user is signed out.
 */
class TokenAuthenticator @Inject constructor(
    private val tokenStore: TokenStore,
    private val refreshApi: Provider<RefreshApi>,
    private val sessionManager: Provider<SessionManager>,
) : Authenticator {

    override fun authenticate(route: Route?, response: Response): Request? {
        val failedToken = response.request.header("Authorization")?.removePrefix("Bearer ") ?: return null
        if (priorResponses(response) >= 2) return null
        // A wrong password on a re-authenticated action (delete account, change password) is a 401
        // too, but the session is fine: only refresh when the access token itself was rejected.
        if (!isTokenRejection(response)) return null

        synchronized(this) {
            val current = tokenStore.current() ?: return null
            if (current.accessToken != failedToken) {
                // Another request already refreshed the token while we were waiting.
                return response.request.withToken(current.accessToken)
            }
            val refreshed = runCatching { refreshApi.get().refresh(RefreshRequest(current.refreshToken)).execute() }
                .getOrNull() ?: return null // network error: let the caller show "offline"
            if (!refreshed.isSuccessful) {
                if (refreshed.code() == 401) sessionManager.get().onSessionExpired()
                return null
            }
            val tokens = refreshed.body() ?: return null
            runBlocking { sessionManager.get().updateTokens(tokens) }
            return response.request.withToken(tokens.accessToken)
        }
    }

    private fun isTokenRejection(response: Response): Boolean {
        val body = runCatching { response.peekBody(4096).string() }.getOrDefault("")
        return body.isBlank() || TOKEN_ERRORS.any { body.contains("\"code\":\"$it\"") || body.contains("\"code\": \"$it\"") }
    }

    private fun Request.withToken(token: String): Request =
        newBuilder().header("Authorization", "Bearer $token").build()

    private fun priorResponses(response: Response): Int {
        var count = 1
        var prior = response.priorResponse
        while (prior != null) {
            count++
            prior = prior.priorResponse
        }
        return count
    }

    private companion object {
        val TOKEN_ERRORS = listOf("invalid_token", "unauthorized")
    }
}
