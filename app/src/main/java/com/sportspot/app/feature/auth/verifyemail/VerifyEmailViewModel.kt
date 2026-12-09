package com.sportspot.app.feature.auth.verifyemail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sportspot.app.R
import com.sportspot.app.core.data.AuthRepository
import com.sportspot.app.core.network.ApiResult
import com.sportspot.app.core.network.AppError
import com.sportspot.app.core.session.SessionManager
import com.sportspot.app.core.ui.UiText
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Seconds before another code can be requested (matches the server's cooldown). */
const val RESEND_COOLDOWN_SECONDS = 60

data class VerifyEmailUiState(
    val email: String = "",
    val code: String = "",
    val codeError: UiText? = null,
    val isVerifying: Boolean = false,
    val isResending: Boolean = false,
    val resendIn: Int = 0,
    val message: UiText? = null,
)

@HiltViewModel
class VerifyEmailViewModel @Inject constructor(
    private val auth: AuthRepository,
    session: SessionManager,
) : ViewModel() {

    private val _state = MutableStateFlow(
        // The code was just sent at sign-up: start with the cooldown running.
        VerifyEmailUiState(email = session.currentUser?.email.orEmpty(), resendIn = RESEND_COOLDOWN_SECONDS),
    )
    val state: StateFlow<VerifyEmailUiState> = _state.asStateFlow()

    private val _verified = Channel<Unit>(Channel.BUFFERED)
    val verified = _verified.receiveAsFlow()

    private var countdown: Job? = null

    init {
        startCountdown()
    }

    fun onCodeChange(value: String) = _state.update { it.copy(code = value, codeError = null, message = null) }

    fun verify(code: String = _state.value.code) {
        if (code.length != 6) {
            _state.update { it.copy(codeError = UiText.Res(R.string.validation_code)) }
            return
        }
        if (_state.value.isVerifying) return
        viewModelScope.launch {
            _state.update { it.copy(isVerifying = true, codeError = null, message = null) }
            when (val result = auth.verifyEmail(code)) {
                is ApiResult.Success -> {
                    _state.update { it.copy(isVerifying = false) }
                    _verified.send(Unit)
                }
                is ApiResult.Failure -> _state.update {
                    val error = result.error
                    val text = if (error is AppError.Api && error.code == "invalid_code") {
                        UiText.Res(R.string.verify_invalid_code)
                    } else {
                        UiText.Error(error)
                    }
                    it.copy(isVerifying = false, code = "", codeError = text)
                }
            }
        }
    }

    fun resend() {
        val s = _state.value
        if (s.isResending || s.resendIn > 0) return
        viewModelScope.launch {
            _state.update { it.copy(isResending = true, message = null, codeError = null) }
            when (val result = auth.resendVerification()) {
                is ApiResult.Success -> {
                    _state.update { it.copy(isResending = false, code = "", resendIn = RESEND_COOLDOWN_SECONDS, message = UiText.Res(R.string.verify_code_sent)) }
                    startCountdown()
                }
                is ApiResult.Failure -> _state.update { it.copy(isResending = false, message = UiText.Error(result.error)) }
            }
        }
    }

    private fun startCountdown() {
        countdown?.cancel()
        countdown = viewModelScope.launch {
            while (_state.value.resendIn > 0) {
                delay(1_000)
                _state.update { it.copy(resendIn = (it.resendIn - 1).coerceAtLeast(0)) }
            }
        }
    }
}
