package com.sportspot.app.core.network.api

import com.sportspot.app.core.model.AuthTokens
import com.sportspot.app.core.model.User
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST

interface AuthApi {
    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): AuthTokens

    @POST("auth/register")
    suspend fun register(@Body body: RegisterRequest): AuthTokens

    @POST("auth/logout")
    suspend fun logout(@Body body: LogoutRequest)

    @POST("auth/password/forgot")
    suspend fun forgotPassword(@Body body: ForgotPasswordRequest)

    @POST("auth/password/reset")
    suspend fun resetPassword(@Body body: ResetPasswordRequest)

    @GET("me")
    suspend fun me(): User

    @PATCH("me")
    suspend fun updateMe(@Body body: UpdateProfileRequest): User

    @POST("me/password")
    suspend fun changePassword(@Body body: ChangePasswordRequest)

    @POST("me/delete")
    suspend fun deleteAccount(@Body body: DeleteAccountRequest)
}

/** Used only by the token authenticator, on a client without the authenticator itself. */
interface RefreshApi {
    @POST("auth/refresh")
    fun refresh(@Body body: RefreshRequest): retrofit2.Call<AuthTokens>
}
