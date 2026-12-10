package com.sportspot.app.feature.leagues.invitations

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sportspot.app.R
import com.sportspot.app.core.data.LeagueRepository
import com.sportspot.app.core.model.LeagueInvitation
import com.sportspot.app.core.model.LeaguePreview
import com.sportspot.app.core.network.ApiResult
import com.sportspot.app.core.network.AppError
import com.sportspot.app.core.ui.UiText
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class InvitationsUiState(
    val invitations: List<LeagueInvitation> = emptyList(),
    val loading: Boolean = true,
    val loadError: AppError? = null,
    /** Invitations with an answer on its way. */
    val working: Set<String> = emptySet(),
    val code: String = "",
    val codeError: UiText? = null,
    val checkingCode: Boolean = false,
    /** The league the typed code opens, shown before joining. */
    val preview: LeaguePreview? = null,
    val joining: Boolean = false,
    val message: UiText? = null,
)

/** Joining private leagues: invitations to answer, and joining by a code a friend shared. */
@HiltViewModel
class InvitationsViewModel @Inject constructor(private val repository: LeagueRepository) : ViewModel() {

    private val _state = MutableStateFlow(InvitationsUiState())
    val state: StateFlow<InvitationsUiState> = _state.asStateFlow()

    /** The league just joined, to open it. */
    private val _joined = Channel<String>(Channel.BUFFERED)
    val joined = _joined.receiveAsFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            when (val result = repository.myInvitations()) {
                is ApiResult.Success -> _state.update { it.copy(invitations = result.data, loading = false, loadError = null) }
                is ApiResult.Failure -> _state.update { it.copy(loading = false, loadError = result.error) }
            }
        }
    }

    fun accept(invitation: LeagueInvitation) = answer(invitation) {
        when (val result = repository.acceptInvitation(invitation.id)) {
            is ApiResult.Success -> {
                _joined.trySend(result.data.id)
                null
            }
            is ApiResult.Failure -> UiText.Error(result.error)
        }
    }

    fun decline(invitation: LeagueInvitation) = answer(invitation) {
        when (val result = repository.declineInvitation(invitation.leagueId, invitation.id)) {
            is ApiResult.Success -> UiText.Res(R.string.invitations_declined, listOf(invitation.leagueName))
            is ApiResult.Failure -> UiText.Error(result.error)
        }
    }

    private fun answer(invitation: LeagueInvitation, call: suspend () -> UiText?) {
        if (invitation.id in _state.value.working) return
        _state.update { it.copy(working = it.working + invitation.id) }
        viewModelScope.launch {
            val message = call()
            val failed = message is UiText.Error
            _state.update { s ->
                s.copy(
                    working = s.working - invitation.id,
                    invitations = if (failed) s.invitations else s.invitations.filterNot { it.id == invitation.id },
                    message = message ?: s.message,
                )
            }
        }
    }

    fun editCode(value: String) {
        // Letters and digits only, upper case, with the dash after four shown by the field itself.
        val clean = value.uppercase().filter { it.isLetterOrDigit() }.take(CODE_LENGTH)
        _state.update { it.copy(code = clean, codeError = null, preview = null) }
    }

    fun checkCode() {
        val s = _state.value
        if (s.checkingCode) return
        if (s.code.length != CODE_LENGTH) {
            _state.update { it.copy(codeError = UiText.Res(R.string.invitations_code_length)) }
            return
        }
        _state.update { it.copy(checkingCode = true, codeError = null) }
        viewModelScope.launch {
            when (val result = repository.previewCode(s.code)) {
                is ApiResult.Success -> _state.update { it.copy(checkingCode = false, preview = result.data) }
                is ApiResult.Failure -> _state.update { it.copy(checkingCode = false, codeError = UiText.Error(result.error)) }
            }
        }
    }

    fun joinPreviewed() {
        val s = _state.value
        val preview = s.preview ?: return
        if (s.joining) return
        if (preview.alreadyMember) {
            _joined.trySend(preview.leagueId)
            return
        }
        _state.update { it.copy(joining = true) }
        viewModelScope.launch {
            when (val result = repository.joinByCode(s.code)) {
                is ApiResult.Success -> {
                    _state.update { it.copy(joining = false, code = "", preview = null) }
                    _joined.trySend(result.data.id)
                }
                is ApiResult.Failure -> _state.update { it.copy(joining = false, message = UiText.Error(result.error)) }
            }
        }
    }

    fun messageShown() = _state.update { it.copy(message = null) }

    private companion object {
        const val CODE_LENGTH = 8
    }
}
