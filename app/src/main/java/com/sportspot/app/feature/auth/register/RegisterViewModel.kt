package com.sportspot.app.feature.auth.register

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sportspot.app.core.data.AuthRepository
import com.sportspot.app.core.network.AppError
import com.sportspot.app.core.network.ApiResult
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
    val error: UiText? = null,
)

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val auth: AuthRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val _state = MutableStateFlow(RegisterUiState(isOwner = savedStateHandle.get<Boolean>("asOwner") ?: false))
    val state: StateFlow<RegisterUiState> = _state.asStateFlow()

    private val _registered = Channel<Unit>(Channel.BUFFERED)
    val registered = _registered.receiveAsFlow()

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
        if (s.isLoading) return
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            when (val result = auth.register(s.email, s.password, s.fullName, s.phone, s.isOwner)) {
                is ApiResult.Success -> {
                    _state.update { it.copy(isLoading = false) }
                    _registered.send(Unit)
                }
                is ApiResult.Failure -> {
                    val error = result.error
                    _state.update {
                        if (error is AppError.Api && error.code == "email_taken") {
                            it.copy(isLoading = false, emailError = com.sportspot.app.R.string.validation_email_taken)
                        } else {
                            it.copy(isLoading = false, error = UiText.Error(error))
                        }
                    }
                }
            }
        }
    }
}
