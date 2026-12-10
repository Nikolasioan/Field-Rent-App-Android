package com.sportspot.app.core.navigation

import kotlinx.serialization.Serializable

// Type-safe navigation destinations. Arguments are only ids/primitive values; screens load
// everything else themselves, so a destination can always be restored from saved state.

// Auth
@Serializable data object LoginRoute
@Serializable data class RegisterRoute(val asOwner: Boolean = false)
@Serializable data object ForgotPasswordRoute
@Serializable data object VerifyEmailRoute

// Player tabs
@Serializable data object ExploreRoute
@Serializable data object MyBookingsRoute
@Serializable data object FavoritesRoute
@Serializable data object ProfileRoute

// Player flow
@Serializable data class CompanyRoute(val companyId: String)
@Serializable data class SlotPickerRoute(val fieldId: String, val companyId: String)
@Serializable
data class CheckoutRoute(
    val fieldId: String,
    val companyId: String,
    val startAt: String,
    val endAt: String,
    val slotCount: Int,
    val priceCents: Int,
)
@Serializable data class BookingDetailRoute(val bookingId: String, val justBooked: Boolean = false)
/** [write] opens the review sheet straight away (from the "How was your game?" notification). */
@Serializable data class ReviewsRoute(val companyId: String, val ownerMode: Boolean = false, val write: Boolean = false)

// Profile
@Serializable data object EditProfileRoute
@Serializable data object ChangePasswordRoute
@Serializable data object AccountSecurityRoute
@Serializable data object ChangeEmailRoute

// Notifications (both roles)
@Serializable data object NotificationsRoute
@Serializable data object NotificationSettingsRoute

// Owner tabs
@Serializable data object OwnerDashboardRoute
@Serializable data object OwnerBookingsRoute
@Serializable data object OwnerVenuesRoute

// Owner flow
@Serializable data class CompanyEditorRoute(val companyId: String? = null)
@Serializable data class FieldEditorRoute(val companyId: String, val fieldId: String? = null)
@Serializable data class ScheduleRoute(val fieldId: String, val companyId: String)
@Serializable data class OwnerBookingDetailRoute(val bookingId: String)

/** A venue's insights for one period, opened from a notification. [date] is any day in the period. */
@Serializable data class OwnerInsightsRoute(val companyId: String, val period: String = "week", val date: String? = null)

/** A phone or walk-in booking entered by the venue. [date] is an ISO local date. */
@Serializable data class OwnerNewBookingRoute(val companyId: String, val fieldId: String? = null, val date: String? = null)

/** A venue's deals and discount codes. */
@Serializable data class OwnerPromotionsRoute(val companyId: String)
@Serializable data class PromotionEditorRoute(val companyId: String, val promotionId: String? = null)
/** One promotion and what it did for the venue. */
@Serializable data class PromotionDetailRoute(val promotionId: String)

// Leagues (both roles)
@Serializable data object LeaguesRoute
@Serializable data class LeagueRoute(val leagueId: String)
@Serializable data class LeagueEditorRoute(val leagueId: String? = null)
@Serializable data class LeagueTeamRoute(val teamId: String)
@Serializable data class LeagueMatchRoute(val matchId: String)
@Serializable data class ResultEntryRoute(val matchId: String)
/** A team asks to join a public league. */
@Serializable data class JoinLeagueRoute(val leagueId: String)
/** The organizer answers join requests. */
@Serializable data class LeagueRequestsRoute(val leagueId: String)
/** The organizer invites, and removes, the members of a private league. */
@Serializable data class LeagueMembersRoute(val leagueId: String)
/** Invitations the signed-in person received. */
@Serializable data object LeagueInvitationsRoute
