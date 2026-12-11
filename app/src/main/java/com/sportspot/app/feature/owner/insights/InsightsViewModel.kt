package com.sportspot.app.feature.owner.insights

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sportspot.app.core.data.OwnerRepository
import com.sportspot.app.core.model.FieldInfo
import com.sportspot.app.core.model.Insights
import com.sportspot.app.core.model.InsightsPeriod
import com.sportspot.app.core.network.ApiResult
import com.sportspot.app.core.network.AppError
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

data class InsightsUiState(
    val companyId: String? = null,
    val fields: List<FieldInfo> = emptyList(),
    val period: InsightsPeriod = InsightsPeriod.MONTH,
    /** Any day inside the period shown; null means the current one. */
    val anchor: LocalDate? = null,
    val fieldId: String? = null,
    /** The days shown when [period] is custom. */
    val custom: CustomRange? = null,
    /** The custom dates picker is open. */
    val pickingRange: Boolean = false,
    val insights: Insights? = null,
    val loading: Boolean = true,
    val error: AppError? = null,
) {
    /** The days on screen: the custom ones, or those of the calendar period shown. */
    val shownRange: CustomRange?
        get() = if (period == InsightsPeriod.CUSTOM) custom else insights?.let(CustomRange::of)

    val canGoForward: Boolean
        get() = when {
            insights == null || insights.isCurrent -> false
            // A custom range only moves forward while it doesn't start after today.
            period == InsightsPeriod.CUSTOM -> custom != null && custom.last.isBefore(LocalDate.now())
            else -> true
        }
}

/**
 * Drives the Insights view: the Dashboard tab's own (following the venue picked at the top), or a
 * standalone one opened from a notification for a given venue and period.
 */
@HiltViewModel
class InsightsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: OwnerRepository,
) : ViewModel() {

    // Set when opened as OwnerInsightsRoute (a notification); absent inside the Dashboard tab.
    private val fixedCompanyId: String? = savedStateHandle["companyId"]

    private val _state = MutableStateFlow(
        InsightsUiState(
            // Links only carry calendar periods: a custom one has no dates to go with it.
            period = savedStateHandle.get<String>("period")
                ?.let { p -> InsightsPeriod.entries.firstOrNull { it.apiValue == p && it != InsightsPeriod.CUSTOM } }
                ?: InsightsPeriod.MONTH,
            anchor = savedStateHandle.get<String>("date")?.let { runCatching { LocalDate.parse(it) }.getOrNull() },
        ),
    )
    val state: StateFlow<InsightsUiState> = _state.asStateFlow()
    private var loadJob: Job? = null

    init {
        if (fixedCompanyId != null) {
            switchCompany(fixedCompanyId, keepPeriod = true)
        } else {
            viewModelScope.launch {
                repository.selectedCompanyId.collect { id -> if (id != null) switchCompany(id, keepPeriod = false) }
            }
        }
        viewModelScope.launch {
            repository.companies.collect { all ->
                val id = _state.value.companyId
                _state.update { s -> s.copy(fields = all?.firstOrNull { it.id == id }?.fields.orEmpty()) }
            }
        }
        // A booking added, cancelled or marked paid changes the numbers.
        viewModelScope.launch { repository.bookingChanges.collect { load(quiet = true) } }
    }

    private fun switchCompany(id: String, keepPeriod: Boolean) {
        _state.update {
            it.copy(
                companyId = id,
                fieldId = null,
                anchor = if (keepPeriod) it.anchor else null,
                insights = null,
                fields = repository.companies.value?.firstOrNull { c -> c.id == id }?.fields.orEmpty(),
            )
        }
        load()
    }

    fun selectPeriod(period: InsightsPeriod) {
        if (period == _state.value.period) return
        // Custom starts from the days already on screen; the dates box changes them.
        if (period == InsightsPeriod.CUSTOM) {
            return applyRange(_state.value.shownRange ?: CustomRange.lastDays(30, LocalDate.now()))
        }
        // Keep looking at the same moment: switching from a past week to "month" shows that month.
        _state.update {
            val shown = it.insights
            it.copy(period = period, anchor = if (shown == null || shown.isCurrent) null else LocalDate.parse(shown.start))
        }
        load()
    }

    fun openRangePicker() = _state.update { it.copy(pickingRange = true) }

    fun closeRangePicker() = _state.update { it.copy(pickingRange = false) }

    fun applyRange(range: CustomRange) {
        if (range.isTooLong) return
        _state.update { it.copy(period = InsightsPeriod.CUSTOM, custom = range, anchor = null, pickingRange = false) }
        load()
    }

    fun selectField(fieldId: String?) {
        _state.update { it.copy(fieldId = fieldId) }
        load()
    }

    fun previous() {
        if (shiftCustom(-1)) return
        val start = _state.value.insights?.start?.let(LocalDate::parse) ?: return
        _state.update { it.copy(anchor = start.minusDays(1)) }
        load()
    }

    fun next() {
        if (!_state.value.canGoForward) return
        if (shiftCustom(1)) return
        val insights = _state.value.insights ?: return
        _state.update { it.copy(anchor = LocalDate.parse(insights.end)) }
        load()
    }

    fun current() {
        // A custom range keeps its length and ends today.
        _state.update { s -> s.copy(anchor = null, custom = s.custom?.let { CustomRange.lastDays(it.days, LocalDate.now()) }) }
        load()
    }

    /** Moves a custom range by its own length; false when the period isn't custom. */
    private fun shiftCustom(steps: Int): Boolean {
        val s = _state.value
        val range = s.custom?.takeIf { s.period == InsightsPeriod.CUSTOM } ?: return false
        _state.update { it.copy(custom = range.shift(steps)) }
        load()
        return true
    }

    fun refresh() = load()

    private fun load(quiet: Boolean = false) {
        val s = _state.value
        val companyId = s.companyId ?: return
        loadJob?.cancel()
        if (!quiet) _state.update { it.copy(loading = true, error = null) }
        loadJob = viewModelScope.launch {
            val custom = s.custom.takeIf { s.period == InsightsPeriod.CUSTOM }
            val result = if (custom != null) {
                repository.insights(companyId, s.period, custom.first, s.fieldId, end = custom.last)
            } else {
                repository.insights(companyId, s.period, s.anchor, s.fieldId)
            }
            _state.update {
                when (result) {
                    is ApiResult.Success -> it.copy(insights = result.data, loading = false, error = null)
                    is ApiResult.Failure -> it.copy(loading = false, error = if (quiet && it.insights != null) null else result.error)
                }
            }
        }
    }
}
