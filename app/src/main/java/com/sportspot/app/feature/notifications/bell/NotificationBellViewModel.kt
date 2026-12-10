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

/** [unread] is the badge: notifications that arrived since the inbox was last opened. */
data class BellState(val visible: Boolean = false, val unread: Int = 0)

@HiltViewModel
class NotificationBellViewModel @Inject constructor(
    private val repository: NotificationRepository,
    session: SessionManager,
) : ViewModel() {

    val state: StateFlow<BellState> = combine(session.state, repository.badge) { s, badge ->
        BellState(visible = s is SessionState.SignedIn, unread = badge)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), BellState())

    fun refresh() = repository.refreshUnread()
}
