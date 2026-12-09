package com.sportspot.app.feature.leagues.team.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.components.status.StatusPill
import com.sportspot.app.core.designsystem.theme.Spacing
import com.sportspot.app.core.model.LeaguePlayer
import com.sportspot.app.core.model.Sport
import com.sportspot.app.feature.leagues.components.RedCardColor
import com.sportspot.app.feature.leagues.components.YellowCardColor
import java.util.Locale

/** Number, name and position, with the season line that matters in this sport. */
@Composable
fun PlayerRow(player: LeaguePlayer, sport: Sport, teamColor: Color, onClick: (() -> Unit)?) {
    Row(
        Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = Spacing.lg, vertical = Spacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(36.dp).background(teamColor.copy(alpha = 0.15f), CircleShape), contentAlignment = Alignment.Center) {
            Text(player.number?.toString() ?: "–", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.width(Spacing.md))
        Column(Modifier.weight(1f)) {
            Text(player.name, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            val line = seasonLine(player, sport)
            val details = listOfNotNull(player.position, line).joinToString(" · ")
            if (details.isNotEmpty()) {
                Text(details, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.xs), verticalAlignment = Alignment.CenterVertically) {
            if (sport == Sport.FOOTBALL) {
                if (player.yellowCards > 0) CardCount(YellowCardColor, player.yellowCards)
                if (player.redCards > 0) CardCount(RedCardColor, player.redCards)
            }
            if (player.suspendedMatches > 0) {
                StatusPill(pluralStringResource(R.plurals.player_suspended, player.suspendedMatches, player.suspendedMatches), RedCardColor)
            }
        }
    }
}

@Composable
private fun seasonLine(player: LeaguePlayer, sport: Sport): String? {
    if (player.appearances == 0) return null
    val s = player.stats
    return when (sport) {
        Sport.FOOTBALL -> stringResource(R.string.player_line_football, s["goals"] ?: 0, s["assists"] ?: 0, player.appearances)
        Sport.BASKETBALL -> stringResource(
            R.string.player_line_basketball,
            perGame(s["points"], player.appearances),
            perGame(s["rebounds"], player.appearances),
            perGame(s["assists"], player.appearances),
        )
        Sport.VOLLEYBALL -> stringResource(R.string.player_line_volleyball, s["points"] ?: 0, s["aces"] ?: 0, s["blocks"] ?: 0)
        Sport.TENNIS, Sport.PADEL -> null
    }
}

private fun perGame(total: Int?, games: Int): String =
    String.format(Locale.getDefault(), "%.1f", (total ?: 0).toDouble() / games.coerceAtLeast(1))

@Composable
private fun CardCount(color: Color, count: Int) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(width = 10.dp, height = 14.dp).background(color, MaterialTheme.shapes.extraSmall))
        Spacer(Modifier.width(2.dp))
        Text(count.toString(), style = MaterialTheme.typography.labelMedium)
    }
}
