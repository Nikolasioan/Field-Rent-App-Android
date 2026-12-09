package com.sportspot.app.feature.profile.security

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sportspot.app.R
import com.sportspot.app.core.auth.SocialProvider
import com.sportspot.app.core.auth.SocialSignInResult
import com.sportspot.app.core.data.AuthRepository
import com.sportspot.app.core.model.DeviceSession
import com.sportspot.app.core.model.User
import com.sportspot.app.core.network.ApiResult
import com.sportspot.app.core.network.AppError
import com.sportspot.app.core.session.SessionManager
import com.sportspot.app.core.session.SessionState
import com.sportspot.app.core.ui.UiText
import com.sportspot.app.feature.auth.components.displayName
import com.sportspot.app.feature.auth.components.failureMessage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AccountSecurityUiState(
    val user: User? = null,
    val sessions: List<DeviceSession> = emptyList(),
    val sessionsLoading: Boolean = true,
    val sessionsError: AppError? = null,
    /** Provider being connected or disconnected. */
    val providerBusy: SocialProvider? = null,
    /** Session being signed out ("*" for all others). */
    val sessionBusy: String? = null,
    val confirmUnlink: SocialProvider? = null,
    /** One-off confirmation or error, shown in a snackbar. */
    val message: UiText? = null,
)

@HiltViewModel
class AccountSecurityViewModel @Inject constructor(
    private val auth: AuthRepository,
    session: SessionManager,
) : ViewModel() {

    private val _state = MutableStateFlow(AccountSecurityUiState(user = session.currentUser))
    val state: StateFlow<AccountSecurityUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            session.state.collect { s -> _state.update { it.copy(user = (s as? SessionState.SignedIn)?.user) } }
        }
        viewModelScope.launch { auth.refreshProfile() }
        loadSessions()
    }

    fun loadSessions() {
        viewModelScope.launch {
            _state.update { it.copy(sessionsLoading = true, sessionsError = null) }
            when (val result = auth.sessions()) {
                is ApiResult.Success -> _state.update {
                    // This device first, then the most recently active.
                    it.copy(sessionsLoading = false, sessions = result.data.sortedWith(compareByDescending<DeviceSession> { s -> s.current }.thenByDescending { s -> s.lastActiveAt }))
                }
                is ApiResult.Failure -> _state.update { it.copy(sessionsLoading = false, sessionsError = result.error) }
            }
        }
    }

    fun onConnectStarted(provider: SocialProvider) = _state.update { it.copy(providerBusy = provider) }

    fun onConnectResult(provider: SocialProvider, result: SocialSignInResult) {
        if (result !is SocialSignInResult.Success) {
            _state.update { it.copy(providerBusy = null) }
            result.failureMessage(provider)?.let { show(it) }
            return
        }
        viewModelScope.launch {
            when (val linked = auth.link(result.token)) {
                is ApiResult.Success -> show(UiText.Res(R.string.security_connected, listOf(provider.displayName())))
                is ApiResult.Failure -> show(UiText.Error(linked.error))
            }
            _state.update { it.copy(providerBusy = null) }
        }
    }

    fun askUnlink(provider: SocialProvider) = _state.update { it.copy(confirmUnlink = provider) }
    fun dismissUnlink() = _state.update { it.copy(confirmUnlink = null) }

    fun unlink() {
        val provider = _state.value.confirmUnlink ?: return
        _state.update { it.copy(confirmUnlink = null, providerBusy = provider) }
        viewModelScope.launch {
            when (val result = auth.unlink(provider)) {
                is ApiResult.Success -> show(UiText.Res(R.string.security_disconnected, listOf(provider.displayName())))
                is ApiResult.Failure -> show(UiText.Error(result.error))
            }
            _state.update { it.copy(providerBusy = null) }
        }
    }

    fun signOutDevice(id: String) {
        if (_state.value.sessionBusy != null) return
        _state.update { it.copy(sessionBusy = id) }
        viewModelScope.launch {
            when (val result = auth.endSession(id)) {
                is ApiResult.Success -> _state.update { s -> s.copy(sessions = s.sessions.filterNot { it.id == id }) }
                is ApiResult.Failure -> show(UiText.Error(result.error))
            }
            _state.update { it.copy(sessionBusy = null) }
        }
    }

    fun signOutOtherDevices() {
        if (_state.value.sessionBusy != null) return
        _state.update { it.copy(sessionBusy = ALL_OTHERS) }
        viewModelScope.launch {
            when (val result = auth.endOtherSessions()) {
                is ApiResult.Success -> {
                    _state.update { s -> s.copy(sessions = s.sessions.filter { it.current }) }
                    show(UiText.Res(R.string.security_signed_out_others))
                }
                is ApiResult.Failure -> show(UiText.Error(result.error))
            }
            _state.update { it.copy(sessionBusy = null) }
        }
    }

    fun messageShown() = _state.update { it.copy(message = null) }

    private fun show(message: UiText) = _state.update { it.copy(message = message) }

    companion object {
        const val ALL_OTHERS = "*"
    }
}
