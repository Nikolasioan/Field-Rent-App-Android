package com.sportspot.app.feature.owner.bookingdetail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.sportspot.app.R
import com.sportspot.app.core.data.OwnerRepository
import com.sportspot.app.core.model.Booking
import com.sportspot.app.core.model.BookingStatus
import com.sportspot.app.core.model.PaymentMethod
import com.sportspot.app.core.model.PaymentStatus
import com.sportspot.app.core.navigation.OwnerBookingDetailRoute
import com.sportspot.app.core.network.AppError
import com.sportspot.app.core.network.ApiResult
import com.sportspot.app.core.network.api.CancelScope
import com.sportspot.app.core.network.api.OwnerBookingEditRequest
import com.sportspot.app.core.ui.UiText
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.OffsetDateTime
import javax.inject.Inject

data class OwnerBookingDetailUiState(
    val loading: Boolean = true,
    val booking: Booking? = null,
    val error: AppError? = null,
    val notesDraft: String = "",
    val savingNotes: Boolean = false,
    val busy: Boolean = false,
    val message: UiText? = null,
    val editing: Boolean = false,
) {
    /** Phone and walk-in bookings: the venue typed the details, so it can correct them. */
    val canEdit: Boolean get() = booking?.let { it.createdByCompany && it.status == BookingStatus.CONFIRMED } == true

    val notesChanged: Boolean get() = notesDraft.trim() != booking?.internalNotes.orEmpty()

    val canTogglePaid: Boolean
        get() {
            val b = booking ?: return false
            return b.status == BookingStatus.CONFIRMED && b.paymentMethod == PaymentMethod.ON_SITE &&
                b.paymentStatus != PaymentStatus.REFUNDED
        }

    val canCancel: Boolean
        get() {
            val b = booking ?: return false
            val active = b.status == BookingStatus.CONFIRMED || b.status == BookingStatus.PENDING_PAYMENT
            return active && runCatching { OffsetDateTime.parse(b.endAt).toInstant().isAfter(Instant.now()) }.getOrDefault(false)
        }
}

@HiltViewModel
class OwnerBookingDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: OwnerRepository,
) : ViewModel() {

    private val bookingId = savedStateHandle.toRoute<OwnerBookingDetailRoute>().bookingId
    private val _state = MutableStateFlow(OwnerBookingDetailUiState())
    val state: StateFlow<OwnerBookingDetailUiState> = _state.asStateFlow()

    init {
        load()
    }

    fun load() {
        _state.update { it.copy(loading = it.booking == null, error = null) }
        viewModelScope.launch {
            when (val result = repository.booking(bookingId)) {
                is ApiResult.Success -> show(result.data)
                is ApiResult.Failure -> _state.update { it.copy(loading = false, error = result.error) }
            }
        }
    }

    fun onNotesChange(value: String) = _state.update { it.copy(notesDraft = value.take(1000)) }

    fun saveNotes() {
        if (_state.value.savingNotes) return
        _state.update { it.copy(savingNotes = true) }
        viewModelScope.launch {
            when (val result = repository.updateNotes(bookingId, _state.value.notesDraft)) {
                is ApiResult.Success -> {
                    show(result.data)
                    _state.update { it.copy(savingNotes = false, message = UiText.Res(R.string.owner_notes_saved)) }
                }
                is ApiResult.Failure -> _state.update { it.copy(savingNotes = false, message = UiText.Error(result.error)) }
            }
        }
    }

    fun setPaid(paid: Boolean) = runAction { repository.setPaid(bookingId, paid) }

    fun cancel(reason: String, alsoLaterWeeks: Boolean) = runAction(success = R.string.owner_booking_cancelled) {
        repository.cancelBooking(bookingId, reason, if (alsoLaterWeeks) CancelScope.FOLLOWING else CancelScope.THIS)
    }

    fun setNoShow(noShow: Boolean) = runAction(success = if (noShow) R.string.owner_no_show_marked else null) {
        repository.setNoShow(bookingId, noShow)
    }

    fun startEditing() = _state.update { it.copy(editing = true) }
    fun stopEditing() = _state.update { it.copy(editing = false) }

    fun saveEdit(body: OwnerBookingEditRequest) = runAction(success = R.string.owner_booking_updated) {
        repository.editBooking(bookingId, body).also { result ->
            if (result is ApiResult.Success) _state.update { it.copy(editing = false) }
        }
    }

    fun messageShown() = _state.update { it.copy(message = null) }

    private fun runAction(success: Int? = null, call: suspend () -> ApiResult<Booking>) {
        if (_state.value.busy) return
        _state.update { it.copy(busy = true) }
        viewModelScope.launch {
            when (val result = call()) {
                is ApiResult.Success -> {
                    show(result.data)
                    _state.update { it.copy(busy = false, message = success?.let { id -> UiText.Res(id) }) }
                }
                is ApiResult.Failure -> _state.update { it.copy(busy = false, message = UiText.Error(result.error)) }
            }
        }
    }

    private fun show(booking: Booking) = _state.update {
        it.copy(
            loading = false,
            booking = booking,
            // Keep what the owner is typing; only reset the draft when it matched the saved value.
            notesDraft = if (it.booking == null || !it.notesChanged) booking.internalNotes.orEmpty() else it.notesDraft,
        )
    }
}
