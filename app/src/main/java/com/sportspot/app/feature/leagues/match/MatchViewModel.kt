package com.sportspot.app.feature.leagues.match

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.sportspot.app.R
import com.sportspot.app.core.data.LeagueRepository
import com.sportspot.app.core.data.OwnerRepository
import com.sportspot.app.core.model.FieldInfo
import com.sportspot.app.core.model.LeagueFormat
import com.sportspot.app.core.model.MatchDetail
import com.sportspot.app.core.model.Side
import com.sportspot.app.core.navigation.LeagueMatchRoute
import com.sportspot.app.core.network.ApiResult
import com.sportspot.app.core.network.AppError
import com.sportspot.app.core.network.api.MatchUpdateRequest
import com.sportspot.app.core.network.getOrNull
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

enum class MatchSheet { EDIT, WALKOVER }

data class MatchUiState(
    val match: MatchDetail? = null,
    val leagueFormat: LeagueFormat? = null,
    /** Fields of the hosting venue, when the organizer owns it (matches can then be placed on a field). */
    val venueFields: List<FieldInfo> = emptyList(),
    val loading: Boolean = true,
    val loadError: AppError? = null,
    val sheet: MatchSheet? = null,
    val busy: Boolean = false,
    val message: UiText? = null,
)

@HiltViewModel
class MatchViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: LeagueRepository,
    private val ownerRepository: OwnerRepository,
    private val session: SessionManager,
) : ViewModel() {

    private val matchId = savedStateHandle.toRoute<LeagueMatchRoute>().matchId
    private val _state = MutableStateFlow(MatchUiState())
    val state: StateFlow<MatchUiState> = _state.asStateFlow()

    private val _deleted = Channel<Unit>(Channel.BUFFERED)
    val deleted = _deleted.receiveAsFlow()

    init {
        load()
        viewModelScope.launch {
            repository.changes.collect { id -> if (id == _state.value.match?.leagueId) load() }
        }
    }

    fun load() {
        if (_state.value.match == null) _state.update { it.copy(loading = true, loadError = null) }
        viewModelScope.launch {
            when (val result = repository.match(matchId)) {
                is ApiResult.Success -> {
                    val match = result.data
                    _state.update { it.copy(match = match, loading = false, loadError = null) }
                    if (match.isOrganizer && _state.value.leagueFormat == null) loadOrganizerContext(match.leagueId)
                }
                is ApiResult.Failure -> _state.update {
                    it.copy(loading = false, loadError = if (it.match == null) result.error else null)
                }
            }
        }
    }

    private suspend fun loadOrganizerContext(leagueId: String) {
        val league = repository.league(leagueId).getOrNull() ?: return
        _state.update { it.copy(leagueFormat = league.format) }
        val venueId = league.company?.id ?: return
        if (session.currentUser?.isOwner != true) return
        val companies = ownerRepository.companies.value ?: ownerRepository.refreshCompanies().getOrNull()
        val fields = companies?.firstOrNull { it.id == venueId }?.fields.orEmpty().filter { it.sport == league.sport }
        _state.update { it.copy(venueFields = fields) }
    }

    fun openSheet(sheet: MatchSheet?) = _state.update { it.copy(sheet = sheet) }
    fun messageShown() = _state.update { it.copy(message = null) }

    private fun perform(success: Int, block: suspend (leagueId: String) -> ApiResult<*>) {
        val leagueId = _state.value.match?.leagueId ?: return
        if (_state.value.busy) return
        _state.update { it.copy(busy = true) }
        viewModelScope.launch {
            when (val result = block(leagueId)) {
                is ApiResult.Success -> _state.update { it.copy(busy = false, sheet = null, message = UiText.Res(success)) }
                is ApiResult.Failure -> _state.update { it.copy(busy = false, message = UiText.Error(result.error)) }
            }
        }
    }

    fun update(request: MatchUpdateRequest) = perform(R.string.match_updated) { repository.updateMatch(it, matchId, request) }
    fun walkover(winner: Side) = perform(R.string.match_result_saved) { repository.walkover(it, matchId, winner) }
    fun clearResult() = perform(R.string.match_result_removed) { repository.clearResult(it, matchId) }

    fun delete() {
        val leagueId = _state.value.match?.leagueId ?: return
        _state.update { it.copy(busy = true) }
        viewModelScope.launch {
            when (val result = repository.deleteMatch(leagueId, matchId)) {
                is ApiResult.Success -> _deleted.trySend(Unit)
                is ApiResult.Failure -> _state.update { it.copy(busy = false, message = UiText.Error(result.error)) }
            }
        }
    }
}
