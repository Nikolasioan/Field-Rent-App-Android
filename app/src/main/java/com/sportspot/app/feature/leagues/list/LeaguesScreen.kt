package com.sportspot.app.feature.leagues.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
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
import com.sportspot.app.core.designsystem.components.filter.SearchField
import com.sportspot.app.core.designsystem.components.filter.SportFilterRow
import com.sportspot.app.core.designsystem.components.signin.SignInPrompt
import com.sportspot.app.core.designsystem.components.state.EmptyState
import com.sportspot.app.core.designsystem.components.state.ErrorState
import com.sportspot.app.core.designsystem.components.state.RowSkeleton
import com.sportspot.app.core.designsystem.components.state.SkeletonList
import com.sportspot.app.core.designsystem.components.text.FitText
import com.sportspot.app.core.designsystem.layout.Layout
import com.sportspot.app.core.designsystem.theme.Spacing
import com.sportspot.app.core.ui.OnNearEnd
import com.sportspot.app.feature.leagues.list.components.JoinPrivateLeagueRow
import com.sportspot.app.feature.leagues.list.components.LeagueCard

@Composable
fun LeaguesScreen(
    onLeagueClick: (String) -> Unit,
    onCreateLeague: () -> Unit,
    onSignIn: () -> Unit,
    onJoinPrivate: () -> Unit,
    viewModel: LeaguesViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()
    listState.OnNearEnd { viewModel.loadMore() }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text(stringResource(R.string.leagues_title), style = MaterialTheme.typography.headlineSmall) })
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { if (state.signedIn) onCreateLeague() else onSignIn() },
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text(stringResource(R.string.leagues_create)) },
            )
        },
        contentWindowInsets = WindowInsets(0),
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            PrimaryTabRow(selectedTabIndex = state.tab.ordinal) {
                Tab(
                    selected = state.tab == LeaguesTab.DISCOVER,
                    onClick = { viewModel.selectTab(LeaguesTab.DISCOVER) },
                    text = { FitText(stringResource(R.string.leagues_tab_discover)) },
                )
                Tab(
                    selected = state.tab == LeaguesTab.MINE,
                    onClick = { viewModel.selectTab(LeaguesTab.MINE) },
                    text = { FitText(stringResource(R.string.leagues_tab_mine)) },
                )
                Tab(
                    selected = state.tab == LeaguesTab.FOLLOWING,
                    onClick = { viewModel.selectTab(LeaguesTab.FOLLOWING) },
                    text = { FitText(stringResource(R.string.leagues_tab_following)) },
                )
            }
            if (state.tab.needsAccount && !state.signedIn) {
                SignInPrompt(
                    stringResource(
                        if (state.tab == LeaguesTab.FOLLOWING) R.string.leagues_following_signin else R.string.leagues_signin_message,
                    ),
                    onSignIn,
                )
                return@Column
            }
            if (state.tab == LeaguesTab.DISCOVER) {
                SearchField(
                    value = state.query,
                    onValueChange = viewModel::search,
                    placeholder = stringResource(R.string.leagues_search_hint),
                    modifier = Modifier.padding(horizontal = Layout.gutter, vertical = Spacing.sm),
                )
            }
            if (state.tab == LeaguesTab.MINE) {
                JoinPrivateLeagueRow(
                    invitations = state.invitations,
                    onClick = onJoinPrivate,
                    modifier = Modifier.padding(start = Layout.gutter, end = Layout.gutter, top = Spacing.md),
                )
            }
            SportFilterRow(
                selected = state.sport,
                onSelect = viewModel::selectSport,
                modifier = Modifier.padding(top = if (state.tab == LeaguesTab.MINE) Spacing.md else 0.dp, bottom = Spacing.sm),
            )
            val list = state.list
            PullToRefreshBox(isRefreshing = list.isRefreshing, onRefresh = viewModel::refreshAll, modifier = Modifier.fillMaxSize()) {
                when {
                    list.isInitialLoading || (list.page == 0 && list.error == null) -> SkeletonList { RowSkeleton(CircleShape, 48.dp) }
                    list.error != null && list.items.isEmpty() -> ErrorState(list.error, onRetry = viewModel::refresh)
                    list.items.isEmpty() -> LazyColumn(Modifier.fillMaxSize()) {
                        item {
                            when (state.tab) {
                                LeaguesTab.FOLLOWING -> EmptyState(
                                    icon = Icons.Outlined.NotificationsNone,
                                    title = stringResource(R.string.leagues_empty_following_title),
                                    message = stringResource(R.string.leagues_empty_following_message),
                                    actionLabel = stringResource(R.string.leagues_tab_discover),
                                    onAction = { viewModel.selectTab(LeaguesTab.DISCOVER) },
                                )
                                else -> {
                                    val mine = state.tab == LeaguesTab.MINE
                                    EmptyState(
                                        icon = Icons.Outlined.EmojiEvents,
                                        title = stringResource(if (mine) R.string.leagues_empty_mine_title else R.string.leagues_empty_title),
                                        message = stringResource(
                                            if (mine) R.string.leagues_empty_mine_message else R.string.leagues_empty_message,
                                        ),
                                        actionLabel = stringResource(R.string.leagues_create),
                                        onAction = { if (state.signedIn) onCreateLeague() else onSignIn() },
                                    )
                                }
                            }
                        }
                    }
                    else -> LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = Layout.gutter, end = Layout.gutter, top = Spacing.sm, bottom = 96.dp),
                        verticalArrangement = Arrangement.spacedBy(Spacing.md),
                    ) {
                        items(list.items, key = { it.id }) { league ->
                            LeagueCard(league, onClick = { onLeagueClick(league.id) }, modifier = Modifier.animateItem())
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
