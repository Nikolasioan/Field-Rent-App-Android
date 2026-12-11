package com.sportspot.app.feature.favorites

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.components.company.CompanyCard
import com.sportspot.app.core.designsystem.components.signin.SignInPrompt
import com.sportspot.app.core.designsystem.components.state.EmptyState
import com.sportspot.app.core.designsystem.components.state.ErrorState
import com.sportspot.app.core.designsystem.components.state.SkeletonList
import com.sportspot.app.core.designsystem.components.state.VenueCardSkeleton
import com.sportspot.app.core.designsystem.layout.AdaptiveGutter
import com.sportspot.app.core.designsystem.layout.Layout
import com.sportspot.app.core.designsystem.layout.cardColumns
import com.sportspot.app.core.designsystem.layout.cardRows
import com.sportspot.app.core.designsystem.theme.Spacing
import com.sportspot.app.core.ui.OnNearEnd

@Composable
fun FavoritesScreen(
    onCompanyClick: (String) -> Unit,
    onExplore: () -> Unit,
    onSignIn: () -> Unit,
    viewModel: FavoritesViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    Column(Modifier.fillMaxSize()) {
        TopAppBar(title = { Text(stringResource(R.string.favorites_title), style = MaterialTheme.typography.headlineSmall) })
        if (!state.signedIn) {
            SignInPrompt(stringResource(R.string.favorites_signin_message), onSignIn)
            return@Column
        }
        val list = state.list
        val listState = rememberLazyListState()
        listState.OnNearEnd { viewModel.loadMore() }
        PullToRefreshBox(isRefreshing = list.isRefreshing, onRefresh = viewModel::refresh, modifier = Modifier.fillMaxSize()) {
            when {
                list.isInitialLoading || (list.page == 0 && list.error == null) -> SkeletonList(count = 3) { VenueCardSkeleton() }
                list.error != null && list.items.isEmpty() -> ErrorState(list.error, onRetry = viewModel::refresh)
                list.items.isEmpty() -> LazyColumn(Modifier.fillMaxSize()) {
                    item {
                        EmptyState(
                            icon = Icons.Outlined.FavoriteBorder,
                            title = stringResource(R.string.favorites_empty_title),
                            message = stringResource(R.string.favorites_empty_message),
                            actionLabel = stringResource(R.string.action_find_venue),
                            onAction = onExplore,
                        )
                    }
                }
                else -> AdaptiveGutter(maxContentWidth = Layout.MaxGridWidth) {
                    BoxWithConstraints(Modifier.fillMaxSize()) {
                        val columns = cardColumns(maxWidth - Layout.gutter * 2, Spacing.md)
                        LazyColumn(
                            state = listState,
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(horizontal = Layout.gutter, vertical = Spacing.screen),
                            verticalArrangement = Arrangement.spacedBy(Spacing.md),
                        ) {
                            cardRows(list.items, columns, key = { it.id }, spacing = Spacing.md) { company ->
                                CompanyCard(
                                    company = company,
                                    onClick = { onCompanyClick(company.id) },
                                    onToggleFavorite = { viewModel.remove(company) },
                                    modifier = Modifier.animateItem(),
                                )
                            }
                            if (list.isLoading) {
                                item { Box(Modifier.fillMaxWidth().padding(16.dp), Alignment.Center) { CircularProgressIndicator() } }
                            }
                        }
                    }
                }
            }
        }
    }
}
