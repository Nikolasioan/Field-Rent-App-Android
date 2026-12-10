package com.sportspot.app.feature.owner.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sportspot.app.core.data.OwnerRepository
import com.sportspot.app.core.model.Booking
import com.sportspot.app.core.model.TodaySummary
import com.sportspot.app.core.network.ApiResult
import com.sportspot.app.core.network.AppError
import com.sportspot.app.core.network.getOrNull
import com.sportspot.app.core.session.SessionManager
import com.sportspot.app.core.session.SessionState
import com.sportspot.app.feature.owner.components.OwnerCompanies
import com.sportspot.app.feature.owner.components.observeCompanies
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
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

data class OwnerDashboardUiState(
    val companies: OwnerCompanies = OwnerCompanies(null, null),
    val dashboard: TodaySummary? = null,
    val today: List<Booking> = emptyList(),
    val loading: Boolean = true,
    val refreshing: Boolean = false,
    val error: AppError? = null,
    val needsEmailVerification: Boolean = false,
    val view: DashboardView = DashboardView.TODAY,
    /** Played, pay-at-venue bookings not marked paid: shown in a sheet when open. */
    val unpaid: List<Booking>? = null,
    val unpaidOpen: Boolean = false,
    val payingId: String? = null,
)

enum class DashboardView { TODAY, INSIGHTS }

@HiltViewModel
class OwnerDashboardViewModel @Inject constructor(
    private val repository: OwnerRepository,
    session: SessionManager,
) : ViewModel() {

    private val _state = MutableStateFlow(OwnerDashboardUiState())
    val state: StateFlow<OwnerDashboardUiState> = _state.asStateFlow()
    private var loadJob: Job? = null

    init {
        viewModelScope.launch {
            session.state.collect { s ->
                val unverified = (s as? SessionState.SignedIn)?.user?.emailVerified == false
                _state.update { it.copy(needsEmailVerification = unverified) }
            }
        }
        viewModelScope.launch {
            repository.observeCompanies().collect { companies -> _state.update { it.copy(companies = companies) } }
        }
        viewModelScope.launch {
            repository.selectedCompanyId.collect { id ->
                if (id != null) {
                    _state.update { it.copy(dashboard = null, today = emptyList(), loading = true) }
                    loadStats(id)
                }
            }
        }
        viewModelScope.launch {
            repository.bookingChanges.collect { repository.selectedCompanyId.value?.let(::loadStats) }
        }
        viewModelScope.launch {
            repository.companies.map { it == null }.distinctUntilChanged().collect { missing -> if (missing) refresh() }
        }
    }

    fun select(companyId: String) = repository.selectCompany(companyId)

    fun showView(view: DashboardView) = _state.update { it.copy(view = view) }

    fun openUnpaid() {
        _state.update { it.copy(unpaidOpen = true) }
        loadUnpaid()
    }

    fun closeUnpaid() = _state.update { it.copy(unpaidOpen = false, unpaid = null) }

    fun markPaid(bookingId: String) {
        if (_state.value.payingId != null) return
        _state.update { it.copy(payingId = bookingId) }
        viewModelScope.launch {
            val result = repository.setPaid(bookingId, true)
            _state.update { s ->
                s.copy(
                    payingId = null,
                    unpaid = if (result is ApiResult.Success) s.unpaid?.filterNot { it.id == bookingId } else s.unpaid,
                )
            }
        }
    }

    private fun loadUnpaid() {
        val companyId = repository.selectedCompanyId.value ?: return
        viewModelScope.launch {
            val result = repository.unpaidBookings(companyId)
            _state.update { it.copy(unpaid = result.getOrNull() ?: emptyList()) }
        }
    }

    fun refresh() {
        _state.update { it.copy(refreshing = it.dashboard != null, loading = it.dashboard == null, error = null) }
        viewModelScope.launch {
            when (val result = repository.refreshCompanies()) {
                is ApiResult.Success -> {
                    val id = repository.selectedCompanyId.value
                    if (id != null) loadStats(id) else _state.update { it.copy(loading = false, refreshing = false) }
                }
                is ApiResult.Failure -> _state.update { it.copy(loading = false, refreshing = false, error = result.error) }
            }
        }
    }

    private fun loadStats(companyId: String) {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            val zone = _state.value.companies.all?.firstOrNull { it.id == companyId }?.timezone
            val today = LocalDate.now(zone?.let { runCatching { ZoneId.of(it) }.getOrNull() } ?: ZoneId.systemDefault())
            val stats = async { repository.today(companyId) }
            val bookings = async { repository.bookings(companyId, today, today) }
            val statsResult = stats.await()
            val bookingsResult = bookings.await()
            _state.update {
                it.copy(
                    dashboard = statsResult.getOrNull() ?: it.dashboard,
                    today = bookingsResult.getOrNull()?.sortedBy { b -> b.startAt } ?: it.today,
                    error = (statsResult as? ApiResult.Failure)?.error,
                    loading = false,
                    refreshing = false,
                )
            }
        }
    }
}
