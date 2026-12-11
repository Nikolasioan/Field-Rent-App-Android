package com.sportspot.app.feature.owner.insights

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.util.Locale

class CustomRangeTest {
    private val oct1 = LocalDate.of(2026, 10, 1)
    private val dec11 = LocalDate.of(2026, 12, 11)

    @Test
    fun `counts both ends and compares with as many days just before`() {
        val range = CustomRange(oct1, dec11)
        assertEquals(72, range.days)
        assertEquals(CustomRange(LocalDate.of(2026, 7, 21), LocalDate.of(2026, 9, 30)), range.previous)
        assertEquals(CustomRange(LocalDate.of(2026, 12, 12), LocalDate.of(2027, 2, 21)), range.shift(1))
    }

    @Test
    fun `last days end today`() {
        assertEquals(CustomRange(LocalDate.of(2026, 12, 5), dec11), CustomRange.lastDays(7, dec11))
        assertEquals(1, CustomRange.lastDays(1, dec11).days)
    }

    @Test
    fun `a year at most`() {
        assertFalse(CustomRange(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31)).isTooLong)
        assertTrue(CustomRange(LocalDate.of(2026, 1, 1), LocalDate.of(2027, 1, 2)).isTooLong) // 367 days
    }

    @Test(expected = IllegalArgumentException::class)
    fun `the last day can't come first`() {
        CustomRange(dec11, oct1)
    }

    @Test
    fun `labels drop what both ends share`() {
        val en = Locale.UK
        assertEquals("1–11 Dec 2026", CustomRange(LocalDate.of(2026, 12, 1), dec11).label(en))
        assertEquals("1 Oct – 11 Dec 2026", CustomRange(oct1, dec11).label(en))
        assertEquals("15 Mar 2026 – 14 Mar 2027", CustomRange(LocalDate.of(2026, 3, 15), LocalDate.of(2027, 3, 14)).label(en))
        assertEquals("11 Dec 2026", CustomRange(dec11, dec11).label(en))
        assertEquals("20–30 Nov", CustomRange(LocalDate.of(2026, 11, 20), LocalDate.of(2026, 11, 30)).shortLabel(en))
    }
}
