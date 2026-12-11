package com.sportspot.app.feature.booking.checkout

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.sportspot.app.R
import com.sportspot.app.core.data.BookingRepository
import com.sportspot.app.core.data.CompanyRepository
import com.sportspot.app.core.data.PromotionRepository
import com.sportspot.app.core.model.CodeStatus
import com.sportspot.app.core.model.PriceQuote
import com.sportspot.app.core.model.Booking
import com.sportspot.app.core.model.BookingStatus
import com.sportspot.app.core.model.CompanyDetail
import com.sportspot.app.core.model.FieldInfo
import com.sportspot.app.core.model.PaymentMethod
import com.sportspot.app.core.model.PaymentSheetParams
import com.sportspot.app.core.navigation.CheckoutRoute
import com.sportspot.app.core.network.AppError
import com.sportspot.app.core.network.ApiResult
import com.sportspot.app.core.session.SessionManager
import com.sportspot.app.core.ui.UiText
import com.sportspot.app.feature.auth.components.Validation
import com.sportspot.app.feature.payment.PaymentOutcome
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

data class CheckoutUiState(
    val isLoading: Boolean = true,
    val company: CompanyDetail? = null,
    val field: FieldInfo? = null,
    val paymentMethod: PaymentMethod? = null,
    val phone: String = "",
    val phoneError: Int? = null,
    val notes: String = "",
    val isSubmitting: Boolean = false,
    val pendingBooking: Booking? = null, // created, waiting for online payment
    val error: UiText? = null,
    val loadError: AppError? = null,
    /** The price the server works out, with the best deal or the code. Null until it's known. */
    val quote: PriceQuote? = null,
    val codeOpen: Boolean = false,
    val codeInput: String = "",
    /** The code that lowers this booking's price; sent with the booking. */
    val appliedCode: String? = null,
    val codeChecking: Boolean = false,
    val codeError: UiText? = null,
    /** The code was valid, but the deal already on these slots saves more. */
    val betterDealKept: Boolean = false,
) {
    val availableMethods: List<PaymentMethod>
        get() = buildList {
            if (company?.onlinePaymentAvailable == true) add(PaymentMethod.ONLINE)
            if (company?.allowOnSitePayment == true) add(PaymentMethod.ON_SITE)
        }
}

sealed interface CheckoutEvent {
    data class PresentPayment(val params: PaymentSheetParams) : CheckoutEvent
    data class Done(val bookingId: String) : CheckoutEvent
}

