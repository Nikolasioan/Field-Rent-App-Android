package com.sportspot.app.feature.owner.schedule

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.sportspot.app.R
import com.sportspot.app.core.data.OwnerRepository
import com.sportspot.app.core.model.AvailabilityException
import com.sportspot.app.core.model.AvailabilityRule
import com.sportspot.app.core.model.FieldInfo
import com.sportspot.app.core.model.Schedule
import com.sportspot.app.core.navigation.ScheduleRoute
import com.sportspot.app.core.network.AppError
import com.sportspot.app.core.network.ApiResult
import com.sportspot.app.core.network.getOrNull
import com.sportspot.app.core.ui.UiText
import com.sportspot.app.core.util.Formatters
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject

data class ScheduleUiState(
    val loading: Boolean = true,
    val error: AppError? = null,
    val field: FieldInfo? = null,
    val schedule: Schedule = Schedule(emptyList(), emptyList()),
    val otherFields: List<FieldInfo> = emptyList(),
    val today: LocalDate = LocalDate.now(),
    val ruleDraft: RuleDraft? = null,
    val exceptionDraft: ExceptionDraft? = null,
    val draftError: UiText? = null,
    val saving: Boolean = false,
    val copyDialogOpen: Boolean = false,
    val message: UiText? = null,
) {
    val currency: String get() = this.field?.currency ?: "EUR"
    val upcomingExceptions: List<AvailabilityException>
        get() = schedule.exceptions.filter { !LocalDate.parse(it.date).isBefore(today) }.sortedBy { it.date }
}

