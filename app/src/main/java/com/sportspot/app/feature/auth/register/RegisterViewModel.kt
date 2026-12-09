package com.sportspot.app.feature.auth.register

import androidx.lifecycle.SavedStateHandle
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

data class RegisterUiState(
    val isOwner: Boolean = false,
    val fullName: String = "",
    val email: String = "",
    val phone: String = "",
    val password: String = "",
    val nameError: Int? = null,
    val emailError: Int? = null,
    val phoneError: Int? = null,
    val passwordError: Int? = null,
    val isLoading: Boolean = false,
    val socialLoading: SocialProvider? = null,
    val error: UiText? = null,
) {
    val busy: Boolean get() = isLoading || socialLoading != null
}

sealed interface RegisterEvent {
    /** Signed up with email: the address still has to be confirmed with the emailed code. */
    data object NeedsEmailVerification : RegisterEvent

    /** Signed in with Google or Facebook (the email is already verified by the provider). */
    data class SignedIn(val outcome: SignInOutcome) : RegisterEvent
}

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val auth: AuthRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val _state = MutableStateFlow(RegisterUiState(isOwner = savedStateHandle.get<Boolean>("asOwner") ?: false))
    val state: StateFlow<RegisterUiState> = _state.asStateFlow()

    private val _events = Channel<RegisterEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    fun setOwner(value: Boolean) = _state.update { it.copy(isOwner = value, phoneError = null) }
    fun onNameChange(v: String) = _state.update { it.copy(fullName = v, nameError = null, error = null) }
    fun onEmailChange(v: String) = _state.update { it.copy(email = v, emailError = null, error = null) }
    fun onPhoneChange(v: String) = _state.update { it.copy(phone = v, phoneError = null, error = null) }
    fun onPasswordChange(v: String) = _state.update { it.copy(password = v, passwordError = null, error = null) }

    fun submit() {
        val s = _state.value
        val errors = s.copy(
            nameError = Validation.required(s.fullName),
            emailError = Validation.email(s.email),
            // Venues must be reachable by phone, players may add it later.
            phoneError = Validation.phone(s.phone, required = s.isOwner),
            passwordError = Validation.password(s.password),
        )
        if (listOf(errors.nameError, errors.emailError, errors.phoneError, errors.passwordError).any { it != null }) {
            _state.value = errors
            return
        }
        if (s.busy) return
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            when (val result = auth.register(s.email, s.password, s.fullName, s.phone, s.isOwner)) {
                is ApiResult.Success -> {
                    _state.update { it.copy(isLoading = false, password = "") }
                    _events.send(RegisterEvent.NeedsEmailVerification)
                }
                is ApiResult.Failure -> {
                    val error = result.error
                    _state.update {
                        if (error is AppError.Api && error.code == "email_taken") {
                            it.copy(isLoading = false, emailError = R.string.validation_email_taken)
                        } else {
                            it.copy(isLoading = false, error = UiText.Error(error))
                        }
                    }
                }
            }
        }
    }

    fun onSocialStarted(provider: SocialProvider) = _state.update { it.copy(socialLoading = provider, error = null) }

    fun onSocialResult(provider: SocialProvider, result: SocialSignInResult) {
        if (result !is SocialSignInResult.Success) {
            _state.update { it.copy(socialLoading = null, error = result.failureMessage(provider)) }
            return
        }
        viewModelScope.launch {
            when (val outcome = auth.signInWithProvider(result.token, asOwner = _state.value.isOwner)) {
                is ApiResult.Success -> {
                    _state.update { it.copy(socialLoading = null) }
                    _events.send(RegisterEvent.SignedIn(outcome.data))
                }
                is ApiResult.Failure -> _state.update { it.copy(socialLoading = null, error = UiText.Error(outcome.error)) }
            }
        }
    }
}
