package com.sportspot.app.feature.owner.venues

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sportspot.app.core.data.OwnerRepository
import com.sportspot.app.core.model.CompanyDetail
import com.sportspot.app.core.network.AppError
import com.sportspot.app.core.network.ApiResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class OwnerVenuesUiState(
    val companies: List<CompanyDetail>? = null,
    val refreshing: Boolean = false,
    val error: AppError? = null,
)

@HiltViewModel
class OwnerVenuesViewModel @Inject constructor(private val repository: OwnerRepository) : ViewModel() {

    private val _state = MutableStateFlow(OwnerVenuesUiState())
    val state: StateFlow<OwnerVenuesUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch { repository.companies.collect { list -> _state.update { it.copy(companies = list) } } }
        refresh()
    }

    fun refresh() {
        _state.update { it.copy(refreshing = it.companies != null, error = null) }
        viewModelScope.launch {
            val result = repository.refreshCompanies()
            _state.update { it.copy(refreshing = false, error = (result as? ApiResult.Failure)?.error) }
        }
    }
}
