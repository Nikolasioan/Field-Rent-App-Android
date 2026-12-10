package com.sportspot.app.feature.owner.insights

import com.sportspot.app.core.model.HeatCell
import com.sportspot.app.core.model.Metric
import com.sportspot.app.feature.owner.insights.InsightsMath.Direction
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class InsightsMathTest {

    @Test
    fun `a change says which way it went and whether that's good`() {
        val up = InsightsMath.change(Metric(120.0, 100.0), higherIsBetter = true)!!
        assertEquals(Direction.UP, up.direction)
        assertEquals(20.0, up.amount, 0.001)
        assertEquals(true, up.good)

        val moreCancellations = InsightsMath.change(Metric(6.0, 3.0), higherIsBetter = false)!!
        assertEquals(Direction.UP, moreCancellations.direction)
        assertEquals(false, moreCancellations.good)

        val flat = InsightsMath.change(Metric(100.4, 100.0), higherIsBetter = true)!!
        assertEquals(Direction.FLAT, flat.direction)
        assertNull(flat.good)
    }

    @Test
    fun `percentages move in points and nothing earlier means no change`() {
        val occupancy = InsightsMath.change(Metric(62.0, 55.0), higherIsBetter = true, points = true)!!
        assertEquals(7.0, occupancy.amount, 0.001)
        assertNull(InsightsMath.change(Metric(10.0, null), higherIsBetter = true))
        assertNull(InsightsMath.change(Metric(10.0, 0.0), higherIsBetter = true))
    }

    @Test
    fun `heatmap columns cover only the open hours`() {
        val cells = listOf(
            HeatCell(0, 8, 0, 0),
            HeatCell(0, 9, 60, 0),
            HeatCell(1, 22, 60, 30),
        )
        assertEquals(9..22, InsightsMath.hourRange(cells))
        assertNull(InsightsMath.hourRange(listOf(HeatCell(0, 8, 0, 0))))
    }

    @Test
    fun `busiest and quietest hours need something booked`() {
        val cells = listOf(
            HeatCell(0, 18, 240, 240),
            HeatCell(2, 10, 240, 0),
            HeatCell(3, 7, 30, 0),
        )
        val (busiest, quietest) = InsightsMath.busiestAndQuietest(cells)!!
        assertEquals(InsightsMath.Spot(0, 18, 100.0), busiest)
        assertEquals(InsightsMath.Spot(2, 10, 0.0), quietest)
        assertNull(InsightsMath.busiestAndQuietest(listOf(HeatCell(0, 18, 240, 0))))
    }

    @Test
    fun `chart tops are rounded up to friendly numbers`() {
        assertEquals(100.0, InsightsMath.niceCeiling(87.0), 0.001)
        assertEquals(1500.0, InsightsMath.niceCeiling(1340.0), 0.001)
        assertEquals(25000.0, InsightsMath.niceCeiling(23000.0), 0.001)
        assertEquals(1.0, InsightsMath.niceCeiling(0.0), 0.001)
        assertEquals(0.0, InsightsMath.share(3, 0), 0.001)
        assertEquals(25.0, InsightsMath.share(1, 4), 0.001)
    }
}
