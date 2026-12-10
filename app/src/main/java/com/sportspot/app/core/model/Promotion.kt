package com.sportspot.app.core.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** A deal lowers prices for everyone automatically; a code is typed at checkout. */
@Serializable
enum class PromotionKind {
    @SerialName("deal") DEAL,
    @SerialName("code") CODE,
}

@Serializable
enum class DiscountType {
    /** discountValue is a percentage. */
    @SerialName("percent") PERCENT,

    /** discountValue is in cents: off each covered slot (deal) or off the booking (code). */
    @SerialName("amount") AMOUNT,
}

@Serializable
enum class PromotionState {
    @SerialName("scheduled") SCHEDULED,
    @SerialName("running") RUNNING,
    @SerialName("paused") PAUSED,
    @SerialName("used_up") USED_UP,
    @SerialName("ended") ENDED,
}

/** Shared by deals shown to players and promotions shown to owners: what it takes off, and when. */
interface PromotionTerms {
    val discountType: DiscountType
    val discountValue: Int
    val weekdays: List<Int>?
    val startTime: String?
    val endTime: String?
    val fieldIds: List<String>?
    val minMinutes: Int?
    val startsOn: String
    val endsOn: String?
}

@Serializable
data class Promotion(
    val id: String,
    val companyId: String,
    val kind: PromotionKind,
    val name: String,
    val code: String? = null,
    override val discountType: DiscountType,
    override val discountValue: Int,
    override val startsOn: String,
    override val endsOn: String? = null,
    override val weekdays: List<Int>? = null,
    override val startTime: String? = null,
    override val endTime: String? = null,
    override val fieldIds: List<String>? = null,
    val maxUses: Int? = null,
    val oncePerPlayer: Boolean = false,
    val newCustomersOnly: Boolean = false,
    override val minMinutes: Int? = null,
    val state: PromotionState = PromotionState.RUNNING,
    val uses: Int = 0,
    val discountGivenCents: Int = 0,
    val revenueCents: Int = 0,
    val endedAt: String? = null,
    val createdAt: String,
) : PromotionTerms

/** An automatic deal as players see it on a venue card and page. */
@Serializable
data class Deal(
    val id: String,
    val name: String,
    override val discountType: DiscountType,
    override val discountValue: Int,
    override val startsOn: String,
    override val endsOn: String? = null,
    override val weekdays: List<Int>? = null,
    override val startTime: String? = null,
    override val endTime: String? = null,
    override val fieldIds: List<String>? = null,
    override val minMinutes: Int? = null,
    val newCustomersOnly: Boolean = false,
) : PromotionTerms

// --- Checkout ------------------------------------------------------------------------------------

@Serializable
enum class CodeStatus {
    @SerialName("applied") APPLIED,

    /** The code is valid, but the deal already on these slots saves more, so the deal is kept. */
    @SerialName("better_deal") BETTER_DEAL,
}

@Serializable
data class AppliedPromotion(
    val id: String,
    val kind: PromotionKind,
    val name: String,
    val code: String? = null,
    val discountType: DiscountType,
    val discountValue: Int,
)

@Serializable
data class PriceQuote(
    val listPriceCents: Int,
    val discountCents: Int,
    val priceCents: Int,
    val currency: String,
    val promotion: AppliedPromotion? = null,
    val codeStatus: CodeStatus? = null,
)

@Serializable
data class BookingPromotion(val id: String, val name: String, val code: String? = null)

// --- Results -------------------------------------------------------------------------------------

@Serializable
enum class PromotionVerdict {
    @SerialName("too_early") TOO_EARLY,
    @SerialName("paying_off") PAYING_OFF,
    @SerialName("not_paying_off") NOT_PAYING_OFF,
    @SerialName("bringing_new") BRINGING_NEW,
    @SerialName("mostly_regulars") MOSTLY_REGULARS,
}

/** A deal's hours while it ran against the same hours just before it, over the same length of time. */
@Serializable
data class HoursComparison(
    val hasBefore: Boolean,
    val beforeStart: String,
    val beforeEnd: String,
    val weeks: Double,
    val occupancyBeforePercent: Double,
    val occupancyDuringPercent: Double,
    val bookingsBefore: Int,
    val bookingsDuring: Int,
    val revenueBeforeCents: Int,
    val revenueDuringCents: Int,
    val otherOccupancyBeforePercent: Double,
    val otherOccupancyDuringPercent: Double,
    val extraRevenueCents: Int,
)

@Serializable
data class CustomersEffect(
    val customers: Int,
    val new: Int,
    val returning: Int,
    val cameBack: Int,
    val cameBackBookings: Int,
    val cameBackRevenueCents: Int,
)

@Serializable
data class PromotionResult(
    val promotion: Promotion,
    val measuredFrom: String,
    val measuredUntil: String,
    val bookings: Int,
    val revenueCents: Int,
    val discountCents: Int,
    val customers: CustomersEffect,
    val hours: HoursComparison? = null,
    val verdict: PromotionVerdict,
)
