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
    val insights: Insights? = null,
    val loading: Boolean = true,
    val error: AppError? = null,
) {
    val canGoForward: Boolean get() = insights?.isCurrent == false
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
            period = savedStateHandle.get<String>("period")?.let { p -> InsightsPeriod.entries.firstOrNull { it.apiValue == p } }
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
        // Keep looking at the same moment: switching from a past week to "month" shows that month.
        _state.update {
            val shown = it.insights
            it.copy(period = period, anchor = if (shown == null || shown.isCurrent) null else LocalDate.parse(shown.start))
        }
        load()
    }

    fun selectField(fieldId: String?) {
        _state.update { it.copy(fieldId = fieldId) }
        load()
    }

    fun previous() {
        val start = _state.value.insights?.start?.let(LocalDate::parse) ?: return
        _state.update { it.copy(anchor = start.minusDays(1)) }
        load()
    }

    fun next() {
        val insights = _state.value.insights ?: return
        if (insights.isCurrent) return
        _state.update { it.copy(anchor = LocalDate.parse(insights.end)) }
        load()
    }

    fun current() {
        _state.update { it.copy(anchor = null) }
        load()
    }

    fun refresh() = load()

    private fun load(quiet: Boolean = false) {
        val s = _state.value
        val companyId = s.companyId ?: return
        loadJob?.cancel()
        if (!quiet) _state.update { it.copy(loading = true, error = null) }
        loadJob = viewModelScope.launch {
            val result = repository.insights(companyId, s.period, s.anchor, s.fieldId)
            _state.update {
                when (result) {
                    is ApiResult.Success -> it.copy(insights = result.data, loading = false, error = null)
                    is ApiResult.Failure -> it.copy(loading = false, error = if (quiet && it.insights != null) null else result.error)
                }
            }
        }
    }
}
