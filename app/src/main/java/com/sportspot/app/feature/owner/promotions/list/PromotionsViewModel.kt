package com.sportspot.app.feature.owner.promotions.list

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.sportspot.app.core.data.OwnerRepository
import com.sportspot.app.core.data.PromotionRepository
import com.sportspot.app.core.model.Promotion
import com.sportspot.app.core.model.PromotionState
import com.sportspot.app.core.navigation.OwnerPromotionsRoute
import com.sportspot.app.core.network.AppError
import com.sportspot.app.core.network.ApiResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PromotionsUiState(
    val companyId: String,
    val companyName: String? = null,
    val currency: String = "EUR",
    val promotions: List<Promotion>? = null,
    val loading: Boolean = true,
    val refreshing: Boolean = false,
    val error: AppError? = null,
) {
    /** Running, starting later or paused: the ones the owner still manages. */
    val current: List<Promotion> get() = promotions.orEmpty().filter { it.state !in FINISHED }
    val finished: List<Promotion> get() = promotions.orEmpty().filter { it.state in FINISHED }

    private companion object {
        val FINISHED = setOf(PromotionState.ENDED, PromotionState.USED_UP)
    }
}

@HiltViewModel
class PromotionsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    owner: OwnerRepository,
    private val repository: PromotionRepository,
) : ViewModel() {

    private val companyId = savedStateHandle.toRoute<OwnerPromotionsRoute>().companyId
    private val company = owner.companies.value?.firstOrNull { it.id == companyId }

    private val _state = MutableStateFlow(
        PromotionsUiState(companyId = companyId, companyName = company?.name, currency = company?.currency ?: "EUR"),
    )
    val state: StateFlow<PromotionsUiState> = _state.asStateFlow()

    init {
        load()
        viewModelScope.launch { repository.changes.collect { load(quiet = true) } }
    }

    fun refresh() {
        _state.update { it.copy(refreshing = true) }
        load(quiet = true)
    }

    fun load(quiet: Boolean = false) {
        if (!quiet) _state.update { it.copy(loading = true, error = null) }
        viewModelScope.launch {
            when (val result = repository.list(companyId)) {
                is ApiResult.Success -> _state.update {
                    it.copy(promotions = result.data, loading = false, refreshing = false, error = null)
                }
                is ApiResult.Failure -> _state.update { it.copy(loading = false, refreshing = false, error = result.error) }
            }
        }
    }
}
