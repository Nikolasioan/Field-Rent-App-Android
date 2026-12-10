package com.sportspot.app.feature.leagues.team

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sportspot.app.R
import com.sportspot.app.feature.notifications.components.FollowButton
import com.sportspot.app.core.designsystem.components.dialog.ConfirmDialog
import com.sportspot.app.core.designsystem.components.section.SectionHeader
import com.sportspot.app.core.designsystem.components.state.ErrorState
import com.sportspot.app.core.designsystem.components.state.LoadingState
import com.sportspot.app.core.designsystem.layout.Layout
import com.sportspot.app.core.designsystem.theme.Spacing
import com.sportspot.app.core.model.LeaguePlayer
import com.sportspot.app.core.model.LeagueTeam
import com.sportspot.app.core.model.TeamDetail
import com.sportspot.app.core.util.ExternalActions
import com.sportspot.app.feature.leagues.components.FormGuide
import com.sportspot.app.feature.leagues.components.MatchCard
import com.sportspot.app.feature.leagues.components.TeamBadge
import com.sportspot.app.feature.leagues.components.TeamFormSheet
import com.sportspot.app.feature.leagues.components.teamColor
import com.sportspot.app.feature.leagues.team.components.PlayerRow
import com.sportspot.app.feature.leagues.team.components.PlayerSheet

@Composable
fun TeamScreen(
    onBack: () -> Unit,
    onLeagueClick: (String) -> Unit,
    onMatchClick: (String) -> Unit,
    viewModel: TeamViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val message = state.message?.asString()
    var confirmDelete by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(Unit) { viewModel.deleted.collect { onBack() } }
    LaunchedEffect(message) {
        if (message != null) {
            snackbar.showSnackbar(message)
            viewModel.messageShown()
        }
    }

    val team = state.team
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(team?.name.orEmpty(), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.cd_back)) }
                },
                actions = {
                    if (team != null && state.canFollow) {
                        FollowButton(following = team.isFollowing, onToggle = viewModel::toggleFollow)
                    }
                    if (team != null && team.isOrganizer) {
                        IconButton(onClick = { viewModel.openSheet(TeamSheet.EditTeam) }) {
                            Icon(Icons.Outlined.Edit, stringResource(R.string.team_edit))
                        }
                        IconButton(onClick = { confirmDelete = true }) {
                            Icon(Icons.Outlined.Delete, stringResource(R.string.team_delete))
                        }
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        when {
            state.loading -> LoadingState(Modifier.padding(padding))
            team == null -> state.loadError?.let { ErrorState(it, viewModel::load, Modifier.padding(padding)) }
            else -> TeamContent(
                team = team,
                onLeagueClick = onLeagueClick,
                onMatchClick = onMatchClick,
                onAddPlayer = { viewModel.openSheet(TeamSheet.EditPlayer(null)) },
                onPlayerClick = { viewModel.openSheet(TeamSheet.EditPlayer(it)) },
                modifier = Modifier.padding(padding),
            )
        }
    }

    if (team != null) {
        when (val sheet = state.sheet) {
            TeamSheet.EditTeam -> TeamFormSheet(
                initial = LeagueTeam(
                    id = team.id, name = team.name, shortName = team.shortName, color = team.color, seed = team.seed,
                    groupLabel = team.groupLabel, captainName = team.captainName, contactPhone = team.contactPhone,
                ),
                busy = state.busy,
                onDismiss = { viewModel.openSheet(null) },
                onSave = viewModel::saveTeam,
            )
            is TeamSheet.EditPlayer -> PlayerSheet(
                sport = team.sport,
                initial = sheet.player,
                busy = state.busy,
                onDismiss = { viewModel.openSheet(null) },
                onSave = { viewModel.savePlayer(sheet.player, it) },
                onDelete = sheet.player?.let { player -> { viewModel.deletePlayer(player) } },
            )
            null -> Unit
        }
    }
    if (confirmDelete) {
        ConfirmDialog(
            title = stringResource(R.string.team_delete_title),
            message = stringResource(R.string.team_delete_message),
            confirmLabel = stringResource(R.string.action_delete),
            destructive = true,
            onConfirm = { confirmDelete = false; viewModel.deleteTeam() },
            onDismiss = { confirmDelete = false },
        )
    }
}

@Composable
private fun TeamContent(
    team: TeamDetail,
    onLeagueClick: (String) -> Unit,
    onMatchClick: (String) -> Unit,
    onAddPlayer: () -> Unit,
    onPlayerClick: (LeaguePlayer) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val color = teamColor(team.brief)
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(Spacing.md),
    ) {
        item(key = "header") {
            Column(
                Modifier.fillMaxWidth().padding(horizontal = Layout.gutter, vertical = Spacing.sm),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(Spacing.sm),
            ) {
                TeamBadge(team.brief, size = 80.dp)
                Text(team.name, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text(
                    listOfNotNull(team.leagueName, team.groupLabel?.let { stringResource(R.string.league_group, it) }).joinToString(" · "),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.clickable { onLeagueClick(team.leagueId) },
                )
                if (team.form.isNotEmpty()) FormGuide(team.form, size = 22.dp)
                team.captainName?.let {
                    Text(stringResource(R.string.team_captain_short, it), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                team.contactPhone?.let { phone ->
                    Row(Modifier.clickable { ExternalActions.dial(context, phone) }, verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Call, null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(Spacing.xs))
                        Text(phone, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
        item(key = "players-title") {
            SectionHeader(
                title = stringResource(R.string.team_players),
                actionLabel = if (team.canEditPlayers) stringResource(R.string.player_add) else null,
                onAction = if (team.canEditPlayers) onAddPlayer else null,
                modifier = Modifier.padding(horizontal = Layout.gutter),
            )
        }
        item(key = "players") {
            Card(
                Modifier.fillMaxWidth().padding(horizontal = Layout.gutter),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
            ) {
                if (team.players.isEmpty()) {
                    Row(Modifier.padding(Spacing.lg), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.PersonAdd, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.width(Spacing.md))
                        Text(
                            stringResource(if (team.canEditPlayers) R.string.team_no_players_organizer else R.string.team_no_players),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                team.players.forEachIndexed { index, player ->
                    PlayerRow(player, team.sport, color, onClick = if (team.canEditPlayers) ({ onPlayerClick(player) }) else null)
                    if (index < team.players.lastIndex) {
                        HorizontalDivider(Modifier.padding(start = 64.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                    }
                }
            }
        }
        if (team.matches.isNotEmpty()) {
            item(key = "matches-title") {
                SectionHeader(title = stringResource(R.string.team_matches), modifier = Modifier.padding(horizontal = Layout.gutter))
            }
            items(team.matches, key = { it.id }) { match ->
                MatchCard(
                    match = match,
                    timezone = team.timezone,
                    onClick = { onMatchClick(match.id) },
                    modifier = Modifier.padding(horizontal = Layout.gutter),
                )
            }
        }
    }
}
