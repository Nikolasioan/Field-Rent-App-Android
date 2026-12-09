package com.sportspot.app.core.notifications

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import com.sportspot.app.MainActivity
import com.sportspot.app.core.data.NotificationRepository
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * Receives taps on our notifications. It is not exported, so other apps can't start it with a
 * crafted link: only our own PendingIntents reach it. It records the destination, marks the
 * notification read and brings the app forward.
 */
@AndroidEntryPoint
class NotificationOpenActivity : ComponentActivity() {

    @Inject lateinit var links: DeepLinkBus
    @Inject lateinit var notifications: NotificationRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        links.open(DeepLink.parse(intent.getStringExtra(EXTRA_LINK)))
        intent.getStringExtra(EXTRA_ID)?.takeIf { it.isNotBlank() }?.let(notifications::markRead)
        startActivity(
            Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP),
        )
        finish()
    }

    companion object {
        const val EXTRA_LINK = "link"
        const val EXTRA_ID = "notification_id"
    }
}
