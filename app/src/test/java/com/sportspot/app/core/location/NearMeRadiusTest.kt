package com.sportspot.app.core.location

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class NearMeRadiusTest {

    @Test
    fun `unknown or missing values fall back to the default`() {
        assertEquals(10, NearMeRadius.sanitize(null))
        assertEquals(10, NearMeRadius.sanitize(7))
        assertEquals(25, NearMeRadius.sanitize(25))
    }

    @Test
    fun `widening steps to the next option and stops at the widest`() {
        assertEquals(25, NearMeRadius.wider(10))
        assertEquals(5, NearMeRadius.wider(2))
        assertNull(NearMeRadius.wider(50))
    }
}
