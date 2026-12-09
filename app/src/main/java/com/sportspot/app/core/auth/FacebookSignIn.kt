package com.sportspot.app.core.auth

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import com.facebook.CallbackManager
import com.facebook.FacebookCallback
import com.facebook.FacebookException
import com.facebook.login.LoginManager
import com.facebook.login.LoginResult

/** Starts Facebook Login and reports the user access token (verified later by the backend). */
fun interface FacebookSignInLauncher {
    fun launch()
}

private val PERMISSIONS = listOf("public_profile", "email")

@Composable
fun rememberFacebookSignIn(onResult: (SocialSignInResult) -> Unit): FacebookSignInLauncher {
    if (!SocialAuthConfig.facebookEnabled) {
        return remember { FacebookSignInLauncher { onResult(SocialSignInResult.Failed(null)) } }
    }
    val currentOnResult = rememberUpdatedState(onResult)
    val callbackManager = remember { CallbackManager.Factory.create() }
    val loginManager = remember { LoginManager.getInstance() }
    val launcher = rememberLauncherForActivityResult(
        loginManager.createLogInActivityResultContract(callbackManager, null),
    ) { /* delivered to the callback registered below */ }

    DisposableEffect(callbackManager) {
        loginManager.registerCallback(
            callbackManager,
            object : FacebookCallback<LoginResult> {
                override fun onSuccess(result: LoginResult) {
                    val token = result.accessToken.token
                    // We only need the token once; our own session takes over from here.
                    loginManager.logOut()
                    currentOnResult.value(SocialSignInResult.Success(SocialToken.Facebook(token)))
                }

                override fun onCancel() = currentOnResult.value(SocialSignInResult.Cancelled)

                override fun onError(error: FacebookException) =
                    currentOnResult.value(SocialSignInResult.Failed(error.localizedMessage))
            },
        )
        onDispose { loginManager.unregisterCallback(callbackManager) }
    }
    return remember(launcher) { FacebookSignInLauncher { launcher.launch(PERMISSIONS) } }
}
