package com.sportspot.app.feature.owner.insights

import com.sportspot.app.core.model.HeatCell
import com.sportspot.app.core.model.Metric
import kotlin.math.abs

/** Pure helpers behind the insights screen, kept free of Android so they're unit-tested. */
object InsightsMath {

    enum class Direction { UP, DOWN, FLAT }

    /**
     * How a number moved against the previous period, and whether that's good news. [points] for
     * numbers that are percentages already (occupancy, rates): a change of 5 points, not 12 %.
     */
    data class Change(val direction: Direction, val amount: Double, val points: Boolean, val good: Boolean?)

    fun change(metric: Metric, higherIsBetter: Boolean, points: Boolean = false): Change? {
        val amount = (if (points) metric.changePoints else metric.changePercent) ?: return null
        val threshold = if (points) 0.5 else 1.0
        val direction = when {
            abs(amount) < threshold -> Direction.FLAT
            amount > 0 -> Direction.UP
            else -> Direction.DOWN
        }
        val good = when (direction) {
            Direction.FLAT -> null
            Direction.UP -> higherIsBetter
            Direction.DOWN -> !higherIsBetter
        }
        return Change(direction, abs(amount), points, good)
    }

    /** The open hours shown as heatmap columns: from the earliest to the latest open hour. */
    fun hourRange(cells: List<HeatCell>): IntRange? {
        val open = cells.filter { it.offeredMinutes > 0 }
        if (open.isEmpty()) return null
        return open.minOf { it.hour }..open.maxOf { it.hour }
    }

    data class Spot(val weekday: Int, val hour: Int, val percent: Double)

    /**
     * The busiest and the quietest hour of the week, among hours open long enough to say (at least
     * an hour over the period). Null when nothing was booked: "quietest" means nothing then.
     */
    fun busiestAndQuietest(cells: List<HeatCell>): Pair<Spot, Spot>? {
        val open = cells.filter { it.offeredMinutes >= 60 }
        if (open.none { it.bookedMinutes > 0 }) return null
        fun HeatCell.toSpot() = Spot(weekday, hour, percent)
        // Ties go to the earlier day and hour, so the answer doesn't jump around between refreshes.
        val ordered = open.sortedWith(compareBy({ it.weekday }, { it.hour }))
        val busiest = ordered.maxBy { it.percent }
        val quietest = ordered.minBy { it.percent }
        return busiest.toSpot() to quietest.toSpot()
    }

    /** Share of a whole in percent, 0 when the whole is 0. */
    fun share(part: Int, whole: Int): Double = if (whole > 0) part * 100.0 / whole else 0.0

    /** A rounded "nice" top for a chart axis: 87 → 100, 1 340 → 1 500, 23 000 → 25 000. */
    fun niceCeiling(value: Double): Double {
        if (value <= 0) return 1.0
        var magnitude = 1.0
        while (magnitude * 10 <= value) magnitude *= 10
        val steps = listOf(1.0, 1.5, 2.0, 2.5, 3.0, 4.0, 5.0, 6.0, 8.0, 10.0)
        return steps.first { it * magnitude >= value } * magnitude
    }
}
