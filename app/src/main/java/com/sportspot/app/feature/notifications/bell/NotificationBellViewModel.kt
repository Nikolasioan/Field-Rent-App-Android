package com.sportspot.app.feature.notifications.bell

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sportspot.app.core.data.NotificationRepository
import com.sportspot.app.core.session.SessionManager
import com.sportspot.app.core.session.SessionState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class BellState(val visible: Boolean = false, val unread: Int = 0)

@HiltViewModel
class NotificationBellViewModel @Inject constructor(
    private val repository: NotificationRepository,
    session: SessionManager,
) : ViewModel() {

    val state: StateFlow<BellState> = combine(session.state, repository.unread) { s, unread ->
        BellState(visible = s is SessionState.SignedIn, unread = unread)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), BellState())

    fun refresh() = repository.refreshUnread()
}
