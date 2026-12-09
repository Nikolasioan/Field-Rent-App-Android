package com.sportspot.app.feature.reviews

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.sportspot.app.core.data.ReviewRepository
import com.sportspot.app.core.model.Review
import com.sportspot.app.core.model.ReviewSort
import com.sportspot.app.core.model.ReviewSummary
import com.sportspot.app.core.navigation.ReviewsRoute
import com.sportspot.app.core.network.ApiResult
import com.sportspot.app.core.network.getOrNull
import com.sportspot.app.core.session.SessionManager
import com.sportspot.app.core.ui.PagedState
import com.sportspot.app.core.ui.UiText
import com.sportspot.app.core.ui.load
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ReviewsUiState(
    val ownerMode: Boolean = false,
    val signedIn: Boolean = false,
    val summary: ReviewSummary? = null,
    val sort: ReviewSort = ReviewSort.NEWEST,
    val list: PagedState<Review> = PagedState(),
    val isSaving: Boolean = false,
    val editorOpen: Boolean = false,
    val replyTarget: Review? = null,
    val message: UiText? = null,
)

@HiltViewModel
class ReviewsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: ReviewRepository,
    session: SessionManager,
) : ViewModel() {

    private val route = savedStateHandle.toRoute<ReviewsRoute>()
    private val _state = MutableStateFlow(ReviewsUiState(ownerMode = route.ownerMode, signedIn = session.currentUser != null))
    val state: StateFlow<ReviewsUiState> = _state.asStateFlow()
    private var listJob: Job? = null
    private var promptHandled = false

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            repository.summary(route.companyId).getOrNull()?.let { summary ->
                // Opened from the review prompt: go straight to writing, once, if a review is still possible.
                val write = route.write && !promptHandled && summary.canReview && summary.myReview == null
                promptHandled = true
                _state.update { it.copy(summary = summary, editorOpen = it.editorOpen || write) }
            }
        }
        load(refresh = true)
    }

    fun loadMore() = load(refresh = false)

    fun setSort(sort: ReviewSort) {
        _state.update { it.copy(sort = sort) }
        load(refresh = true)
    }

    private fun load(refresh: Boolean) {
        if (refresh) listJob?.cancel() else if (listJob?.isActive == true) return
        val sort = _state.value.sort
        val current = _state.value.list.let { if (refresh) it.copy(isLoading = false) else it }
        listJob = viewModelScope.launch {
            current.load(refresh, { page -> repository.list(route.companyId, sort, page) }) { list -> _state.update { it.copy(list = list) } }
        }
    }

    fun openEditor(open: Boolean) = _state.update { it.copy(editorOpen = open) }
    fun openReply(review: Review?) = _state.update { it.copy(replyTarget = review) }
    fun messageShown() = _state.update { it.copy(message = null) }

    fun saveReview(rating: Int, comment: String) = mutate(
        call = { repository.save(route.companyId, rating, comment) },
        success = com.sportspot.app.R.string.review_saved,
    ) { it.copy(editorOpen = false) }

    fun deleteReview() = mutate(
        call = { repository.deleteMine(route.companyId) },
        success = com.sportspot.app.R.string.review_deleted,
    ) { it.copy(editorOpen = false) }

    fun saveReply(text: String) {
        val target = _state.value.replyTarget ?: return
        mutate(call = { repository.reply(target.id, text) }, success = com.sportspot.app.R.string.review_reply_saved) {
            it.copy(replyTarget = null)
        }
    }

    private fun <T> mutate(call: suspend () -> ApiResult<T>, success: Int, onSuccess: (ReviewsUiState) -> ReviewsUiState) {
        if (_state.value.isSaving) return
        viewModelScope.launch {
            _state.update { it.copy(isSaving = true) }
            when (val result = call()) {
                is ApiResult.Success -> {
                    _state.update { onSuccess(it).copy(isSaving = false, message = UiText.Res(success)) }
                    refresh()
                }
                is ApiResult.Failure -> _state.update { it.copy(isSaving = false, message = UiText.Error(result.error)) }
            }
        }
    }
}
