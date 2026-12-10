package com.sportspot.app.feature.booking.slotpicker

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.sportspot.app.core.data.BookingRepository
import com.sportspot.app.core.data.CompanyRepository
import com.sportspot.app.core.model.CompanyDetail
import com.sportspot.app.core.model.DayAvailability
import com.sportspot.app.core.model.FieldInfo
import com.sportspot.app.core.model.Slot
import com.sportspot.app.core.model.chainFrom
import com.sportspot.app.core.model.SlotStatus
import com.sportspot.app.core.navigation.SlotPickerRoute
import com.sportspot.app.core.network.AppError
import com.sportspot.app.core.network.ApiResult
import com.sportspot.app.core.network.getOrNull
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject

data class SlotPickerUiState(
    val isLoading: Boolean = true,
    val field: FieldInfo? = null,
    val company: CompanyDetail? = null,
    val dates: List<LocalDate> = emptyList(),
    val availabilityByDate: Map<LocalDate, Int> = emptyMap(),
    val selectedDate: LocalDate = LocalDate.now(),
    /** Slots of [selectedDate]; null while they load, so another day's slots are never shown under its header. */
    val day: DayAvailability? = null,
    val dayLoading: Boolean = false,
    /** Loading [selectedDate] failed; the page stays usable and offers a retry. */
    val dayError: AppError? = null,
    val selectedStart: String? = null,
    val slotCount: Int = 1,
    val error: AppError? = null,
) {
    private val slots: List<Slot> get() = day?.slots.orEmpty()

    /** Consecutive available slots starting at the selected one (max [MAX_SLOTS]). */
    val chainFromSelection: List<Slot> get() = slots.chainFrom(selectedStart, MAX_SLOTS)

    val selectedSlots: List<Slot> get() = chainFromSelection.take(slotCount)
    val totalCents: Int get() = selectedSlots.sumOf { it.priceCents }

    /** The total before deals: shown struck through next to [totalCents] when a deal applies. */
    val originalTotalCents: Int get() = selectedSlots.sumOf { it.originalPriceCents ?: it.priceCents }

    companion object {
        const val MAX_SLOTS = 4
        const val CALENDAR_DAYS = 21
    }
}

@HiltViewModel
class SlotPickerViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: CompanyRepository,
    bookings: BookingRepository,
) : ViewModel() {

    private val route = savedStateHandle.toRoute<SlotPickerRoute>()
    private val _state = MutableStateFlow(SlotPickerUiState())
    val state: StateFlow<SlotPickerUiState> = _state.asStateFlow()
    private var dayJob: Job? = null

    init {
        load()
        // Refresh when a booking was made elsewhere (e.g. coming back from checkout).
        viewModelScope.launch { bookings.changes.collect { refreshDay() } }
    }

    fun load() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            val companyDeferred = async { repository.company(route.companyId) }
            val fieldResult = repository.field(route.fieldId)
            val companyResult = companyDeferred.await()
            if (fieldResult is ApiResult.Failure || companyResult is ApiResult.Failure) {
                val error = (fieldResult as? ApiResult.Failure)?.error ?: (companyResult as ApiResult.Failure).error
                _state.update { it.copy(isLoading = false, error = error) }
                return@launch
            }
            val company = (companyResult as ApiResult.Success).data
            val today = LocalDate.now(runCatching { ZoneId.of(company.timezone) }.getOrDefault(ZoneId.systemDefault()))
            val dates = (0 until SlotPickerUiState.CALENDAR_DAYS).map { today.plusDays(it.toLong()) }
            _state.update {
                it.copy(
                    isLoading = false,
                    field = (fieldResult as ApiResult.Success).data,
                    company = company,
                    dates = dates,
                    selectedDate = today,
                )
            }
            loadCalendar(today)
            selectDate(today)
        }
    }

    private fun loadCalendar(start: LocalDate) {
        viewModelScope.launch {
            val days = repository.calendar(route.fieldId, start, SlotPickerUiState.CALENDAR_DAYS).getOrNull() ?: return@launch
            _state.update { s -> s.copy(availabilityByDate = days.associate { LocalDate.parse(it.date) to it.available }) }
        }
    }

    fun selectDate(date: LocalDate) {
        if (date == _state.value.selectedDate && _state.value.day != null) return
        _state.update { it.copy(selectedDate = date, day = null, selectedStart = null, slotCount = 1) }
        refreshDay()
    }

    fun retryDay() = refreshDay()

    private fun refreshDay() {
        val date = _state.value.selectedDate
        dayJob?.cancel()
        dayJob = viewModelScope.launch {
            _state.update { it.copy(dayLoading = true, dayError = null) }
            when (val result = repository.availability(route.fieldId, date)) {
                is ApiResult.Success -> _state.update { s ->
                    val stillAvailable = result.data.slots.any { it.startAt == s.selectedStart && it.status == SlotStatus.AVAILABLE }
                    s.copy(
                        day = result.data,
                        dayLoading = false,
                        dayError = null,
                        selectedStart = if (stillAvailable) s.selectedStart else null,
                        availabilityByDate = s.availabilityByDate + (date to result.data.slots.count { it.status == SlotStatus.AVAILABLE }),
                    )
                }
                is ApiResult.Failure -> _state.update { it.copy(dayLoading = false, dayError = result.error) }
            }
        }
    }

    fun selectSlot(slot: Slot) {
        if (slot.status != SlotStatus.AVAILABLE) return
        _state.update { it.copy(selectedStart = if (it.selectedStart == slot.startAt) null else slot.startAt, slotCount = 1) }
    }

    fun setSlotCount(count: Int) = _state.update {
        it.copy(slotCount = count.coerceIn(1, it.chainFromSelection.size.coerceAtLeast(1)))
    }
}
