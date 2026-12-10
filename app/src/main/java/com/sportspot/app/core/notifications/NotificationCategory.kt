package com.sportspot.app.core.notifications

import android.app.NotificationManager
import androidx.annotation.StringRes
import androidx.core.app.NotificationCompat
import com.sportspot.app.R

/** Where a channel appears in the system settings. */
enum class ChannelGroup(val id: String, @StringRes val label: Int) {
    PLAYING("playing", R.string.notif_group_playing),
    VENUES("venues", R.string.notif_group_venues),
    ACCOUNT("account", R.string.notif_group_account),
}

/**
 * The notification categories, one Android channel each (the ids match the API's categories), so
 * people can fine-tune sound and vibration per category in the system settings too.
 */
enum class NotificationCategory(
    val id: String,
    @StringRes val label: Int,
    @StringRes val description: Int,
    val importance: Int,
    val group: ChannelGroup,
    val systemCategory: String,
) {
    BOOKINGS(
        "bookings", R.string.notif_cat_bookings, R.string.notif_cat_bookings_desc,
        NotificationManager.IMPORTANCE_HIGH, ChannelGroup.PLAYING, NotificationCompat.CATEGORY_EVENT,
    ),
    REMINDERS(
        "reminders", R.string.notif_cat_reminders, R.string.notif_cat_reminders_desc,
        NotificationManager.IMPORTANCE_HIGH, ChannelGroup.PLAYING, NotificationCompat.CATEGORY_REMINDER,
    ),
    LEAGUES(
        "leagues", R.string.notif_cat_leagues, R.string.notif_cat_leagues_desc,
        NotificationManager.IMPORTANCE_DEFAULT, ChannelGroup.PLAYING, NotificationCompat.CATEGORY_EVENT,
    ),
    REVIEWS(
        "reviews", R.string.notif_cat_reviews, R.string.notif_cat_reviews_desc,
        NotificationManager.IMPORTANCE_LOW, ChannelGroup.PLAYING, NotificationCompat.CATEGORY_SOCIAL,
    ),
    DEALS(
        "deals", R.string.notif_cat_deals, R.string.notif_cat_deals_desc,
        NotificationManager.IMPORTANCE_LOW, ChannelGroup.PLAYING, NotificationCompat.CATEGORY_PROMO,
    ),
    VENUE_BOOKINGS(
        "venue_bookings", R.string.notif_cat_venue_bookings, R.string.notif_cat_venue_bookings_desc,
        NotificationManager.IMPORTANCE_HIGH, ChannelGroup.VENUES, NotificationCompat.CATEGORY_EVENT,
    ),
    VENUE_REVIEWS(
        "venue_reviews", R.string.notif_cat_venue_reviews, R.string.notif_cat_venue_reviews_desc,
        NotificationManager.IMPORTANCE_DEFAULT, ChannelGroup.VENUES, NotificationCompat.CATEGORY_SOCIAL,
    ),
    ACCOUNT(
        "account", R.string.notif_cat_account, R.string.notif_cat_account_desc,
        NotificationManager.IMPORTANCE_HIGH, ChannelGroup.ACCOUNT, NotificationCompat.CATEGORY_STATUS,
    ),
    ;

    companion object {
        fun from(id: String?): NotificationCategory? = entries.firstOrNull { it.id == id }
    }
}
