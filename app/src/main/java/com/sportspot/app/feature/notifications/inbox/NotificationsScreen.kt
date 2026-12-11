package com.sportspot.app.feature.notifications.inbox

import android.text.format.DateUtils
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.DoneAll
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.Settings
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
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.components.state.EmptyState
import com.sportspot.app.core.designsystem.components.state.ErrorState
import com.sportspot.app.core.designsystem.components.state.RowSkeleton
import com.sportspot.app.core.designsystem.components.state.SkeletonList
import com.sportspot.app.core.designsystem.layout.Layout
import com.sportspot.app.core.designsystem.theme.Spacing
import com.sportspot.app.core.model.AppNotification
import com.sportspot.app.core.notifications.DeepLink
import com.sportspot.app.core.ui.OnNearEnd
import com.sportspot.app.core.util.Formatters
import com.sportspot.app.feature.notifications.components.NotificationInvite
import com.sportspot.app.feature.notifications.components.NotificationRow
import java.time.Instant

@Composable
fun NotificationsScreen(
    onBack: () -> Unit,
    onOpen: (DeepLink) -> Unit,
    onSettings: () -> Unit,
    viewModel: NotificationsViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val message = state.message?.asString()
    LaunchedEffect(Unit) { viewModel.open.collect(onOpen) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.onVisible() }
    LaunchedEffect(message) {
        if (message != null) {
            snackbar.showSnackbar(message)
            viewModel.messageShown()
        }
    }
    NotificationsContent(
        state = state,
        onBack = onBack,
        onSettings = onSettings,
        onMarkAllRead = viewModel::markAllRead,
        onRefresh = viewModel::refresh,
        onLoadMore = viewModel::loadMore,
        onOpen = viewModel::open,
        snackbar = snackbar,
        invite = { NotificationInvite(stringResource(R.string.notif_invite_inbox), Modifier.padding(horizontal = Layout.gutter)) },
    )
}

@Composable
fun NotificationsContent(
    state: NotificationsUiState,
    onBack: (() -> Unit)?,
    onSettings: () -> Unit,
    onMarkAllRead: () -> Unit,
    onRefresh: () -> Unit,
    onLoadMore: () -> Unit,
    onOpen: (AppNotification) -> Unit,
    snackbar: SnackbarHostState = remember { SnackbarHostState() },
    nowMillis: Long = System.currentTimeMillis(),
    invite: @Composable () -> Unit = {},
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.notifications_title)) },
                navigationIcon = {
                    if (onBack != null) {
                        IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.cd_back)) }
                    }
                },
                actions = {
                    if (state.hasUnread) {
                        IconButton(onClick = onMarkAllRead) { Icon(Icons.Outlined.DoneAll, stringResource(R.string.notifications_mark_all_read)) }
                    }
                    IconButton(onClick = onSettings) { Icon(Icons.Outlined.Settings, stringResource(R.string.notif_settings_title)) }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        val list = state.list
        val listState = rememberLazyListState()
        listState.OnNearEnd(onLoadMore = onLoadMore)
        PullToRefreshBox(isRefreshing = list.isRefreshing, onRefresh = onRefresh, modifier = Modifier.fillMaxSize().padding(padding)) {
            when {
                list.isInitialLoading || (list.page == 0 && list.error == null) -> SkeletonList(count = 6, spacing = Spacing.sm) { RowSkeleton(CircleShape, 40.dp) }
                list.error != null && list.items.isEmpty() -> ErrorState(list.error, onRetry = onRefresh)
                list.items.isEmpty() -> LazyColumn(Modifier.fillMaxSize()) {
                    item { Column(Modifier.padding(top = Spacing.sm)) { invite() } }
                    item {
                        EmptyState(
                            icon = Icons.Outlined.NotificationsNone,
                            title = stringResource(R.string.notifications_empty_title),
                            message = stringResource(R.string.notifications_empty_message),
                        )
                    }
                }
                else -> LazyColumn(state = listState, modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = Spacing.xl)) {
                    item(key = "invite") { Column(Modifier.padding(vertical = Spacing.sm)) { invite() } }
                    inboxSections(list.items, Instant.ofEpochMilli(nowMillis)).forEach { (section, entries) ->
                        item(key = "section:${section.name}", contentType = "section") {
                            Text(
                                stringResource(section.label),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier
                                    .animateItem()
                                    .semantics { heading() }
                                    .padding(horizontal = Layout.gutter)
                                    .padding(top = Spacing.md, bottom = Spacing.xs),
                            )
                        }
                        items(entries, key = { it.id }, contentType = { "notification" }) { notification ->
                            NotificationRow(
                                notification = notification,
                                time = relativeTime(notification.createdAt, nowMillis),
                                onClick = { onOpen(notification) },
                                modifier = Modifier.animateItem(),
                            )
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                        }
                    }
                    if (list.isLoading) {
                        item { Box(Modifier.fillMaxWidth().padding(16.dp), Alignment.Center) { CircularProgressIndicator() } }
                    }
                }
            }
        }
    }
}

/** "5 min. ago", "Yesterday", "3 Dec", in the phone's language. */
private fun relativeTime(iso: String, nowMillis: Long): String = runCatching {
    val millis = Formatters.parseInstant(iso).toEpochMilli()
    DateUtils.getRelativeTimeSpanString(millis, nowMillis, DateUtils.MINUTE_IN_MILLIS, DateUtils.FORMAT_ABBREV_RELATIVE).toString()
}.getOrDefault("")
