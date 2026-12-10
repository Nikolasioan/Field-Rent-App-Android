package com.sportspot.app.core.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class BookingStatus {
    @SerialName("pending_payment") PENDING_PAYMENT,
    @SerialName("confirmed") CONFIRMED,
    @SerialName("cancelled") CANCELLED,
    @SerialName("expired") EXPIRED,
}

@Serializable
enum class PaymentMethod {
    @SerialName("online") ONLINE,
    @SerialName("on_site") ON_SITE,
}

@Serializable
enum class PaymentStatus {
    @SerialName("unpaid") UNPAID,
    @SerialName("paid") PAID,
    @SerialName("refunded") REFUNDED,
}

@Serializable
enum class CancelledBy {
    @SerialName("player") PLAYER,
    @SerialName("company") COMPANY,
    @SerialName("system") SYSTEM,
}

/** How a booking reached the venue. */
@Serializable
enum class BookingSource {
    @SerialName("app") APP,
    @SerialName("phone") PHONE,
    @SerialName("walk_in") WALK_IN,
}

@Serializable
enum class BookingScope(val apiValue: String) {
    UPCOMING("upcoming"),
    PAST("past"),
    CANCELLED("cancelled"),
}

@Serializable
data class BookingField(
    val id: String,
    val name: String,
    val sport: Sport,
    val isIndoor: Boolean,
    val photoUrl: String? = null,
)

@Serializable
data class BookingCompany(
    val id: String,
    val name: String,
    val phone: String,
    val email: String? = null,
    val address: String,
    val city: String,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val logoUrl: String? = null,
    val timezone: String,
)

@Serializable
data class BookingCustomer(
    val name: String,
    val phone: String? = null,
    val email: String? = null,
    val isRegistered: Boolean,
)

@Serializable
data class Booking(
    val id: String,
    val reference: String,
    val status: BookingStatus,
    val paymentMethod: PaymentMethod,
    val paymentStatus: PaymentStatus,
    val priceCents: Int,
    /** Taken off by a promotion: the price before it was priceCents + discountCents. */
    val discountCents: Int = 0,
    val promotion: BookingPromotion? = null,
    val currency: String,
    val startAt: String,
    val endAt: String,
    val slotCount: Int,
    val holdExpiresAt: String? = null,
    val notes: String? = null,
    val field: BookingField,
    val company: BookingCompany,
    val customer: BookingCustomer,
    val cancellationDeadline: String? = null,
    val canCancel: Boolean,
    val canReview: Boolean,
    val cancelledAt: String? = null,
    val cancelledBy: CancelledBy? = null,
    val cancellationReason: String? = null,
    val createdAt: String,
    // Owner view only
    val internalNotes: String? = null,
    val createdByCompany: Boolean = false,
    val source: BookingSource = BookingSource.APP,
    val seriesId: String? = null,
    val seriesRemaining: Int = 0, // later active weeks of the same weekly series
    val noShow: Boolean = false,
    val canMarkNoShow: Boolean = false,
)

@Serializable
data class PaymentSheetParams(
    val paymentIntentClientSecret: String,
    val publishableKey: String,
    val amountCents: Int,
    val currency: String,
)

@Serializable
data class BookingCreated(
    val booking: Booking,
    val payment: PaymentSheetParams? = null,
)
