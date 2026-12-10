package com.sportspot.app.feature.explore

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sportspot.app.core.data.CompanyFilter
import com.sportspot.app.core.data.CompanyRepository
import com.sportspot.app.core.data.CompanySort
import com.sportspot.app.core.data.ExplorePreferences
import com.sportspot.app.core.location.LocationProvider
import com.sportspot.app.core.location.LocationResult
import com.sportspot.app.core.location.NearMeRadius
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
    /** "Deals near you": venues with a running deal, closest first when the position is known. */
    val deals: List<CompanySummary> = emptyList(),
) {
    /** The deals row is a browsing aid: it steps aside while someone searches for a name. */
    val showDeals: Boolean get() = deals.isNotEmpty() && filter.query.isBlank()

    val nearMe: Boolean get() = filter.nearMe

    /** In "near me", the next radius to offer when nothing is close enough. */
    val widerRadiusKm: Int? get() = if (nearMe) NearMeRadius.wider(filter.radiusKm) else null
}

sealed interface ExploreEvent {
    data object SignInRequired : ExploreEvent
    data object LocationUnavailable : ExploreEvent
    data object LocationOff : ExploreEvent
    data object LocationPermissionDenied : ExploreEvent
}

@OptIn(FlowPreview::class)
@HiltViewModel
class ExploreViewModel @Inject constructor(
    private val repository: CompanyRepository,
    private val location: LocationProvider,
    private val preferences: ExplorePreferences,
    private val session: SessionManager,
) : ViewModel() {

    private val _state = MutableStateFlow(ExploreUiState())
    val state: StateFlow<ExploreUiState> = _state.asStateFlow()

    private val _events = Channel<ExploreEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    private var loadJob: Job? = null
    private var dealsJob: Job? = null

    init {
        refresh()
        viewModelScope.launch {
            val radius = preferences.radiusKm()
            _state.update { it.copy(filter = it.filter.copy(radiusKm = radius)) }
        }
        viewModelScope.launch {
            // Debounced search-as-you-type
            _state.map { it.filter.query }.distinctUntilChanged().drop(1).debounce(350).collect { refresh() }
        }
        viewModelScope.launch {
            repository.favoriteChanges.collect { (id, value) -> updateFavorite(id, value) }
        }
        viewModelScope.launch {
            // "Recommended" is personal: reload it when someone signs in or out or turns personalisation on or off.
            session.state
                .map { s -> (s as? SessionState.SignedIn)?.user?.let { it.id to it.personalizationEnabled } }
                .distinctUntilChanged()
                .drop(1)
                .collect { refresh() }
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
        locateAndSearch(sortByDistance = true)
    }

    fun onLocationPermissionDenied() {
        _events.trySend(ExploreEvent.LocationPermissionDenied)
    }

    fun onRadiusSelected(km: Int) {
        val radius = NearMeRadius.sanitize(km)
        if (radius == _state.value.filter.radiusKm) return
        _state.update { it.copy(filter = it.filter.copy(radiusKm = radius)) }
        viewModelScope.launch { preferences.setRadiusKm(radius) }
        refresh()
    }

    fun widenRadius() {
        _state.value.widerRadiusKm?.let(::onRadiusSelected)
    }

    /** Pull to refresh also updates the position in "near me", since people move. */
    fun onPullToRefresh() {
        if (_state.value.nearMe) locateAndSearch(sortByDistance = false) else refresh()
    }

    private fun locateAndSearch(sortByDistance: Boolean) {
        if (_state.value.locating) return
        viewModelScope.launch {
            _state.update { it.copy(locating = true) }
            val result = location.locate()
            _state.update { it.copy(locating = false) }
            when (result) {
                is LocationResult.Found -> {
                    _state.update {
                        val sort = if (sortByDistance) CompanySort.DISTANCE else it.filter.sort
                        it.copy(filter = it.filter.copy(latitude = result.position.latitude, longitude = result.position.longitude, sort = sort))
                    }
                    refresh()
                }
                LocationResult.LocationOff -> _events.send(ExploreEvent.LocationOff)
                LocationResult.PermissionDenied -> _events.send(ExploreEvent.LocationPermissionDenied)
                LocationResult.Unavailable -> _events.send(ExploreEvent.LocationUnavailable)
            }
            // A pull to refresh that could not locate still refreshes with the last known position.
            if (result !is LocationResult.Found && _state.value.nearMe) refresh()
        }
    }

    fun refresh() {
        load(refresh = true)
        loadDeals()
    }

    private fun loadDeals() {
        dealsJob?.cancel()
        val filter = _state.value.filter
        val dealsFilter = CompanyFilter(
            sport = filter.sport,
            latitude = filter.latitude,
            longitude = filter.longitude,
            radiusKm = maxOf(filter.radiusKm, DEALS_RADIUS_KM),
            sort = if (filter.nearMe) CompanySort.DISTANCE else CompanySort.RECOMMENDED,
            dealsOnly = true,
        )
        dealsJob = viewModelScope.launch {
            (repository.search(dealsFilter, 1) as? ApiResult.Success)?.let { result ->
                _state.update { it.copy(deals = result.data.items.take(MAX_DEALS)) }
            }
        }
    }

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
        s.copy(
            list = s.list.copy(items = s.list.items.map { if (it.id == id) it.copy(isFavorite = value) else it }),
            deals = s.deals.map { if (it.id == id) it.copy(isFavorite = value) else it },
        )
    }

    private companion object {
        const val DEALS_RADIUS_KM = 25
        const val MAX_DEALS = 10
    }
}
