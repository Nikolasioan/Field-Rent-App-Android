package com.sportspot.app.core.integrity

import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeoutOrNull
import okhttp3.Interceptor
import okhttp3.Response
import okio.Buffer
import retrofit2.Invocation
import java.security.MessageDigest
import javax.inject.Inject

/**
 * Adds `X-Integrity-Token` to calls marked [RequiresIntegrity]. The token is bound to the request
 * with `requestHash = SHA-256("METHOD\nPATH\nSHA-256(body)")`, which the server recomputes, so a
 * token can't be lifted onto a different request.
 *
 * Installed as a *network* interceptor so a retried request (after a silent token refresh) gets a
 * fresh token: Google invalidates a token once it has been checked.
 */
class IntegrityInterceptor @Inject constructor(private val tokens: IntegrityTokenProvider) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val method = request.tag(Invocation::class.java)?.method()
        if (!tokens.enabled || method?.isAnnotationPresent(RequiresIntegrity::class.java) != true) {
            return chain.proceed(request)
        }
        val body = Buffer().also { request.body?.writeTo(it) }.readByteArray()
        val hash = requestHash(request.method, request.url.encodedPath, body)
        val token = runBlocking { withTimeoutOrNull(TIMEOUT_MS) { tokens.token(hash) } }
        return chain.proceed(if (token != null) request.newBuilder().header(HEADER, token).build() else request)
    }

    companion object {
        const val HEADER = "X-Integrity-Token"
        private const val TIMEOUT_MS = 6_000L

        fun requestHash(method: String, path: String, body: ByteArray): String {
            val canonical = "${method.uppercase()}\n$path\n${sha256(body)}"
            return sha256(canonical.toByteArray(Charsets.UTF_8))
        }

        private fun sha256(bytes: ByteArray): String =
            MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }
    }
}
