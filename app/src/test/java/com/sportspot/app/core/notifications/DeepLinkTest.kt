package com.sportspot.app.core.notifications

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DeepLinkTest {

    private val id = "3f2b8c1e-9a4d-4e7b-8c2a-1d5e6f7a8b9c"

    @Test
    fun `parses every link the server sends`() {
        assertEquals(DeepLink.Booking(id), DeepLink.parse("sportspot://bookings/$id"))
        assertEquals(DeepLink.OwnerBooking(id), DeepLink.parse("sportspot://owner/bookings/$id"))
        assertEquals(DeepLink.OwnerBookings, DeepLink.parse("sportspot://owner/bookings"))
        assertEquals(DeepLink.Reviews(id, write = false), DeepLink.parse("sportspot://venues/$id/reviews"))
        assertEquals(DeepLink.Reviews(id, write = true), DeepLink.parse("sportspot://venues/$id/reviews?write=1"))
        assertEquals(DeepLink.OwnerReviews(id), DeepLink.parse("sportspot://owner/venues/$id/reviews"))
        assertEquals(DeepLink.VenueEditor(id), DeepLink.parse("sportspot://owner/venues/$id/edit"))
        assertEquals(DeepLink.Venue(id), DeepLink.parse("sportspot://venues/$id"))
        assertEquals(DeepLink.League(id), DeepLink.parse("sportspot://leagues/$id"))
        assertEquals(DeepLink.Match(id), DeepLink.parse("sportspot://matches/$id"))
        assertEquals(DeepLink.LeagueRequests(id), DeepLink.parse("sportspot://leagues/$id/requests"))
        assertEquals(DeepLink.LeagueInvitations, DeepLink.parse("sportspot://leagues/invitations"))
        assertEquals(DeepLink.LeagueMembers(id), DeepLink.parse("sportspot://leagues/$id/members"))
        assertEquals(DeepLink.Leagues, DeepLink.parse("sportspot://leagues"))
        assertEquals(DeepLink.Security, DeepLink.parse("sportspot://account/security"))
        assertEquals(DeepLink.Inbox, DeepLink.parse("sportspot://notifications"))
        assertEquals(
            DeepLink.OwnerInsights(id, "week", "2026-12-07"),
            DeepLink.parse("sportspot://owner/insights?company=$id&period=week&date=2026-12-07"),
        )
    }

    @Test
    fun `insights links drop anything they don't expect`() {
        assertEquals(
            DeepLink.OwnerInsights(id, "week", null),
            DeepLink.parse("sportspot://owner/insights?company=$id&period=decade&date=../../x"),
        )
        assertEquals(DeepLink.Inbox, DeepLink.parse("sportspot://owner/insights?company=not-an-id"))
        assertEquals(DeepLink.Inbox, DeepLink.parse("sportspot://owner/insights"))
        assertTrue(DeepLink.OwnerInsights(id, "month", null).ownerOnly)
    }

    @Test
    fun `anything unexpected falls back to the inbox`() {
        listOf(
            null,
            "",
            "https://evil.example/bookings/$id",
            "sportspot://bookings/not-an-id",
            "sportspot://bookings/$id/extra",
            "sportspot://bookings/../../etc",
            "sportspot://admin/users",
            "sportspot://leagues/not-an-id/requests",
            "sportspot://leagues/$id/settings",
            "sportspot://leagues/not-an-id/members",
        ).forEach { assertEquals(it.toString(), DeepLink.Inbox, DeepLink.parse(it)) }
    }

    @Test
    fun `owner screens are marked owner only`() {
        assertTrue(DeepLink.OwnerBooking(id).ownerOnly)
        assertTrue(DeepLink.VenueEditor(id).ownerOnly)
        assertTrue(DeepLink.OwnerBookings.ownerOnly)
        assertFalse(DeepLink.Booking(id).ownerOnly)
        assertFalse(DeepLink.Security.ownerOnly)
    }

    @Test
    fun `links from outside the app only ever open a league`() {
        val league = DeepLink.League(id)
        assertEquals(league, DeepLink.fromExternal("https://api.sportspot.app/l/$id"))
        assertEquals(league, DeepLink.fromExternal("https://api.sportspot.app/l/$id/"))
        assertEquals(league, DeepLink.fromExternal("http://10.0.2.2:8000/l/$id"))
        assertEquals(league, DeepLink.fromExternal("sportspot://leagues/$id"))
        assertTrue(league.openForGuests)

        assertNull(DeepLink.fromExternal(null))
        assertNull(DeepLink.fromExternal("sportspot://owner/payments"))
        assertNull(DeepLink.fromExternal("sportspot://bookings/$id"))
        assertNull(DeepLink.fromExternal("sportspot://leagues/$id/requests"))
        assertNull(DeepLink.fromExternal("https://api.sportspot.app/l/not-an-id"))
        assertNull(DeepLink.fromExternal("https://api.sportspot.app/x/l/$id"))
        assertNull(DeepLink.fromExternal("ftp://api.sportspot.app/l/$id"))
        assertNull(DeepLink.fromExternal("https://api.sportspot.app/l/$id/../../owner"))
        assertFalse(DeepLink.Booking(id).openForGuests)
    }
}
