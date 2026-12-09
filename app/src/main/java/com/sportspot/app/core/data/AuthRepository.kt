package com.sportspot.app.core.data

import android.content.Context
import android.os.Build
import com.sportspot.app.core.auth.GoogleSignIn
import com.sportspot.app.core.auth.SocialProvider
import com.sportspot.app.core.auth.SocialToken
import com.sportspot.app.core.model.AuthTokens
import com.sportspot.app.core.model.DeviceSession
import com.sportspot.app.core.model.User
import com.sportspot.app.core.network.ApiResult
import com.sportspot.app.core.network.api.AuthApi
import com.sportspot.app.core.network.api.ChangeEmailRequest
import com.sportspot.app.core.network.api.ChangePasswordRequest
import com.sportspot.app.core.network.api.CodeRequest
import com.sportspot.app.core.network.api.DeleteAccountRequest
import com.sportspot.app.core.network.api.FacebookSignInRequest
import com.sportspot.app.core.network.api.ForgotPasswordRequest
import com.sportspot.app.core.network.api.GoogleSignInRequest
import com.sportspot.app.core.network.api.LinkFacebookRequest
import com.sportspot.app.core.network.api.LinkGoogleRequest
import com.sportspot.app.core.network.api.LoginRequest
import com.sportspot.app.core.network.api.LogoutRequest
import com.sportspot.app.core.network.api.PersonalizationRequest
import com.sportspot.app.core.network.api.RegisterRequest
import com.sportspot.app.core.network.api.ResetPasswordRequest
import com.sportspot.app.core.network.api.UpdateProfileRequest
import com.sportspot.app.core.network.apiCall
import com.sportspot.app.core.network.map
import com.sportspot.app.core.network.onSuccess
import com.sportspot.app.core.session.SessionManager
import com.sportspot.app.core.session.TokenStore
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/** Result of a sign-in: the user, and whether a Google/Facebook sign-in just created the account. */
data class SignInOutcome(val user: User, val isNewUser: Boolean)

