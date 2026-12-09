package com.sportspot.app.core.network

import com.sportspot.app.BuildConfig
import com.sportspot.app.core.session.TokenStore
import okhttp3.Interceptor
import okhttp3.Response
import java.util.Locale
import javax.inject.Inject

/** Adds the bearer token (when signed in) and identifying headers to every API request. */
class AuthInterceptor @Inject constructor(private val tokenStore: TokenStore) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val builder = original.newBuilder()
            .header("Accept", "application/json")
            .header("Accept-Language", Locale.getDefault().toLanguageTag())
            .header("User-Agent", "SportSpot-Android/${BuildConfig.VERSION_NAME}")
        if (!isPublicAuthEndpoint(original.url.encodedPath) && original.header("Authorization") == null) {
            tokenStore.current()?.accessToken?.let { builder.header("Authorization", "Bearer $it") }
        }
        return chain.proceed(builder.build())
    }

    /** Sign-in endpoints never carry a token; email verification (under /auth/email/) does. */
    private fun isPublicAuthEndpoint(path: String): Boolean = path.contains("/auth/") && !path.contains("/auth/email/")
}
