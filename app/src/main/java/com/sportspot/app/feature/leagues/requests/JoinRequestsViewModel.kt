package com.sportspot.app.feature.leagues.requests

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.sportspot.app.R
import com.sportspot.app.core.data.LeagueRepository
import com.sportspot.app.core.model.JoinRequest
import com.sportspot.app.core.model.LeagueDetail
import com.sportspot.app.core.navigation.LeagueRequestsRoute
import com.sportspot.app.core.network.ApiResult
import com.sportspot.app.core.network.AppError
import com.sportspot.app.core.ui.UiText
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class JoinRequestsUiState(
    val league: LeagueDetail? = null,
    val requests: List<JoinRequest> = emptyList(),
    val loading: Boolean = true,
    val refreshing: Boolean = false,
    val loadError: AppError? = null,
    /** Requests with an answer on its way, so their buttons show progress and can't be pressed twice. */
    val working: Set<String> = emptySet(),
    /** The request being declined: its sheet asks for an optional reason. */
    val declining: JoinRequest? = null,
    val message: UiText? = null,
)

@HiltViewModel
class JoinRequestsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: LeagueRepository,
) : ViewModel() {

    private val leagueId = savedStateHandle.toRoute<LeagueRequestsRoute>().leagueId
    private val _state = MutableStateFlow(JoinRequestsUiState())
    val state: StateFlow<JoinRequestsUiState> = _state.asStateFlow()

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
            when (val result = repository.joinRequests(leagueId)) {
                is ApiResult.Success -> _state.update {
                    it.copy(
                        requests = result.data,
                        league = (league.await() as? ApiResult.Success)?.data ?: it.league,
                        loading = false,
                        refreshing = false,
                        loadError = null,
                    )
                }
                is ApiResult.Failure -> _state.update {
                    it.copy(loading = false, refreshing = false, loadError = if (it.requests.isEmpty()) result.error else null)
                }
            }
        }
    }

    fun setAcceptsRequests(accepts: Boolean) {
        val league = _state.value.league ?: return
        _state.update { it.copy(league = league.copy(acceptsRequests = accepts)) }
        viewModelScope.launch {
            when (val result = repository.setAcceptsRequests(leagueId, accepts)) {
                is ApiResult.Success -> _state.update { it.copy(league = result.data) }
                is ApiResult.Failure -> _state.update {
                    it.copy(league = it.league?.copy(acceptsRequests = !accepts), message = UiText.Error(result.error))
                }
            }
        }
    }

    fun approve(request: JoinRequest) = answer(request, R.string.requests_approved) {
        repository.approveRequest(leagueId, request.id)
    }

    fun startDecline(request: JoinRequest?) = _state.update { it.copy(declining = request) }

    fun decline(reason: String) {
        val request = _state.value.declining ?: return
        _state.update { it.copy(declining = null) }
        answer(request, R.string.requests_declined) { repository.declineRequest(leagueId, request.id, reason) }
    }

    fun messageShown() = _state.update { it.copy(message = null) }

    private fun answer(request: JoinRequest, success: Int, call: suspend () -> ApiResult<*>) {
        if (request.id in _state.value.working) return
        _state.update { it.copy(working = it.working + request.id) }
        viewModelScope.launch {
            val result = call()
            _state.update { s ->
                when (result) {
                    is ApiResult.Success -> s.copy(
                        working = s.working - request.id,
                        requests = s.requests.filterNot { it.id == request.id },
                        message = UiText.Res(success, listOf(request.teamName)),
                    )
                    is ApiResult.Failure -> s.copy(working = s.working - request.id, message = UiText.Error(result.error))
                }
            }
            if (result is ApiResult.Success) {
                // The team list and the join state changed: count, closures, and the request card's twin.
                (repository.league(leagueId) as? ApiResult.Success)?.let { fresh -> _state.update { it.copy(league = fresh.data) } }
            }
        }
    }
}
