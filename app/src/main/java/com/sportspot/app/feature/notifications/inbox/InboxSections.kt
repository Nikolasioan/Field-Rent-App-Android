package com.sportspot.app.feature.notifications.inbox

import androidx.annotation.StringRes
import com.sportspot.app.R
import com.sportspot.app.core.model.AppNotification
import com.sportspot.app.core.util.Formatters
import java.time.Instant
import java.time.ZoneId
import java.time.temporal.ChronoUnit

/** Inbox headings, newest first, like the system's own notification history. */
enum class InboxSection(@StringRes val label: Int) {
    TODAY(R.string.notifications_section_today),
    YESTERDAY(R.string.notifications_section_yesterday),
    THIS_WEEK(R.string.notifications_section_this_week),
    EARLIER(R.string.notifications_section_earlier),
}

/** Splits the (newest-first) inbox into day sections in the phone's time zone; empty ones are left out. */
fun inboxSections(
    items: List<AppNotification>,
    now: Instant,
    zone: ZoneId = ZoneId.systemDefault(),
): List<Pair<InboxSection, List<AppNotification>>> {
    val today = now.atZone(zone).toLocalDate()
    return items.groupBy { item ->
        val day = runCatching { Formatters.parseInstant(item.createdAt).atZone(zone).toLocalDate() }.getOrDefault(today)
        when (ChronoUnit.DAYS.between(day, today)) {
            in Long.MIN_VALUE..0L -> InboxSection.TODAY
            1L -> InboxSection.YESTERDAY
            in 2L..6L -> InboxSection.THIS_WEEK
            else -> InboxSection.EARLIER
        }
    }.toSortedMap().toList()
}
