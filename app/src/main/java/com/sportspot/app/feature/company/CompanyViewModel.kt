package com.sportspot.app.feature.company

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.sportspot.app.core.data.CompanyRepository
import com.sportspot.app.core.data.ReviewRepository
import com.sportspot.app.core.model.CompanyDetail
import com.sportspot.app.core.model.Review
import com.sportspot.app.core.model.ReviewSort
import com.sportspot.app.core.model.ReviewSummary
import com.sportspot.app.core.model.Sport
import com.sportspot.app.core.navigation.CompanyRoute
import com.sportspot.app.core.network.AppError
import com.sportspot.app.core.network.ApiResult
import com.sportspot.app.core.network.getOrNull
import com.sportspot.app.core.session.SessionManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CompanyUiState(
    val isLoading: Boolean = true,
    val company: CompanyDetail? = null,
    val reviewSummary: ReviewSummary? = null,
    val topReviews: List<Review> = emptyList(),
    val sportFilter: Sport? = null,
    val error: AppError? = null,
)

@HiltViewModel
class CompanyViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val companies: CompanyRepository,
    private val reviews: ReviewRepository,
    private val session: SessionManager,
) : ViewModel() {

    val companyId: String = savedStateHandle.toRoute<CompanyRoute>().companyId

    private val _state = MutableStateFlow(CompanyUiState())
    val state: StateFlow<CompanyUiState> = _state.asStateFlow()

    private val _signInRequired = Channel<Unit>(Channel.BUFFERED)
    val signInRequired = _signInRequired.receiveAsFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            val summary = async { reviews.summary(companyId).getOrNull() }
            val top = async { reviews.list(companyId, ReviewSort.NEWEST, 1).getOrNull()?.items.orEmpty().take(3) }
            when (val result = companies.company(companyId)) {
                is ApiResult.Success -> _state.update {
                    it.copy(isLoading = false, company = result.data, reviewSummary = summary.await(), topReviews = top.await())
                }
                is ApiResult.Failure -> _state.update { it.copy(isLoading = false, error = result.error) }
            }
        }
    }

    fun setSportFilter(sport: Sport?) = _state.update { it.copy(sportFilter = sport) }

    fun toggleFavorite() {
        val company = _state.value.company ?: return
        if (session.currentUser == null) {
            _signInRequired.trySend(Unit)
            return
        }
        val newValue = !company.isFavorite
        _state.update { it.copy(company = company.copy(isFavorite = newValue)) }
        viewModelScope.launch {
            if (companies.setFavorite(companyId, newValue) is ApiResult.Failure) {
                _state.update { s -> s.copy(company = s.company?.copy(isFavorite = !newValue)) }
            }
        }
    }
}
