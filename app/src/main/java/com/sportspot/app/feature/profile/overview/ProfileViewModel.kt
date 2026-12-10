package com.sportspot.app.feature.profile.overview

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sportspot.app.core.data.AuthRepository
import com.sportspot.app.core.model.LeagueToHandOver
import com.sportspot.app.core.model.User
import com.sportspot.app.core.network.ApiResult
import com.sportspot.app.core.network.detailsOf
import com.sportspot.app.core.session.SessionManager
import com.sportspot.app.core.session.SessionState
import com.sportspot.app.core.ui.UiText
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.builtins.ListSerializer
import javax.inject.Inject

data class ProfileUiState(
    val user: User? = null,
    val signingOut: Boolean = false,
    val deleteDialogOpen: Boolean = false,
    /** The password, or for Google/Facebook-only accounts the code we emailed. */
    val deleteSecret: String = "",
    val deleteCodeSent: Boolean = false,
    val sendingDeleteCode: Boolean = false,
    val deleting: Boolean = false,
    val deleteError: UiText? = null,
    /** Leagues where this person is the only main coordinator: the account can go once each has another. */
    val leaguesToHandOver: List<LeagueToHandOver> = emptyList(),
    /** The value being saved, shown right away so the switch responds instantly. */
    val personalizationPending: Boolean? = null,
) {
    val deleteUsesCode: Boolean get() = user?.hasPassword == false
    val personalizationEnabled: Boolean get() = personalizationPending ?: (user?.personalizationEnabled ?: true)
}

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val auth: AuthRepository,
    session: SessionManager,
) : ViewModel() {

    private val _state = MutableStateFlow(ProfileUiState())
    val state: StateFlow<ProfileUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            session.state.collect { s -> _state.update { it.copy(user = (s as? SessionState.SignedIn)?.user) } }
        }
        // Keep the cached profile fresh (e.g. changed from another device).
        if (session.currentUser != null) viewModelScope.launch { auth.refreshProfile() }
    }

    fun signOut() {
        if (_state.value.signingOut) return
        _state.update { it.copy(signingOut = true) }
        viewModelScope.launch {
            auth.logout()
            _state.update { it.copy(signingOut = false) }
        }
    }

    fun setPersonalization(enabled: Boolean) {
        if (_state.value.personalizationPending != null) return
        _state.update { it.copy(personalizationPending = enabled) }
        viewModelScope.launch {
            // On failure the switch falls back to the saved value.
            auth.setPersonalization(enabled)
            _state.update { it.copy(personalizationPending = null) }
        }
    }

    fun openDeleteDialog() = _state.update {
        it.copy(deleteDialogOpen = true, deleteSecret = "", deleteCodeSent = false, deleteError = null)
    }
    fun closeDeleteDialog() = _state.update { it.copy(deleteDialogOpen = false, deleteSecret = "") }
    fun onDeleteSecretChange(value: String) = _state.update { it.copy(deleteSecret = value.take(128), deleteError = null) }

    /** Accounts without a password confirm deletion with a code sent to their email. */
    fun sendDeleteCode() {
        if (_state.value.sendingDeleteCode) return
        _state.update { it.copy(sendingDeleteCode = true, deleteError = null) }
        viewModelScope.launch {
            when (val result = auth.requestDeletionCode()) {
                is ApiResult.Success -> _state.update { it.copy(sendingDeleteCode = false, deleteCodeSent = true) }
                is ApiResult.Failure -> _state.update { it.copy(sendingDeleteCode = false, deleteError = UiText.Error(result.error)) }
            }
        }
    }

    fun deleteAccount() {
        val s = _state.value
        if (s.deleteSecret.isEmpty() || s.deleting) return
        _state.update { it.copy(deleting = true, deleteError = null) }
        viewModelScope.launch {
            when (val result = auth.deleteAccount(s.deleteSecret, usesCode = s.deleteUsesCode)) {
                is ApiResult.Success -> _state.update { ProfileUiState() }
                is ApiResult.Failure -> {
                    val leagues = result.error.detailsOf(SOLE_MAIN_COORDINATOR, ListSerializer(LeagueToHandOver.serializer()))
                    _state.update {
                        if (leagues.isNullOrEmpty()) {
                            it.copy(deleting = false, deleteError = UiText.Error(result.error))
                        } else {
                            it.copy(deleting = false, deleteDialogOpen = false, deleteSecret = "", leaguesToHandOver = leagues)
                        }
                    }
                }
            }
        }
    }

    fun closeHandOver() = _state.update { it.copy(leaguesToHandOver = emptyList()) }

    private companion object {
        const val SOLE_MAIN_COORDINATOR = "sole_main_coordinator"
    }
}
