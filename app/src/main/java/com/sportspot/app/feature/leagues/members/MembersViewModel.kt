package com.sportspot.app.feature.leagues.members

import android.util.Patterns
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.sportspot.app.R
import com.sportspot.app.core.data.LeagueRepository
import com.sportspot.app.core.model.InviteCode
import com.sportspot.app.core.model.LeagueDetail
import com.sportspot.app.core.model.LeagueMember
import com.sportspot.app.core.model.LeagueMembers
import com.sportspot.app.core.model.LeagueRole
import com.sportspot.app.core.navigation.LeagueMembersRoute
import com.sportspot.app.core.network.ApiResult
import com.sportspot.app.core.network.AppError
import com.sportspot.app.core.session.SessionManager
import com.sportspot.app.core.ui.UiText
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class MembersUiState(
    val league: LeagueDetail? = null,
    val members: LeagueMembers = LeagueMembers(),
    val loading: Boolean = true,
    val refreshing: Boolean = false,
    val loadError: AppError? = null,
    val myId: String? = null,
    val email: String = "",
    val emailError: Boolean = false,
    /** What the email invitation makes them. */
    val inviteRole: LeagueRole = LeagueRole.MEMBER,
    val inviting: Boolean = false,
    val codeBusy: Boolean = false,
    /** An option that changes someone's place in the league, waiting for confirmation. */
    val confirming: PendingOption? = null,
    val message: UiText? = null,
) {
    val myRole: LeagueRole get() = members.myRole
    val mainCount: Int get() = members.members.count { it.role == LeagueRole.MAIN }
    val invitableRoles: List<LeagueRole> get() = invitableRoles(myRole, league?.isPublic ?: true)
}

data class PendingOption(val member: LeagueMember, val option: MemberOption)

