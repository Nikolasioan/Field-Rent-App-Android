package com.sportspot.app.feature.leagues.detail.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.theme.Spacing
import com.sportspot.app.core.model.Sport
import com.sportspot.app.core.model.StandingGroup
import com.sportspot.app.core.model.StandingRow
import com.sportspot.app.feature.leagues.components.FormGuide
import com.sportspot.app.feature.leagues.components.TeamBadge

/** [optional] columns (won, drawn, lost) are the first to go when the team name would get too narrow. */
private data class TableColumn(
    val header: String,
    val width: Dp,
    val bold: Boolean = false,
    val optional: Boolean = false,
    val value: (StandingRow) -> String,
)

private fun signed(value: Int): String = if (value > 0) "+$value" else value.toString()

@Composable
private fun columnsFor(sport: Sport): List<TableColumn> {
    val played = TableColumn(stringResource(R.string.table_played), 28.dp) { it.played.toString() }
    val won = TableColumn(stringResource(R.string.table_won), 28.dp, optional = true) { it.won.toString() }
    val drawn = TableColumn(stringResource(R.string.table_drawn), 28.dp, optional = true) { it.drawn.toString() }
    val lost = TableColumn(stringResource(R.string.table_lost), 28.dp, optional = true) { it.lost.toString() }
    val points = TableColumn(stringResource(R.string.table_points), 36.dp, bold = true) { it.points.toString() }
    return when (sport) {
        Sport.FOOTBALL -> listOf(played, won, drawn, lost, TableColumn(stringResource(R.string.table_goal_diff), 36.dp) { signed(it.diff) }, points)
        Sport.BASKETBALL -> listOf(played, won, lost, TableColumn(stringResource(R.string.table_diff), 44.dp) { signed(it.diff) }, points)
        Sport.VOLLEYBALL -> listOf(
            played, won, lost,
            TableColumn(stringResource(R.string.table_sets), 44.dp) { "${it.setsWon ?: it.scored}:${it.setsLost ?: it.conceded}" },
            points,
        )
        Sport.TENNIS, Sport.PADEL -> listOf(
            played, won, lost,
            TableColumn(stringResource(R.string.table_sets), 40.dp) { signed((it.setsWon ?: 0) - (it.setsLost ?: 0)) },
            TableColumn(stringResource(R.string.table_games), 44.dp) { signed((it.gamesWon ?: 0) - (it.gamesLost ?: 0)) },
            points,
        )
    }
}

/** League or group table with the sport's own columns; qualifying places are marked on the left. */
@Composable
fun StandingsTable(
    group: StandingGroup,
    sport: Sport,
    onTeamClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val allColumns = columnsFor(sport)
    val fontScale = LocalDensity.current.fontScale
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        BoxWithConstraints {
            val columns = fittingColumns(allColumns, maxWidth, fontScale)
            // On small phones with large text the crest takes room the team's name needs.
            val compact = maxWidth / fontScale.coerceAtLeast(1f) < 300.dp
            Column {
                group.label?.let {
                    Text(
                        stringResource(R.string.league_group, it),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(start = Spacing.lg, top = Spacing.md, end = Spacing.lg),
                    )
                }
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = Spacing.md, vertical = Spacing.sm),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("#", Modifier.width(28.dp), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
                    Text(
                        stringResource(R.string.table_team),
                        Modifier.weight(1f),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    columns.forEach { column ->
                        Text(
                            column.header,
                            Modifier.width(column.width),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                        )
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                group.rows.forEachIndexed { index, row ->
                    StandingLine(row, columns, compact, onClick = { onTeamClick(row.team.id) })
                    if (index < group.rows.lastIndex) {
                        HorizontalDivider(Modifier.padding(start = 64.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                    }
                }
                if (group.rows.any { it.qualifies }) {
                    Row(Modifier.padding(Spacing.md), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.width(4.dp).height(14.dp).background(MaterialTheme.colorScheme.primary))
                        Spacer(Modifier.width(Spacing.sm))
                        Text(stringResource(R.string.table_qualifies), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

/** Space a row needs besides the stat columns: marker, position, badge, gaps and paddings. */
private val RowChrome = 90.dp
private val MinTeamNameWidth = 96.dp

/**
 * Number columns grow with the font size; on narrow cards (small phones, large text) the optional
 * columns are dropped, from the right, until the team name keeps a readable width.
 */
private fun fittingColumns(columns: List<TableColumn>, width: Dp, fontScale: Float): List<TableColumn> {
    val scale = fontScale.coerceIn(1f, 1.6f)
    var shown = columns.map { it.copy(width = it.width * scale) }
    fun fits() = RowChrome + MinTeamNameWidth * scale + shown.fold(0.dp) { sum, column -> sum + column.width } <= width
    while (!fits()) {
        val drop = shown.lastOrNull { it.optional } ?: break
        shown = shown - drop
    }
    return shown
}

@Composable
private fun StandingLine(row: StandingRow, columns: List<TableColumn>, compact: Boolean, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .width(4.dp)
                .fillMaxHeight()
                .background(if (row.qualifies) MaterialTheme.colorScheme.primary else Color.Transparent),
        )
        Row(Modifier.weight(1f).padding(start = Spacing.sm, end = Spacing.md, top = Spacing.sm, bottom = Spacing.sm), verticalAlignment = Alignment.CenterVertically) {
            Text(
                row.position.toString(),
                Modifier.width(24.dp),
                style = MaterialTheme.typography.labelLarge,
                textAlign = TextAlign.Center,
            )
            if (!compact) {
                TeamBadge(row.team, size = 26.dp)
                Spacer(Modifier.width(Spacing.sm))
            }
            Column(Modifier.weight(1f)) {
                // Two lines before cutting: "Psychiko Rovers" reads better wrapped than as "Psyc…".
                Text(row.team.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                if (row.form.isNotEmpty()) {
                    FormGuide(row.form, size = 8.dp, showLetters = false, modifier = Modifier.padding(top = 3.dp))
                }
            }
            columns.forEach { column ->
                Text(
                    column.value(row),
                    Modifier.width(column.width),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = if (column.bold) FontWeight.Bold else FontWeight.Normal,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                )
            }
        }
    }
}
