package com.sportspot.app.navigation

import androidx.navigation.NavHostController
import com.sportspot.app.core.navigation.AccountSecurityRoute
import com.sportspot.app.core.navigation.BookingDetailRoute
import com.sportspot.app.core.navigation.CompanyEditorRoute
import com.sportspot.app.core.navigation.CompanyRoute
import com.sportspot.app.core.navigation.LeagueInvitationsRoute
import com.sportspot.app.core.navigation.LeagueMatchRoute
import com.sportspot.app.core.navigation.LeagueMembersRoute
import com.sportspot.app.core.navigation.LeagueRequestsRoute
import com.sportspot.app.core.navigation.LeagueRoute
import com.sportspot.app.core.navigation.NotificationsRoute
import com.sportspot.app.core.navigation.OwnerBookingDetailRoute
import com.sportspot.app.core.navigation.OwnerInsightsRoute
import com.sportspot.app.core.navigation.ReviewsRoute
import com.sportspot.app.core.notifications.DeepLink

/**
 * Opens a notification's destination on top of the current tab, so Back returns to where the person was.
 * Venue-owner screens only open for owners; anything else falls back to the inbox.
 */
fun NavHostController.openDeepLink(link: DeepLink, isOwner: Boolean) {
    if (link == DeepLink.OwnerBookings && isOwner) {
        navigateToTab(TopLevelDestination.OWNER_BOOKINGS) // "3 new bookings": the bookings tab
        return
    }
    if (link == DeepLink.Leagues) {
        navigateToTab(TopLevelDestination.LEAGUES)
        return
    }
    val route: Any = when {
        link.ownerOnly && !isOwner -> NotificationsRoute
        else -> when (link) {
            is DeepLink.Booking -> BookingDetailRoute(link.bookingId)
            is DeepLink.OwnerBooking -> OwnerBookingDetailRoute(link.bookingId)
            DeepLink.OwnerBookings -> NotificationsRoute // only reached by non-owners, handled above
            is DeepLink.Reviews -> ReviewsRoute(link.companyId, write = link.write)
            is DeepLink.Venue -> CompanyRoute(link.companyId)
            is DeepLink.OwnerReviews -> ReviewsRoute(link.companyId, ownerMode = true)
            is DeepLink.VenueEditor -> CompanyEditorRoute(link.companyId)
            is DeepLink.OwnerInsights -> OwnerInsightsRoute(link.companyId, link.period, link.date)
            is DeepLink.League -> LeagueRoute(link.leagueId)
            is DeepLink.LeagueRequests -> LeagueRequestsRoute(link.leagueId)
            is DeepLink.LeagueMembers -> LeagueMembersRoute(link.leagueId)
            DeepLink.LeagueInvitations -> LeagueInvitationsRoute
            DeepLink.Leagues -> NotificationsRoute // handled above
            is DeepLink.Match -> LeagueMatchRoute(link.matchId)
            DeepLink.Security -> AccountSecurityRoute
            DeepLink.Inbox -> NotificationsRoute
        }
    }
    navigate(route) { launchSingleTop = true }
}
