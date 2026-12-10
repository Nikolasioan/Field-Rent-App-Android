package com.sportspot.app.core.model

import kotlinx.serialization.Serializable

/** One entry of the notification inbox, worded by the server in the app's language. */
@Serializable
data class AppNotification(
    val id: String,
    val type: String,
    val category: String,
    val title: String,
    val body: String,
    val link: String? = null,
    val createdAt: String,
    val read: Boolean,
    /** The tag of the phone notification for this entry, to clear it once read in the app. */
    val tag: String? = null,
)

@Serializable
data class CategorySetting(
    val category: String,
    val enabled: Boolean,
    val locked: Boolean = false,
)

@Serializable
data class NotificationSettings(
    val categories: List<CategorySetting> = emptyList(),
    val quietHoursEnabled: Boolean = true,
    val quietStart: String = "23:00",
    val quietEnd: String = "08:00",
    val timezone: String = "",
)

@Serializable
data class UnreadCount(
    val unread: Int,
    /** Arrived since the inbox was last opened: what the bell badge shows. */
    val unseen: Int = unread,
)
