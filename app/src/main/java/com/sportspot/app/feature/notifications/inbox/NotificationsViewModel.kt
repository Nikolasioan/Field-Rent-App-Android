package com.sportspot.app.feature.notifications.inbox

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sportspot.app.core.data.NotificationRepository
import com.sportspot.app.core.model.AppNotification
import com.sportspot.app.core.network.ApiResult
import com.sportspot.app.core.notifications.AppNotifier
import com.sportspot.app.core.notifications.DeepLink
import com.sportspot.app.core.ui.PagedState
import com.sportspot.app.core.ui.UiText
import com.sportspot.app.core.ui.load
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class NotificationsUiState(
    val list: PagedState<AppNotification> = PagedState(),
    val message: UiText? = null,
) {
    val hasUnread: Boolean get() = list.items.any { !it.read }
}

@HiltViewModel
class NotificationsViewModel @Inject constructor(
    private val repository: NotificationRepository,
    private val notifier: AppNotifier,
) : ViewModel() {

    private val _state = MutableStateFlow(NotificationsUiState())
    val state: StateFlow<NotificationsUiState> = _state.asStateFlow()

    private val _open = MutableSharedFlow<DeepLink>(extraBufferCapacity = 1)
    val open: SharedFlow<DeepLink> = _open.asSharedFlow()

    private var loadJob: Job? = null

    init {
        viewModelScope.launch {
            repository.arrivals.collect { onVisible() } // arrived while the inbox is open: already seen
        }
    }

    /** The inbox is (again) on screen: show what's new, and clear the bell badge. */
    fun onVisible() {
        load(refresh = true, silent = true)
        repository.markSeen()
    }

    fun refresh() = load(refresh = true)
    fun loadMore() = load(refresh = false)

    /** [silent]: update in place, without the pull-to-refresh spinner (coming back to the screen). */
    private fun load(refresh: Boolean, silent: Boolean = false) {
        if (refresh) loadJob?.cancel() else if (loadJob?.isActive == true) return
        val current = if (refresh) _state.value.list.copy(isLoading = false) else _state.value.list
        loadJob = viewModelScope.launch {
            current.load(refresh, { page -> repository.inbox(page) }) { list ->
                _state.update { it.copy(list = if (silent) list.copy(isRefreshing = false) else list) }
            }
        }
    }

    fun open(notification: AppNotification) {
        notification.tag?.let { notifier.dismiss(it, notification.category) }
        if (!notification.read) {
            repository.markRead(notification.id)
            _state.update { s ->
                s.copy(list = s.list.copy(items = s.list.items.map { if (it.id == notification.id) it.copy(read = true) else it }))
            }
        }
        _open.tryEmit(DeepLink.parse(notification.link))
    }

    fun markAllRead() {
        val snapshot = _state.value.list
        _state.update { s -> s.copy(list = s.list.copy(items = s.list.items.map { it.copy(read = true) })) }
        notifier.dismissAll()
        viewModelScope.launch {
            val result = repository.markAllRead()
            if (result is ApiResult.Failure) _state.update { it.copy(list = snapshot, message = UiText.Error(result.error)) }
        }
    }

    fun messageShown() = _state.update { it.copy(message = null) }
}