@HiltViewModel
class ScheduleViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: OwnerRepository,
) : ViewModel() {

    private val route = savedStateHandle.toRoute<ScheduleRoute>()
    private val _state = MutableStateFlow(ScheduleUiState())
    val state: StateFlow<ScheduleUiState> = _state.asStateFlow()

    init {
        load()
    }

    fun load() {
        _state.update { it.copy(loading = it.field == null, error = null) }
        viewModelScope.launch {
            val field = async { repository.field(route.fieldId) }
            val schedule = async { repository.schedule(route.fieldId) }
            val fieldResult = field.await()
            val scheduleResult = schedule.await()
            val company = repository.companies.value?.firstOrNull { it.id == route.companyId }
                ?: repository.company(route.companyId).getOrNull()
            val zone = company?.timezone?.let { runCatching { ZoneId.of(it) }.getOrNull() } ?: ZoneId.systemDefault()
            val loadedField = fieldResult.getOrNull()
            val loadedSchedule = scheduleResult.getOrNull()
            _state.update {
                when {
                    fieldResult is ApiResult.Failure -> it.copy(loading = false, error = fieldResult.error)
                    scheduleResult is ApiResult.Failure -> it.copy(loading = false, error = scheduleResult.error)
                    loadedField == null || loadedSchedule == null -> it.copy(loading = false)
                    else -> it.copy(
                        loading = false,
                        field = loadedField,
                        schedule = loadedSchedule.sorted(),
                        otherFields = company?.fields.orEmpty().filter { f -> f.id != route.fieldId },
                        today = LocalDate.now(zone),
                    )
                }
            }
        }
    }

    // region Rules

    fun newRule() = _state.update {
        val basePrice = it.field?.basePriceCents
        it.copy(ruleDraft = RuleDraft(price = basePrice?.let(Formatters::priceInput).orEmpty()), draftError = null)
    }

    fun editRule(rule: AvailabilityRule) = _state.update { it.copy(ruleDraft = RuleDraft.from(rule), draftError = null) }
    fun updateRule(block: (RuleDraft) -> RuleDraft) = _state.update { s -> s.copy(ruleDraft = s.ruleDraft?.let(block), draftError = null) }
    fun closeRule() = _state.update { it.copy(ruleDraft = null, draftError = null) }

    fun saveRule() {
        val s = _state.value
        val draft = s.ruleDraft ?: return
        if (s.saving) return
        val validation = when {
            draft.weekdays.isEmpty() -> R.string.schedule_error_weekdays
            draft.windowMinutes <= 0 -> R.string.schedule_error_window
            draft.slotCount == 0 -> R.string.schedule_error_too_short
            draft.validFrom != null && draft.validUntil != null && draft.validUntil.isBefore(draft.validFrom) -> R.string.schedule_error_dates
            else -> null
        }
        val price = parsePrice(draft.price, s.field)
        if (validation != null || price == INVALID_PRICE) {
            _state.update { it.copy(draftError = UiText.Res(validation ?: R.string.validation_price)) }
            return
        }
        _state.update { it.copy(saving = true) }
        viewModelScope.launch {
            when (val result = repository.saveRule(route.fieldId, draft.id, draft.toRequest(price))) {
                is ApiResult.Success -> _state.update { st ->
                    val rules = st.schedule.rules.filterNot { r -> r.id == result.data.id } + result.data
                    st.copy(saving = false, ruleDraft = null, schedule = st.schedule.copy(rules = rules).sorted())
                }
                is ApiResult.Failure -> _state.update { it.copy(saving = false, draftError = UiText.Error(result.error)) }
            }
        }
    }

    fun deleteRule() {
        val id = _state.value.ruleDraft?.id ?: return
        _state.update { it.copy(saving = true) }
        viewModelScope.launch {
            when (val result = repository.deleteRule(id)) {
                is ApiResult.Success -> _state.update { st ->
                    st.copy(saving = false, ruleDraft = null, schedule = st.schedule.copy(rules = st.schedule.rules.filterNot { it.id == id }))
                }
                is ApiResult.Failure -> _state.update { it.copy(saving = false, draftError = UiText.Error(result.error)) }
            }
        }
    }

    // endregion

    // region Special dates

    fun newException() = _state.update { it.copy(exceptionDraft = ExceptionDraft(date = it.today), draftError = null) }
    fun updateException(block: (ExceptionDraft) -> ExceptionDraft) =
        _state.update { s -> s.copy(exceptionDraft = s.exceptionDraft?.let(block), draftError = null) }
    fun closeException() = _state.update { it.copy(exceptionDraft = null, draftError = null) }

    fun saveException() {
        val s = _state.value
        val draft = s.exceptionDraft ?: return
        if (s.saving) return
        val price = if (draft.isClosed) null else parsePrice(draft.price, s.field)
        if (price == INVALID_PRICE) {
            _state.update { it.copy(draftError = UiText.Res(R.string.validation_price)) }
            return
        }
        _state.update { it.copy(saving = true) }
        viewModelScope.launch {
            when (val result = repository.createException(route.fieldId, draft.toRequest(price))) {
                is ApiResult.Success -> _state.update { st ->
                    st.copy(
                        saving = false,
                        exceptionDraft = null,
                        schedule = st.schedule.copy(exceptions = st.schedule.exceptions + result.data).sorted(),
                    )
                }
                is ApiResult.Failure -> _state.update { it.copy(saving = false, draftError = UiText.Error(result.error)) }
            }
        }
    }

    fun deleteException(exception: AvailabilityException) {
        val before = _state.value.schedule
        _state.update { it.copy(schedule = it.schedule.copy(exceptions = it.schedule.exceptions - exception)) }
        viewModelScope.launch {
            val result = repository.deleteException(exception.id)
            if (result is ApiResult.Failure) _state.update { it.copy(schedule = before, message = UiText.Error(result.error)) }
        }
    }

    // endregion

    // region Copy

    fun openCopy() = _state.update { it.copy(copyDialogOpen = true) }
    fun closeCopy() = _state.update { it.copy(copyDialogOpen = false) }

    fun copyTo(fieldIds: List<String>) {
        if (fieldIds.isEmpty()) return
        _state.update { it.copy(copyDialogOpen = false, saving = true) }
        viewModelScope.launch {
            when (val result = repository.copyRules(route.fieldId, fieldIds)) {
                is ApiResult.Success -> _state.update {
                    it.copy(saving = false, message = UiText.Res(R.string.schedule_copied, listOf(fieldIds.size)))
                }
                is ApiResult.Failure -> _state.update { it.copy(saving = false, message = UiText.Error(result.error)) }
            }
        }
    }

    // endregion

    fun messageShown() = _state.update { it.copy(message = null) }

    /** Empty or equal to the field's base price means "use the base price" (null). */
    private fun parsePrice(input: String, field: FieldInfo?): Int? {
        if (input.isBlank()) return null
        val cents = Formatters.parsePriceCents(input) ?: return INVALID_PRICE
        return if (cents == field?.basePriceCents) null else cents
    }

    private fun Schedule.sorted() = Schedule(
        rules = rules.sortedWith(compareBy({ it.weekdays.minOrNull() ?: 8 }, { it.startTime })),
        exceptions = exceptions.sortedWith(compareBy({ it.date }, { it.startTime ?: "" })),
    )

    private companion object {
        const val INVALID_PRICE = -1
    }
}
