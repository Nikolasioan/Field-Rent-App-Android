package com.sportspot.app.feature.leagues.match

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.EditCalendar
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.FlagCircle
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.Scoreboard
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.components.button.PrimaryButton
import com.sportspot.app.core.designsystem.components.dialog.ConfirmDialog
import com.sportspot.app.core.designsystem.components.state.ErrorState
import com.sportspot.app.core.designsystem.components.state.LoadingState
import com.sportspot.app.core.designsystem.layout.Layout
import com.sportspot.app.core.designsystem.theme.Spacing
import com.sportspot.app.core.model.LeagueFormat
import com.sportspot.app.core.model.MatchDetail
import com.sportspot.app.core.model.MatchStage
import com.sportspot.app.core.model.MatchStatus
import com.sportspot.app.core.model.Side
import com.sportspot.app.core.model.Sport
import com.sportspot.app.core.util.Formatters
import com.sportspot.app.feature.leagues.components.boxScoreKeys
import com.sportspot.app.feature.leagues.match.components.BoxScore
import com.sportspot.app.feature.leagues.match.components.EventsTimeline
import com.sportspot.app.feature.leagues.match.components.Lineups
import com.sportspot.app.feature.leagues.match.components.MatchEditSheet
import com.sportspot.app.feature.leagues.match.components.MatchSectionCard
import com.sportspot.app.feature.leagues.match.components.Scoreboard

@Composable
fun MatchScreen(
    onBack: () -> Unit,
    onLeagueClick: (String) -> Unit,
    onTeamClick: (String) -> Unit,
    onEnterResult: (String) -> Unit,
    viewModel: MatchViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val message = state.message?.asString()
    var menuOpen by remember { mutableStateOf(false) }
    var confirmClear by rememberSaveable { mutableStateOf(false) }
    var confirmDelete by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(Unit) { viewModel.deleted.collect { onBack() } }
    LaunchedEffect(message) {
        if (message != null) {
            snackbar.showSnackbar(message)
            viewModel.messageShown()
        }
    }

    val match = state.match
    val played = match?.status == MatchStatus.COMPLETED
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(match?.leagueName.orEmpty(), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.cd_back)) }
                },
                actions = {
                    if (match != null && match.isOrganizer) {
                        IconButton(onClick = { menuOpen = true }) { Icon(Icons.Filled.MoreVert, stringResource(R.string.cd_more)) }
                        DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.match_edit)) },
                                leadingIcon = { Icon(Icons.Outlined.EditCalendar, null) },
                                onClick = { menuOpen = false; viewModel.openSheet(MatchSheet.EDIT) },
                            )
                            if (match.canEditResult) {
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.match_walkover_action)) },
                                    leadingIcon = { Icon(Icons.Outlined.FlagCircle, null) },
                                    onClick = { menuOpen = false; viewModel.openSheet(MatchSheet.WALKOVER) },
                                )
                            }
                            if (played && match.canEditResult) {
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.match_remove_result)) },
                                    leadingIcon = { Icon(Icons.Outlined.RestartAlt, null) },
                                    onClick = { menuOpen = false; confirmClear = true },
                                )
                            }
                            if (state.leagueFormat == LeagueFormat.CUSTOM && !played) {
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.match_delete)) },
                                    leadingIcon = { Icon(Icons.Outlined.Delete, null) },
                                    onClick = { menuOpen = false; confirmDelete = true },
                                )
                            }
                        }
                    }
                },
            )
        },
        bottomBar = {
            if (match != null && match.isOrganizer && match.canEditResult) {
                Surface(tonalElevation = 3.dp) {
                    PrimaryButton(
                        text = stringResource(if (played) R.string.match_edit_result else R.string.match_enter_result),
                        onClick = { onEnterResult(match.id) },
                        icon = Icons.Outlined.Scoreboard,
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = Layout.gutter, vertical = Spacing.md),
                    )
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        when {
            state.loading -> LoadingState(Modifier.padding(padding))
            match == null -> state.loadError?.let { ErrorState(it, viewModel::load, Modifier.padding(padding)) }
            else -> MatchContent(match, onLeagueClick, onTeamClick, Modifier.padding(padding))
        }
    }

    if (match != null) {
        when (state.sheet) {
            MatchSheet.EDIT -> MatchEditSheet(
                match = match,
                venueFields = state.venueFields,
                busy = state.busy,
                onDismiss = { viewModel.openSheet(null) },
                onSave = viewModel::update,
            )
            MatchSheet.WALKOVER -> AlertDialog(
                onDismissRequest = { viewModel.openSheet(null) },
                icon = { Icon(Icons.Outlined.FlagCircle, null) },
                title = { Text(stringResource(R.string.match_walkover_title)) },
                text = { Text(stringResource(R.string.match_walkover_message)) },
                confirmButton = {
                    Column(horizontalAlignment = Alignment.End) {
                        TextButton(onClick = { viewModel.walkover(Side.HOME) }, enabled = !state.busy) {
                            Text(stringResource(R.string.match_walkover_winner, match.homeTeam?.name.orEmpty()))
                        }
                        TextButton(onClick = { viewModel.walkover(Side.AWAY) }, enabled = !state.busy) {
                            Text(stringResource(R.string.match_walkover_winner, match.awayTeam?.name.orEmpty()))
                        }
                    }
                },
                dismissButton = { TextButton(onClick = { viewModel.openSheet(null) }) { Text(stringResource(R.string.action_cancel)) } },
            )
            null -> Unit
        }
    }
    if (confirmClear) {
        ConfirmDialog(
            title = stringResource(R.string.match_remove_result_title),
            message = stringResource(R.string.match_remove_result_message),
            confirmLabel = stringResource(R.string.match_remove_result),
            destructive = true,
            onConfirm = { confirmClear = false; viewModel.clearResult() },
            onDismiss = { confirmClear = false },
        )
    }
    if (confirmDelete) {
        ConfirmDialog(
            title = stringResource(R.string.match_delete_title),
            message = stringResource(R.string.match_delete_message),
            confirmLabel = stringResource(R.string.action_delete),
            destructive = true,
            onConfirm = { confirmDelete = false; viewModel.delete() },
            onDismiss = { confirmDelete = false },
        )
    }
}

