package com.sportspot.app.core.ui

import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class ErrorCodesTest {

    @Test
    fun `the errors people meet while booking are translated`() {
        val codes = listOf(
            "slot_taken", "slot_in_past", "slot_not_offered", "date_out_of_range", "too_many_pending_payments",
            "cancellation_window_passed", "payment_method_unavailable", "not_cancellable", "payment_not_pending",
            "payment_provider_error", "review_requires_booking", "invalid_input",
        )
        codes.forEach { assertNotNull(it, messageForErrorCode(it)) }
    }

    @Test
    fun `the errors venues and organizers meet are translated`() {
        val codes = listOf(
            "series_unavailable", "rule_overlap", "exception_overlap", "already_paid", "app_booking", "not_started",
            "no_payment_method", "invalid_image", "schedule_exists", "settings_locked", "number_taken", "applicant_gone",
        )
        codes.forEach { assertNotNull(it, messageForErrorCode(it)) }
    }

    @Test
    fun `unknown codes fall back to the server message`() {
        assertNull(messageForErrorCode("something_new"))
    }
}
