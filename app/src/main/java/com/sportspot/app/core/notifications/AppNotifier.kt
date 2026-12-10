package com.sportspot.app.core.notifications

import android.Manifest
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.sportspot.app.R
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Shows a push as a system notification:
 * - in its category's channel, with the brand colour and a monochrome icon,
 * - replacing an earlier one about the same thing (a confirmed booking that is then cancelled
 *   shows only the cancellation),
 * - grouped per category once there are several (a busy venue's new bookings),
 * - opening the right screen on tap.
 */
@Singleton
class AppNotifier @Inject constructor(@ApplicationContext private val context: Context) {

    private val manager = NotificationManagerCompat.from(context)

    fun canNotify(): Boolean {
        val granted = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        return granted && manager.areNotificationsEnabled()
    }

    fun show(payload: PushPayload) {
        if (!canNotify()) return
        NotificationChannels.createAll(context)
        val notification = NotificationCompat.Builder(context, payload.category.id)
            .setSmallIcon(R.drawable.ic_stat_notification)
            .setColor(ContextCompat.getColor(context, R.color.notification_accent))
            .setContentTitle(payload.title)
            .setContentText(payload.body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(payload.body))
            .setCategory(payload.category.systemCategory)
            .setGroup(payload.category.id)
            .setAutoCancel(true)
            .setContentIntent(openIntent(payload.link, payload.id, payload.tag.hashCode()))
            .apply { payload.sentAtMillis?.let { setWhen(it).setShowWhen(true) } }
            .build()
        notify(payload.tag, notification)
        updateGroupSummary(payload.category)
    }

    private fun openIntent(link: String?, notificationId: String, requestCode: Int): PendingIntent {
        val intent = Intent(context, NotificationOpenActivity::class.java)
            .putExtra(NotificationOpenActivity.EXTRA_LINK, link)
            .putExtra(NotificationOpenActivity.EXTRA_ID, notificationId)
        return PendingIntent.getActivity(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
    }

    /** Read in the app: take it off the phone's notification shade too. */
    fun dismiss(tag: String, category: String) {
        manager.cancel(tag, NOTIFICATION_ID)
        NotificationCategory.from(category)?.let(::updateGroupSummary)
    }

    /** Everything was marked read in the app. */
    fun dismissAll() = manager.cancelAll()

    /** Once a category has two or more notifications, a summary keeps them tidy in the shade. */
    private fun updateGroupSummary(category: NotificationCategory) {
        val system = context.getSystemService(NotificationManager::class.java) ?: return
        val active = system.activeNotifications.filter {
            it.notification.group == category.id && it.tag != summaryTag(category)
        }
        if (active.size < 2) {
            manager.cancel(summaryTag(category), NOTIFICATION_ID)
            return
        }
        val style = NotificationCompat.InboxStyle()
        active.take(5).forEach { entry ->
            entry.notification.extras.getCharSequence(NotificationCompat.EXTRA_TITLE)?.let(style::addLine)
        }
        val title = context.getString(category.label)
        style.setSummaryText(context.resources.getQuantityString(R.plurals.notif_summary_count, active.size, active.size))
        val summary = NotificationCompat.Builder(context, category.id)
            .setSmallIcon(R.drawable.ic_stat_notification)
            .setColor(ContextCompat.getColor(context, R.color.notification_accent))
            .setContentTitle(title)
            .setStyle(style)
            .setGroup(category.id)
            .setGroupSummary(true)
            .setGroupAlertBehavior(NotificationCompat.GROUP_ALERT_CHILDREN)
            .setAutoCancel(true)
            .setContentIntent(openIntent(null, "", summaryTag(category).hashCode()))
            .build()
        notify(summaryTag(category), summary)
    }

    @Suppress("MissingPermission") // checked in canNotify()
    private fun notify(tag: String, notification: android.app.Notification) {
        if (canNotify()) manager.notify(tag, NOTIFICATION_ID, notification)
    }

    private fun summaryTag(category: NotificationCategory) = "summary:${category.id}"

    private companion object {
        const val NOTIFICATION_ID = 1 // the tag tells notifications apart
    }
}
