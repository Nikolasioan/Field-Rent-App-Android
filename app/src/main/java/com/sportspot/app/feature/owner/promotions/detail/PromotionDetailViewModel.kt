package com.sportspot.app.feature.owner.promotions.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.sportspot.app.R
import com.sportspot.app.core.data.OwnerRepository
import com.sportspot.app.core.data.PromotionRepository
import com.sportspot.app.core.model.CompanyDetail
import com.sportspot.app.core.model.Promotion
import com.sportspot.app.core.model.PromotionResult
import com.sportspot.app.core.model.PromotionState
import com.sportspot.app.core.navigation.PromotionDetailRoute
import com.sportspot.app.core.network.AppError
import com.sportspot.app.core.network.ApiResult
import com.sportspot.app.core.ui.UiText
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class PendingAction { END, DELETE }

data class PromotionDetailUiState(
    val result: PromotionResult? = null,
    val company: CompanyDetail? = null,
    val loading: Boolean = true,
    val error: AppError? = null,
    val busy: Boolean = false,
    val confirming: PendingAction? = null,
    val message: UiText? = null,
) {
    val promotion: Promotion? get() = result?.promotion
    val currency: String get() = company?.currency ?: "EUR"
    val isOver: Boolean get() = promotion?.state == PromotionState.ENDED
    /** Only a promotion nobody used can be removed; one with bookings is ended so its numbers stay. */
    val canDelete: Boolean get() = promotion?.uses == 0 && result?.bookings == 0
}

@HiltViewModel
class PromotionDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val owner: OwnerRepository,
    private val repository: PromotionRepository,
) : ViewModel() {

    private val id = savedStateHandle.toRoute<PromotionDetailRoute>().promotionId
    private val _state = MutableStateFlow(PromotionDetailUiState())
    val state: StateFlow<PromotionDetailUiState> = _state.asStateFlow()

    private val _deleted = Channel<Unit>(Channel.BUFFERED)
    val deleted = _deleted.receiveAsFlow()

    init {
        load()
        // Back from the editor: show the saved version.
        viewModelScope.launch { repository.changes.collect { load(quiet = true) } }
    }

    fun load(quiet: Boolean = false) {
        if (!quiet) _state.update { it.copy(loading = true, error = null) }
        viewModelScope.launch {
            when (val result = repository.get(id)) {
                is ApiResult.Success -> _state.update {
                    val companyId = result.data.promotion.companyId
                    it.copy(
                        result = result.data,
                        company = owner.companies.value?.firstOrNull { c -> c.id == companyId } ?: it.company,
                        loading = false,
                        error = null,
                    )
                }
                is ApiResult.Failure -> _state.update { it.copy(loading = false, error = result.error) }
            }
        }
    }

    fun setPaused(paused: Boolean) = act(if (paused) R.string.promo_paused_message else R.string.promo_resumed_message) {
        repository.setPaused(id, paused)
    }

    fun ask(action: PendingAction) = _state.update { it.copy(confirming = action) }

    fun dismiss() = _state.update { it.copy(confirming = null) }

    fun confirm() {
        when (_state.value.confirming) {
            PendingAction.END -> act(R.string.promo_ended_message) { repository.end(id) }
            PendingAction.DELETE -> delete()
            null -> Unit
        }
        _state.update { it.copy(confirming = null) }
    }

    private fun delete() {
        _state.update { it.copy(busy = true) }
        viewModelScope.launch {
            when (val result = repository.delete(id)) {
                is ApiResult.Success -> _deleted.trySend(Unit)
                is ApiResult.Failure -> _state.update { it.copy(busy = false, message = UiText.Error(result.error)) }
            }
        }
    }

    private fun act(done: Int, call: suspend () -> ApiResult<Promotion>) {
        if (_state.value.busy) return
        _state.update { it.copy(busy = true) }
        viewModelScope.launch {
            when (val result = call()) {
                // The repository announces the change, which reloads the numbers too.
                is ApiResult.Success -> _state.update {
                    it.copy(busy = false, result = it.result?.copy(promotion = result.data), message = UiText.Res(done))
                }
                is ApiResult.Failure -> _state.update { it.copy(busy = false, message = UiText.Error(result.error)) }
            }
        }
    }

    fun messageShown() = _state.update { it.copy(message = null) }
}
