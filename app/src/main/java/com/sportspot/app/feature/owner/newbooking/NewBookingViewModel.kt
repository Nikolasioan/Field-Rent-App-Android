package com.sportspot.app.feature.owner.newbooking

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.sportspot.app.R
import com.sportspot.app.core.data.OwnerRepository
import com.sportspot.app.core.model.BookingSource
import com.sportspot.app.core.model.CompanyDetail
import com.sportspot.app.core.model.Customer
import com.sportspot.app.core.model.DayAvailability
import com.sportspot.app.core.model.FieldInfo
import com.sportspot.app.core.model.SeriesPreview
import com.sportspot.app.core.model.Slot
import com.sportspot.app.core.model.chainFrom
import com.sportspot.app.core.navigation.OwnerNewBookingRoute
import com.sportspot.app.core.network.ApiResult
import com.sportspot.app.core.network.AppError
import com.sportspot.app.core.network.api.OwnerBookingRequest
import com.sportspot.app.core.network.api.weekly
import com.sportspot.app.core.ui.UiText
import com.sportspot.app.core.util.Formatters
import com.sportspot.app.feature.auth.components.Validation
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject

data class NewBookingUiState(
    val company: CompanyDetail? = null,
    val fieldId: String? = null,
    val today: LocalDate = LocalDate.now(),
    val date: LocalDate = LocalDate.now(),
    val day: DayAvailability? = null,
    val loadingSlots: Boolean = true,
    val slotsError: AppError? = null,
    val selectedStart: String? = null,
    val slotCount: Int = 1,
    val source: BookingSource = BookingSource.PHONE,
    val customerName: String = "",
    val customerPhone: String = "",
    val customerEmail: String = "",
    val suggestions: List<Customer> = emptyList(),
    /** The past customer picked from the suggestions, to show their history (no-shows). */
    val knownCustomer: Customer? = null,
    val sendConfirmation: Boolean = false,
    val notes: String = "",
    val markPaid: Boolean = false,
    val customPrice: Boolean = false,
    val priceInput: String = "",
    val repeatWeekly: Boolean = false,
    val weeks: Int = DEFAULT_WEEKS,
    val preview: SeriesPreview? = null,
    val previewLoading: Boolean = false,
    val nameError: Int? = null,
    val phoneError: Int? = null,
    val emailError: Int? = null,
    val priceError: Int? = null,
    val saving: Boolean = false,
    val error: UiText? = null,
    /** Some weeks aren't free: ask before creating only the free ones. */
    val confirmSkip: Boolean = false,
) {
    val fields: List<FieldInfo> get() = company?.fields.orEmpty().filter { it.isActive }
    val currency: String get() = company?.currency ?: "EUR"
    val dates: List<LocalDate> get() = (0L..MAX_DAYS_AHEAD).map { today.plusDays(it) }
    val chain: List<Slot> get() = day?.slots.orEmpty().chainFrom(selectedStart, MAX_SLOTS)
    val selected: List<Slot> get() = chain.take(slotCount)
    val listPriceCents: Int get() = selected.sumOf { it.priceCents }
    val agreedPriceCents: Int? get() = if (customPrice) Formatters.parsePriceCents(priceInput) else null

    /** Price of one booking (one week of a series). */
    val priceCents: Int get() = agreedPriceCents ?: listPriceCents
    val freeWeeks: Int get() = preview?.available ?: 0
    val busyWeeks: Int get() = preview?.occurrences?.count { it.problem != null } ?: 0
    val totalCents: Int get() = if (repeatWeekly) preview?.totalCents ?: priceCents * weeks else priceCents
    val canSubmit: Boolean get() = selected.isNotEmpty() && !saving && !(repeatWeekly && (previewLoading || freeWeeks == 0))

    companion object {
        const val MAX_SLOTS = 8
        const val DEFAULT_WEEKS = 8
        const val MAX_WEEKS = 26
        const val MAX_DAYS_AHEAD = 90L
    }
}

sealed interface NewBookingEvent {
    data class Created(val bookingId: String) : NewBookingEvent
}

