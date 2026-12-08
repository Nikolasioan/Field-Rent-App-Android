package com.sportspot.app.feature.auth.forgotpassword

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sportspot.app.core.data.AuthRepository
import com.sportspot.app.core.network.ApiResult
import com.sportspot.app.core.ui.UiText
import com.sportspot.app.feature.auth.components.Validation
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class ResetStep { REQUEST, RESET, DONE }

data class ForgotPasswordUiState(
    val step: ResetStep = ResetStep.REQUEST,
    val email: String = "",
    val code: String = "",
    val newPassword: String = "",
    val emailError: Int? = null,
    val codeError: Int? = null,
    val passwordError: Int? = null,
    val isLoading: Boolean = false,
    val error: UiText? = null,
)

@HiltViewModel
class ForgotPasswordViewModel @Inject constructor(private val auth: AuthRepository) : ViewModel() {
    private val _state = MutableStateFlow(ForgotPasswordUiState())
    val state: StateFlow<ForgotPasswordUiState> = _state.asStateFlow()

    fun onEmailChange(v: String) = _state.update { it.copy(email = v, emailError = null, error = null) }
    fun onCodeChange(v: String) = _state.update { it.copy(code = v.filter(Char::isDigit).take(6), codeError = null, error = null) }
    fun onPasswordChange(v: String) = _state.update { it.copy(newPassword = v, passwordError = null, error = null) }

    fun requestCode() {
        val s = _state.value
        Validation.email(s.email)?.let { err -> _state.update { it.copy(emailError = err) }; return }
        if (s.isLoading) return
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            when (val result = auth.forgotPassword(s.email)) {
                is ApiResult.Success -> _state.update { it.copy(isLoading = false, step = ResetStep.RESET) }
                is ApiResult.Failure -> _state.update { it.copy(isLoading = false, error = UiText.Error(result.error)) }
            }
        }
    }

    fun reset() {
        val s = _state.value
        val codeError = if (s.code.length != 6) com.sportspot.app.R.string.validation_code else null
        val passwordError = Validation.password(s.newPassword)
        if (codeError != null || passwordError != null) {
            _state.update { it.copy(codeError = codeError, passwordError = passwordError) }
            return
        }
        if (s.isLoading) return
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            when (val result = auth.resetPassword(s.email, s.code, s.newPassword)) {
                is ApiResult.Success -> _state.update { it.copy(isLoading = false, step = ResetStep.DONE, newPassword = "") }
                is ApiResult.Failure -> _state.update { it.copy(isLoading = false, error = UiText.Error(result.error)) }
            }
        }
    }

    fun backToRequest() = _state.update { it.copy(step = ResetStep.REQUEST, code = "", error = null) }
}
