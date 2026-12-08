package com.sportspot.app.core.data

import android.os.Build
import com.sportspot.app.core.model.User
import com.sportspot.app.core.network.ApiResult
import com.sportspot.app.core.network.apiCall
import com.sportspot.app.core.network.api.AuthApi
import com.sportspot.app.core.network.api.ChangePasswordRequest
import com.sportspot.app.core.network.api.DeleteAccountRequest
import com.sportspot.app.core.network.api.ForgotPasswordRequest
import com.sportspot.app.core.network.api.LoginRequest
import com.sportspot.app.core.network.api.LogoutRequest
import com.sportspot.app.core.network.api.RegisterRequest
import com.sportspot.app.core.network.api.ResetPasswordRequest
import com.sportspot.app.core.network.api.UpdateProfileRequest
import com.sportspot.app.core.network.onSuccess
import com.sportspot.app.core.session.SessionManager
import com.sportspot.app.core.session.TokenStore
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepository @Inject constructor(
    private val api: AuthApi,
    private val session: SessionManager,
    private val tokenStore: TokenStore,
) {
    private val deviceName: String get() = "${Build.MANUFACTURER} ${Build.MODEL}".take(100)

    suspend fun login(email: String, password: String): ApiResult<User> {
        val result = apiCall { api.login(LoginRequest(email.trim(), password, deviceName)) }
        return when (result) {
            is ApiResult.Success -> {
                session.signIn(result.data)
                ApiResult.Success(result.data.user)
            }
            is ApiResult.Failure -> result
        }
    }

    suspend fun register(
        email: String,
        password: String,
        fullName: String,
        phone: String?,
        isOwner: Boolean,
    ): ApiResult<User> {
        val request = RegisterRequest(
            email = email.trim(),
            password = password,
            fullName = fullName.trim(),
            phone = phone?.trim()?.ifBlank { null },
            accountType = if (isOwner) "owner" else "player",
            deviceName = deviceName,
        )
        return when (val result = apiCall { api.register(request) }) {
            is ApiResult.Success -> {
                session.signIn(result.data)
                ApiResult.Success(result.data.user)
            }
            is ApiResult.Failure -> result
        }
    }

    suspend fun logout() {
        tokenStore.current()?.refreshToken?.let { token -> apiCall { api.logout(LogoutRequest(token)) } }
        session.signOut()
    }

    suspend fun forgotPassword(email: String) = apiCall { api.forgotPassword(ForgotPasswordRequest(email.trim())) }

    suspend fun resetPassword(email: String, code: String, newPassword: String) =
        apiCall { api.resetPassword(ResetPasswordRequest(email.trim(), code.trim(), newPassword)) }

    suspend fun refreshProfile(): ApiResult<User> = apiCall { api.me() }.onSuccess { session.updateUser(it) }

    suspend fun updateProfile(fullName: String, phone: String?): ApiResult<User> =
        apiCall { api.updateMe(UpdateProfileRequest(fullName.trim(), phone?.trim()?.ifBlank { null })) }
            .onSuccess { session.updateUser(it) }

    /** Changing the password signs out every device, including this one. */
    suspend fun changePassword(current: String, new: String): ApiResult<Unit> =
        apiCall { api.changePassword(ChangePasswordRequest(current, new)) }.onSuccess { session.signOut() }

    suspend fun deleteAccount(password: String): ApiResult<Unit> =
        apiCall { api.deleteAccount(DeleteAccountRequest(password)) }.onSuccess { session.signOut() }
}
