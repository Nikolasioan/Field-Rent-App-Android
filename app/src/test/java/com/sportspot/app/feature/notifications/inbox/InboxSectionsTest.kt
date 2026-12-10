package com.sportspot.app.feature.notifications.inbox

import com.sportspot.app.core.model.AppNotification
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Instant
import java.time.ZoneId

class InboxSectionsTest {

    private val athens = ZoneId.of("Europe/Athens")
    private val now = Instant.parse("2026-12-09T20:00:00Z") // 22:00 in Athens, a Wednesday

    private fun at(iso: String) = AppNotification(
        id = iso, type = "x", category = "bookings", title = "t", body = "b", createdAt = iso, read = false,
    )

    @Test
    fun `groups by the phone's local day, newest first`() {
        val items = listOf(
            at("2026-12-09T19:30:00Z"),
            at("2026-12-08T22:30:00Z"), // 00:30 on the 9th in Athens: today, not yesterday
            at("2026-12-08T10:00:00Z"),
            at("2026-12-05T10:00:00Z"),
            at("2026-11-20T10:00:00Z"),
        )
        val sections = inboxSections(items, now, athens)
        assertEquals(
            listOf(InboxSection.TODAY, InboxSection.YESTERDAY, InboxSection.THIS_WEEK, InboxSection.EARLIER),
            sections.map { it.first },
        )
        assertEquals(listOf("2026-12-09T19:30:00Z", "2026-12-08T22:30:00Z"), sections[0].second.map { it.id })
    }

    @Test
    fun `empty sections are left out`() {
        val sections = inboxSections(listOf(at("2026-11-01T10:00:00Z")), now, athens)
        assertEquals(listOf(InboxSection.EARLIER), sections.map { it.first })
    }
}
