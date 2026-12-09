package com.sportspot.app.feature.leagues.team

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.sportspot.app.R
import com.sportspot.app.core.data.LeagueRepository
import com.sportspot.app.core.model.LeaguePlayer
import com.sportspot.app.core.model.TeamDetail
import com.sportspot.app.core.navigation.LeagueTeamRoute
import com.sportspot.app.core.network.ApiResult
import com.sportspot.app.core.network.AppError
import com.sportspot.app.core.network.api.PlayerRequest
import com.sportspot.app.core.network.api.TeamRequest
import com.sportspot.app.core.session.SessionManager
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

/** Which sheet is open: editing the team, or adding (player == null) / editing a player. */
sealed interface TeamSheet {
    data object EditTeam : TeamSheet
    data class EditPlayer(val player: LeaguePlayer?) : TeamSheet
}

data class TeamUiState(
    val team: TeamDetail? = null,
    val loading: Boolean = true,
    val loadError: AppError? = null,
    val sheet: TeamSheet? = null,
    val busy: Boolean = false,
    val message: UiText? = null,
    val canFollow: Boolean = false,
)

@HiltViewModel
class TeamViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: LeagueRepository,
    private val session: SessionManager,
) : ViewModel() {

    private val teamId = savedStateHandle.toRoute<LeagueTeamRoute>().teamId
    private val _state = MutableStateFlow(TeamUiState(canFollow = session.currentUser != null))
    val state: StateFlow<TeamUiState> = _state.asStateFlow()

    private val _deleted = Channel<Unit>(Channel.BUFFERED)
    val deleted = _deleted.receiveAsFlow()

    init {
        load()
        viewModelScope.launch {
            repository.changes.collect { id -> if (id == _state.value.team?.leagueId) load() }
        }
    }

    fun load() {
        if (_state.value.team == null) _state.update { it.copy(loading = true, loadError = null) }
        viewModelScope.launch {
            when (val result = repository.team(teamId)) {
                is ApiResult.Success -> _state.update { it.copy(team = result.data, loading = false, loadError = null) }
                is ApiResult.Failure -> _state.update {
                    it.copy(loading = false, loadError = if (it.team == null) result.error else null)
                }
            }
        }
    }

    fun openSheet(sheet: TeamSheet?) = _state.update { it.copy(sheet = sheet) }
    fun messageShown() = _state.update { it.copy(message = null) }

    private fun perform(success: Int?, block: suspend (leagueId: String) -> ApiResult<*>) {
        val leagueId = _state.value.team?.leagueId ?: return
        if (_state.value.busy) return
        _state.update { it.copy(busy = true) }
        viewModelScope.launch {
            when (val result = block(leagueId)) {
                is ApiResult.Success -> _state.update {
                    it.copy(busy = false, sheet = null, message = success?.let { id -> UiText.Res(id) })
                }
                is ApiResult.Failure -> _state.update { it.copy(busy = false, message = UiText.Error(result.error)) }
            }
        }
    }

    fun saveTeam(request: TeamRequest) = perform(R.string.team_saved) { repository.updateTeam(it, teamId, request) }

    fun savePlayer(existing: LeaguePlayer?, request: PlayerRequest) = perform(
        if (existing == null) R.string.player_added else R.string.player_saved,
    ) { leagueId ->
        if (existing == null) repository.addPlayer(leagueId, teamId, request) else repository.updatePlayer(leagueId, existing.id, request)
    }

    fun deletePlayer(player: LeaguePlayer) = perform(R.string.player_removed) { repository.deletePlayer(it, player.id) }

    /** Optimistic: the bell flips at once and flips back if the server says no. */
    fun toggleFollow() {
        val team = _state.value.team ?: return
        if (session.currentUser == null) return
        val follow = !team.isFollowing
        _state.update { it.copy(team = team.copy(isFollowing = follow)) }
        viewModelScope.launch {
            when (val result = repository.setTeamFollowed(teamId, follow)) {
                is ApiResult.Success -> _state.update {
                    it.copy(message = UiText.Res(if (follow) R.string.follow_team_on else R.string.follow_off))
                }
                is ApiResult.Failure -> _state.update { s ->
                    s.copy(team = s.team?.copy(isFollowing = !follow), message = UiText.Error(result.error))
                }
            }
        }
    }

    fun deleteTeam() {
        val leagueId = _state.value.team?.leagueId ?: return
        if (_state.value.busy) return
        _state.update { it.copy(busy = true) }
        viewModelScope.launch {
            when (val result = repository.deleteTeam(leagueId, teamId)) {
                is ApiResult.Success -> _deleted.trySend(Unit)
                is ApiResult.Failure -> _state.update { it.copy(busy = false, message = UiText.Error(result.error)) }
            }
        }
    }
}
