package com.sportspot.app.feature.owner.bookings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sportspot.app.core.data.OwnerRepository
import com.sportspot.app.core.model.Booking
import com.sportspot.app.core.model.DayAvailability
import com.sportspot.app.core.model.FieldInfo
import com.sportspot.app.core.model.Slot
import com.sportspot.app.core.model.chainFrom
import com.sportspot.app.core.network.AppError
import com.sportspot.app.core.network.ApiResult
import com.sportspot.app.core.network.api.OwnerBookingRequest
import com.sportspot.app.core.ui.UiText
import com.sportspot.app.feature.auth.components.Validation
import com.sportspot.app.feature.owner.components.OwnerCompanies
import com.sportspot.app.feature.owner.components.observeCompanies
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject

data class ManualBookingState(
    val fieldId: String,
    val date: LocalDate,
    val day: DayAvailability? = null,
    val loadingSlots: Boolean = true,
    val slotsError: AppError? = null,
    val selectedStart: String? = null,
    val slotCount: Int = 1,
    val customerName: String = "",
    val customerPhone: String = "",
    val notes: String = "",
    val markPaid: Boolean = false,
    val nameError: Int? = null,
    val phoneError: Int? = null,
    val saving: Boolean = false,
    val error: UiText? = null,
) {
    val chain: List<Slot> get() = day?.slots.orEmpty().chainFrom(selectedStart, MAX_SLOTS)
    val totalCents: Int get() = chain.take(slotCount).sumOf { it.priceCents }

    companion object {
        const val MAX_SLOTS = 8
    }
}

data class OwnerBookingsUiState(
    val companies: OwnerCompanies = OwnerCompanies(null, null),
    val dates: List<LocalDate> = emptyList(),
    val today: LocalDate = LocalDate.now(),
    val selectedDate: LocalDate = LocalDate.now(),
    val fieldFilter: String? = null,
    val showCancelled: Boolean = false,
    val bookings: List<Booking> = emptyList(),
    val loading: Boolean = true,
    val error: AppError? = null,
    val sheet: ManualBookingState? = null,
) {
    val fields: List<FieldInfo> get() = companies.selected?.fields.orEmpty()
}

sealed interface OwnerBookingsEvent {
    data class Created(val booking: Booking) : OwnerBookingsEvent
}

@HiltViewModel
class OwnerBookingsViewModel @Inject constructor(private val repository: OwnerRepository) : ViewModel() {

    private val _state = MutableStateFlow(OwnerBookingsUiState())
    val state: StateFlow<OwnerBookingsUiState> = _state.asStateFlow()

    private val _events = Channel<OwnerBookingsEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    private var loadJob: Job? = null
    private var slotsJob: Job? = null

    init {
        viewModelScope.launch {
            repository.observeCompanies().collect { companies -> _state.update { it.copy(companies = companies) } }
        }
        viewModelScope.launch {
            repository.selectedCompanyId.distinctUntilChanged().collect { id ->
                if (id == null) return@collect
                val today = today()
                _state.update {
                    it.copy(
                        dates = (-14L..60L).map { offset -> today.plusDays(offset) },
                        today = today,
                        selectedDate = today,
                        fieldFilter = null,
                        bookings = emptyList(),
                    )
                }
                load()
            }
        }
        viewModelScope.launch { repository.bookingChanges.collect { load() } }
        viewModelScope.launch {
            repository.companies.map { it == null }.distinctUntilChanged().collect { missing ->
                if (missing) repository.refreshCompanies()
            }
        }
    }

    fun select(companyId: String) = repository.selectCompany(companyId)

    fun selectDate(date: LocalDate) {
        _state.update { it.copy(selectedDate = date) }
        load()
    }

    fun selectField(fieldId: String?) {
        _state.update { it.copy(fieldFilter = fieldId) }
        load()
    }

    fun toggleCancelled() {
        _state.update { it.copy(showCancelled = !it.showCancelled) }
        load()
    }

    fun load() {
        val s = _state.value
        val companyId = s.companies.selected?.id ?: repository.selectedCompanyId.value ?: return
        loadJob?.cancel()
        _state.update { it.copy(loading = true, error = null) }
        loadJob = viewModelScope.launch {
            val result = repository.bookings(companyId, s.selectedDate, s.selectedDate, s.fieldFilter, s.showCancelled)
            _state.update {
                when (result) {
                    is ApiResult.Success -> it.copy(bookings = result.data.sortedBy { b -> b.startAt }, loading = false)
                    is ApiResult.Failure -> it.copy(error = result.error, loading = false)
                }
            }
        }
    }

