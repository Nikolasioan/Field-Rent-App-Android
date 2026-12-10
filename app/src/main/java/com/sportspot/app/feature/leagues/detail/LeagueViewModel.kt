package com.sportspot.app.feature.leagues.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.sportspot.app.R
import com.sportspot.app.core.data.LeagueRepository
import com.sportspot.app.core.model.LeagueDetail
import com.sportspot.app.core.model.LeagueFormat
import com.sportspot.app.core.model.LeagueMatch
import com.sportspot.app.core.model.LeagueStats
import com.sportspot.app.core.model.MatchStage
import com.sportspot.app.core.model.MatchStatus
import com.sportspot.app.core.model.Standings
import com.sportspot.app.core.navigation.LeagueRoute
import com.sportspot.app.core.network.ApiResult
import com.sportspot.app.core.network.AppError
import com.sportspot.app.core.network.api.MatchCreateRequest
import com.sportspot.app.core.network.api.ScheduleRequest
import com.sportspot.app.core.network.api.TeamRequest
import com.sportspot.app.core.network.getOrNull
import com.sportspot.app.core.session.SessionManager
import com.sportspot.app.core.session.SessionState
import com.sportspot.app.core.ui.UiText
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class LeagueTab { TABLE, GROUPS, BRACKET, FIXTURES, STATS, TEAMS }

enum class FixtureFilter { ALL, UPCOMING, RESULTS }

/** Organizer sheets opened from the league page. */
enum class LeagueSheet { ADD_TEAM, SCHEDULE, KNOCKOUT, ADD_MATCH }

fun tabsFor(format: LeagueFormat): List<LeagueTab> = when (format) {
    LeagueFormat.ROUND_ROBIN, LeagueFormat.CUSTOM -> listOf(LeagueTab.TABLE, LeagueTab.FIXTURES, LeagueTab.STATS, LeagueTab.TEAMS)
    LeagueFormat.KNOCKOUT -> listOf(LeagueTab.BRACKET, LeagueTab.FIXTURES, LeagueTab.STATS, LeagueTab.TEAMS)
    LeagueFormat.GROUPS_KNOCKOUT -> listOf(LeagueTab.GROUPS, LeagueTab.BRACKET, LeagueTab.FIXTURES, LeagueTab.STATS, LeagueTab.TEAMS)
}

data class LeagueUiState(
    val league: LeagueDetail? = null,
    val standings: Standings? = null,
    val matches: List<LeagueMatch> = emptyList(),
    val stats: LeagueStats? = null,
    val tab: LeagueTab? = null,
    val fixtureFilter: FixtureFilter = FixtureFilter.ALL,
    val loading: Boolean = true,
    val refreshing: Boolean = false,
    val loadError: AppError? = null,
    val sheet: LeagueSheet? = null,
    val busy: Boolean = false,
    val message: UiText? = null,
    val canFollow: Boolean = false,
    val signedIn: Boolean = false,
    /** Asked to confirm before leaving the league. */
    val confirmLeave: Boolean = false,
) {
    val tabs: List<LeagueTab> get() = league?.let { tabsFor(it.format) }.orEmpty()
    val selectedTab: LeagueTab? get() = tab?.takeIf { it in tabs } ?: tabs.firstOrNull()
    val knockoutMatches: List<LeagueMatch> get() = matches.filter { it.stage == MatchStage.KNOCKOUT }
    val knockoutRounds: Int get() = knockoutMatches.maxOfOrNull { it.round } ?: 0

    val visibleMatches: List<LeagueMatch>
        get() = when (fixtureFilter) {
            FixtureFilter.ALL -> matches
            FixtureFilter.UPCOMING -> matches.filter { it.status == MatchStatus.SCHEDULED || it.status == MatchStatus.POSTPONED }
            FixtureFilter.RESULTS -> matches.filter { it.status == MatchStatus.COMPLETED }.reversed()
        }
}

