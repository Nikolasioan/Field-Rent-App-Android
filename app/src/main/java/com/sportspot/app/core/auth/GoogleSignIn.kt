package com.sportspot.app.core.auth

import android.content.Context
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.ClearCredentialException
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import com.sportspot.app.BuildConfig

/**
 * "Sign in with Google" through Android Credential Manager. Returns Google's ID token, which the
 * backend verifies (signature, audience = our web client ID, expiry) before trusting anything in it.
 */
object GoogleSignIn {

    /** [activityContext] must be an Activity: Credential Manager shows its UI on top of it. */
    suspend fun requestIdToken(activityContext: Context): SocialSignInResult {
        if (!SocialAuthConfig.googleEnabled) return SocialSignInResult.Failed(null)
        val option = GetSignInWithGoogleOption.Builder(serverClientId = BuildConfig.GOOGLE_WEB_CLIENT_ID).build()
        val request = GetCredentialRequest.Builder().addCredentialOption(option).build()
        return try {
            val credential = CredentialManager.create(activityContext).getCredential(activityContext, request).credential
            if (credential is CustomCredential && credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                SocialSignInResult.Success(SocialToken.Google(GoogleIdTokenCredential.createFrom(credential.data).idToken))
            } else {
                SocialSignInResult.Failed(null)
            }
        } catch (e: GetCredentialCancellationException) {
            SocialSignInResult.Cancelled
        } catch (e: NoCredentialException) {
            SocialSignInResult.NoAccount
        } catch (e: GetCredentialException) {
            SocialSignInResult.Failed(e.errorMessage?.toString())
        } catch (e: GoogleIdTokenParsingException) {
            SocialSignInResult.Failed(null)
        }
    }

    /** On sign-out, so the next sign-in shows the account chooser instead of reusing the account. */
    suspend fun clearState(context: Context) {
        if (!SocialAuthConfig.googleEnabled) return
        try {
            CredentialManager.create(context).clearCredentialState(ClearCredentialStateRequest())
        } catch (_: ClearCredentialException) {
            // Nothing stored: fine.
        }
    }
}
