package com.sportspot.app.core.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class SlotStatus {
    @SerialName("available") AVAILABLE,
    @SerialName("booked") BOOKED,
    @SerialName("past") PAST,
}

@Serializable
data class Slot(
    val startAt: String,
    val endAt: String,
    val localStart: String, // "HH:mm:ss"
    val localEnd: String,
    val priceCents: Int,
    val status: SlotStatus,
    /** The price before a deal, when [priceCents] already has one. */
    val originalPriceCents: Int? = null,
)

@Serializable
data class DayAvailability(
    val fieldId: String,
    val date: String,
    val timezone: String,
    val currency: String,
    val closed: Boolean,
    val note: String? = null,
    val slots: List<Slot>,
    /** A deal applies only to bookings of at least this many minutes (longer than one slot). */
    val dealMinMinutes: Int? = null,
)

@Serializable
data class DaySummary(
    val date: String,
    val available: Int,
    val total: Int,
    val closed: Boolean,
)

@Serializable
data class AvailabilityRule(
    val id: String,
    val fieldId: String,
    val weekdays: List<Int>,
    val startTime: String,
    val endTime: String,
    val slotMinutes: Int,
    val stepMinutes: Int,
    val priceCents: Int? = null,
    val validFrom: String? = null,
    val validUntil: String? = null,
    val label: String? = null,
    val isActive: Boolean,
)

@Serializable
data class AvailabilityException(
    val id: String,
    val fieldId: String,
    val date: String,
    val isClosed: Boolean,
    val startTime: String? = null,
    val endTime: String? = null,
    val slotMinutes: Int,
    val stepMinutes: Int,
    val priceCents: Int? = null,
    val note: String? = null,
)

@Serializable
data class Schedule(
    val rules: List<AvailabilityRule>,
    val exceptions: List<AvailabilityException>,
)

/**
 * Consecutive available slots starting at [startAt] (at most [max]), following end → start links.
 * Works for overlapping grids too (step shorter than the slot length).
 */
fun List<Slot>.chainFrom(startAt: String?, max: Int): List<Slot> {
    val start = firstOrNull { it.startAt == startAt && it.status == SlotStatus.AVAILABLE } ?: return emptyList()
    val byStart = filter { it.status == SlotStatus.AVAILABLE }.associateBy { it.startAt }
    val chain = mutableListOf(start)
    while (chain.size < max) {
        val next = byStart[chain.last().endAt] ?: break
        chain += next
    }
    return chain
}
