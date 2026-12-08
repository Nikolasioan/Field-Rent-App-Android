package com.sportspot.app.feature.owner.schedule

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime

class RuleDraftTest {

    @Test
    fun `closing at midnight counts until the end of the day`() {
        val draft = RuleDraft(start = LocalTime.of(17, 0), end = LocalTime.MIDNIGHT, slotMinutes = 60)
        assertEquals(7 * 60, draft.windowMinutes)
        assertEquals(7, draft.slotCount)
    }

    @Test
    fun `whole day window`() {
        val draft = RuleDraft(start = LocalTime.MIDNIGHT, end = LocalTime.MIDNIGHT, slotMinutes = 90)
        assertEquals(24 * 60, draft.windowMinutes)
        assertEquals(16, draft.slotCount)
    }

    @Test
    fun `custom step creates overlapping start times`() {
        val draft = RuleDraft(start = LocalTime.of(9, 0), end = LocalTime.of(12, 0), slotMinutes = 60, stepMinutes = 30)
        assertEquals(5, draft.slotCount) // 9:00, 9:30, 10:00, 10:30, 11:00
    }

    @Test
    fun `window shorter than a slot has no slots`() {
        assertEquals(0, RuleDraft(start = LocalTime.of(9, 0), end = LocalTime.of(9, 45), slotMinutes = 60).slotCount)
    }

    @Test
    fun `request uses API formats and sorted weekdays`() {
        val request = RuleDraft(
            weekdays = setOf(7, 1, 3),
            start = LocalTime.of(8, 5),
            end = LocalTime.MIDNIGHT,
            validFrom = LocalDate.of(2027, 6, 1),
            label = "  ",
        ).toRequest(priceCents = 5000)
        assertEquals(listOf(1, 3, 7), request.weekdays)
        assertEquals("08:05", request.startTime)
        assertEquals("00:00", request.endTime)
        assertEquals("2027-06-01", request.validFrom)
        assertNull(request.label)
        assertNull(request.stepMinutes)
        assertEquals(5000, request.priceCents)
    }

    @Test
    fun `closed special date sends no times or price`() {
        val request = ExceptionDraft(date = LocalDate.of(2026, 12, 25), isClosed = true, price = "50").toRequest(5000)
        assertNull(request.startTime)
        assertNull(request.endTime)
        assertNull(request.priceCents)
    }
}
