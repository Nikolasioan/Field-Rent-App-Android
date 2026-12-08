package com.sportspot.app.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SlotChainTest {

    private fun slot(start: Int, end: Int, status: SlotStatus = SlotStatus.AVAILABLE) = Slot(
        startAt = "2026-12-10T%02d:00:00+02:00".format(start),
        endAt = "2026-12-10T%02d:00:00+02:00".format(end),
        localStart = "%02d:00:00".format(start),
        localEnd = "%02d:00:00".format(end),
        priceCents = 4000,
        status = status,
    )

    @Test
    fun `chain follows consecutive available slots up to the limit`() {
        val slots = (17 until 23).map { slot(it, it + 1) }
        val chain = slots.chainFrom(slots[0].startAt, max = 4)
        assertEquals(listOf(17, 18, 19, 20), chain.map { it.localStart.take(2).toInt() })
    }

    @Test
    fun `chain stops at a booked slot`() {
        val slots = listOf(slot(17, 18), slot(18, 19), slot(19, 20, SlotStatus.BOOKED), slot(20, 21))
        assertEquals(2, slots.chainFrom(slots[0].startAt, max = 8).size)
    }

    @Test
    fun `booked or unknown start gives an empty chain`() {
        val slots = listOf(slot(17, 18, SlotStatus.BOOKED), slot(18, 19))
        assertTrue(slots.chainFrom(slots[0].startAt, max = 4).isEmpty())
        assertTrue(slots.chainFrom("nope", max = 4).isEmpty())
    }

    @Test
    fun `overlapping grid links end to start instead of list order`() {
        // 60' slots starting every 30': 17-18, 17:30-18:30 (skipped), 18-19
        val slots = listOf(
            slot(17, 18),
            Slot("2026-12-10T17:30:00+02:00", "2026-12-10T18:30:00+02:00", "17:30:00", "18:30:00", 4000, SlotStatus.AVAILABLE),
            slot(18, 19),
        )
        val chain = slots.chainFrom(slots[0].startAt, max = 4)
        assertEquals(listOf("17:00:00", "18:00:00"), chain.map { it.localStart })
    }
}
