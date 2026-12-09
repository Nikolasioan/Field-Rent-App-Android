package com.sportspot.app.core.integrity

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class IntegrityInterceptorTest {

    @Test
    fun `request hash matches the server`() {
        // Same vector as test_request_hash_matches_the_android_client in the backend.
        val hash = IntegrityInterceptor.requestHash("POST", "/api/v1/auth/login", """{"email":"a@b.co"}""".toByteArray())
        assertEquals("f875e1d435ade8b44c572af44bd56ecfeeaa334fac540aa3dab0d53bdeac20c6", hash)
    }

    @Test
    fun `request hash binds method, path and body`() {
        val base = IntegrityInterceptor.requestHash("POST", "/api/v1/bookings", "{}".toByteArray())
        assertNotEquals(base, IntegrityInterceptor.requestHash("PUT", "/api/v1/bookings", "{}".toByteArray()))
        assertNotEquals(base, IntegrityInterceptor.requestHash("POST", "/api/v1/reviews", "{}".toByteArray()))
        assertNotEquals(base, IntegrityInterceptor.requestHash("POST", "/api/v1/bookings", "{ }".toByteArray()))
    }
}
