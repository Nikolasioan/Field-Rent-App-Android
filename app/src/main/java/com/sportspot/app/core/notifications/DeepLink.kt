package com.sportspot.app.core.notifications

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.net.URI
import javax.inject.Inject
import javax.inject.Singleton

/** Where a notification takes you. Only these shapes are accepted; anything else opens the inbox. */
sealed interface DeepLink {
    data class Booking(val bookingId: String) : DeepLink
    data class OwnerBooking(val bookingId: String) : DeepLink
    data object OwnerBookings : DeepLink
    data class Reviews(val companyId: String, val write: Boolean) : DeepLink

    /** A venue's page, e.g. from a new deal nearby. */
    data class Venue(val companyId: String) : DeepLink
    data class OwnerReviews(val companyId: String) : DeepLink
    data class VenueEditor(val companyId: String) : DeepLink

    /** A venue's dashboard insights for one period, e.g. last week from the Monday summary. */
    data class OwnerInsights(val companyId: String, val period: String, val date: String?) : DeepLink
    data class League(val leagueId: String) : DeepLink
    data class LeagueRequests(val leagueId: String) : DeepLink
    data class LeagueMembers(val leagueId: String) : DeepLink

    /** The Leagues tab, e.g. after being taken out of a private league that can't be opened any more. */
    data object Leagues : DeepLink
    data object LeagueInvitations : DeepLink
    data class Match(val matchId: String) : DeepLink
    data object Security : DeepLink
    data object Inbox : DeepLink

    /** Opened for guests too: a public league reads without an account. */
    val openForGuests: Boolean
        get() = this is League

    /** Venue-owner screens: only opened when the signed-in account manages venues. */
    val ownerOnly: Boolean
        get() = this is OwnerBooking || this == OwnerBookings || this is OwnerReviews || this is VenueEditor ||
            this is OwnerInsights

    companion object {
        private const val SCHEME = "sportspot://"
        private val ID = Regex("^[0-9a-fA-F-]{36}$")

        private val DATE = Regex("^\\d{4}-\\d{2}-\\d{2}$")
        private val PERIODS = setOf("week", "month", "quarter", "year")

        private val SHARE_PATH = Regex("^/l/([0-9a-fA-F-]{36})/?$")

        /**
         * A link from outside the app (a shared league link, or sportspot://leagues/{id}). Only a
         * league can be opened this way: other apps and web pages can't reach any other screen.
         */
        fun fromExternal(link: String?): League? {
            if (link == null) return null
            if (link.startsWith(SCHEME)) return parse(link) as? League
            val uri = runCatching { URI(link) }.getOrNull() ?: return null
            if (uri.scheme != "https" && uri.scheme != "http") return null
            return uri.path?.let { SHARE_PATH.find(it)?.groupValues?.get(1) }?.let(::League)
        }

        fun parse(link: String?): DeepLink {
            if (link == null || !link.startsWith(SCHEME)) return Inbox
            val (path, query) = link.removePrefix(SCHEME).split('?', limit = 2).let { it[0] to it.getOrNull(1).orEmpty() }
            val parts = path.trim('/').split('/')
            fun id(index: Int): String? = parts.getOrNull(index)?.takeIf { ID.matches(it) }
            val params = query.split('&').mapNotNull { pair ->
                pair.split('=', limit = 2).takeIf { it.size == 2 }?.let { it[0] to it[1] }
            }.toMap()
            val write = params["write"] == "1"
            return when {
                parts.size == 2 && parts[0] == "bookings" -> id(1)?.let(::Booking)
                parts.size == 3 && parts[0] == "owner" && parts[1] == "bookings" -> id(2)?.let(::OwnerBooking)
                path == "owner/bookings" -> OwnerBookings
                parts.size == 2 && parts[0] == "venues" -> id(1)?.let(::Venue)
                parts.size == 3 && parts[0] == "venues" && parts[2] == "reviews" -> id(1)?.let { Reviews(it, write) }
                parts.size == 4 && parts[0] == "owner" && parts[1] == "venues" && parts[3] == "reviews" ->
                    id(2)?.let(::OwnerReviews)
                parts.size == 4 && parts[0] == "owner" && parts[1] == "venues" && parts[3] == "edit" ->
                    id(2)?.let(::VenueEditor)
                path == "owner/insights" -> params["company"]?.takeIf { ID.matches(it) }?.let { company ->
                    OwnerInsights(
                        companyId = company,
                        period = params["period"]?.takeIf { it in PERIODS } ?: "week",
                        date = params["date"]?.takeIf { DATE.matches(it) },
                    )
                }
                path == "leagues/invitations" -> LeagueInvitations
                path == "leagues" -> Leagues
                parts.size == 2 && parts[0] == "leagues" -> id(1)?.let(::League)
                parts.size == 3 && parts[0] == "leagues" && parts[2] == "requests" -> id(1)?.let(::LeagueRequests)
                parts.size == 3 && parts[0] == "leagues" && parts[2] == "members" -> id(1)?.let(::LeagueMembers)
                parts.size == 2 && parts[0] == "matches" -> id(1)?.let(::Match)
                path == "account/security" -> Security
                else -> null
            } ?: Inbox
        }
    }
}

/**
 * Hands a tapped notification's destination from [NotificationOpenActivity] to the navigation.
 * In memory only: nothing outside the app can put a link here.
 */
@Singleton
class DeepLinkBus @Inject constructor() {
    private val _pending = MutableStateFlow<DeepLink?>(null)
    val pending: StateFlow<DeepLink?> = _pending.asStateFlow()

    fun open(link: DeepLink) {
        _pending.value = link
    }

    fun consumed() {
        _pending.value = null
    }
}
