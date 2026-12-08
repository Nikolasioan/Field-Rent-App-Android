package com.sportspot.app.feature.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sportspot.app.core.data.CompanyRepository
import com.sportspot.app.core.model.CompanySummary
import com.sportspot.app.core.network.ApiResult
import com.sportspot.app.core.session.SessionManager
import com.sportspot.app.core.session.SessionState
import com.sportspot.app.core.ui.PagedState
import com.sportspot.app.core.ui.load
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class FavoritesUiState(
    val signedIn: Boolean = true,
    val list: PagedState<CompanySummary> = PagedState(),
)

@HiltViewModel
class FavoritesViewModel @Inject constructor(
    private val repository: CompanyRepository,
    private val session: SessionManager,
) : ViewModel() {

    private val _state = MutableStateFlow(FavoritesUiState())
    val state: StateFlow<FavoritesUiState> = _state.asStateFlow()
    private var loadJob: Job? = null

    init {
        viewModelScope.launch {
            session.state.collect { s ->
                val signedIn = s is SessionState.SignedIn
                _state.value = FavoritesUiState(signedIn = signedIn)
                if (signedIn) refresh()
            }
        }
        viewModelScope.launch {
            // A venue favorited elsewhere must show up here; an un-favorited one disappears immediately.
            repository.favoriteChanges.collect { (id, favorite) ->
                if (favorite) refresh() else removeLocally(id)
            }
        }
    }

    fun refresh() = load(refresh = true)
    fun loadMore() = load(refresh = false)

    private fun load(refresh: Boolean) {
        if (!_state.value.signedIn) return
        if (refresh) loadJob?.cancel() else if (loadJob?.isActive == true) return
        val current = if (refresh) _state.value.list.copy(isLoading = false) else _state.value.list
        loadJob = viewModelScope.launch {
            current.load(refresh, { page -> repository.favorites(page) }) { list -> _state.update { it.copy(list = list) } }
        }
    }

    fun remove(company: CompanySummary) {
        val snapshot = _state.value.list
        removeLocally(company.id)
        viewModelScope.launch {
            if (repository.setFavorite(company.id, false) is ApiResult.Failure) {
                _state.update { it.copy(list = snapshot) }
            }
        }
    }

    private fun removeLocally(id: String) = _state.update { s ->
        s.copy(list = s.list.copy(items = s.list.items.filterNot { it.id == id }))
    }
}
