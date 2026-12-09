package com.sportspot.app.feature.leagues.match.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.components.status.StatusPill
import com.sportspot.app.core.designsystem.theme.Spacing
import com.sportspot.app.core.model.LineupPlayer
import com.sportspot.app.core.model.MatchEvent
import com.sportspot.app.core.model.MatchEventType
import com.sportspot.app.core.model.PlayerStatLine
import com.sportspot.app.core.model.TeamBrief
import com.sportspot.app.feature.leagues.components.EventIcon
import com.sportspot.app.feature.leagues.components.RedCardColor
import com.sportspot.app.feature.leagues.components.TeamBadge
import com.sportspot.app.feature.leagues.components.label
import com.sportspot.app.feature.leagues.components.statShort

@Composable
fun MatchSectionCard(title: String, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Text(
            title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(start = Spacing.lg, end = Spacing.lg, top = Spacing.md, bottom = Spacing.sm),
        )
        content()
        Spacer(Modifier.padding(bottom = Spacing.sm))
    }
}

/** Football timeline: home events on the left, away events on the right, in minute order. */
@Composable
fun EventsTimeline(events: List<MatchEvent>, homeTeamId: String?, modifier: Modifier = Modifier) {
    MatchSectionCard(stringResource(R.string.match_events), modifier) {
        events.forEach { event ->
            // An own goal is listed under the team it counted for.
            val forHome = (event.teamId == homeTeamId) != (event.type == MatchEventType.OWN_GOAL)
            Row(
                Modifier.fillMaxWidth().padding(horizontal = Spacing.lg, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (forHome) {
                    EventText(event, Modifier.weight(1f), TextAlign.End)
                    Spacer(Modifier.width(Spacing.sm))
                    EventIcon(event.type)
                    Minute(event.minute)
                    Spacer(Modifier.weight(1f))
                } else {
                    Spacer(Modifier.weight(1f))
                    Minute(event.minute)
                    EventIcon(event.type)
                    Spacer(Modifier.width(Spacing.sm))
                    EventText(event, Modifier.weight(1f), TextAlign.Start)
                }
            }
        }
    }
}

@Composable
private fun Minute(minute: Int?) {
    Text(
        minute?.let { "$it'" } ?: "",
        Modifier.width(40.dp),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
    )
}

@Composable
private fun EventText(event: MatchEvent, modifier: Modifier, align: TextAlign) {
    Column(modifier) {
        Text(
            event.playerName ?: event.type.label(),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            textAlign = align,
            modifier = Modifier.fillMaxWidth(),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        val sub = when {
            event.assistPlayerName != null -> stringResource(R.string.event_assist_by, event.assistPlayerName)
            event.type == MatchEventType.PENALTY_GOAL || event.type == MatchEventType.OWN_GOAL -> event.type.label()
            else -> null
        }
        sub?.let {
            Text(
                it,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = align,
                modifier = Modifier.fillMaxWidth(),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** Box score of one team: a row per player, a column per statistic. */
@Composable
fun BoxScore(team: TeamBrief?, lines: List<PlayerStatLine>, keys: List<String>, modifier: Modifier = Modifier) {
    MatchSectionCard(team?.name ?: stringResource(R.string.match_team_tbd), modifier) {
        val cell = Modifier.width(34.dp)
        Row(Modifier.fillMaxWidth().padding(horizontal = Spacing.lg), verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.match_player), Modifier.weight(1f), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            keys.forEach { key ->
                Text(statShort(key), cell, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
            }
        }
        HorizontalDivider(Modifier.padding(vertical = Spacing.xs), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
        lines.sortedByDescending { it.stats[keys.first()] ?: 0 }.forEach { line ->
            Row(Modifier.fillMaxWidth().padding(horizontal = Spacing.lg, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    listOfNotNull(line.number?.toString(), line.playerName).joinToString("  "),
                    Modifier.weight(1f),
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                keys.forEachIndexed { index, key ->
                    Text(
                        (line.stats[key] ?: 0).toString(),
                        cell,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = if (index == 0) FontWeight.Bold else FontWeight.Normal,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

/** Squads side by side; before kick-off, suspended players are flagged. */
@Composable
fun Lineups(
    home: TeamBrief?,
    away: TeamBrief?,
    homePlayers: List<LineupPlayer>,
    awayPlayers: List<LineupPlayer>,
    modifier: Modifier = Modifier,
) {
    MatchSectionCard(stringResource(R.string.match_squads), modifier) {
        Row(Modifier.fillMaxWidth().padding(horizontal = Spacing.lg), horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
            SquadColumn(home, homePlayers, Modifier.weight(1f))
            SquadColumn(away, awayPlayers, Modifier.weight(1f))
        }
    }
}

@Composable
private fun SquadColumn(team: TeamBrief?, players: List<LineupPlayer>, modifier: Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TeamBadge(team, size = 20.dp)
            Spacer(Modifier.width(Spacing.xs))
            Text(team?.name ?: stringResource(R.string.match_team_tbd), style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        if (players.isEmpty()) {
            Text(stringResource(R.string.match_no_squad), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        players.forEach { player ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    player.number?.toString() ?: "–",
                    Modifier.width(22.dp),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    player.name,
                    Modifier.weight(1f, fill = false),
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (player.suspended) {
                    Spacer(Modifier.width(Spacing.xs))
                    StatusPill(stringResource(R.string.player_suspended_short), RedCardColor)
                }
            }
        }
    }
}
