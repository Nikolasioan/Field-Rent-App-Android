package com.sportspot.app.feature.leagues.detail.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.Functions
import androidx.compose.material.icons.outlined.SportsScore
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.components.stat.StatCard
import com.sportspot.app.core.designsystem.components.state.EmptyState
import com.sportspot.app.core.designsystem.layout.Layout
import com.sportspot.app.core.designsystem.theme.Spacing
import com.sportspot.app.core.model.LeaderCategory
import com.sportspot.app.core.model.LeagueStats
import com.sportspot.app.core.model.Sport
import com.sportspot.app.feature.leagues.components.RedCardColor
import com.sportspot.app.feature.leagues.components.TeamBadge
import com.sportspot.app.feature.leagues.components.statLabel
import java.util.Locale

private const val LEADERS_SHOWN = 5

/** League totals, leaderboards per statistic and (football) players serving a suspension. */
@Composable
fun StatsSection(stats: LeagueStats, onTeamClick: (String) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier.padding(horizontal = Layout.gutter), verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
        val scoredLabel = stringResource(
            when (stats.sport) {
                Sport.FOOTBALL -> R.string.stats_total_goals
                Sport.BASKETBALL -> R.string.stats_total_points
                else -> R.string.stats_total_sets
            },
        )
        // Same height side by side, whatever the captions.
        Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
            StatCard(
                label = stringResource(R.string.stats_matches_played),
                value = stats.matchesPlayed.toString(),
                icon = Icons.Outlined.SportsScore,
                modifier = Modifier.weight(1f).fillMaxHeight(),
            )
            StatCard(
                label = scoredLabel,
                value = stats.totalScored.toString(),
                icon = Icons.Outlined.Functions,
                modifier = Modifier.weight(1f).fillMaxHeight(),
                caption = stringResource(R.string.stats_per_match, String.format(Locale.getDefault(), "%.1f", stats.averagePerMatch)),
            )
        }
        val withEntries = stats.categories.filter { it.entries.isNotEmpty() }
        if (withEntries.isEmpty()) {
            EmptyState(
                icon = Icons.Outlined.BarChart,
                title = stringResource(R.string.stats_empty_title),
                message = stringResource(
                    if (stats.sport == Sport.TENNIS || stats.sport == Sport.PADEL) R.string.stats_empty_racket else R.string.stats_empty_message,
                ),
            )
        }
        withEntries.forEach { category -> LeaderCard(category, onTeamClick) }
        if (stats.suspended.isNotEmpty()) {
            SectionCard(title = stringResource(R.string.stats_suspended), icon = Icons.Outlined.Block) {
                stats.suspended.forEach { s ->
                    Row(
                        Modifier.fillMaxWidth().clickable { onTeamClick(s.team.id) }.padding(horizontal = Spacing.lg, vertical = Spacing.sm),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        TeamBadge(s.team, size = 24.dp)
                        Spacer(Modifier.width(Spacing.sm))
                        Column(Modifier.weight(1f)) {
                            Text(s.playerName, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                            Text(s.team.name, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(
                            pluralStringResource(R.plurals.stats_matches_ban, s.matches, s.matches),
                            style = MaterialTheme.typography.labelMedium,
                            color = RedCardColor,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionCard(title: String, icon: ImageVector, content: @Composable () -> Unit) {
    Card(
        Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Row(Modifier.padding(start = Spacing.lg, end = Spacing.lg, top = Spacing.md, bottom = Spacing.xs), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(Spacing.sm))
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        }
        content()
        Spacer(Modifier.padding(bottom = Spacing.sm))
    }
}

@Composable
private fun LeaderCard(category: LeaderCategory, onTeamClick: (String) -> Unit) {
    val perGame = category.entries.any { it.perGame != null }
    SectionCard(title = statLabel(category.key), icon = Icons.Outlined.BarChart) {
        if (perGame) {
            Row(Modifier.fillMaxWidth().padding(horizontal = Spacing.lg)) {
                Spacer(Modifier.weight(1f))
                Text(stringResource(R.string.stats_total), Modifier.width(48.dp), style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.End, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(stringResource(R.string.stats_avg), Modifier.width(48.dp), style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.End, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        category.entries.take(LEADERS_SHOWN).forEachIndexed { index, entry ->
            Row(
                Modifier.fillMaxWidth().clickable { onTeamClick(entry.team.id) }.padding(horizontal = Spacing.lg, vertical = Spacing.sm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    "${index + 1}",
                    Modifier.width(20.dp),
                    style = MaterialTheme.typography.labelLarge,
                    color = if (index == 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                )
                TeamBadge(entry.team, size = 24.dp)
                Spacer(Modifier.width(Spacing.sm))
                Column(Modifier.weight(1f)) {
                    Text(entry.playerName, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(
                        "${entry.team.name} · ${pluralStringResource(R.plurals.stats_games, entry.games, entry.games)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Text(
                    entry.value.toString(),
                    Modifier.width(48.dp),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.End,
                )
                if (perGame) {
                    Text(
                        entry.perGame?.let { String.format(Locale.getDefault(), "%.1f", it) } ?: "–",
                        Modifier.width(48.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.End,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}
