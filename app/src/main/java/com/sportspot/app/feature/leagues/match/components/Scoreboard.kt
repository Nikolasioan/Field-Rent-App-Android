package com.sportspot.app.feature.leagues.match.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import com.sportspot.app.core.model.MatchDetail
import com.sportspot.app.core.model.MatchStatus
import com.sportspot.app.core.model.Side
import com.sportspot.app.core.model.TeamBrief
import com.sportspot.app.core.util.Formatters
import com.sportspot.app.feature.leagues.components.MatchStatusPill
import com.sportspot.app.feature.leagues.components.TeamBadge
import com.sportspot.app.feature.leagues.components.teamInitials

/** Both crests, the score (or kick-off time) and the sport's breakdown: periods, sets or penalties. */
@Composable
fun Scoreboard(match: MatchDetail, onTeamClick: (String) -> Unit, modifier: Modifier = Modifier) {
    val played = match.status == MatchStatus.COMPLETED && match.homeScore != null && match.awayScore != null
    val score = match.match.score
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Column(Modifier.padding(Spacing.lg), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            MatchStatusPill(match.status)
            Row(verticalAlignment = Alignment.CenterVertically) {
                TeamColumn(match.homeTeam, match.winnerTeamId, onTeamClick, Modifier.weight(1f))
                // Wide enough for three-digit basketball scores; the team columns give way.
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.widthIn(min = 120.dp).padding(horizontal = Spacing.sm),
                ) {
                    if (played) {
                        Text(
                            "${match.homeScore}  –  ${match.awayScore}",
                            style = MaterialTheme.typography.displaySmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false,
                        )
                        score.penalties?.let {
                            Text(stringResource(R.string.match_penalties_long, it.first, it.second), style = MaterialTheme.typography.labelMedium)
                        }
                        score.walkover?.let {
                            Text(stringResource(R.string.match_walkover), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    } else {
                        val time = match.scheduledAt?.let { runCatching { Formatters.zoned(it, match.timezone) }.getOrNull() }
                        Text(
                            time?.let(Formatters::time) ?: stringResource(R.string.match_vs),
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                        time?.let { Text(Formatters.day(it), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                    }
                }
                TeamColumn(match.awayTeam, match.winnerTeamId, onTeamClick, Modifier.weight(1f))
            }
            if (played && score.walkover == null) {
                val columns = when {
                    score.periods.isNotEmpty() -> score.periods.mapIndexed { i, p -> periodLabel(i, score.regulationPeriods) to p }
                    score.sets.isNotEmpty() -> score.sets.mapIndexed { i, p ->
                        val tiebreak = score.superTiebreak && i == score.sets.lastIndex
                        (if (tiebreak) stringResource(R.string.match_super_tiebreak_short) else stringResource(R.string.match_set_short, i + 1)) to p
                    }
                    else -> emptyList()
                }
                if (columns.isNotEmpty()) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    Breakdown(match.homeTeam, match.awayTeam, columns)
                }
            }
        }
    }
}

@Composable
private fun periodLabel(index: Int, regulation: Int): String =
    if (index < regulation) {
        stringResource(if (regulation == 2) R.string.match_half_short else R.string.match_quarter_short, index + 1)
    } else {
        stringResource(R.string.match_overtime_short, index - regulation + 1)
    }

@Composable
private fun TeamColumn(team: TeamBrief?, winnerId: String?, onTeamClick: (String) -> Unit, modifier: Modifier) {
    Column(
        modifier.then(if (team != null) Modifier.clickable { onTeamClick(team.id) } else Modifier),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.xs),
    ) {
        TeamBadge(team, size = 56.dp)
        Text(
            team?.name ?: stringResource(R.string.match_team_tbd),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = if (team != null && team.id == winnerId) FontWeight.Bold else FontWeight.Medium,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** Small grid: one column per period or set, one row per team. */
@Composable
private fun Breakdown(home: TeamBrief?, away: TeamBrief?, columns: List<Pair<String, Pair<Int, Int>>>) {
    val cell = Modifier.width(36.dp)
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("", Modifier.weight(1f))
            columns.forEach { (label, _) ->
                Text(label, cell, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
            }
        }
        listOf(Side.HOME to home, Side.AWAY to away).forEach { (side, team) ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(team?.let(::teamInitials) ?: "?", Modifier.weight(1f), style = MaterialTheme.typography.labelLarge)
                columns.forEach { (_, pair) ->
                    val mine = if (side == Side.HOME) pair.first else pair.second
                    val theirs = if (side == Side.HOME) pair.second else pair.first
                    Text(
                        mine.toString(),
                        cell,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = if (mine > theirs) FontWeight.Bold else FontWeight.Normal,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}
