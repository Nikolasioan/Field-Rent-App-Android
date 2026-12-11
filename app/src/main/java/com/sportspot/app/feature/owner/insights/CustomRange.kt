package com.sportspot.app.feature.owner.insights

import com.sportspot.app.core.model.Insights
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

/** A run of days the owner picked for Insights, both ends included. Kept free of Android so it's unit-tested. */
data class CustomRange(val first: LocalDate, val last: LocalDate) {
    init {
        require(!last.isBefore(first)) { "The last day is before the first" }
    }

    val days: Int get() = ChronoUnit.DAYS.between(first, last).toInt() + 1

    val isTooLong: Boolean get() = days > MAX_DAYS

    /** The same number of days just before: what the arrows on the numbers compare with. */
    val previous: CustomRange get() = shift(-1)

    /** The same length moved [steps] whole ranges back (negative) or forward. */
    fun shift(steps: Int): CustomRange {
        val by = days.toLong() * steps
        return CustomRange(first.plusDays(by), last.plusDays(by))
    }

    /** "1–11 Dec 2026", "1 Oct – 11 Dec 2026" or "15 Mar 2026 – 14 Mar 2027". */
    fun label(locale: Locale = Locale.getDefault()): String {
        val full = DateTimeFormatter.ofPattern("d MMM yyyy", locale)
        return when {
            first == last -> first.format(full)
            first.year != last.year -> "${first.format(full)} – ${last.format(full)}"
            first.month != last.month -> "${first.format(DateTimeFormatter.ofPattern("d MMM", locale))} – ${last.format(full)}"
            else -> "${first.dayOfMonth}–${last.format(full)}"
        }
    }

    /** Like [label] without the year: "20–30 Nov", for the comparison note. */
    fun shortLabel(locale: Locale = Locale.getDefault()): String {
        val dayMonth = DateTimeFormatter.ofPattern("d MMM", locale)
        return when {
            first == last -> first.format(dayMonth)
            first.month != last.month || first.year != last.year -> "${first.format(dayMonth)} – ${last.format(dayMonth)}"
            else -> "${first.dayOfMonth}–${last.format(dayMonth)}"
        }
    }

    companion object {
        /** The longest range the server answers for: a year. */
        const val MAX_DAYS = 366

        /** The earliest day there can be numbers for, as on the server. */
        val EARLIEST: LocalDate = LocalDate.of(2020, 1, 1)

        /** How far ahead a range may reach (bookings already made), within the server's limit. */
        const val DAYS_AHEAD = 365L

        /** The days some insights cover (their end is exclusive). */
        fun of(insights: Insights): CustomRange =
            CustomRange(LocalDate.parse(insights.start), LocalDate.parse(insights.end).minusDays(1))

        /** The last [days] days, today included. */
        fun lastDays(days: Int, today: LocalDate): CustomRange = CustomRange(today.minusDays(days - 1L), today)
    }
}
