package com.sportspot.app.core.data

import com.sportspot.app.core.model.AppNotification
import com.sportspot.app.core.model.NotificationSettings
import com.sportspot.app.core.model.Page
import com.sportspot.app.core.network.ApiResult
import com.sportspot.app.core.network.apiCall
import com.sportspot.app.core.network.api.NotificationApi
import com.sportspot.app.core.network.api.NotificationSettingsRequest
import com.sportspot.app.core.network.onSuccess
import com.sportspot.app.core.session.SessionManager
import com.sportspot.app.core.session.SessionState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

/** The notification inbox, its unread badge and the person's notification settings. */
@Singleton
class NotificationRepository @Inject constructor(
    private val api: NotificationApi,
    private val session: SessionManager,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _badge = MutableStateFlow(0)

    /**
     * The bell badge: notifications that arrived since the inbox was last opened. Opening the inbox
     * clears it; the entries themselves stay highlighted as unread until they are opened.
     */
    val badge: StateFlow<Int> = _badge.asStateFlow()

    private val _arrivals = MutableSharedFlow<Unit>(extraBufferCapacity = 1)

    /** Emits when a push arrives while the app is running, so an open inbox can refresh. */
    val arrivals: SharedFlow<Unit> = _arrivals.asSharedFlow()

    init {
        scope.launch {
            session.state.collect { if (it is SessionState.SignedOut) _badge.value = 0 }
        }
    }

    fun refreshUnread() {
        if (session.currentUser == null) return
        scope.launch { apiCall { api.unreadCount() }.onSuccess { _badge.value = it.unseen } }
    }

    fun onPushReceived() {
        _arrivals.tryEmit(Unit)
        refreshUnread()
    }

    suspend fun inbox(page: Int): ApiResult<Page<AppNotification>> = apiCall { api.inbox(page = page) }

    /** Opening a notification marks it read (from the inbox, or from the system tray). */
    fun markRead(id: String) {
        scope.launch {
            apiCall { api.markRead(id) }
            refreshUnread()
        }
    }

    /** The inbox is on screen: clear the badge at once, and tell the server. */
    fun markSeen() {
        if (session.currentUser == null) return
        _badge.value = 0
        scope.launch { apiCall { api.markSeen() }.onSuccess { refreshUnread() } }
    }

    suspend fun markAllRead(): ApiResult<Unit> = apiCall { api.markAllRead() }.onSuccess { _badge.value = 0 }

    suspend fun settings(): ApiResult<NotificationSettings> = apiCall { api.settings() }

    suspend fun updateSettings(request: NotificationSettingsRequest): ApiResult<NotificationSettings> =
        apiCall { api.updateSettings(request) }
}
