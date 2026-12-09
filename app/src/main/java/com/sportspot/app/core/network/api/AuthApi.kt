package com.sportspot.app.core.network.api

import com.sportspot.app.core.integrity.RequiresIntegrity
import com.sportspot.app.core.model.AuthTokens
import com.sportspot.app.core.model.DeviceSession
import com.sportspot.app.core.model.User
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path

interface AuthApi {
    // Sign up / sign in
    @RequiresIntegrity
    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): AuthTokens

    @RequiresIntegrity
    @POST("auth/register")
    suspend fun register(@Body body: RegisterRequest): AuthTokens

    @RequiresIntegrity
    @POST("auth/google")
    suspend fun signInWithGoogle(@Body body: GoogleSignInRequest): AuthTokens

    @RequiresIntegrity
    @POST("auth/facebook")
    suspend fun signInWithFacebook(@Body body: FacebookSignInRequest): AuthTokens

    @POST("auth/logout")
    suspend fun logout(@Body body: LogoutRequest)

    // Email verification
    @POST("auth/email/verify")
    suspend fun verifyEmail(@Body body: CodeRequest): User

    @POST("auth/email/verify/resend")
    suspend fun resendVerification()

    // Forgotten password
    @RequiresIntegrity
    @POST("auth/password/forgot")
    suspend fun forgotPassword(@Body body: ForgotPasswordRequest)

    @RequiresIntegrity
    @POST("auth/password/reset")
    suspend fun resetPassword(@Body body: ResetPasswordRequest): AuthTokens

    // Profile
    @GET("me")
    suspend fun me(): User

    @PATCH("me")
    suspend fun updateMe(@Body body: UpdateProfileRequest): User

    @PATCH("me")
    suspend fun updatePersonalization(@Body body: PersonalizationRequest): User

    // Account security
    @POST("me/password")
    suspend fun changePassword(@Body body: ChangePasswordRequest): AuthTokens

    @POST("me/email")
    suspend fun changeEmail(@Body body: ChangeEmailRequest)

    @POST("me/email/confirm")
    suspend fun confirmEmailChange(@Body body: CodeRequest): User

    @POST("me/identities/google")
    suspend fun linkGoogle(@Body body: LinkGoogleRequest): User

    @POST("me/identities/facebook")
    suspend fun linkFacebook(@Body body: LinkFacebookRequest): User

    @DELETE("me/identities/{provider}")
    suspend fun unlink(@Path("provider") provider: String): User

    @GET("me/sessions")
    suspend fun sessions(): List<DeviceSession>

    @DELETE("me/sessions/{id}")
    suspend fun endSession(@Path("id") id: String)

    @POST("me/sessions/revoke-others")
    suspend fun endOtherSessions(): RevokedSessions

    @POST("me/delete/code")
    suspend fun requestDeletionCode()

    @POST("me/delete")
    suspend fun deleteAccount(@Body body: DeleteAccountRequest)
}

/** Used only by the token authenticator, on a client without the authenticator itself. */
interface RefreshApi {
    @POST("auth/refresh")
    fun refresh(@Body body: RefreshRequest): retrofit2.Call<AuthTokens>
}
