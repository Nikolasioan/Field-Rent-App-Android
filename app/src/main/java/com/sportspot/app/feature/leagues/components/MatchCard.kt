package com.sportspot.app.feature.leagues.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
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
import com.sportspot.app.core.designsystem.theme.Spacing
import com.sportspot.app.core.model.LeagueMatch
import com.sportspot.app.core.model.MatchStatus
import com.sportspot.app.core.model.TeamBrief
import com.sportspot.app.core.util.Formatters

/** Kick-off as "Sat 10 Jan · 20:00" in the league's time zone, or null when not scheduled yet. */
fun kickoffText(iso: String?, zone: String): String? = iso?.let {
    runCatching {
        val time = Formatters.zoned(it, zone)
        "${Formatters.day(time)} · ${Formatters.time(time)}"
    }.getOrNull()
}

/** "25-20 · 20-25 · 15-13" for set sports, null otherwise. */
fun setsLine(match: LeagueMatch): String? =
    match.score.sets.takeIf { it.isNotEmpty() && match.score.walkover == null }?.joinToString(" · ") { "${it.first}-${it.second}" }

/**
 * Fixture or result: both teams on their own line with the score (or kick-off time) beside them,
 * the winner in bold. Used in fixture lists, team pages and venue pages.
 */
@Composable
fun MatchCard(
    match: LeagueMatch,
    timezone: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    caption: String? = null,
) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Row(Modifier.padding(horizontal = Spacing.lg, vertical = Spacing.md), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                TeamLine(match.homeTeam, match.homeScore, match)
                TeamLine(match.awayTeam, match.awayScore, match)
            }
            if (!match.isPlayed) {
                Spacer(Modifier.width(Spacing.md))
                Column(horizontalAlignment = Alignment.End, modifier = Modifier.widthIn(min = 64.dp)) {
                    when (match.status) {
                        MatchStatus.POSTPONED, MatchStatus.CANCELLED -> MatchStatusPill(match.status)
                        else -> {
                            val time = match.scheduledAt?.let { runCatching { Formatters.zoned(it, timezone) }.getOrNull() }
                            if (time != null) {
                                Text(Formatters.time(time), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                                Text(Formatters.day(time), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            } else {
                                Text(
                                    stringResource(R.string.match_time_tbd),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.End,
                                )
                            }
                        }
                    }
                }
            }
        }
        val footer = listOfNotNull(
            caption,
            match.score.penalties?.let { stringResource(R.string.match_penalties_short, it.first, it.second) },
            match.score.walkover?.let { stringResource(R.string.match_walkover) },
            setsLine(match),
            match.fieldName ?: match.location,
        )
        if (footer.isNotEmpty()) {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            Text(
                footer.joinToString("  •  "),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = Spacing.lg, vertical = Spacing.sm),
            )
        }
    }
}

@Composable
private fun TeamLine(team: TeamBrief?, score: Int?, match: LeagueMatch) {
    val won = match.isPlayed && team != null && match.winnerTeamId == team.id
    val lost = match.isPlayed && match.winnerTeamId != null && !won
    Row(verticalAlignment = Alignment.CenterVertically) {
        TeamBadge(team, size = 24.dp)
        Spacer(Modifier.width(Spacing.sm))
        Text(
            team?.name ?: stringResource(R.string.match_team_tbd),
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = if (won) FontWeight.Bold else FontWeight.Normal,
            color = if (team == null || lost) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        if (match.isPlayed && score != null) {
            Text(
                score.toString(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = if (won) FontWeight.Bold else FontWeight.Medium,
                color = if (lost) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}
