package com.sportspot.app.core.auth

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.launch

/** One entry point for every social sign-in button: starts the provider's flow and reports the result. */
class SocialSignInLauncher internal constructor(
    private val google: () -> Unit,
    private val facebook: FacebookSignInLauncher,
) {
    fun launch(provider: SocialProvider) = when (provider) {
        SocialProvider.GOOGLE -> google()
        SocialProvider.FACEBOOK -> facebook.launch()
    }
}

@Composable
fun rememberSocialSignIn(onResult: (SocialProvider, SocialSignInResult) -> Unit): SocialSignInLauncher {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val currentOnResult = rememberUpdatedState(onResult)
    val facebook = rememberFacebookSignIn { currentOnResult.value(SocialProvider.FACEBOOK, it) }
    return remember(context, facebook) {
        SocialSignInLauncher(
            google = {
                scope.launch { currentOnResult.value(SocialProvider.GOOGLE, GoogleSignIn.requestIdToken(context)) }
            },
            facebook = facebook,
        )
    }
}
