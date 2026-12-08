package com.sportspot.app.feature.bookings.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.sportspot.app.core.data.BookingRepository
import com.sportspot.app.core.model.Booking
import com.sportspot.app.core.model.BookingStatus
import com.sportspot.app.core.model.PaymentSheetParams
import com.sportspot.app.core.navigation.BookingDetailRoute
import com.sportspot.app.core.network.AppError
import com.sportspot.app.core.network.ApiResult
import com.sportspot.app.core.ui.UiText
import com.sportspot.app.feature.payment.PaymentOutcome
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class BookingDetailUiState(
    val isLoading: Boolean = true,
    val booking: Booking? = null,
    val justBooked: Boolean = false,
    val waitingForPayment: Boolean = false,
    val isCancelling: Boolean = false,
    val isPaying: Boolean = false,
    val message: UiText? = null,
    val error: AppError? = null,
)

@HiltViewModel
class BookingDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: BookingRepository,
) : ViewModel() {

    private val route = savedStateHandle.toRoute<BookingDetailRoute>()
    private val _state = MutableStateFlow(BookingDetailUiState(justBooked = route.justBooked))
    val state: StateFlow<BookingDetailUiState> = _state.asStateFlow()

    private val _presentPayment = Channel<PaymentSheetParams>(Channel.BUFFERED)
    val presentPayment = _presentPayment.receiveAsFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = it.booking == null, error = null) }
            when (val result = repository.get(route.bookingId)) {
                is ApiResult.Success -> {
                    _state.update { it.copy(isLoading = false, booking = result.data) }
                    if (route.justBooked && result.data.status == BookingStatus.PENDING_PAYMENT) awaitConfirmation()
                }
                is ApiResult.Failure -> _state.update { it.copy(isLoading = false, error = result.error) }
            }
        }
    }

    /**
     * After paying, the booking is confirmed by the server when Stripe's webhook arrives (usually
     * within seconds). Poll briefly so the user sees "Confirmed" without refreshing.
     */
    private suspend fun awaitConfirmation() {
        _state.update { it.copy(waitingForPayment = true) }
        repeat(10) { attempt ->
            delay(if (attempt < 3) 1_500L else 3_000L)
            val booking = (repository.get(route.bookingId) as? ApiResult.Success)?.data ?: return@repeat
            _state.update { it.copy(booking = booking) }
            if (booking.status != BookingStatus.PENDING_PAYMENT) {
                _state.update { it.copy(waitingForPayment = false) }
                repository.notifyChanged()
                return
            }
        }
        _state.update { it.copy(waitingForPayment = false) }
    }

    fun cancel(reason: String?) {
        if (_state.value.isCancelling) return
        viewModelScope.launch {
            _state.update { it.copy(isCancelling = true, message = null) }
            when (val result = repository.cancel(route.bookingId, reason)) {
                is ApiResult.Success -> _state.update {
                    it.copy(isCancelling = false, booking = result.data, justBooked = false, message = UiText.Res(com.sportspot.app.R.string.booking_cancelled_message))
                }
                is ApiResult.Failure -> _state.update { it.copy(isCancelling = false, message = UiText.Error(result.error)) }
            }
        }
    }

    fun pay() {
        if (_state.value.isPaying) return
        viewModelScope.launch {
            _state.update { it.copy(isPaying = true, message = null) }
            when (val result = repository.resumePayment(route.bookingId)) {
                is ApiResult.Success -> {
                    _state.update { it.copy(isPaying = false) }
                    _presentPayment.send(result.data)
                }
                is ApiResult.Failure -> _state.update { it.copy(isPaying = false, message = UiText.Error(result.error)) }
            }
        }
    }

    fun onPaymentOutcome(outcome: PaymentOutcome, message: String?) {
        when (outcome) {
            PaymentOutcome.COMPLETED -> viewModelScope.launch { awaitConfirmation() }
            PaymentOutcome.CANCELED -> Unit
            PaymentOutcome.FAILED -> _state.update {
                it.copy(message = message?.let { m -> UiText.Raw(m) } ?: UiText.Res(com.sportspot.app.R.string.checkout_payment_failed))
            }
        }
    }

    fun messageShown() = _state.update { it.copy(message = null) }
}
