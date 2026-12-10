package com.sportspot.app.feature.notifications.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.RateReview
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.sportspot.app.core.designsystem.theme.BasketballColor
import com.sportspot.app.core.designsystem.theme.DealText
import com.sportspot.app.core.designsystem.theme.FootballColor
import com.sportspot.app.core.designsystem.theme.PadelColor
import com.sportspot.app.core.designsystem.theme.Pitch
import com.sportspot.app.core.designsystem.theme.StarColor
import com.sportspot.app.core.designsystem.theme.WarningColor
import com.sportspot.app.core.notifications.NotificationCategory

val NotificationCategory?.icon: ImageVector
    get() = when (this) {
        NotificationCategory.BOOKINGS -> Icons.Outlined.EventAvailable
        NotificationCategory.REMINDERS -> Icons.Outlined.Alarm
        NotificationCategory.LEAGUES -> Icons.Outlined.EmojiEvents
        NotificationCategory.REVIEWS -> Icons.Outlined.StarOutline
        NotificationCategory.DEALS -> Icons.Outlined.LocalOffer
        NotificationCategory.VENUE_BOOKINGS -> Icons.Outlined.Storefront
        NotificationCategory.VENUE_REVIEWS -> Icons.Outlined.RateReview
        NotificationCategory.ACCOUNT -> Icons.Outlined.Shield
        null -> Icons.Outlined.Notifications
    }

val NotificationCategory?.tint: Color
    get() = when (this) {
        NotificationCategory.BOOKINGS, NotificationCategory.VENUE_BOOKINGS -> Pitch
        NotificationCategory.REMINDERS -> BasketballColor
        NotificationCategory.LEAGUES -> FootballColor
        NotificationCategory.REVIEWS, NotificationCategory.VENUE_REVIEWS -> StarColor
        NotificationCategory.ACCOUNT -> WarningColor
        NotificationCategory.DEALS -> DealText
        null -> PadelColor
    }
