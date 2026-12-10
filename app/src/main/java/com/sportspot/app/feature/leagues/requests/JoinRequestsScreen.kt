package com.sportspot.app.feature.leagues.requests

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.components.banner.AlertBanner
import com.sportspot.app.core.designsystem.components.form.SwitchRow
import com.sportspot.app.core.designsystem.components.state.EmptyState
import com.sportspot.app.core.designsystem.components.state.ErrorState
import com.sportspot.app.core.designsystem.components.state.LoadingState
import com.sportspot.app.core.designsystem.layout.Layout
import com.sportspot.app.core.designsystem.layout.readableWidth
import com.sportspot.app.core.designsystem.theme.Spacing
import com.sportspot.app.core.model.JoinClosedReason
import com.sportspot.app.core.model.LeagueDetail
import com.sportspot.app.feature.leagues.requests.components.DeclineSheet
import com.sportspot.app.feature.leagues.requests.components.JoinRequestCard

/** The organizer's inbox of teams asking to join, and the switch that opens or closes it. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JoinRequestsScreen(onBack: () -> Unit, viewModel: JoinRequestsViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val message = state.message?.asString()
    LaunchedEffect(message) {
        if (message != null) {
            snackbar.showSnackbar(message)
            viewModel.messageShown()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.requests_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.cd_back)) }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        when {
            state.loading -> LoadingState(Modifier.padding(padding))
            state.loadError != null -> ErrorState(state.loadError!!, viewModel::load, Modifier.padding(padding))
            else -> PullToRefreshBox(
                isRefreshing = state.refreshing,
                onRefresh = viewModel::refresh,
                modifier = Modifier.fillMaxSize().padding(padding),
            ) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = Layout.gutter, end = Layout.gutter, top = Spacing.sm, bottom = 32.dp),
                    verticalArrangement = Arrangement.spacedBy(Spacing.md),
                ) {
                    state.league?.let { league ->
                        item(key = "switch") {
                            RequestsSwitch(league, viewModel::setAcceptsRequests, Modifier.readableWidth())
                        }
                    }
                    if (state.requests.isEmpty()) {
                        item(key = "empty") {
                            EmptyState(
                                icon = Icons.Outlined.Inbox,
                                title = stringResource(R.string.requests_empty_title),
                                message = stringResource(R.string.requests_empty_message),
                            )
                        }
                    }
                    items(state.requests, key = { it.id }) { request ->
                        JoinRequestCard(
                            request = request,
                            working = request.id in state.working,
                            canApprove = state.league?.joinClosed == null,
                            onApprove = { viewModel.approve(request) },
                            onDecline = { viewModel.startDecline(request) },
                            modifier = Modifier.readableWidth().animateItem(),
                        )
                    }
                }
            }
        }
    }
    state.declining?.let { request ->
        DeclineSheet(teamName = request.teamName, onDismiss = { viewModel.startDecline(null) }, onDecline = viewModel::decline)
    }
}

@Composable
private fun RequestsSwitch(league: LeagueDetail, onChange: (Boolean) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
        Card(
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        ) {
            SwitchRow(
                title = stringResource(R.string.requests_switch),
                subtitle = stringResource(if (league.acceptsRequests) R.string.requests_switch_on else R.string.requests_switch_off),
                checked = league.acceptsRequests,
                onCheckedChange = onChange,
                modifier = Modifier.padding(Spacing.lg),
            )
        }
        league.joinClosed?.let { reason ->
            AlertBanner(
                icon = Icons.Outlined.Info,
                title = stringResource(R.string.requests_closed_title),
                message = stringResource(
                    when (reason) {
                        JoinClosedReason.SCHEDULE -> R.string.requests_closed_schedule
                        JoinClosedReason.FULL -> R.string.requests_closed_full
                    },
                ),
                color = MaterialTheme.colorScheme.tertiary,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
