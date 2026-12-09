package com.sportspot.app.feature.profile.password

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sportspot.app.R
import com.sportspot.app.core.data.AuthRepository
import com.sportspot.app.core.network.ApiResult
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

data class ChangePasswordUiState(
    /** False for Google/Facebook accounts without a password yet: this page then adds one. */
    val hasPassword: Boolean = true,
    val current: String = "",
    val new: String = "",
    val confirm: String = "",
    val currentError: Int? = null,
    val newError: Int? = null,
    val confirmError: Int? = null,
    val saving: Boolean = false,
    val error: UiText? = null,
)

/** Changes or adds the password. Every other device is signed out; this one stays signed in. */
@HiltViewModel
class ChangePasswordViewModel @Inject constructor(
    private val auth: AuthRepository,
    session: SessionManager,
) : ViewModel() {

    private val _state = MutableStateFlow(ChangePasswordUiState(hasPassword = session.currentUser?.hasPassword ?: true))
    val state: StateFlow<ChangePasswordUiState> = _state.asStateFlow()

    private val _changed = Channel<Unit>(Channel.CONFLATED)
    val changed = _changed.receiveAsFlow()

    fun onCurrentChange(v: String) = _state.update { it.copy(current = v, currentError = null, error = null) }
    fun onNewChange(v: String) = _state.update { it.copy(new = v, newError = null, error = null) }
    fun onConfirmChange(v: String) = _state.update { it.copy(confirm = v, confirmError = null, error = null) }

    fun submit() {
        val s = _state.value
        if (s.saving) return
        val currentError = if (s.hasPassword) Validation.required(s.current) else null
        val newError = Validation.password(s.new)
            ?: if (s.hasPassword && s.new == s.current) R.string.validation_password_same else null
        val confirmError = if (s.confirm != s.new) R.string.validation_password_match else null
        if (currentError != null || newError != null || confirmError != null) {
            _state.update { it.copy(currentError = currentError, newError = newError, confirmError = confirmError) }
            return
        }
        _state.update { it.copy(saving = true, error = null) }
        viewModelScope.launch {
            when (val result = auth.changePassword(s.current.takeIf { s.hasPassword }, s.new)) {
                is ApiResult.Success -> {
                    _state.update { it.copy(saving = false, current = "", new = "", confirm = "") }
                    _changed.trySend(Unit)
                }
                is ApiResult.Failure -> _state.update { it.copy(saving = false, error = UiText.Error(result.error)) }
            }
        }
    }
}
