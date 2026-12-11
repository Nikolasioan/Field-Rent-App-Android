package com.sportspot.app.core.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** The owner's home screen: today at a glance and what needs doing. */
@Serializable
data class TodaySummary(
    val todayBookings: Int,
    val todayRevenueCents: Int,
    val todayOccupancyPercent: Double,
    val todayFreeSlots: Int,
    val upcomingWeek: Int,
    val toCollectCents: Int,
    val toCollectCount: Int,
    val reviewsAwaitingReply: Int,
    val currency: String,
    val ratingAvg: Double,
    val ratingCount: Int,
)

@Serializable
enum class InsightsPeriod(val apiValue: String) {
    @SerialName("week") WEEK("week"),
    @SerialName("month") MONTH("month"),
    @SerialName("quarter") QUARTER("quarter"),
    @SerialName("year") YEAR("year"),

    /** Any run of days the owner picks, compared with as many days just before. */
    @SerialName("custom") CUSTOM("custom"),
}

@Serializable
enum class Granularity {
    @SerialName("day") DAY,
    @SerialName("week") WEEK,
    @SerialName("month") MONTH,
}

/** A number and the same stretch of the previous period (null when there's nothing to compare). */
@Serializable
data class Metric(val value: Double, val previous: Double? = null) {
    /** Change in percent, or null when there's no earlier value to compare with. */
    val changePercent: Double?
        get() = previous?.takeIf { it > 0.0 }?.let { (value - it) / it * 100 }

    /** Change in percentage points, for numbers that already are percentages. */
    val changePoints: Double? get() = previous?.let { value - it }
}

@Serializable
data class InsightsSummary(
    val revenueCents: Metric,
    val bookings: Metric,
    val occupancyPercent: Metric,
    val hoursBooked: Metric,
    val avgBookingCents: Metric,
    val cancellationRatePercent: Metric,
    val noShowRatePercent: Metric,
    val cancellations: Int,
    val cancelledByPlayers: Int,
    val cancelledByVenue: Int,
    val noShows: Int,
    val upcomingBookings: Int,
    val upcomingRevenueCents: Int,
)

@Serializable
data class PaymentsBreakdown(
    val onlineCents: Int,
    val atVenueCents: Int,
    val toCollectCents: Int,
    val lostToNoShowsCents: Int,
) {
    val totalCents: Int get() = onlineCents + atVenueCents + toCollectCents + lostToNoShowsCents
}

@Serializable
data class ChannelStats(val source: BookingSource, val bookings: Int, val revenueCents: Int)

@Serializable
data class RevenueBucket(
    val start: String, // local date
    val end: String, // exclusive
    val revenueCents: Int,
    val upcomingRevenueCents: Int,
    val bookings: Int,
)

@Serializable
data class HeatCell(val weekday: Int, val hour: Int, val offeredMinutes: Int, val bookedMinutes: Int) {
    val percent: Double get() = if (offeredMinutes > 0) bookedMinutes * 100.0 / offeredMinutes else 0.0
}

@Serializable
data class FieldStats(
    val fieldId: String,
    val name: String,
    val sport: Sport,
    val isActive: Boolean,
    val revenueCents: Int,
    val bookings: Int,
    val hoursBooked: Double,
    val occupancyPercent: Double,
)

/** Someone who booked at the venue before. */
@Serializable
data class Customer(
    val name: String,
    val phone: String? = null,
    val email: String? = null,
    val isRegistered: Boolean,
    val bookings: Int,
    val noShows: Int,
    val spentCents: Int,
    val lastBookingAt: String,
)

@Serializable
data class CustomerStats(val total: Int, val new: Int, val returning: Int, val top: List<Customer>)

@Serializable
data class ReviewStats(
    val ratingAvg: Double,
    val ratingCount: Int,
    val periodAvg: Double? = null,
    val periodCount: Int,
    val distribution: Map<Int, Int>,
    val awaitingReply: Int,
    val latest: List<Review>,
)

@Serializable
data class Insights(
    val period: InsightsPeriod,
    val start: String,
    val end: String,
    val isCurrent: Boolean,
    val measuredUntil: String,
    val previousStart: String,
    val previousEnd: String,
    val timezone: String,
    val currency: String,
    val fieldId: String? = null,
    val granularity: Granularity,
    val summary: InsightsSummary,
    val payments: PaymentsBreakdown,
    val channels: List<ChannelStats>,
    val series: List<RevenueBucket>,
    val heatmap: List<HeatCell>,
    val fields: List<FieldStats>,
    val customers: CustomerStats,
    val reviews: ReviewStats,
)

// --- Weekly series of manual bookings ------------------------------------------------------------

@Serializable
enum class OccurrenceProblem {
    @SerialName("taken") TAKEN,
    @SerialName("not_offered") NOT_OFFERED,
    @SerialName("past") PAST,
}

@Serializable
data class Occurrence(
    val startAt: String,
    val endAt: String,
    val priceCents: Int,
    val problem: OccurrenceProblem? = null,
)

@Serializable
data class SeriesPreview(val occurrences: List<Occurrence>, val available: Int, val totalCents: Int)

@Serializable
data class SeriesCreated(val bookings: List<Booking>, val skipped: List<Occurrence>)