@Composable
private fun MatchContent(match: MatchDetail, onLeagueClick: (String) -> Unit, onTeamClick: (String) -> Unit, modifier: Modifier) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = Layout.gutter, vertical = Spacing.md),
        verticalArrangement = Arrangement.spacedBy(Spacing.md),
    ) {
        item { Scoreboard(match, onTeamClick) }
        item { MatchInfo(match, onLeagueClick) }
        if (match.sport == Sport.FOOTBALL && match.events.isNotEmpty()) {
            item { EventsTimeline(match.events, match.homeTeam?.id) }
        }
        val keys = boxScoreKeys(match.sport)
        if (keys.isNotEmpty() && match.playerStats.isNotEmpty()) {
            listOf(match.homeTeam, match.awayTeam).forEach { team ->
                val lines = match.playerStats.filter { it.teamId == team?.id }
                if (lines.isNotEmpty()) item { BoxScore(team, lines, keys) }
            }
        }
        if (match.homeTeam != null || match.awayTeam != null) {
            item { Lineups(match.homeTeam, match.awayTeam, match.homePlayers, match.awayPlayers) }
        }
    }
}

@Composable
private fun MatchInfo(match: MatchDetail, onLeagueClick: (String) -> Unit) {
    MatchSectionCard(stringResource(R.string.match_info)) {
        Column(Modifier.padding(horizontal = Spacing.lg), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            val stage = when (match.stage) {
                MatchStage.KNOCKOUT -> stringResource(R.string.match_stage_knockout, match.round)
                MatchStage.GROUP -> stringResource(R.string.match_stage_group, match.groupLabel.orEmpty(), match.round)
                MatchStage.LEAGUE -> stringResource(R.string.round_matchday, match.round)
            }
            InfoRow(Icons.Outlined.EmojiEvents, "${match.leagueName} · $stage", onClick = { onLeagueClick(match.leagueId) })
            val time = match.scheduledAt?.let { runCatching { Formatters.zoned(it, match.timezone) }.getOrNull() }
            InfoRow(
                Icons.Outlined.CalendarMonth,
                time?.let { "${Formatters.day(it)} · ${Formatters.time(it)}" } ?: stringResource(R.string.match_time_tbd),
            )
            val place = listOfNotNull(match.fieldName, match.location).joinToString(" · ")
            if (place.isNotEmpty()) InfoRow(Icons.Outlined.Place, place)
        }
    }
}

@Composable
private fun InfoRow(icon: ImageVector, text: String, onClick: (() -> Unit)? = null) {
    Row(
        Modifier.fillMaxWidth().then(if (onClick != null) Modifier.padding(vertical = 2.dp) else Modifier),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, null, Modifier.size(18.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.width(Spacing.sm))
        if (onClick != null) {
            TextButton(onClick = onClick, contentPadding = PaddingValues(0.dp)) { Text(text, style = MaterialTheme.typography.bodyMedium) }
        } else {
            Text(text, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
