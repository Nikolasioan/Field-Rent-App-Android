package com.sportspot.app.core.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PriceParsingTest {

    @Test
    fun `accepts whole and decimal amounts with dot or comma`() {
        assertEquals(4000, Formatters.parsePriceCents("40"))
        assertEquals(3750, Formatters.parsePriceCents("37.50"))
        assertEquals(3750, Formatters.parsePriceCents(" 37,5 "))
        assertEquals(0, Formatters.parsePriceCents("0"))
    }

    @Test
    fun `rejects negative, malformed and sub-cent values`() {
        assertNull(Formatters.parsePriceCents("-1"))
        assertNull(Formatters.parsePriceCents("abc"))
        assertNull(Formatters.parsePriceCents("1.234"))
        assertNull(Formatters.parsePriceCents(""))
    }

    @Test
    fun `price input round-trips`() {
        assertEquals("40", Formatters.priceInput(4000))
        assertEquals("37.50", Formatters.priceInput(3750))
        assertEquals(3750, Formatters.parsePriceCents(Formatters.priceInput(3750)))
    }
}
