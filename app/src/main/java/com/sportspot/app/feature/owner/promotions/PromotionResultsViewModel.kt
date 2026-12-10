package com.sportspot.app.feature.owner.promotions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sportspot.app.core.data.PromotionRepository
import com.sportspot.app.core.model.PromotionResult
import com.sportspot.app.core.network.ApiResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

/** What the dashboard card needs: the promotions that ran in the period on screen, and how they did. */
data class PromotionResultsUiState(
    val key: Key? = null,
    val results: List<PromotionResult>? = null,
    val failed: Boolean = false,
) {
    data class Key(val companyId: String, val start: LocalDate, val end: LocalDate)
}

@HiltViewModel
class PromotionResultsViewModel @Inject constructor(private val repository: PromotionRepository) : ViewModel() {

    private val _state = MutableStateFlow(PromotionResultsUiState())
    val state: StateFlow<PromotionResultsUiState> = _state.asStateFlow()
    private var job: Job? = null

    init {
        viewModelScope.launch { repository.changes.collect { _state.value.key?.let { fetch(it) } } }
    }

    /** Shows [companyId]'s promotions between [start] and [end] (exclusive). Does nothing if already shown. */
    fun show(companyId: String, start: LocalDate, end: LocalDate) {
        val key = PromotionResultsUiState.Key(companyId, start, end)
        if (key == _state.value.key && !_state.value.failed) return
        // Keep the old rows on screen while the next period loads, unless it's another venue.
        val sameVenue = _state.value.key?.companyId == companyId
        _state.value = PromotionResultsUiState(key = key, results = if (sameVenue) _state.value.results else null)
        fetch(key)
    }

    private fun fetch(key: PromotionResultsUiState.Key) {
        job?.cancel()
        job = viewModelScope.launch {
            val result = repository.results(key.companyId, key.start, key.end)
            if (_state.value.key != key) return@launch
            _state.value = when (result) {
                is ApiResult.Success -> _state.value.copy(results = result.data, failed = false)
                is ApiResult.Failure -> _state.value.copy(failed = true)
            }
        }
    }
}
