package com.sportspot.app.core.network.api

import com.sportspot.app.core.model.Amenity
import com.sportspot.app.core.model.BookingSource
import com.sportspot.app.core.model.PaymentMethod
import com.sportspot.app.core.model.Sport
import com.sportspot.app.core.model.Surface
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Request bodies. Field names are converted to snake_case by the Json naming strategy.

@Serializable
data class LoginRequest(val email: String, val password: String, val deviceName: String?)

@Serializable
data class RegisterRequest(
    val email: String,
    val password: String,
    val fullName: String,
    val phone: String?,
    val accountType: String,
    val deviceName: String?,
    /** The sign-up page shows the terms next to the button, so creating an account accepts them. */
    val acceptTerms: Boolean,
)

@Serializable
data class RefreshRequest(val refreshToken: String)

@Serializable
data class LogoutRequest(val refreshToken: String, val allDevices: Boolean = false)

@Serializable
data class ForgotPasswordRequest(val email: String)

@Serializable
data class ResetPasswordRequest(val email: String, val code: String, val newPassword: String, val deviceName: String?)

@Serializable
data class GoogleSignInRequest(
    val idToken: String,
    val accountType: String,
    val deviceName: String?,
    /** Only checked when the sign-in creates an account; the terms are shown next to the button. */
    val acceptTerms: Boolean,
)

@Serializable
data class FacebookSignInRequest(
    val accessToken: String,
    val accountType: String,
    val deviceName: String?,
    val acceptTerms: Boolean,
)

@Serializable
data class LinkGoogleRequest(val idToken: String)

@Serializable
data class LinkFacebookRequest(val accessToken: String)

@Serializable
data class CodeRequest(val code: String)

@Serializable
data class UpdateProfileRequest(val fullName: String?, val phone: String?)

@Serializable
data class PersonalizationRequest(val personalizationEnabled: Boolean)

/** [currentPassword] is null when adding a first password to a Google/Facebook account. */
@Serializable
data class ChangePasswordRequest(val currentPassword: String?, val newPassword: String, val deviceName: String?)

@Serializable
data class ChangeEmailRequest(val newEmail: String, val password: String?)

/** Accounts with a password confirm with it; Google/Facebook-only accounts with an emailed code. */
@Serializable
data class DeleteAccountRequest(val password: String? = null, val code: String? = null)

@Serializable
data class RevokedSessions(val revoked: Int)

@Serializable
data class CreateBookingRequest(
    val fieldId: String,
    val startAt: String,
    val slotCount: Int,
    val paymentMethod: PaymentMethod,
    val notes: String?,
    val contactPhone: String?,
    /** A discount code typed at checkout. The server works out the price either way. */
    val promoCode: String? = null,
)

@Serializable
data class QuoteRequest(
    val fieldId: String,
    val startAt: String,
    val slotCount: Int,
    val promoCode: String?,
)

@Serializable
data class PromotionRequest(
    val kind: com.sportspot.app.core.model.PromotionKind,
    val name: String,
    val code: String?,
    val discountType: com.sportspot.app.core.model.DiscountType,
    val discountValue: Int,
    val startsOn: String,
    val endsOn: String?,
    val weekdays: List<Int>?,
    val startTime: String?,
    val endTime: String?,
    val fieldIds: List<String>?,
    val maxUses: Int?,
    val oncePerPlayer: Boolean,
    val newCustomersOnly: Boolean,
    val minMinutes: Int?,
)

@Serializable
data class CancelBookingRequest(val reason: String?)

@Serializable
data class ReviewRequest(val rating: Int, val comment: String?)

@Serializable
data class ReplyRequest(val reply: String)

@Serializable
data class CompanyRequest(
    val name: String,
    val description: String?,
    val email: String?,
    val phone: String,
    val website: String?,
    val address: String,
    val city: String,
    val postalCode: String?,
    val latitude: Double?,
    val longitude: Double?,
    val amenities: List<Amenity>,
    val cancellationHours: Int,
    val allowOnSitePayment: Boolean,
    val allowOnlinePayment: Boolean,
)

@Serializable
data class CompanyActiveRequest(
    val isActive: Boolean,
    /** Closing with bookings ahead: the owner confirmed they are cancelled, refunded and the players told. */
    val cancelUpcomingBookings: Boolean = false,
    val cancellationReason: String? = null,
)

@Serializable
data class FieldRequest(
    val name: String,
    val sport: Sport,
    val surface: Surface,
    val isIndoor: Boolean,
    val hasLighting: Boolean,
    val playersPerSide: Int?,
    val description: String?,
    val basePriceCents: Int,
)

@Serializable
data class FieldActiveRequest(
    val isActive: Boolean,
    val cancelUpcomingBookings: Boolean = false,
    val cancellationReason: String? = null,
)

/** Details of the `has_upcoming_bookings` error: closing a venue or field that still has bookings ahead. */
@Serializable
data class UpcomingBookings(val count: Int)

@Serializable
data class RuleRequest(
    val weekdays: List<Int>,
    val startTime: String,
    val endTime: String,
    val slotMinutes: Int,
    val stepMinutes: Int?,
    val priceCents: Int?,
    val validFrom: String?,
    val validUntil: String?,
    val label: String?,
    val isActive: Boolean = true,
)

@Serializable
data class ExceptionRequest(
    val date: String,
    val isClosed: Boolean,
    val startTime: String?,
    val endTime: String?,
    val slotMinutes: Int,
    val stepMinutes: Int?,
    val priceCents: Int?,
    val note: String?,
)

@Serializable
data class CopyRulesRequest(val targetFieldIds: List<String>, val replaceExisting: Boolean = true)

@Serializable
data class CopyRulesResult(val copied: Int)

@Serializable
data class OwnerBookingRequest(
    val startAt: String,
    val slotCount: Int,
    val source: BookingSource,
    val customerName: String,
    val customerPhone: String?,
    val customerEmail: String?,
    val notes: String?,
    val markPaid: Boolean,
    val priceCents: Int?, // null: the field's own prices for that time
    val sendConfirmation: Boolean,
)

/** The same booking every week; [skipUnavailable] creates the free weeks when some are taken. */
@Serializable
data class OwnerSeriesRequest(
    val startAt: String,
    val slotCount: Int,
    val source: BookingSource,
    val customerName: String,
    val customerPhone: String?,
    val customerEmail: String?,
    val notes: String?,
    val markPaid: Boolean,
    val priceCents: Int?,
    val sendConfirmation: Boolean,
    val weeks: Int,
    val skipUnavailable: Boolean,
)

fun OwnerBookingRequest.weekly(weeks: Int, skipUnavailable: Boolean) = OwnerSeriesRequest(
    startAt, slotCount, source, customerName, customerPhone, customerEmail, notes, markPaid, priceCents,
    sendConfirmation, weeks, skipUnavailable,
)

@Serializable
enum class CancelScope {
    @SerialName("this") THIS,
    @SerialName("following") FOLLOWING,
}

@Serializable
data class OwnerCancelRequest(val reason: String, val scope: CancelScope = CancelScope.THIS)

/** Corrections to a booking the venue entered itself. */
@Serializable
data class OwnerBookingEditRequest(
    val customerName: String,
    val customerPhone: String?,
    val customerEmail: String?,
    val priceCents: Int,
)

@Serializable
data class InternalNotesRequest(val internalNotes: String?)

@Serializable
data class OnboardingLink(val url: String)

@Serializable
data class PaymentAccountStatus(val connected: Boolean, val chargesEnabled: Boolean)
