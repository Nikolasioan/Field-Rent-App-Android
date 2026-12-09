package com.sportspot.app.feature.auth.components

import com.sportspot.app.R
import com.sportspot.app.core.auth.SocialAuthConfig
import com.sportspot.app.core.auth.SocialProvider
import com.sportspot.app.core.auth.SocialSignInResult
import com.sportspot.app.core.ui.UiText

/** Providers configured in this build, in the order the buttons are shown. */
val availableProviders: List<SocialProvider>
    get() = buildList {
        if (SocialAuthConfig.googleEnabled) add(SocialProvider.GOOGLE)
        if (SocialAuthConfig.facebookEnabled) add(SocialProvider.FACEBOOK)
    }

fun SocialProvider.displayName(): String = when (this) {
    SocialProvider.GOOGLE -> "Google"
    SocialProvider.FACEBOOK -> "Facebook"
}

/** What to show when the provider's own flow didn't produce a token (null: nothing, e.g. cancelled). */
fun SocialSignInResult.failureMessage(provider: SocialProvider): UiText? = when (this) {
    is SocialSignInResult.Success, SocialSignInResult.Cancelled -> null
    SocialSignInResult.NoAccount -> UiText.Res(R.string.social_error_no_account)
    is SocialSignInResult.Failed -> UiText.Res(R.string.social_error_failed, listOf(provider.displayName()))
}
