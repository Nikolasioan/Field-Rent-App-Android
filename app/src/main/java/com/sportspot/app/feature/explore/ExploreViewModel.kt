package com.sportspot.app.feature.explore

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sportspot.app.core.data.CompanyFilter
import com.sportspot.app.core.data.CompanyRepository
import com.sportspot.app.core.data.CompanySort
import com.sportspot.app.core.location.LocationProvider
import com.sportspot.app.core.model.CompanySummary
import com.sportspot.app.core.model.Sport
import com.sportspot.app.core.network.ApiResult
import com.sportspot.app.core.session.SessionManager
import com.sportspot.app.core.session.SessionState
import com.sportspot.app.core.ui.PagedState
import com.sportspot.app.core.ui.load
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ExploreUiState(
    val filter: CompanyFilter = CompanyFilter(),
    val list: PagedState<CompanySummary> = PagedState(),
    val locating: Boolean = false,
    val userName: String? = null,
    val needsEmailVerification: Boolean = false,
) {
    val nearMe: Boolean get() = filter.latitude != null
}

sealed interface ExploreEvent {
    data object SignInRequired : ExploreEvent
    data object LocationUnavailable : ExploreEvent
}

@OptIn(FlowPreview::class)
@HiltViewModel
class ExploreViewModel @Inject constructor(
    private val repository: CompanyRepository,
    private val location: LocationProvider,
    private val session: SessionManager,
) : ViewModel() {

    private val _state = MutableStateFlow(ExploreUiState())
    val state: StateFlow<ExploreUiState> = _state.asStateFlow()

    private val _events = Channel<ExploreEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    private var loadJob: Job? = null

    init {
        refresh()
        viewModelScope.launch {
            // Debounced search-as-you-type
            _state.map { it.filter.query }.distinctUntilChanged().drop(1).debounce(350).collect { refresh() }
        }
        viewModelScope.launch {
            repository.favoriteChanges.collect { (id, value) -> updateFavorite(id, value) }
        }
        viewModelScope.launch {
            session.state.collect { s ->
                val user = (s as? SessionState.SignedIn)?.user
                _state.update {
                    it.copy(userName = user?.fullName?.substringBefore(' '), needsEmailVerification = user?.emailVerified == false)
                }
            }
        }
    }

    fun onQueryChange(query: String) = _state.update { it.copy(filter = it.filter.copy(query = query.take(100))) }

    fun onSportSelected(sport: Sport?) {
        _state.update { it.copy(filter = it.filter.copy(sport = sport)) }
        refresh()
    }

    fun onSortSelected(sort: CompanySort) {
        _state.update { it.copy(filter = it.filter.copy(sort = sort)) }
        refresh()
    }

    /** Called after the location permission was granted (or to turn "near me" off). */
    fun setNearMe(enabled: Boolean) {
        if (!enabled) {
            _state.update { it.copy(filter = it.filter.copy(latitude = null, longitude = null, sort = CompanySort.RECOMMENDED)) }
            refresh()
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(locating = true) }
            val position = location.current()
            if (position == null) {
                _state.update { it.copy(locating = false) }
                _events.send(ExploreEvent.LocationUnavailable)
                return@launch
            }
            _state.update {
                it.copy(
                    locating = false,
                    filter = it.filter.copy(latitude = position.latitude, longitude = position.longitude, sort = CompanySort.DISTANCE),
                )
            }
            refresh()
        }
    }

    fun refresh() = load(refresh = true)

    fun loadMore() = load(refresh = false)

    private fun load(refresh: Boolean) {
        if (refresh) loadJob?.cancel()
        else if (loadJob?.isActive == true) return
        val filter = _state.value.filter
        val current = if (refresh) _state.value.list.copy(isLoading = false) else _state.value.list
        loadJob = viewModelScope.launch {
            current.load(refresh, { page -> repository.search(filter, page) }) { list -> _state.update { it.copy(list = list) } }
        }
    }

    fun toggleFavorite(company: CompanySummary) {
        if (session.currentUser == null) {
            _events.trySend(ExploreEvent.SignInRequired)
            return
        }
        val newValue = !company.isFavorite
        updateFavorite(company.id, newValue) // optimistic
        viewModelScope.launch {
            if (repository.setFavorite(company.id, newValue) is ApiResult.Failure) updateFavorite(company.id, !newValue)
        }
    }

    private fun updateFavorite(id: String, value: Boolean) = _state.update { s ->
        s.copy(list = s.list.copy(items = s.list.items.map { if (it.id == id) it.copy(isFavorite = value) else it }))
    }
}