@Singleton
class AuthRepository @Inject constructor(
    private val api: AuthApi,
    private val session: SessionManager,
    private val tokenStore: TokenStore,
    @ApplicationContext private val context: Context,
) {
    private val deviceName: String get() = "${Build.MANUFACTURER.replaceFirstChar { it.uppercase() }} ${Build.MODEL}".take(100)

    // --- Sign in ---------------------------------------------------------------------------------

    suspend fun login(email: String, password: String): ApiResult<SignInOutcome> =
        signInWith { api.login(LoginRequest(email.trim(), password, deviceName)) }

    suspend fun register(
        email: String,
        password: String,
        fullName: String,
        phone: String?,
        isOwner: Boolean,
    ): ApiResult<SignInOutcome> = signInWith {
        api.register(
            RegisterRequest(
                email = email.trim(),
                password = password,
                fullName = fullName.trim(),
                phone = phone?.trim()?.ifBlank { null },
                accountType = accountType(isOwner),
                deviceName = deviceName,
                acceptTerms = true,
            ),
        )
    }

    /** [asOwner] only matters when this sign-in creates a new account. */
    suspend fun signInWithProvider(token: SocialToken, asOwner: Boolean): ApiResult<SignInOutcome> = signInWith {
        when (token) {
            // Both pages with Google and Facebook buttons show the terms that a new account accepts.
            is SocialToken.Google -> api.signInWithGoogle(
                GoogleSignInRequest(token.idToken, accountType(asOwner), deviceName, acceptTerms = true),
            )
            is SocialToken.Facebook -> api.signInWithFacebook(
                FacebookSignInRequest(token.accessToken, accountType(asOwner), deviceName, acceptTerms = true),
            )
        }
    }

    suspend fun logout() {
        tokenStore.current()?.refreshToken?.let { token -> apiCall { api.logout(LogoutRequest(token)) } }
        GoogleSignIn.clearState(context)
        session.signOut()
    }

    // --- Email verification and password reset ---------------------------------------------------

    suspend fun verifyEmail(code: String): ApiResult<User> =
        apiCall { api.verifyEmail(CodeRequest(code.trim())) }.onSuccess { session.updateUser(it) }

    suspend fun resendVerification(): ApiResult<Unit> = apiCall { api.resendVerification() }

    suspend fun forgotPassword(email: String) = apiCall { api.forgotPassword(ForgotPasswordRequest(email.trim())) }

    /** Sets the new password and signs this device in (every other device is signed out). */
    suspend fun resetPassword(email: String, code: String, newPassword: String): ApiResult<SignInOutcome> =
        signInWith { api.resetPassword(ResetPasswordRequest(email.trim(), code.trim(), newPassword, deviceName)) }

    // --- Profile -------------------------------------------------------------------------------

    suspend fun refreshProfile(): ApiResult<User> = apiCall { api.me() }.onSuccess { session.updateUser(it) }

    suspend fun updateProfile(fullName: String, phone: String?): ApiResult<User> =
        apiCall { api.updateMe(UpdateProfileRequest(fullName.trim(), phone?.trim()?.ifBlank { null })) }
            .onSuccess { session.updateUser(it) }

    // --- Account security ------------------------------------------------------------------------

    /** Changes (or adds) the password. Other devices are signed out; this one stays signed in. */
    suspend fun setPersonalization(enabled: Boolean): ApiResult<User> =
        apiCall { api.updatePersonalization(PersonalizationRequest(enabled)) }.onSuccess { session.updateUser(it) }

    suspend fun changePassword(current: String?, new: String): ApiResult<User> =
        signInWith { api.changePassword(ChangePasswordRequest(current?.ifEmpty { null }, new, deviceName)) }
            .map { it.user }

    suspend fun requestEmailChange(newEmail: String, password: String?): ApiResult<Unit> =
        apiCall { api.changeEmail(ChangeEmailRequest(newEmail.trim(), password?.ifEmpty { null })) }

    suspend fun confirmEmailChange(code: String): ApiResult<User> =
        apiCall { api.confirmEmailChange(CodeRequest(code.trim())) }.onSuccess { session.updateUser(it) }

    suspend fun link(token: SocialToken): ApiResult<User> = apiCall {
        when (token) {
            is SocialToken.Google -> api.linkGoogle(LinkGoogleRequest(token.idToken))
            is SocialToken.Facebook -> api.linkFacebook(LinkFacebookRequest(token.accessToken))
        }
    }.onSuccess { session.updateUser(it) }

    suspend fun unlink(provider: SocialProvider): ApiResult<User> =
        apiCall { api.unlink(provider.apiName) }.onSuccess { session.updateUser(it) }

    suspend fun sessions(): ApiResult<List<DeviceSession>> = apiCall { api.sessions() }

    suspend fun endSession(id: String): ApiResult<Unit> = apiCall { api.endSession(id) }

    suspend fun endOtherSessions(): ApiResult<Int> = apiCall { api.endOtherSessions() }.map { it.revoked }

    suspend fun requestDeletionCode(): ApiResult<Unit> = apiCall { api.requestDeletionCode() }

    /** [secret] is the password, or the emailed code for accounts without a password. */
    suspend fun deleteAccount(secret: String, usesCode: Boolean): ApiResult<Unit> = apiCall {
        api.deleteAccount(if (usesCode) DeleteAccountRequest(code = secret.trim()) else DeleteAccountRequest(password = secret))
    }.onSuccess {
        GoogleSignIn.clearState(context)
        session.signOut()
    }

    private suspend fun signInWith(call: suspend () -> AuthTokens): ApiResult<SignInOutcome> =
        when (val result = apiCall { call() }) {
            is ApiResult.Success -> {
                session.signIn(result.data)
                ApiResult.Success(SignInOutcome(result.data.user, result.data.isNewUser))
            }
            is ApiResult.Failure -> result
        }

    private fun accountType(isOwner: Boolean) = if (isOwner) "owner" else "player"
}
