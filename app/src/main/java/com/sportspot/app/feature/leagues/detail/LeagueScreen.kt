package com.sportspot.app.feature.leagues.detail

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Alignment
import androidx.compose.material3.HorizontalDivider
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.AccountTree
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.EventRepeat
import androidx.compose.material.icons.outlined.GroupAdd
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.TableChart
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.components.dialog.ConfirmDialog
import com.sportspot.app.core.designsystem.components.state.EmptyState
import com.sportspot.app.core.designsystem.components.state.ErrorState
import com.sportspot.app.core.designsystem.components.state.LoadingState
import com.sportspot.app.core.designsystem.layout.Layout
import com.sportspot.app.core.designsystem.theme.Spacing
import com.sportspot.app.core.model.LeagueDetail
import com.sportspot.app.core.model.LeagueFormat
import com.sportspot.app.core.util.ExternalActions
import com.sportspot.app.feature.leagues.components.TeamFormSheet
import com.sportspot.app.feature.leagues.detail.components.AddMatchSheet
import com.sportspot.app.feature.leagues.detail.components.BracketView
import com.sportspot.app.feature.leagues.detail.components.JoinStatusCard
import com.sportspot.app.feature.leagues.detail.components.LeagueHeader
import com.sportspot.app.feature.leagues.detail.components.OrganizerCard
import com.sportspot.app.feature.leagues.detail.components.OrganizerJoiningCard
import com.sportspot.app.feature.leagues.detail.components.ScheduleSheet
import com.sportspot.app.feature.leagues.detail.components.StandingsTable
import com.sportspot.app.feature.leagues.detail.components.StatsSection
import com.sportspot.app.feature.leagues.detail.components.TeamsSection
import com.sportspot.app.feature.leagues.detail.components.fixtureItems
import com.sportspot.app.feature.leagues.detail.components.hasJoinStatus
import com.sportspot.app.feature.notifications.components.FollowButton

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LeagueScreen(
    onBack: () -> Unit,
    onEdit: (String) -> Unit,
    onTeamClick: (String) -> Unit,
    onMatchClick: (String) -> Unit,
    onVenueClick: (String) -> Unit,
    onJoin: (String) -> Unit,
    onRequests: (String) -> Unit,
    onMembers: (String) -> Unit,
    onSignIn: () -> Unit,
    viewModel: LeagueViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val message = state.message?.asString()
    var menuOpen by remember { mutableStateOf(false) }
    var confirmDelete by rememberSaveable { mutableStateOf(false) }
    val context = LocalContext.current

    LaunchedEffect(Unit) { viewModel.deleted.collect { onBack() } }
    LaunchedEffect(Unit) { viewModel.left.collect { onBack() } }
    LaunchedEffect(message) {
        if (message != null) {
            snackbar.showSnackbar(message)
            viewModel.messageShown()
        }
    }

    val league = state.league
    // The header already shows the league's name in large type: the bar shows it only once the header
    // has scrolled away, instead of the same name twice at the top of the screen.
    val listState = rememberLazyListState()
    val headerGone by remember { derivedStateOf { listState.firstVisibleItemIndex > 0 } }
    // Only public leagues are shared, as a link that opens them in the app. Private leagues have no
    // Share button: people get in with an invitation or the code from the members screen.
    val shareUrl = league?.shareUrl?.takeIf { league.isPublic }
    val shareText = shareUrl?.let { stringResource(R.string.league_share_text, league.name, it) }
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    AnimatedVisibility(visible = headerGone || league == null, enter = fadeIn(), exit = fadeOut()) {
                        Text(league?.name.orEmpty(), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.cd_back)) }
                },
                actions = {
                    if (league != null && state.canFollow) {
                        FollowButton(following = league.isFollowing, onToggle = viewModel::toggleFollow)
                    }
                    if (shareText != null) {
                        IconButton(onClick = { ExternalActions.share(context, shareText) }) {
                            Icon(Icons.Outlined.Share, stringResource(R.string.cd_share))
                        }
                    }
                    if (league != null && league.isMember && !league.isOrganizer) {
                        IconButton(onClick = { menuOpen = true }) { Icon(Icons.Filled.MoreVert, stringResource(R.string.cd_more)) }
                        DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.league_leave)) },
                                leadingIcon = { Icon(Icons.AutoMirrored.Outlined.Logout, null) },
                                onClick = { menuOpen = false; viewModel.askLeave(true) },
                            )
                        }
                    }
                    if (league != null && league.isOrganizer) {
                        IconButton(onClick = { menuOpen = true }) { Icon(Icons.Filled.MoreVert, stringResource(R.string.cd_more)) }
                        DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                            if (league.isMainCoordinator) {
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.league_edit)) },
                                    leadingIcon = { Icon(Icons.Outlined.Edit, null) },
                                    onClick = { menuOpen = false; onEdit(league.id) },
                                )
                            }
                            if (!league.teamsLocked) {
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.league_add_team)) },
                                    leadingIcon = { Icon(Icons.Outlined.GroupAdd, null) },
                                    onClick = { menuOpen = false; viewModel.openSheet(LeagueSheet.ADD_TEAM) },
                                )
                            }
                            if (league.format == LeagueFormat.CUSTOM) {
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.league_add_match)) },
                                    leadingIcon = { Icon(Icons.Outlined.Add, null) },
                                    onClick = { menuOpen = false; viewModel.openSheet(LeagueSheet.ADD_MATCH) },
                                )
                            } else if (!league.hasResults && league.teamCount >= 2) {
                                DropdownMenuItem(
                                    text = {
                                        Text(stringResource(if (league.hasSchedule) R.string.league_regenerate_schedule else R.string.league_generate_schedule))
                                    },
                                    leadingIcon = { Icon(Icons.Outlined.EventRepeat, null) },
                                    onClick = { menuOpen = false; viewModel.openSheet(LeagueSheet.SCHEDULE) },
                                )
                            }
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.members_title)) },
                                leadingIcon = { Icon(Icons.Outlined.Groups, null) },
                                onClick = { menuOpen = false; onMembers(league.id) },
                            )
                            if (league.isMainCoordinator) {
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.league_delete)) },
                                    leadingIcon = { Icon(Icons.Outlined.Delete, null) },
                                    onClick = { menuOpen = false; confirmDelete = true },
                                )
                            }
                        }
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        when {
            state.loading -> LoadingState(Modifier.padding(padding))
            league == null -> state.loadError?.let { ErrorState(it, { viewModel.load() }, Modifier.padding(padding)) }
            else -> PullToRefreshBox(
                isRefreshing = state.refreshing,
                onRefresh = viewModel::refresh,
                modifier = Modifier.fillMaxSize().padding(padding),
            ) {
                LeagueContent(
                    listState = listState,
                    state = state,
                    league = league,
                    viewModel = viewModel,
                    onTeamClick = onTeamClick,
                    onMatchClick = onMatchClick,
                    onVenueClick = onVenueClick,
                    onJoin = { onJoin(league.id) },
                    onRequests = { onRequests(league.id) },
                    onMembers = { onMembers(league.id) },
                    onSignIn = onSignIn,
                )
            }
        }
    }

    if (league != null) {
        when (state.sheet) {
            LeagueSheet.ADD_TEAM -> TeamFormSheet(
                initial = null,
                busy = state.busy,
                onDismiss = { viewModel.openSheet(null) },
                onSave = viewModel::addTeam,
            )
            LeagueSheet.SCHEDULE, LeagueSheet.KNOCKOUT -> ScheduleSheet(
                knockout = state.sheet == LeagueSheet.KNOCKOUT,
                replacesExisting = state.sheet == LeagueSheet.SCHEDULE && league.hasSchedule,
                busy = state.busy,
                onDismiss = { viewModel.openSheet(null) },
                onConfirm = { if (state.sheet == LeagueSheet.KNOCKOUT) viewModel.startKnockout(it) else viewModel.generateSchedule(it) },
            )
            LeagueSheet.ADD_MATCH -> AddMatchSheet(
                teams = league.teams,
                suggestedRound = state.matches.maxOfOrNull { it.round } ?: 1,
                busy = state.busy,
                onDismiss = { viewModel.openSheet(null) },
                onConfirm = viewModel::createMatch,
            )
            null -> Unit
        }
    }
    if (state.confirmLeave && league != null) {
        ConfirmDialog(
            title = stringResource(R.string.league_leave_title, league.name),
            message = stringResource(
                when {
                    league.myTeam != null -> R.string.league_leave_message_team
                    league.isPublic -> R.string.league_leave_message_public
                    else -> R.string.league_leave_message
                },
            ),
            confirmLabel = stringResource(R.string.league_leave),
            destructive = true,
            onConfirm = viewModel::leave,
            onDismiss = { viewModel.askLeave(false) },
        )
    }
    if (confirmDelete) {
        ConfirmDialog(
            title = stringResource(R.string.league_delete_title),
            message = stringResource(R.string.league_delete_message),
            confirmLabel = stringResource(R.string.action_delete),
            destructive = true,
            onConfirm = { confirmDelete = false; viewModel.deleteLeague() },
            onDismiss = { confirmDelete = false },
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun LeagueContent(
    listState: LazyListState,
    state: LeagueUiState,
    league: LeagueDetail,
    viewModel: LeagueViewModel,
    onTeamClick: (String) -> Unit,
    onMatchClick: (String) -> Unit,
    onVenueClick: (String) -> Unit,
    onJoin: () -> Unit,
    onRequests: () -> Unit,
    onMembers: () -> Unit,
    onSignIn: () -> Unit,
) {
    val tab = state.selectedTab
    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(Spacing.md),
    ) {
        item(key = "header") { LeagueHeader(league, onVenueClick = onVenueClick, modifier = Modifier.padding(top = Spacing.sm)) }
        if (league.isOrganizer) {
            item(key = "organizer") {
                OrganizerCard(
                    league = league,
                    matches = state.matches,
                    onAddTeam = { viewModel.openSheet(LeagueSheet.ADD_TEAM) },
                    onSchedule = { viewModel.openSheet(LeagueSheet.SCHEDULE) },
                    onAddMatch = { viewModel.openSheet(LeagueSheet.ADD_MATCH) },
                    onKnockout = { viewModel.openSheet(LeagueSheet.KNOCKOUT) },
                )
            }
            item(key = "joining") {
                OrganizerJoiningCard(
                    league = league,
                    onAcceptsRequestsChange = viewModel::setAcceptsRequests,
                    onOpenRequests = onRequests,
                    onOpenMembers = onMembers,
                )
            }
        } else if (league.hasJoinStatus(state.signedIn)) {
            item(key = "join-status") {
                JoinStatusCard(
                    league = league,
                    signedIn = state.signedIn,
                    busy = state.busy,
                    onRequest = onJoin,
                    onWithdraw = viewModel::withdrawRequest,
                    onSignIn = onSignIn,
                    onOpenTeam = onTeamClick,
                )
            }
        }
        stickyHeader(key = "tabs") {
            // A scrollable tab row is only as wide as its tabs: the full-width surface keeps the bar
            // edge to edge on tablets instead of ending part-way across the screen.
            Surface(Modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.surface) {
                Box(contentAlignment = Alignment.BottomStart) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                PrimaryScrollableTabRow(
                    selectedTabIndex = state.tabs.indexOf(tab).coerceAtLeast(0),
                    modifier = Modifier.fillMaxWidth(),
                    edgePadding = Layout.gutter,
                    containerColor = Color.Transparent,
                    divider = {},
                ) {
                    state.tabs.forEach { option ->
                        Tab(
                            selected = option == tab,
                            onClick = { viewModel.selectTab(option) },
                            text = { Text(stringResource(option.title)) },
                        )
                    }
                }
                }
            }
        }
        when (tab) {
            LeagueTab.TABLE, LeagueTab.GROUPS -> {
                val groups = state.standings?.groups.orEmpty()
                if (groups.isEmpty() || groups.all { it.rows.isEmpty() }) {
                    item(key = "table-empty") {
                        EmptyState(
                            icon = Icons.Outlined.TableChart,
                            title = stringResource(R.string.table_empty_title),
                            message = stringResource(R.string.table_empty_message),
                        )
                    }
                } else {
                    items(groups, key = { "group-${it.label}" }) { group ->
                        StandingsTable(group, league.sport, onTeamClick, Modifier.padding(horizontal = Layout.gutter))
                    }
                }
            }
            LeagueTab.BRACKET -> {
                val bracket = state.knockoutMatches
                item(key = "bracket") {
                    if (bracket.isEmpty()) {
                        EmptyState(
                            icon = Icons.Outlined.AccountTree,
                            title = stringResource(R.string.bracket_empty_title),
                            message = stringResource(
                                if (league.format == LeagueFormat.GROUPS_KNOCKOUT) R.string.bracket_empty_groups else R.string.bracket_empty_message,
                            ),
                        )
                    } else {
                        BracketView(bracket, league.timezone, onMatchClick)
                    }
                }
            }
            LeagueTab.FIXTURES -> fixtureItems(
                league = league,
                matches = state.visibleMatches,
                filter = state.fixtureFilter,
                knockoutRounds = state.knockoutRounds,
                onFilter = viewModel::setFixtureFilter,
                onMatchClick = onMatchClick,
            )
            LeagueTab.STATS -> item(key = "stats") {
                val stats = state.stats
                if (stats == null) {
                    Box(Modifier.fillMaxWidth().padding(Spacing.xl)) { LoadingState() }
                } else {
                    StatsSection(stats, onTeamClick)
                }
            }
            LeagueTab.TEAMS -> {
                if (league.isOrganizer && !league.teamsLocked) {
                    item(key = "add-team") {
                        Row(Modifier.padding(horizontal = Layout.gutter)) {
                            TextButton(onClick = { viewModel.openSheet(LeagueSheet.ADD_TEAM) }) {
                                Icon(Icons.Outlined.GroupAdd, null)
                                Text(stringResource(R.string.league_add_team), Modifier.padding(start = Spacing.sm))
                            }
                        }
                    }
                }
                item(key = "teams") { TeamsSection(league, onTeamClick) }
            }
            null -> Unit
        }
    }
}

private val LeagueTab.title: Int
    get() = when (this) {
        LeagueTab.TABLE -> R.string.league_tab_table
        LeagueTab.GROUPS -> R.string.league_tab_groups
        LeagueTab.BRACKET -> R.string.league_tab_bracket
        LeagueTab.FIXTURES -> R.string.league_tab_fixtures
        LeagueTab.STATS -> R.string.league_tab_stats
        LeagueTab.TEAMS -> R.string.league_tab_teams
    }
