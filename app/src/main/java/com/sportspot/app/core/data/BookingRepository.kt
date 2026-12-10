package com.sportspot.app.core.data

import com.sportspot.app.core.model.Booking
import com.sportspot.app.core.model.BookingCreated
import com.sportspot.app.core.model.BookingScope
import com.sportspot.app.core.model.Page
import com.sportspot.app.core.model.PaymentMethod
import com.sportspot.app.core.model.PaymentSheetParams
import com.sportspot.app.core.network.ApiResult
import com.sportspot.app.core.network.apiCall
import com.sportspot.app.core.network.api.BookingApi
import com.sportspot.app.core.network.api.CancelBookingRequest
import com.sportspot.app.core.network.api.CreateBookingRequest
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BookingRepository @Inject constructor(private val api: BookingApi) {

    /** Emits whenever bookings change, so lists elsewhere in the app can refresh. */
    private val _changes = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val changes: SharedFlow<Unit> = _changes.asSharedFlow()

    /**
     * [idempotencyKey] must stay the same across retries of the same booking attempt, so a retry
     * after a network timeout never creates a second booking.
     */
    suspend fun create(
        fieldId: String,
        startAt: String,
        slotCount: Int,
        paymentMethod: PaymentMethod,
        notes: String?,
        contactPhone: String?,
        idempotencyKey: String,
        promoCode: String? = null,
    ): ApiResult<BookingCreated> = apiCall {
        api.create(
            CreateBookingRequest(
                fieldId = fieldId,
                startAt = startAt,
                slotCount = slotCount,
                paymentMethod = paymentMethod,
                notes = notes?.trim()?.ifBlank { null },
                contactPhone = contactPhone?.trim()?.ifBlank { null },
                promoCode = promoCode?.trim()?.ifBlank { null },
            ),
            idempotencyKey,
        ).also { _changes.tryEmit(Unit) }
    }

    suspend fun mine(scope: BookingScope, page: Int): ApiResult<Page<Booking>> = apiCall { api.mine(scope.apiValue, page) }

    suspend fun get(id: String): ApiResult<Booking> = apiCall { api.get(id) }

    suspend fun cancel(id: String, reason: String?): ApiResult<Booking> =
        apiCall { api.cancel(id, CancelBookingRequest(reason?.trim()?.ifBlank { null })).also { _changes.tryEmit(Unit) } }

    suspend fun resumePayment(id: String): ApiResult<PaymentSheetParams> = apiCall { api.resumePayment(id) }

    fun notifyChanged() {
        _changes.tryEmit(Unit)
    }
}
