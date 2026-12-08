package com.sportspot.app.feature.bookings.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sportspot.app.core.data.BookingRepository
import com.sportspot.app.core.model.Booking
import com.sportspot.app.core.model.BookingScope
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

data class MyBookingsUiState(
    val signedIn: Boolean = true,
    val scope: BookingScope = BookingScope.UPCOMING,
    val lists: Map<BookingScope, PagedState<Booking>> = BookingScope.entries.associateWith { PagedState() },
) {
    val current: PagedState<Booking> get() = lists.getValue(scope)
}

@HiltViewModel
class MyBookingsViewModel @Inject constructor(
    private val repository: BookingRepository,
    private val session: SessionManager,
) : ViewModel() {

    private val _state = MutableStateFlow(MyBookingsUiState())
    val state: StateFlow<MyBookingsUiState> = _state.asStateFlow()
    private val jobs = mutableMapOf<BookingScope, Job>()

    init {
        viewModelScope.launch {
            session.state.collect { s ->
                val signedIn = s is SessionState.SignedIn
                _state.update { MyBookingsUiState(signedIn = signedIn, scope = it.scope) }
                if (signedIn) refresh()
            }
        }
        viewModelScope.launch { repository.changes.collect { if (_state.value.signedIn) refreshAll() } }
    }

    fun selectScope(scope: BookingScope) {
        _state.update { it.copy(scope = scope) }
        if (_state.value.current.page == 0) refresh()
    }

    fun refresh() = load(_state.value.scope, refresh = true)
    fun loadMore() = load(_state.value.scope, refresh = false)

    private fun refreshAll() = BookingScope.entries.forEach { scope ->
        if (scope == _state.value.scope || _state.value.lists.getValue(scope).page > 0) load(scope, refresh = true)
    }

    private fun load(scope: BookingScope, refresh: Boolean) {
        if (!_state.value.signedIn) return
        if (refresh) jobs[scope]?.cancel() else if (jobs[scope]?.isActive == true) return
        val current = _state.value.lists.getValue(scope).let { if (refresh) it.copy(isLoading = false) else it }
        jobs[scope] = viewModelScope.launch {
            current.load(refresh, { page -> repository.mine(scope, page) }) { list ->
                _state.update { it.copy(lists = it.lists + (scope to list)) }
            }
        }
    }
}
