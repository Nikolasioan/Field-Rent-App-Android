package com.sportspot.app.core.auth

import com.sportspot.app.BuildConfig

/** Which sign-in providers this build can offer. A provider without keys is simply not shown. */
object SocialAuthConfig {
    val googleEnabled: Boolean get() = BuildConfig.GOOGLE_WEB_CLIENT_ID.isNotBlank()
    val facebookEnabled: Boolean get() = BuildConfig.FACEBOOK_APP_ID.isNotBlank() && BuildConfig.FACEBOOK_CLIENT_TOKEN.isNotBlank()
    val anyEnabled: Boolean get() = googleEnabled || facebookEnabled
}

/** [displayName] is the provider's brand name, shown as-is in every language. */
enum class SocialProvider(val apiName: String, val displayName: String) {
    GOOGLE("google", "Google"),
    FACEBOOK("facebook", "Facebook"),
    ;

    companion object {
        fun fromApi(name: String): SocialProvider? = entries.firstOrNull { it.apiName == name }
    }
}

/** A provider token, to be verified by our backend (never trusted by the app itself). */
sealed interface SocialToken {
    val provider: SocialProvider

    data class Google(val idToken: String) : SocialToken {
        override val provider = SocialProvider.GOOGLE
    }

    data class Facebook(val accessToken: String) : SocialToken {
        override val provider = SocialProvider.FACEBOOK
    }
}

sealed interface SocialSignInResult {
    data class Success(val token: SocialToken) : SocialSignInResult
    /** The person closed the sheet: not an error, nothing to show. */
    data object Cancelled : SocialSignInResult
    /** No Google account on the device (or Google Play services missing). */
    data object NoAccount : SocialSignInResult
    data class Failed(val message: String?) : SocialSignInResult
}