    // region Manual booking

    fun openSheet() {
        val s = _state.value
        val field = s.fields.firstOrNull { it.id == s.fieldFilter } ?: s.fields.firstOrNull { it.isActive } ?: return
        _state.update { it.copy(sheet = ManualBookingState(fieldId = field.id, date = maxOf(s.selectedDate, today()))) }
        loadSlots()
    }

    fun closeSheet() {
        slotsJob?.cancel()
        _state.update { it.copy(sheet = null) }
    }

    fun sheetField(fieldId: String) {
        updateSheet { it.copy(fieldId = fieldId, selectedStart = null, slotCount = 1) }
        loadSlots()
    }

    fun sheetDate(date: LocalDate) {
        updateSheet { it.copy(date = date, selectedStart = null, slotCount = 1) }
        loadSlots()
    }

    fun sheetSlot(slot: Slot) = updateSheet {
        if (it.selectedStart == slot.startAt) it.copy(selectedStart = null, slotCount = 1) else it.copy(selectedStart = slot.startAt, slotCount = 1)
    }

    fun sheetCount(count: Int) = updateSheet { it.copy(slotCount = count.coerceIn(1, it.chain.size.coerceAtLeast(1))) }
    fun sheetName(v: String) = updateSheet { it.copy(customerName = v, nameError = null, error = null) }
    fun sheetPhone(v: String) = updateSheet { it.copy(customerPhone = v, phoneError = null, error = null) }
    fun sheetNotes(v: String) = updateSheet { it.copy(notes = v) }
    fun sheetPaid(v: Boolean) = updateSheet { it.copy(markPaid = v) }

    fun submitSheet() {
        val sheet = _state.value.sheet ?: return
        if (sheet.saving) return
        val start = sheet.chain.firstOrNull()
        val nameError = Validation.required(sheet.customerName)
        val phoneError = Validation.phone(sheet.customerPhone)
        if (nameError != null || phoneError != null || start == null) {
            updateSheet { it.copy(nameError = nameError, phoneError = phoneError) }
            return
        }
        updateSheet { it.copy(saving = true, error = null) }
        viewModelScope.launch {
            val request = OwnerBookingRequest(
                startAt = start.startAt,
                slotCount = sheet.slotCount,
                customerName = sheet.customerName.trim(),
                customerPhone = sheet.customerPhone.trim().ifBlank { null },
                notes = sheet.notes.trim().ifBlank { null },
                markPaid = sheet.markPaid,
            )
            when (val result = repository.createBooking(sheet.fieldId, request)) {
                is ApiResult.Success -> {
                    _state.update { it.copy(sheet = null, selectedDate = sheet.date) }
                    load()
                    _events.trySend(OwnerBookingsEvent.Created(result.data))
                }
                is ApiResult.Failure -> {
                    updateSheet { it.copy(saving = false, error = UiText.Error(result.error)) }
                    if ((result.error as? AppError.Api)?.status == 409) loadSlots()
                }
            }
        }
    }

    private fun loadSlots() {
        val sheet = _state.value.sheet ?: return
        slotsJob?.cancel()
        updateSheet { it.copy(loadingSlots = true, slotsError = null) }
        slotsJob = viewModelScope.launch {
            val result = repository.availability(sheet.fieldId, sheet.date)
            updateSheet {
                when (result) {
                    is ApiResult.Success -> it.copy(day = result.data, loadingSlots = false)
                    is ApiResult.Failure -> it.copy(day = null, loadingSlots = false, slotsError = result.error)
                }
            }
        }
    }

    private inline fun updateSheet(crossinline block: (ManualBookingState) -> ManualBookingState) =
        _state.update { s -> s.copy(sheet = s.sheet?.let(block)) }

    // endregion

    private fun today(): LocalDate {
        val zone = _state.value.companies.selected?.timezone ?: repository.companies.value
            ?.firstOrNull { it.id == repository.selectedCompanyId.value }?.timezone
        return LocalDate.now(zone?.let { runCatching { ZoneId.of(it) }.getOrNull() } ?: ZoneId.systemDefault())
    }
}