@HiltViewModel
class CheckoutViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val companies: CompanyRepository,
    private val bookings: BookingRepository,
    private val promotions: PromotionRepository,
    session: SessionManager,
) : ViewModel() {

    val route = savedStateHandle.toRoute<CheckoutRoute>()

    // Same key for every retry of this checkout: a retried request can never double-book. A new key
    // only once the booking it made has lapsed (its time to pay ran out), so the player can book again.
    private var idempotencyKey: String =
        savedStateHandle.get<String>(KEY_IDEMPOTENCY) ?: newIdempotencyKey()

    private fun newIdempotencyKey(): String =
        UUID.randomUUID().toString().also { savedStateHandle[KEY_IDEMPOTENCY] = it }

    private val _state = MutableStateFlow(CheckoutUiState(phone = session.currentUser?.phone.orEmpty()))
    val state: StateFlow<CheckoutUiState> = _state.asStateFlow()

    private val _events = Channel<CheckoutEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, loadError = null) }
            val fieldDeferred = async { companies.field(route.fieldId) }
            val quoteDeferred = async { promotions.quote(route.fieldId, route.startAt, route.slotCount, _state.value.appliedCode) }
            val companyResult = companies.company(route.companyId)
            val fieldResult = fieldDeferred.await()
            if (companyResult is ApiResult.Success && fieldResult is ApiResult.Success) {
                _state.update { s ->
                    // Without a quote (an older server, a hiccup) the slot prices the player picked still hold.
                    val quote = (quoteDeferred.await() as? ApiResult.Success)?.data
                    val updated = s.copy(isLoading = false, company = companyResult.data, field = fieldResult.data, quote = quote ?: s.quote)
                    updated.copy(paymentMethod = updated.availableMethods.firstOrNull())
                }
            } else {
                val error = (companyResult as? ApiResult.Failure)?.error ?: (fieldResult as ApiResult.Failure).error
                _state.update { it.copy(isLoading = false, loadError = error) }
            }
        }
    }

    fun openCode() = _state.update { it.copy(codeOpen = true) }

    fun onCodeChange(v: String) = _state.update {
        it.copy(codeInput = v.filter { c -> c.isLetterOrDigit() || c == '-' }.take(20).uppercase(), codeError = null)
    }

    fun applyCode() {
        val code = _state.value.codeInput.trim()
        if (code.length < 3 || _state.value.codeChecking) {
            if (code.isNotEmpty()) _state.update { it.copy(codeError = UiText.Res(R.string.error_code_invalid)) }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(codeChecking = true, codeError = null, betterDealKept = false) }
            when (val result = promotions.quote(route.fieldId, route.startAt, route.slotCount, code)) {
                is ApiResult.Success -> {
                    val applied = result.data.codeStatus == CodeStatus.APPLIED
                    _state.update {
                        it.copy(
                            codeChecking = false,
                            quote = result.data,
                            appliedCode = code.takeIf { applied },
                            betterDealKept = !applied,
                        )
                    }
                }
                is ApiResult.Failure -> _state.update { it.copy(codeChecking = false, codeError = UiText.Error(result.error)) }
            }
        }
    }

    fun removeCode() {
        _state.update { it.copy(appliedCode = null, codeInput = "", codeError = null, betterDealKept = false) }
        viewModelScope.launch {
            (promotions.quote(route.fieldId, route.startAt, route.slotCount, null) as? ApiResult.Success)?.let { r ->
                _state.update { it.copy(quote = r.data) }
            }
        }
    }

    fun selectMethod(method: PaymentMethod) = _state.update { it.copy(paymentMethod = method, error = null) }
    fun onPhoneChange(v: String) = _state.update { it.copy(phone = v, phoneError = null) }
    fun onNotesChange(v: String) = _state.update { it.copy(notes = v.take(500)) }

    fun confirm() {
        val s = _state.value
        val method = s.paymentMethod ?: return
        if (s.isSubmitting) return
        Validation.phone(s.phone, required = true)?.let { err -> _state.update { it.copy(phoneError = err) }; return }

        // Booking already created but payment not finished: reopen the payment sheet.
        s.pendingBooking?.let { booking ->
            resumePayment(booking.id)
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(isSubmitting = true, error = null) }
            val result = bookings.create(
                fieldId = route.fieldId,
                startAt = route.startAt,
                slotCount = route.slotCount,
                paymentMethod = method,
                notes = s.notes,
                contactPhone = s.phone,
                idempotencyKey = idempotencyKey,
                promoCode = s.appliedCode,
            )
            when (result) {
                is ApiResult.Success -> {
                    val payment = result.data.payment
                    if (result.data.booking.status == BookingStatus.EXPIRED) {
                        // A retry (after the app was closed) found the earlier attempt, whose time to pay ran out.
                        holdExpired()
                    } else if (payment == null) {
                        _state.update { it.copy(isSubmitting = false) }
                        _events.send(CheckoutEvent.Done(result.data.booking.id))
                    } else {
                        _state.update { it.copy(isSubmitting = false, pendingBooking = result.data.booking) }
                        _events.send(CheckoutEvent.PresentPayment(payment))
                    }
                }
                is ApiResult.Failure -> _state.update { it.copy(isSubmitting = false, error = UiText.Error(result.error)) }
            }
        }
    }

    private fun resumePayment(bookingId: String) {
        viewModelScope.launch {
            _state.update { it.copy(isSubmitting = true, error = null) }
            when (val result = bookings.resumePayment(bookingId)) {
                is ApiResult.Success -> {
                    _state.update { it.copy(isSubmitting = false) }
                    _events.send(CheckoutEvent.PresentPayment(result.data))
                }
                is ApiResult.Failure -> {
                    val error = result.error
                    if (error is AppError.Api && error.code == "payment_not_pending") {
                        holdExpired()
                    } else {
                        _state.update { it.copy(isSubmitting = false, error = UiText.Error(error)) }
                    }
                }
            }
        }
    }

    /** The slot was held for a few minutes while paying and that time is up: start a fresh booking next. */
    private fun holdExpired() {
        idempotencyKey = newIdempotencyKey()
        _state.update {
            it.copy(isSubmitting = false, pendingBooking = null, error = UiText.Res(R.string.checkout_hold_expired))
        }
    }

    fun onPaymentOutcome(outcome: PaymentOutcome, message: String?) {
        val booking = _state.value.pendingBooking ?: return
        when (outcome) {
            PaymentOutcome.COMPLETED -> {
                bookings.notifyChanged()
                _events.trySend(CheckoutEvent.Done(booking.id))
            }
            PaymentOutcome.CANCELED -> _state.update { it.copy(error = UiText.Res(com.sportspot.app.R.string.checkout_payment_canceled)) }
            PaymentOutcome.FAILED -> _state.update {
                it.copy(error = message?.let { UiText.Raw(it) } ?: UiText.Res(com.sportspot.app.R.string.checkout_payment_failed))
            }
        }
    }

    private companion object {
        const val KEY_IDEMPOTENCY = "idempotency_key"
    }
}
