package com.sportspot.app.feature.leagues.detail.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.layout.Layout
import com.sportspot.app.core.designsystem.theme.Spacing
import com.sportspot.app.core.designsystem.theme.StarColor
import com.sportspot.app.core.model.LeagueMatch
import com.sportspot.app.core.model.TeamBrief
import com.sportspot.app.feature.leagues.components.TeamBadge
import com.sportspot.app.feature.leagues.components.kickoffText
import com.sportspot.app.feature.leagues.components.knockoutRoundTitle

private val SlotHeight = 88.dp
private val ColumnWidth = 196.dp

/**
 * Knockout bracket: one column per round, each match centred between the two matches feeding it.
 * Byes leave an empty slot so the tree stays aligned.
 */
@Composable
fun BracketView(matches: List<LeagueMatch>, timezone: String, onMatchClick: (String) -> Unit, modifier: Modifier = Modifier) {
    val rounds = matches.maxOfOrNull { it.round } ?: return
    val firstRoundSlots = 1 shl (rounds - 1)
    val champion = matches.firstOrNull { it.round == rounds && it.isPlayed }?.let { final ->
        listOfNotNull(final.homeTeam, final.awayTeam).firstOrNull { it.id == final.winnerTeamId }
    }
    Column(modifier.fillMaxWidth()) {
        champion?.let { ChampionBanner(it) }
        Row(
            Modifier
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = Layout.gutter),
            horizontalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            for (round in 1..rounds) {
                val slots = 1 shl (rounds - round)
                val byIndex = matches.filter { it.round == round }.associateBy { it.bracketIndex ?: 0 }
                Column(Modifier.width(ColumnWidth)) {
                    Text(
                        knockoutRoundTitle(round, rounds),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(bottom = Spacing.sm),
                    )
                    val slotHeight = SlotHeight * (firstRoundSlots / slots)
                    for (index in 0 until slots) {
                        Box(Modifier.height(slotHeight).fillMaxWidth(), contentAlignment = Alignment.Center) {
                            byIndex[index]?.let { match -> BracketMatch(match, timezone, onClick = { onMatchClick(match.id) }) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChampionBanner(team: TeamBrief) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = Layout.gutter, vertical = Spacing.sm),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = StarColor.copy(alpha = 0.16f)),
    ) {
        Row(Modifier.padding(Spacing.lg), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = StarColor, modifier = Modifier.padding(end = Spacing.md))
            TeamBadge(team, size = 36.dp)
            Spacer(Modifier.width(Spacing.md))
            Column {
                Text(stringResource(R.string.league_champion), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(team.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun BracketMatch(match: LeagueMatch, timezone: String, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
    ) {
        BracketTeam(match.homeTeam, match.homeScore, match)
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
        BracketTeam(match.awayTeam, match.awayScore, match)
        if (!match.isPlayed) {
            kickoffText(match.scheduledAt, timezone)?.let {
                Text(
                    it,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = Spacing.sm, bottom = Spacing.xs),
                )
            }
        } else {
            match.score.penalties?.let {
                Text(
                    stringResource(R.string.match_penalties_short, it.first, it.second),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = Spacing.sm, bottom = Spacing.xs),
                )
            }
        }
    }
}

@Composable
private fun BracketTeam(team: TeamBrief?, score: Int?, match: LeagueMatch) {
    val winner = match.isPlayed && team != null && team.id == match.winnerTeamId
    Row(Modifier.padding(horizontal = Spacing.sm, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        TeamBadge(team, size = 20.dp)
        Spacer(Modifier.width(6.dp))
        Text(
            team?.name ?: stringResource(R.string.match_team_tbd),
            style = MaterialTheme.typography.bodySmall,
            fontWeight = if (winner) FontWeight.Bold else FontWeight.Normal,
            color = if (team == null) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        if (match.isPlayed && score != null) {
            Text(score.toString(), style = MaterialTheme.typography.bodySmall, fontWeight = if (winner) FontWeight.Bold else FontWeight.Normal)
        }
    }
}
