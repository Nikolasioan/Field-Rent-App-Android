package com.sportspot.app.core.ui

import com.sportspot.app.core.model.Page
import com.sportspot.app.core.network.AppError
import com.sportspot.app.core.network.ApiResult

/** Immutable state of an incrementally loaded list. */
data class PagedState<T>(
    val items: List<T> = emptyList(),
    val page: Int = 0,
    val endReached: Boolean = false,
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val error: AppError? = null,
) {
    val isInitialLoading: Boolean get() = isLoading && items.isEmpty()
    val isEmpty: Boolean get() = !isLoading && error == null && items.isEmpty() && page > 0
}

/** Loads the next page (or the first one when [refresh]) and returns the new state. */
suspend fun <T> PagedState<T>.load(
    refresh: Boolean,
    fetch: suspend (page: Int) -> ApiResult<Page<T>>,
    update: (PagedState<T>) -> Unit,
) {
    if (isLoading || (!refresh && endReached)) return
    val nextPage = if (refresh) 1 else page + 1
    update(copy(isLoading = true, isRefreshing = refresh && items.isNotEmpty(), error = null))
    when (val result = fetch(nextPage)) {
        is ApiResult.Success -> {
            val newItems = if (refresh) result.data.items else items + result.data.items
            update(
                PagedState(
                    items = newItems,
                    page = nextPage,
                    endReached = !result.data.hasNext,
                    isLoading = false,
                ),
            )
        }
        is ApiResult.Failure -> update(copy(isLoading = false, isRefreshing = false, error = result.error))
    }
}
