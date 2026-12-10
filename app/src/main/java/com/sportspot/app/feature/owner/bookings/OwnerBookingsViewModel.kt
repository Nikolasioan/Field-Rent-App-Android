package com.sportspot.app.feature.owner.bookings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sportspot.app.core.data.OwnerRepository
import com.sportspot.app.core.model.Booking
import com.sportspot.app.core.model.FieldInfo
import com.sportspot.app.core.network.AppError
import com.sportspot.app.core.network.ApiResult
import com.sportspot.app.feature.owner.components.OwnerCompanies
import com.sportspot.app.feature.owner.components.observeCompanies
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject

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
) {
    val fields: List<FieldInfo> get() = companies.selected?.fields.orEmpty()
}

@HiltViewModel
class OwnerBookingsViewModel @Inject constructor(private val repository: OwnerRepository) : ViewModel() {

    private val _state = MutableStateFlow(OwnerBookingsUiState())
    val state: StateFlow<OwnerBookingsUiState> = _state.asStateFlow()

    private var loadJob: Job? = null

    init {
        viewModelScope.launch {
            repository.observeCompanies().collect { companies -> _state.update { it.copy(companies = companies) } }
        }
        viewModelScope.launch {
            repository.selectedCompanyId.collect { id ->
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


    private fun today(): LocalDate {
        val zone = _state.value.companies.selected?.timezone ?: repository.companies.value
            ?.firstOrNull { it.id == repository.selectedCompanyId.value }?.timezone
        return LocalDate.now(zone?.let { runCatching { ZoneId.of(it) }.getOrNull() } ?: ZoneId.systemDefault())
    }
}
