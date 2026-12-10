package com.sportspot.app.feature.leagues.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sportspot.app.core.data.LeagueRepository
import com.sportspot.app.core.model.LeagueSummary
import com.sportspot.app.core.model.Sport
import com.sportspot.app.core.network.getOrNull
import com.sportspot.app.core.session.SessionManager
import com.sportspot.app.core.session.SessionState
import com.sportspot.app.core.ui.PagedState
import com.sportspot.app.core.ui.load
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class LeaguesTab {
    DISCOVER,
    MINE,

    /** Leagues followed directly or through one of their teams. */
    FOLLOWING,
    ;

    val needsAccount: Boolean get() = this != DISCOVER
}

data class LeaguesUiState(
    val tab: LeaguesTab = LeaguesTab.DISCOVER,
    val query: String = "",
    val sport: Sport? = null,
    val signedIn: Boolean = false,
    val list: PagedState<LeagueSummary> = PagedState(),
    /** Invitations to private leagues waiting for an answer. */
    val invitations: Int = 0,
)

@HiltViewModel
class LeaguesViewModel @Inject constructor(
    private val repository: LeagueRepository,
    private val session: SessionManager,
) : ViewModel() {

    private val _state = MutableStateFlow(LeaguesUiState())
    val state: StateFlow<LeaguesUiState> = _state.asStateFlow()
    private var loadJob: Job? = null
    private var searchJob: Job? = null

    init {
        viewModelScope.launch {
            session.state.collect { s ->
                val signedIn = s is SessionState.SignedIn
                if (signedIn != _state.value.signedIn) {
                    _state.update { it.copy(signedIn = signedIn) }
                    refreshAll()
                }
            }
        }
        viewModelScope.launch {
            // A league created, renamed or deleted elsewhere shows up here straight away.
            repository.changes.collect { refreshAll() }
        }
        viewModelScope.launch {
            repository.followChanges.collect { if (_state.value.tab == LeaguesTab.FOLLOWING) refresh() }
        }
        refreshAll()
    }

    fun selectTab(tab: LeaguesTab) {
        if (tab == _state.value.tab) return
        _state.update { it.copy(tab = tab, list = PagedState()) }
        refresh()
    }

    fun selectSport(sport: Sport?) {
        _state.update { it.copy(sport = sport) }
        refresh()
    }

    fun search(query: String) {
        _state.update { it.copy(query = query) }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(SEARCH_DEBOUNCE_MS)
            refresh()
        }
    }

    fun refresh() = load(refresh = true)

    /** Pull to refresh: the list and the invitations. */
    fun refreshAll() {
        refresh()
        loadInvitations()
    }

    private fun loadInvitations() {
        if (!_state.value.signedIn) {
            _state.update { it.copy(invitations = 0) }
            return
        }
        viewModelScope.launch {
            repository.myInvitations().getOrNull()?.let { list -> _state.update { it.copy(invitations = list.size) } }
        }
    }
    fun loadMore() = load(refresh = false)

    private fun load(refresh: Boolean) {
        val s = _state.value
        if (s.tab.needsAccount && !s.signedIn) return
        if (refresh) loadJob?.cancel() else if (loadJob?.isActive == true) return
        val current = if (refresh) s.list.copy(isLoading = false) else s.list
        loadJob = viewModelScope.launch {
            current.load(
                refresh,
                { page ->
                    repository.leagues(
                        page,
                        s.sport,
                        s.query.takeIf { s.tab == LeaguesTab.DISCOVER },
                        mine = s.tab == LeaguesTab.MINE,
                        following = s.tab == LeaguesTab.FOLLOWING,
                    )
                },
            ) { list -> _state.update { it.copy(list = list) } }
        }
    }

    private companion object {
        const val SEARCH_DEBOUNCE_MS = 350L
    }
}
