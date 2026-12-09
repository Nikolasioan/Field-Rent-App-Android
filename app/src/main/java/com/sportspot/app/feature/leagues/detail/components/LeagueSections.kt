package com.sportspot.app.feature.leagues.detail.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.components.chip.SelectableChip
import com.sportspot.app.core.designsystem.components.state.EmptyState
import com.sportspot.app.core.designsystem.layout.Layout
import com.sportspot.app.core.designsystem.theme.Spacing
import com.sportspot.app.core.model.LeagueDetail
import com.sportspot.app.core.model.LeagueFormat
import com.sportspot.app.core.model.LeagueMatch
import com.sportspot.app.core.model.LeagueTeam
import com.sportspot.app.core.model.MatchStage
import com.sportspot.app.feature.leagues.components.MatchCard
import com.sportspot.app.feature.leagues.components.TeamBadge
import com.sportspot.app.feature.leagues.components.roundTitle
import com.sportspot.app.feature.leagues.detail.FixtureFilter

/** Fixture list grouped by stage and round, with the upcoming / results filter on top. */
fun LazyListScope.fixtureItems(
    league: LeagueDetail,
    matches: List<LeagueMatch>,
    filter: FixtureFilter,
    knockoutRounds: Int,
    onFilter: (FixtureFilter) -> Unit,
    onMatchClick: (String) -> Unit,
) {
    item(key = "fixture-filter") {
        FlowRow(Modifier.padding(horizontal = Layout.gutter), horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            FixtureFilter.entries.forEach { option ->
                SelectableChip(
                    label = stringResource(
                        when (option) {
                            FixtureFilter.ALL -> R.string.fixtures_all
                            FixtureFilter.UPCOMING -> R.string.fixtures_upcoming
                            FixtureFilter.RESULTS -> R.string.fixtures_results
                        },
                    ),
                    selected = filter == option,
                    onClick = { onFilter(option) },
                )
            }
        }
    }
    if (matches.isEmpty()) {
        item(key = "fixtures-empty") {
            EmptyState(
                icon = Icons.Outlined.CalendarMonth,
                title = stringResource(if (filter == FixtureFilter.ALL) R.string.fixtures_empty_title else R.string.fixtures_none_title),
                message = stringResource(if (filter == FixtureFilter.ALL) R.string.fixtures_empty_message else R.string.fixtures_none_message),
            )
        }
        return
    }
    val custom = league.format == LeagueFormat.CUSTOM
    matches.groupBy { (it.stage == MatchStage.KNOCKOUT) to it.round }.forEach { (key, roundMatches) ->
        item(key = "round-${key.first}-${key.second}-${filter.name}") {
            Text(
                roundTitle(roundMatches.first(), knockoutRounds, custom),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(start = Layout.gutter, end = Layout.gutter, top = Spacing.sm),
            )
        }
        items(roundMatches, key = { it.id }) { match ->
            MatchCard(
                match = match,
                timezone = league.timezone,
                onClick = { onMatchClick(match.id) },
                caption = match.groupLabel?.let { stringResource(R.string.league_group, it) },
                modifier = Modifier.padding(horizontal = Layout.gutter),
            )
        }
    }
}

/** Teams of the league; the organizer also sees the captain's phone. */
@Composable
fun TeamsSection(league: LeagueDetail, onTeamClick: (String) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier.padding(horizontal = Layout.gutter), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        if (league.teams.isEmpty()) {
            EmptyState(
                icon = Icons.Outlined.Groups,
                title = stringResource(R.string.teams_empty_title),
                message = stringResource(if (league.isOrganizer) R.string.teams_empty_organizer else R.string.teams_empty_message),
            )
        }
        league.teams.forEach { team -> TeamRow(team, onClick = { onTeamClick(team.id) }) }
    }
}

@Composable
private fun TeamRow(team: LeagueTeam, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Row(Modifier.padding(Spacing.md), verticalAlignment = Alignment.CenterVertically) {
            TeamBadge(team.brief, size = 40.dp)
            Spacer(Modifier.width(Spacing.md))
            Column(Modifier.weight(1f)) {
                Text(team.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                val details = listOfNotNull(
                    team.groupLabel?.let { stringResource(R.string.league_group, it) },
                    pluralStringResource(R.plurals.team_players_count, team.playerCount, team.playerCount),
                    team.captainName?.let { stringResource(R.string.team_captain_short, it) },
                    team.contactPhone,
                )
                Text(
                    details.joinToString(" · "),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
