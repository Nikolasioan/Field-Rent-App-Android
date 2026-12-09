package com.sportspot.app.core.notifications

import android.app.NotificationChannel
import android.app.NotificationChannelGroup
import android.app.NotificationManager
import android.content.Context

/**
 * Creates (or renames, after a language change) the app's notification channels. Android keeps the
 * person's own choices (sound, importance, off) when a channel is created again.
 */
object NotificationChannels {
    fun createAll(context: Context) {
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        manager.createNotificationChannelGroups(
            ChannelGroup.entries.map { NotificationChannelGroup(it.id, context.getString(it.label)) },
        )
        manager.createNotificationChannels(
            NotificationCategory.entries.map { category ->
                NotificationChannel(category.id, context.getString(category.label), category.importance).apply {
                    description = context.getString(category.description)
                    group = category.group.id
                    setShowBadge(category != NotificationCategory.REVIEWS)
                }
            },
        )
    }
}
