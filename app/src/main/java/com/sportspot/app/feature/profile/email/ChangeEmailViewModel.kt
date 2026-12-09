package com.sportspot.app.feature.profile.email

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sportspot.app.R
import com.sportspot.app.core.data.AuthRepository
import com.sportspot.app.core.network.ApiResult
import com.sportspot.app.core.network.AppError
import com.sportspot.app.core.session.SessionManager
import com.sportspot.app.core.ui.UiText
import com.sportspot.app.feature.auth.components.Validation
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class ChangeEmailStep { ENTER, CONFIRM }

data class ChangeEmailUiState(
    val currentEmail: String = "",
    val hasPassword: Boolean = true,
    val step: ChangeEmailStep = ChangeEmailStep.ENTER,
    val newEmail: String = "",
    val password: String = "",
    val code: String = "",
    val emailError: Int? = null,
    val passwordError: Int? = null,
    val codeError: UiText? = null,
    val isLoading: Boolean = false,
    val error: UiText? = null,
)

/** New address + password, then the code we email to the new address. */
@HiltViewModel
class ChangeEmailViewModel @Inject constructor(
    private val auth: AuthRepository,
    session: SessionManager,
) : ViewModel() {

    private val _state = MutableStateFlow(
        ChangeEmailUiState(
            currentEmail = session.currentUser?.email.orEmpty(),
            hasPassword = session.currentUser?.hasPassword ?: true,
        ),
    )
    val state: StateFlow<ChangeEmailUiState> = _state.asStateFlow()

    private val _done = Channel<Unit>(Channel.CONFLATED)
    val done = _done.receiveAsFlow()

    fun onEmailChange(v: String) = _state.update { it.copy(newEmail = v, emailError = null, error = null) }
    fun onPasswordChange(v: String) = _state.update { it.copy(password = v, passwordError = null, error = null) }
    fun onCodeChange(v: String) = _state.update { it.copy(code = v, codeError = null, error = null) }
    fun back() = _state.update { it.copy(step = ChangeEmailStep.ENTER, code = "", codeError = null, error = null) }

    fun sendCode() {
        val s = _state.value
        val emailError = Validation.email(s.newEmail)
            ?: if (s.newEmail.trim().equals(s.currentEmail, ignoreCase = true)) R.string.validation_email_same else null
        val passwordError = if (s.hasPassword) Validation.required(s.password) else null
        if (emailError != null || passwordError != null) {
            _state.update { it.copy(emailError = emailError, passwordError = passwordError) }
            return
        }
        if (s.isLoading) return
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            when (val result = auth.requestEmailChange(s.newEmail, s.password.takeIf { s.hasPassword })) {
                is ApiResult.Success -> _state.update { it.copy(isLoading = false, step = ChangeEmailStep.CONFIRM, password = "") }
                is ApiResult.Failure -> _state.update {
                    val error = result.error
                    if (error is AppError.Api && error.code == "email_taken") {
                        it.copy(isLoading = false, emailError = R.string.validation_email_taken)
                    } else {
                        it.copy(isLoading = false, error = UiText.Error(error))
                    }
                }
            }
        }
    }

    fun confirm(code: String = _state.value.code) {
        if (code.length != 6) {
            _state.update { it.copy(codeError = UiText.Res(R.string.validation_code)) }
            return
        }
        if (_state.value.isLoading) return
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            when (val result = auth.confirmEmailChange(code)) {
                is ApiResult.Success -> {
                    _state.update { it.copy(isLoading = false) }
                    _done.trySend(Unit)
                }
                is ApiResult.Failure -> _state.update {
                    val error = result.error
                    val text = if (error is AppError.Api && error.code == "invalid_code") UiText.Res(R.string.verify_invalid_code) else UiText.Error(error)
                    it.copy(isLoading = false, code = "", codeError = text)
                }
            }
        }
    }
}