@HiltViewModel
class NewBookingViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: OwnerRepository,
) : ViewModel() {

    private val route = savedStateHandle.toRoute<OwnerNewBookingRoute>()
    private val _state = MutableStateFlow(NewBookingUiState())
    val state: StateFlow<NewBookingUiState> = _state.asStateFlow()

    private val _events = Channel<NewBookingEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    private var slotsJob: Job? = null
    private var searchJob: Job? = null
    private var previewJob: Job? = null

    init {
        viewModelScope.launch {
            val company = repository.companies.value?.firstOrNull { it.id == route.companyId }
                ?: (repository.company(route.companyId) as? ApiResult.Success)?.data
            if (company == null) {
                _state.update { it.copy(loadingSlots = false, error = UiText.Res(R.string.error_generic_message)) }
                return@launch
            }
            val zone = runCatching { ZoneId.of(company.timezone) }.getOrDefault(ZoneId.systemDefault())
            val today = LocalDate.now(zone)
            val requested = route.date?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
            val field = company.fields.firstOrNull { it.id == route.fieldId && it.isActive } ?: company.fields.firstOrNull { it.isActive }
            _state.update {
                it.copy(
                    company = company,
                    fieldId = field?.id,
                    today = today,
                    date = requested?.takeIf { d -> !d.isBefore(today) } ?: today,
                )
            }
            loadSlots()
        }
    }

    // region Time

    fun selectField(fieldId: String) {
        _state.update { it.copy(fieldId = fieldId, selectedStart = null, slotCount = 1, preview = null) }
        loadSlots()
    }

    fun selectDate(date: LocalDate) {
        _state.update { it.copy(date = date, selectedStart = null, slotCount = 1, preview = null) }
        loadSlots()
    }

    fun selectSlot(slot: Slot) {
        _state.update {
            if (it.selectedStart == slot.startAt) it.copy(selectedStart = null, slotCount = 1, preview = null)
            else it.copy(selectedStart = slot.startAt, slotCount = 1, error = null)
        }
        refreshPreview()
    }

    fun selectCount(count: Int) {
        _state.update { it.copy(slotCount = count.coerceIn(1, it.chain.size.coerceAtLeast(1))) }
        refreshPreview()
    }

    private fun loadSlots() {
        val s = _state.value
        val fieldId = s.fieldId ?: run { _state.update { it.copy(loadingSlots = false) }; return }
        slotsJob?.cancel()
        _state.update { it.copy(loadingSlots = true, slotsError = null) }
        slotsJob = viewModelScope.launch {
            val result = repository.availability(fieldId, s.date)
            _state.update {
                when (result) {
                    is ApiResult.Success -> it.copy(day = result.data, loadingSlots = false)
                    is ApiResult.Failure -> it.copy(day = null, loadingSlots = false, slotsError = result.error)
                }
            }
        }
    }

    // endregion

    // region Customer

    fun selectSource(source: BookingSource) = _state.update { it.copy(source = source) }

    fun onName(value: String) {
        _state.update { it.copy(customerName = value.take(100), nameError = null, error = null, knownCustomer = null) }
        search(value)
    }

    fun onPhone(value: String) {
        _state.update { it.copy(customerPhone = value.take(32), phoneError = null, error = null, knownCustomer = null) }
        search(value)
    }

    fun onEmail(value: String) = _state.update {
        val email = value.take(254)
        it.copy(customerEmail = email, emailError = null, sendConfirmation = it.sendConfirmation && email.isNotBlank())
    }

    fun setSendConfirmation(value: Boolean) = _state.update { it.copy(sendConfirmation = value && it.customerEmail.isNotBlank()) }

    fun pickCustomer(customer: Customer) {
        searchJob?.cancel()
        _state.update {
            it.copy(
                customerName = customer.name,
                customerPhone = customer.phone.orEmpty(),
                customerEmail = customer.email.orEmpty(),
                knownCustomer = customer,
                suggestions = emptyList(),
                nameError = null,
                phoneError = null,
            )
        }
    }

    fun dismissSuggestions() = _state.update { it.copy(suggestions = emptyList()) }

    private fun search(query: String) {
        val companyId = _state.value.company?.id ?: return
        searchJob?.cancel()
        val q = query.trim()
        if (q.length < 2) {
            _state.update { it.copy(suggestions = emptyList()) }
            return
        }
        searchJob = viewModelScope.launch {
            delay(SEARCH_DEBOUNCE_MS)
            val found = (repository.customers(companyId, q) as? ApiResult.Success)?.data.orEmpty()
            _state.update { s ->
                // Hide a suggestion that is exactly what's already typed.
                s.copy(suggestions = found.filterNot { c -> c.name == s.customerName.trim() && c.phone.orEmpty() == s.customerPhone.trim() })
            }
        }
    }

    // endregion

    // region Payment and repeat

    fun setCustomPrice(enabled: Boolean) {
        _state.update {
            it.copy(
                customPrice = enabled,
                priceInput = if (enabled && it.priceInput.isBlank()) Formatters.priceInput(it.listPriceCents) else it.priceInput,
                priceError = null,
            )
        }
        refreshPreview()
    }

    fun onPrice(value: String) {
        _state.update { it.copy(priceInput = value.take(10), priceError = null) }
        refreshPreview()
    }

    fun setMarkPaid(value: Boolean) = _state.update { it.copy(markPaid = value) }
    fun onNotes(value: String) = _state.update { it.copy(notes = value.take(500)) }

    fun setRepeat(enabled: Boolean) {
        _state.update { it.copy(repeatWeekly = enabled, preview = if (enabled) it.preview else null) }
        refreshPreview()
    }

    fun setWeeks(weeks: Int) {
        _state.update { it.copy(weeks = weeks.coerceIn(2, NewBookingUiState.MAX_WEEKS)) }
        refreshPreview()
    }

    private fun refreshPreview() {
        val s = _state.value
        previewJob?.cancel()
        val request = request(s)
        if (!s.repeatWeekly || request == null || s.fieldId == null) {
            _state.update { it.copy(previewLoading = false) }
            return
        }
        _state.update { it.copy(previewLoading = true) }
        previewJob = viewModelScope.launch {
            delay(PREVIEW_DEBOUNCE_MS)
            // Only the time and price matter for which weeks are free; half-typed contact details don't.
            val body = request.weekly(s.weeks, skipUnavailable = true)
                .copy(customerName = "-", customerPhone = null, customerEmail = null, notes = null, sendConfirmation = false)
            val result = repository.previewSeries(s.fieldId, body)
            _state.update {
                when (result) {
                    is ApiResult.Success -> it.copy(preview = result.data, previewLoading = false)
                    is ApiResult.Failure -> it.copy(preview = null, previewLoading = false, error = UiText.Error(result.error))
                }
            }
        }
    }

    // endregion

    // region Submit

    fun submit() {
        val s = _state.value
        if (!s.canSubmit) return
        val nameError = Validation.required(s.customerName)
        val phoneError = Validation.phone(s.customerPhone)
        val emailError = if (s.customerEmail.isBlank()) null else Validation.email(s.customerEmail)
        val priceError = if (s.customPrice && s.agreedPriceCents == null) R.string.validation_price else null
        if (nameError != null || phoneError != null || emailError != null || priceError != null) {
            _state.update { it.copy(nameError = nameError, phoneError = phoneError, emailError = emailError, priceError = priceError) }
            return
        }
        if (s.repeatWeekly && s.busyWeeks > 0) {
            _state.update { it.copy(confirmSkip = true) }
            return
        }
        create(skipUnavailable = false)
    }

    fun confirmSkip() {
        _state.update { it.copy(confirmSkip = false) }
        create(skipUnavailable = true)
    }

    fun dismissSkip() = _state.update { it.copy(confirmSkip = false) }

    private fun create(skipUnavailable: Boolean) {
        val s = _state.value
        val fieldId = s.fieldId ?: return
        val request = request(s) ?: return
        _state.update { it.copy(saving = true, error = null) }
        viewModelScope.launch {
            val created: ApiResult<String> = if (s.repeatWeekly) {
                when (val r = repository.createSeries(fieldId, request.weekly(s.weeks, skipUnavailable))) {
                    is ApiResult.Success -> ApiResult.Success(r.data.bookings.first().id)
                    is ApiResult.Failure -> r
                }
            } else {
                when (val r = repository.createBooking(fieldId, request)) {
                    is ApiResult.Success -> ApiResult.Success(r.data.id)
                    is ApiResult.Failure -> r
                }
            }
            when (created) {
                is ApiResult.Success -> _events.trySend(NewBookingEvent.Created(created.data))
                is ApiResult.Failure -> {
                    _state.update { it.copy(saving = false, error = UiText.Error(created.error)) }
                    if ((created.error as? AppError.Api)?.status == 409) {
                        loadSlots()
                        refreshPreview()
                    }
                }
            }
        }
    }

    private fun request(s: NewBookingUiState): OwnerBookingRequest? {
        val start = s.selected.firstOrNull() ?: return null
        return OwnerBookingRequest(
            startAt = start.startAt,
            slotCount = s.selected.size,
            source = s.source,
            customerName = s.customerName.trim().ifBlank { "-" },
            customerPhone = s.customerPhone.trim().ifBlank { null },
            customerEmail = s.customerEmail.trim().ifBlank { null },
            notes = s.notes.trim().ifBlank { null },
            markPaid = s.markPaid,
            priceCents = s.agreedPriceCents,
            sendConfirmation = s.sendConfirmation && s.customerEmail.isNotBlank(),
        )
    }

    // endregion

    private companion object {
        const val SEARCH_DEBOUNCE_MS = 300L
        const val PREVIEW_DEBOUNCE_MS = 250L
    }
}
