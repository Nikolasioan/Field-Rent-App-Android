package com.sportspot.app.screenshots

import android.app.Application
import com.sportspot.app.core.model.AppNotification
import com.sportspot.app.core.model.CategorySetting
import com.sportspot.app.core.model.NotificationSettings
import com.sportspot.app.core.ui.PagedState
import com.sportspot.app.feature.notifications.inbox.NotificationsContent
import com.sportspot.app.feature.notifications.inbox.NotificationsUiState
import com.sportspot.app.feature.notifications.settings.NotificationSettingsContent
import com.sportspot.app.feature.notifications.settings.NotificationSettingsUiState
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.Instant

/** The inbox and the settings screen, with long Greek text and both roles' categories. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], application = Application::class)
class NotificationsScreenshotTest {

    private val now = Instant.parse("2026-12-09T18:00:00Z")

    private fun item(id: Int, category: String, title: String, body: String, minutesAgo: Long, read: Boolean) = AppNotification(
        id = "00000000-0000-0000-0000-00000000000$id",
        type = "x",
        category = category,
        title = title,
        body = body,
        createdAt = now.minusSeconds(minutesAgo * 60).toString(),
        read = read,
    )

    @Test
    fun inbox() = captureAllVariants("notifications_inbox") {
        NotificationsContent(
            state = NotificationsUiState(
                list = PagedState(
                    items = listOf(
                        item(1, "bookings", "Booking confirmed", "Arena 5x5 · Pitch 2 · Tomorrow 19:00", 4, read = false),
                        item(2, "leagues", "Results are in", "Winter Cup: Lions 3–1 Eagles, and 2 more results", 55, read = false),
                        item(3, "reminders", "Your game starts in 2 hours", "Padel Court A · Today 20:30", 180, read = true),
                        item(4, "account", "New sign-in", "Your account was signed in on Pixel 9", 60 * 26, read = true),
                    ),
                    page = 1,
                    endReached = true,
                ),
            ),
            onBack = {},
            onSettings = {},
            onMarkAllRead = {},
            onRefresh = {},
            onLoadMore = {},
            onOpen = {},
            nowMillis = now.toEpochMilli(),
        )
    }

    @Test
    fun inboxEmpty() = captureAllVariants("notifications_inbox_empty") {
        NotificationsContent(
            state = NotificationsUiState(list = PagedState(page = 1, endReached = true)),
            onBack = {},
            onSettings = {},
            onMarkAllRead = {},
            onRefresh = {},
            onLoadMore = {},
            onOpen = {},
            nowMillis = now.toEpochMilli(),
        )
    }

    @Test
    fun settings() = captureAllVariants("notifications_settings") {
        NotificationSettingsContent(
            state = NotificationSettingsUiState(
                loading = false,
                settings = NotificationSettings(
                    categories = listOf(
                        CategorySetting("bookings", true),
                        CategorySetting("reminders", true),
                        CategorySetting("leagues", false),
                        CategorySetting("reviews", true),
                        CategorySetting("venue_bookings", true),
                        CategorySetting("venue_reviews", true),
                        CategorySetting("account", true, locked = true),
                    ),
                ),
            ),
            systemEnabled = false,
            onBack = {},
            onEnableSystem = {},
            onOpenSystemSettings = {},
            onRetry = {},
            onCategory = { _, _ -> },
            onQuietHours = {},
            onQuietStart = {},
            onQuietEnd = {},
        )
    }
}