@HiltViewModel
class LeagueViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: LeagueRepository,
    private val session: SessionManager,
) : ViewModel() {

    private val leagueId = savedStateHandle.toRoute<LeagueRoute>().leagueId
    private val _state = MutableStateFlow(
        LeagueUiState(canFollow = session.currentUser != null, signedIn = session.currentUser != null),
    )
    val state: StateFlow<LeagueUiState> = _state.asStateFlow()

    private val _deleted = Channel<Unit>(Channel.BUFFERED)
    val deleted = _deleted.receiveAsFlow()

    /** The person left a private league: it isn't theirs to see any more. */
    private val _left = Channel<Unit>(Channel.BUFFERED)
    val left = _left.receiveAsFlow()

    init {
        load()
        viewModelScope.launch {
            repository.changes.filter { it == leagueId }.collect { load(silent = true) }
        }
        viewModelScope.launch {
            // Signing in from the "sign in to join" button comes back here: show their own view.
            session.state.map { it is SessionState.SignedIn }.distinctUntilChanged().drop(1).collect { signedIn ->
                _state.update { it.copy(signedIn = signedIn, canFollow = signedIn) }
                load(silent = true)
            }
        }
    }

    fun refresh() {
        _state.update { it.copy(refreshing = true) }
        load(silent = true)
    }

    fun load(silent: Boolean = false) {
        if (!silent) _state.update { it.copy(loading = it.league == null, loadError = null) }
        viewModelScope.launch {
            val league = async { repository.league(leagueId) }
            val standings = async { repository.standings(leagueId) }
            val matches = async { repository.matches(leagueId) }
            val stats = async { repository.stats(leagueId) }
            when (val result = league.await()) {
                is ApiResult.Success -> _state.update { s ->
                    val detail = result.data
                    s.copy(
                        league = detail,
                        standings = standings.await().getOrNull() ?: s.standings,
                        matches = matches.await().getOrNull() ?: s.matches,
                        stats = stats.await().getOrNull() ?: s.stats,
                        // A new league opens where the organizer has work to do: the team list.
                        tab = s.tab ?: if (detail.isOrganizer && !detail.hasSchedule) LeagueTab.TEAMS else null,
                        loading = false,
                        refreshing = false,
                        loadError = null,
                    )
                }
                is ApiResult.Failure -> _state.update {
                    it.copy(loading = false, refreshing = false, loadError = if (it.league == null) result.error else null)
                }
            }
        }
    }

    fun selectTab(tab: LeagueTab) = _state.update { it.copy(tab = tab) }
    fun setFixtureFilter(filter: FixtureFilter) = _state.update { it.copy(fixtureFilter = filter) }
    fun openSheet(sheet: LeagueSheet?) = _state.update { it.copy(sheet = sheet) }
    fun messageShown() = _state.update { it.copy(message = null) }

    private fun perform(success: Int, block: suspend () -> ApiResult<*>) {
        if (_state.value.busy) return
        _state.update { it.copy(busy = true) }
        viewModelScope.launch {
            when (val result = block()) {
                is ApiResult.Success -> _state.update { it.copy(busy = false, sheet = null, message = UiText.Res(success)) }
                is ApiResult.Failure -> _state.update { it.copy(busy = false, message = UiText.Error(result.error)) }
            }
        }
    }

    fun addTeam(request: TeamRequest) = perform(R.string.league_team_added) { repository.addTeam(leagueId, request) }

    fun generateSchedule(request: ScheduleRequest) = perform(R.string.league_schedule_created) {
        repository.generateSchedule(leagueId, request).also { result ->
            if (result is ApiResult.Success) _state.update { it.copy(tab = LeagueTab.FIXTURES) }
        }
    }

    fun startKnockout(request: ScheduleRequest) = perform(R.string.league_knockout_created) {
        repository.startKnockout(leagueId, request).also { result ->
            if (result is ApiResult.Success) _state.update { it.copy(tab = LeagueTab.BRACKET) }
        }
    }

    fun createMatch(request: MatchCreateRequest) = perform(R.string.league_match_added) { repository.createMatch(leagueId, request) }

    /** Optimistic: the bell flips at once and flips back if the server says no. */
    fun toggleFollow() {
        val league = _state.value.league ?: return
        if (session.currentUser == null) return
        val follow = !league.isFollowing
        _state.update { it.copy(league = league.copy(isFollowing = follow)) }
        viewModelScope.launch {
            when (val result = repository.setLeagueFollowed(leagueId, follow)) {
                is ApiResult.Success -> _state.update {
                    it.copy(message = UiText.Res(if (follow) R.string.follow_league_on else R.string.follow_off))
                }
                is ApiResult.Failure -> _state.update { s ->
                    s.copy(league = s.league?.copy(isFollowing = !follow), message = UiText.Error(result.error))
                }
            }
        }
    }

    /** Optimistic like following: the switch moves at once and moves back if the server says no. */
    fun setAcceptsRequests(accepts: Boolean) {
        val league = _state.value.league ?: return
        _state.update { it.copy(league = league.copy(acceptsRequests = accepts)) }
        viewModelScope.launch {
            when (val result = repository.setAcceptsRequests(leagueId, accepts)) {
                is ApiResult.Success -> _state.update {
                    it.copy(message = UiText.Res(if (accepts) R.string.requests_now_open else R.string.requests_now_closed))
                }
                is ApiResult.Failure -> _state.update { s ->
                    s.copy(league = s.league?.copy(acceptsRequests = !accepts), message = UiText.Error(result.error))
                }
            }
        }
    }

    fun withdrawRequest() {
        val request = _state.value.league?.myRequest ?: return
        perform(R.string.join_withdrawn) { repository.withdrawRequest(leagueId, request.id) }
    }

    fun askLeave(ask: Boolean) = _state.update { it.copy(confirmLeave = ask) }

    fun leave() {
        val league = _state.value.league ?: return
        if (_state.value.busy) return
        _state.update { it.copy(busy = true, confirmLeave = false) }
        viewModelScope.launch {
            when (val result = repository.leave(leagueId)) {
                is ApiResult.Success -> {
                    if (league.isPublic) {
                        _state.update { it.copy(busy = false, message = UiText.Res(R.string.league_left, listOf(league.name))) }
                    } else {
                        _left.trySend(Unit)
                    }
                }
                is ApiResult.Failure -> _state.update { it.copy(busy = false, message = UiText.Error(result.error)) }
            }
        }
    }

    fun deleteLeague() {
        if (_state.value.busy) return
        _state.update { it.copy(busy = true) }
        viewModelScope.launch {
            when (val result = repository.delete(leagueId)) {
                is ApiResult.Success -> _deleted.trySend(Unit)
                is ApiResult.Failure -> _state.update { it.copy(busy = false, message = UiText.Error(result.error)) }
            }
        }
    }
}
