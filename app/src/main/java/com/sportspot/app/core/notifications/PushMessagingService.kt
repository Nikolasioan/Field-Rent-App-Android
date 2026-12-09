package com.sportspot.app.core.notifications

import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.sportspot.app.core.data.NotificationRepository
import com.sportspot.app.core.session.SessionManager
import com.sportspot.app.core.session.SessionState
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeoutOrNull
import javax.inject.Inject

/** Receives pushes from Firebase Cloud Messaging (data messages: we build the notification). */
@AndroidEntryPoint
class PushMessagingService : FirebaseMessagingService() {

    @Inject lateinit var notifier: AppNotifier
    @Inject lateinit var registrar: PushRegistrar
    @Inject lateinit var notifications: NotificationRepository
    @Inject lateinit var session: SessionManager

    override fun onNewToken(token: String) {
        registrar.onNewToken(token)
    }

    override fun onMessageReceived(message: RemoteMessage) {
        // A push that raced a sign-out is dropped: never show someone else's notification. In a cold
        // start the stored session is still being read, so wait for it briefly (this is a worker thread).
        val state = runBlocking { withTimeoutOrNull(3_000) { session.state.first { it !is SessionState.Loading } } }
        if (state !is SessionState.SignedIn) return
        val payload = PushPayload.from(message.data) ?: return
        notifier.show(payload)
        notifications.onPushReceived()
    }
}
