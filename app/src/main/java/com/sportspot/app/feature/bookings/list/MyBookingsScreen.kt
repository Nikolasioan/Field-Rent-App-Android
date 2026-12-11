package com.sportspot.app.feature.bookings.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.EventBusy
import androidx.compose.material.icons.outlined.History
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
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
import com.sportspot.app.core.designsystem.components.booking.BookingCard
import com.sportspot.app.core.designsystem.components.signin.SignInPrompt
import com.sportspot.app.core.designsystem.components.state.EmptyState
import com.sportspot.app.core.designsystem.components.state.ErrorState
import com.sportspot.app.core.designsystem.components.state.RowSkeleton
import com.sportspot.app.core.designsystem.components.state.SkeletonList
import com.sportspot.app.core.designsystem.components.text.FitText
import com.sportspot.app.core.designsystem.layout.Layout
import com.sportspot.app.core.designsystem.theme.Spacing
import com.sportspot.app.core.model.BookingScope
import com.sportspot.app.core.ui.OnNearEnd

@Composable
fun MyBookingsScreen(
    onBookingClick: (String) -> Unit,
    onExplore: () -> Unit,
    onSignIn: () -> Unit,
    viewModel: MyBookingsViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    Column(Modifier.fillMaxSize()) {
        TopAppBar(title = { Text(stringResource(R.string.bookings_title), style = MaterialTheme.typography.headlineSmall) })
        if (!state.signedIn) {
            SignInPrompt(stringResource(R.string.bookings_signin_message), onSignIn)
            return@Column
        }
        PrimaryTabRow(selectedTabIndex = state.scope.ordinal) {
            BookingScope.entries.forEach { scope ->
                Tab(
                    selected = state.scope == scope,
                    onClick = { viewModel.selectScope(scope) },
                    text = {
                        FitText(
                            stringResource(
                                when (scope) {
                                    BookingScope.UPCOMING -> R.string.bookings_upcoming
                                    BookingScope.PAST -> R.string.bookings_past
                                    BookingScope.CANCELLED -> R.string.bookings_cancelled
                                },
                            ),
                        )
                    },
                )
            }
        }
        val list = state.current
        val listState = rememberLazyListState()
        listState.OnNearEnd { viewModel.loadMore() }
        PullToRefreshBox(isRefreshing = list.isRefreshing, onRefresh = viewModel::refresh, modifier = Modifier.fillMaxSize()) {
            when {
                list.isInitialLoading || (list.page == 0 && list.error == null) -> SkeletonList { RowSkeleton() }
                list.error != null && list.items.isEmpty() -> ErrorState(list.error, onRetry = viewModel::refresh)
                list.isEmpty -> LazyColumn(Modifier.fillMaxSize()) {
                    item {
                        when (state.scope) {
                            BookingScope.UPCOMING -> EmptyState(
                                icon = Icons.Outlined.EventAvailable,
                                title = stringResource(R.string.bookings_empty_upcoming_title),
                                message = stringResource(R.string.bookings_empty_upcoming_message),
                                actionLabel = stringResource(R.string.action_find_venue),
                                onAction = onExplore,
                            )
                            BookingScope.PAST -> EmptyState(
                                icon = Icons.Outlined.History,
                                title = stringResource(R.string.bookings_empty_past_title),
                                message = stringResource(R.string.bookings_empty_past_message),
                            )
                            BookingScope.CANCELLED -> EmptyState(
                                icon = Icons.Outlined.EventBusy,
                                title = stringResource(R.string.bookings_empty_cancelled_title),
                                message = stringResource(R.string.bookings_empty_cancelled_message),
                            )
                        }
                    }
                }
                else -> LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = Layout.gutter, vertical = Spacing.screen),
                    verticalArrangement = Arrangement.spacedBy(Spacing.md),
                ) {
                    items(list.items, key = { it.id }) { booking ->
                        BookingCard(booking, onClick = { onBookingClick(booking.id) }, modifier = Modifier.animateItem())
                    }
                    if (list.isLoading) {
                        item { Box(Modifier.fillMaxWidth().padding(16.dp), Alignment.Center) { CircularProgressIndicator() } }
                    }
                }
            }
        }
    }
}
