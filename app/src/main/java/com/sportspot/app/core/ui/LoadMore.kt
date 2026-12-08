package com.sportspot.app.core.ui

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow

/** Calls [onLoadMore] when the user scrolls close to the end of the list. */
@Composable
fun LazyListState.OnNearEnd(threshold: Int = 4, onLoadMore: () -> Unit) {
    val nearEnd by remember {
        derivedStateOf {
            val info = layoutInfo
            val last = info.visibleItemsInfo.lastOrNull()?.index ?: 0
            info.totalItemsCount > 0 && last >= info.totalItemsCount - threshold
        }
    }
    LaunchedEffect(this) {
        snapshotFlow { nearEnd }.collect { if (it) onLoadMore() }
    }
}