@HiltViewModel
class MembersViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: LeagueRepository,
    session: SessionManager,
) : ViewModel() {

    private val leagueId = savedStateHandle.toRoute<LeagueMembersRoute>().leagueId
    private val _state = MutableStateFlow(MembersUiState(myId = session.currentUser?.id))
    val state: StateFlow<MembersUiState> = _state.asStateFlow()

    /** Fires when the signed-in person no longer runs the league, so the screen closes. */
    private val _gone = Channel<Unit>(Channel.CONFLATED)
    val gone = _gone.receiveAsFlow()

    init {
        load()
    }

    fun refresh() {
        _state.update { it.copy(refreshing = true) }
        load()
    }

    fun load() {
        viewModelScope.launch {
            val league = async { repository.league(leagueId) }
            when (val result = repository.members(leagueId)) {
                is ApiResult.Success -> {
                    val detail = (league.await() as? ApiResult.Success)?.data
                    _state.update {
                        val current = detail ?: it.league
                        val roles = invitableRoles(result.data.myRole, current?.isPublic ?: true)
                        it.copy(
                            members = result.data,
                            league = current,
                            inviteRole = it.inviteRole.takeIf { r -> r in roles } ?: roles.firstOrNull() ?: LeagueRole.MEMBER,
                            loading = false,
                            refreshing = false,
                            loadError = null,
                        )
                    }
                }
                is ApiResult.Failure -> _state.update {
                    it.copy(loading = false, refreshing = false, loadError = if (it.league == null) result.error else null)
                }
            }
        }
    }

    fun editEmail(value: String) = _state.update { it.copy(email = value, emailError = false) }

    fun selectInviteRole(role: LeagueRole) = _state.update { it.copy(inviteRole = role) }

    fun invite() {
        val s = _state.value
        val email = s.email.trim()
        if (s.inviting || s.inviteRole !in s.invitableRoles) return
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            _state.update { it.copy(emailError = true) }
            return
        }
        _state.update { it.copy(inviting = true) }
        viewModelScope.launch {
            when (val result = repository.invite(leagueId, email, s.inviteRole)) {
                is ApiResult.Success -> _state.update { st ->
                    val invites = listOf(result.data) + st.members.invites.filterNot { it.id == result.data.id }
                    st.copy(
                        inviting = false,
                        email = "",
                        members = st.members.copy(invites = invites),
                        message = UiText.Res(R.string.members_invited, listOf(result.data.who)),
                    )
                }
                is ApiResult.Failure -> _state.update { it.copy(inviting = false, message = UiText.Error(result.error)) }
            }
        }
    }

    fun cancelInvite(inviteId: String) {
        val before = _state.value.members
        _state.update { it.copy(members = before.copy(invites = before.invites.filterNot { i -> i.id == inviteId })) }
        viewModelScope.launch {
            val result = repository.cancelInvite(leagueId, inviteId)
            if (result is ApiResult.Failure) _state.update { it.copy(members = before, message = UiText.Error(result.error)) }
            else _state.update { it.copy(message = UiText.Res(R.string.members_invite_cancelled)) }
        }
    }

    /** Offering a bigger role is only an invitation, so it goes straight away; the rest asks first. */
    fun choose(member: LeagueMember, option: MemberOption) = when (option) {
        MemberOption.MAKE_COORDINATOR -> offer(member, LeagueRole.COORDINATOR)
        MemberOption.MAKE_MAIN -> offer(member, LeagueRole.MAIN)
        else -> _state.update { it.copy(confirming = PendingOption(member, option)) }
    }

    fun dismissConfirm() = _state.update { it.copy(confirming = null) }

    private fun offer(member: LeagueMember, role: LeagueRole) {
        viewModelScope.launch {
            when (val result = repository.offerRole(leagueId, member.userId, role)) {
                is ApiResult.Success -> _state.update { st ->
                    val invites = listOf(result.data) + st.members.invites.filterNot { it.id == result.data.id }
                    st.copy(
                        members = st.members.copy(invites = invites),
                        message = UiText.Res(R.string.members_role_offered, listOf(member.name)),
                    )
                }
                is ApiResult.Failure -> _state.update { it.copy(message = UiText.Error(result.error)) }
            }
        }
    }

    fun confirm() {
        val (member, option) = _state.value.confirming ?: return
        _state.update { it.copy(confirming = null) }
        viewModelScope.launch {
            val result = when (option) {
                MemberOption.REMOVE_COORDINATOR, MemberOption.STEP_DOWN ->
                    repository.changeRole(leagueId, member.userId, LeagueRole.MEMBER)
                MemberOption.STEP_DOWN_TO_COORDINATOR -> repository.changeRole(leagueId, member.userId, LeagueRole.COORDINATOR)
                MemberOption.REMOVE -> repository.removeMember(leagueId, member.userId)
                MemberOption.LEAVE -> repository.leave(leagueId)
                MemberOption.MAKE_COORDINATOR, MemberOption.MAKE_MAIN -> return@launch
            }
            when (result) {
                is ApiResult.Failure -> _state.update { it.copy(message = UiText.Error(result.error)) }
                is ApiResult.Success -> when (option) {
                    // Members don't see this screen: once they no longer run the league, it closes.
                    MemberOption.STEP_DOWN, MemberOption.LEAVE -> _gone.trySend(Unit)
                    MemberOption.REMOVE -> {
                        _state.update { st ->
                            st.copy(
                                members = st.members.copy(members = st.members.members.filterNot { it.userId == member.userId }),
                                message = UiText.Res(R.string.members_removed, listOf(member.name)),
                            )
                        }
                    }
                    else -> {
                        _state.update { it.copy(message = UiText.Res(R.string.members_role_changed)) }
                        load()
                    }
                }
            }
        }
    }

    /** Creates the first code, or replaces the current one so the old one stops working. */
    fun newCode() = changeCode(R.string.members_code_created) { repository.resetInviteCode(leagueId) }

    fun disableCode() = changeCode(R.string.members_code_off) { repository.disableInviteCode(leagueId) }

    private fun changeCode(success: Int, call: suspend () -> ApiResult<InviteCode>) {
        if (_state.value.codeBusy) return
        _state.update { it.copy(codeBusy = true) }
        viewModelScope.launch {
            when (val result = call()) {
                is ApiResult.Success -> _state.update {
                    it.copy(
                        codeBusy = false,
                        members = it.members.copy(inviteCode = result.data.inviteCode),
                        message = UiText.Res(success),
                    )
                }
                is ApiResult.Failure -> _state.update { it.copy(codeBusy = false, message = UiText.Error(result.error)) }
            }
        }
    }

    fun messageShown() = _state.update { it.copy(message = null) }
}
