package com.sportspot.app.feature.reviews

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.RateReview
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.components.button.PrimaryButton
import com.sportspot.app.core.designsystem.components.chip.SelectableChip
import com.sportspot.app.core.designsystem.components.state.EmptyState
import com.sportspot.app.core.designsystem.components.state.ErrorState
import com.sportspot.app.core.designsystem.layout.Layout
import com.sportspot.app.core.designsystem.theme.Spacing
import com.sportspot.app.core.model.ReviewSort
import com.sportspot.app.core.ui.OnNearEnd
import com.sportspot.app.feature.reviews.components.RatingSummary
import com.sportspot.app.feature.reviews.components.ReplySheet
import com.sportspot.app.feature.reviews.components.ReviewItem
import com.sportspot.app.feature.reviews.components.WriteReviewSheet

@Composable
fun ReviewsScreen(onBack: () -> Unit, viewModel: ReviewsViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val listState = rememberLazyListState()
    val message = state.message?.asString()
    LaunchedEffect(message) {
        if (message != null) {
            snackbar.showSnackbar(message)
            viewModel.messageShown()
        }
    }
    listState.OnNearEnd { viewModel.loadMore() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.reviews_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.cd_back)) }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(horizontal = Layout.gutter, vertical = Spacing.screen),
            verticalArrangement = Arrangement.spacedBy(Spacing.lg),
        ) {
            state.summary?.let { summary ->
                item(key = "summary") { RatingSummary(summary) }
                if (!state.ownerMode && summary.canReview) {
                    item(key = "write") {
                        PrimaryButton(
                            text = stringResource(if (summary.myReview == null) R.string.review_write_title else R.string.review_edit_title),
                            onClick = { viewModel.openEditor(true) },
                            icon = Icons.Outlined.RateReview,
                        )
                    }
                } else if (!state.ownerMode && state.signedIn && summary.myReview == null) {
                    item(key = "hint") {
                        Text(
                            stringResource(R.string.review_after_playing),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            item(key = "sort") {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ReviewSort.entries.forEach { sort ->
                        SelectableChip(
                            label = stringResource(
                                when (sort) {
                                    ReviewSort.NEWEST -> R.string.review_sort_newest
                                    ReviewSort.HIGHEST -> R.string.review_sort_highest
                                    ReviewSort.LOWEST -> R.string.review_sort_lowest
                                },
                            ),
                            selected = state.sort == sort,
                            onClick = { viewModel.setSort(sort) },
                        )
                    }
                }
            }
            val list = state.list
            when {
                list.error != null && list.items.isEmpty() -> item { ErrorState(list.error, viewModel::refresh) }
                list.isEmpty -> item {
                    EmptyState(
                        icon = Icons.Outlined.RateReview,
                        title = stringResource(R.string.reviews_empty_title),
                        message = stringResource(R.string.reviews_empty_message),
                    )
                }
                else -> items(list.items, key = { it.id }) { review ->
                    ReviewItem(
                        review = review,
                        onReply = if (state.ownerMode) ({ viewModel.openReply(review) }) else null,
                    )
                    HorizontalDivider(Modifier.padding(top = Spacing.md), color = MaterialTheme.colorScheme.outlineVariant)
                }
            }
            if (list.isLoading) {
                item { Box(Modifier.fillMaxWidth().padding(16.dp), Alignment.Center) { CircularProgressIndicator() } }
            }
        }
    }

    if (state.editorOpen) {
        WriteReviewSheet(
            existing = state.summary?.myReview,
            saving = state.isSaving,
            onSave = viewModel::saveReview,
            onDelete = viewModel::deleteReview,
            onDismiss = { viewModel.openEditor(false) },
        )
    }
    state.replyTarget?.let { review ->
        ReplySheet(review, state.isSaving, onSave = viewModel::saveReply, onDismiss = { viewModel.openReply(null) })
    }
}
