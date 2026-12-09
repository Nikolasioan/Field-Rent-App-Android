package com.sportspot.app.feature.auth.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sportspot.app.R
import com.sportspot.app.core.auth.SocialProvider
import com.sportspot.app.core.auth.SocialSignInResult
import com.sportspot.app.core.data.AuthRepository
import com.sportspot.app.core.data.SignInOutcome
import com.sportspot.app.core.network.ApiResult
import com.sportspot.app.core.network.AppError
import com.sportspot.app.core.ui.UiText
import com.sportspot.app.feature.auth.components.Validation
import com.sportspot.app.feature.auth.components.availableProviders
import com.sportspot.app.feature.auth.components.failureMessage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val emailError: Int? = null,
    val passwordError: Int? = null,
    val isLoading: Boolean = false,
    /** The provider whose sign-in is in progress, if any. */
    val socialLoading: SocialProvider? = null,
    val error: UiText? = null,
) {
    val busy: Boolean get() = isLoading || socialLoading != null
}

@HiltViewModel
class LoginViewModel @Inject constructor(private val auth: AuthRepository) : ViewModel() {

    private val _state = MutableStateFlow(LoginUiState())
    val state: StateFlow<LoginUiState> = _state.asStateFlow()

    private val _signedIn = Channel<SignInOutcome>(Channel.BUFFERED)
    val signedIn = _signedIn.receiveAsFlow()

    fun onEmailChange(value: String) = _state.update { it.copy(email = value, emailError = null, error = null) }
    fun onPasswordChange(value: String) = _state.update { it.copy(password = value, passwordError = null, error = null) }

    fun submit() {
        val s = _state.value
        val emailError = Validation.email(s.email)
        val passwordError = Validation.required(s.password)
        if (emailError != null || passwordError != null) {
            _state.update { it.copy(emailError = emailError, passwordError = passwordError) }
            return
        }
        if (s.busy) return
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            handle(auth.login(s.email, s.password))
        }
    }

    fun onSocialStarted(provider: SocialProvider) = _state.update { it.copy(socialLoading = provider, error = null) }

    fun onSocialResult(provider: SocialProvider, result: SocialSignInResult) {
        if (result !is SocialSignInResult.Success) {
            _state.update { it.copy(socialLoading = null, error = result.failureMessage(provider)) }
            return
        }
        viewModelScope.launch { handle(auth.signInWithProvider(result.token, asOwner = false)) }
    }

    private suspend fun handle(result: ApiResult<SignInOutcome>) {
        when (result) {
            is ApiResult.Success -> {
                _state.update { it.copy(isLoading = false, socialLoading = null, password = "") }
                _signedIn.send(result.data)
            }
            is ApiResult.Failure -> _state.update {
                it.copy(isLoading = false, socialLoading = null, error = signInError(result.error))
            }
        }
    }

    /**
     * The same message whether the email is unknown, the password wrong or the account has no password
     * (signed up with Google or Facebook), so the page can't be used to find out who has an account.
     */
    private fun signInError(error: AppError): UiText = when {
        error is AppError.Api && error.code == "invalid_credentials" -> UiText.Res(
            if (availableProviders.isEmpty()) R.string.login_invalid_credentials else R.string.login_invalid_credentials_social,
        )
        else -> UiText.Error(error)
    }
}
