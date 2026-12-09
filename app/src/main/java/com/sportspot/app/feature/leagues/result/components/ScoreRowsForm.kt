package com.sportspot.app.feature.leagues.result.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.theme.Spacing
import com.sportspot.app.core.model.MatchDetail
import com.sportspot.app.core.model.Side
import com.sportspot.app.core.model.Sport
import com.sportspot.app.feature.leagues.components.TeamBadge
import com.sportspot.app.feature.leagues.result.ResultEntryUiState

/**
 * Basketball periods or volleyball / tennis / padel sets: one row per period or set with both
 * scores, the running total (or sets won) and buttons for overtime or another set.
 */
@Composable
fun ScoreRowsForm(
    state: ResultEntryUiState,
    match: MatchDetail,
    onRow: (Int, Side, String) -> Unit,
    onAdd: () -> Unit,
    onRemove: () -> Unit,
) {
    val basketball = match.sport == Sport.BASKETBALL
    val rules = state.rules
    val rows = state.form.rows
    FormCard(
        title = stringResource(if (basketball) R.string.result_periods else R.string.result_sets),
        subtitle = stringResource(
            when (match.sport) {
                Sport.BASKETBALL -> R.string.result_periods_hint
                Sport.VOLLEYBALL -> R.string.result_sets_volleyball_hint
                else -> if (rules.superTiebreak) R.string.result_sets_racket_stb_hint else R.string.result_sets_racket_hint
            },
        ),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Spacer(Modifier.width(56.dp))
            listOf(match.homeTeam, match.awayTeam).forEach { team ->
                Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                    TeamBadge(team, size = 20.dp)
                    Spacer(Modifier.width(Spacing.xs))
                    Text(team?.name.orEmpty(), style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
        rows.forEachIndexed { index, row ->
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                Text(
                    rowLabel(match.sport, index, rules.regulationPeriods, rules.superTiebreak && !basketball && index == rules.maxSets - 1),
                    Modifier.width(48.dp),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                ScoreField(row.home, { onRow(index, Side.HOME, it) }, Modifier.weight(1f))
                ScoreField(row.away, { onRow(index, Side.AWAY, it) }, Modifier.weight(1f))
            }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
        val (home, away) = if (basketball) state.rowTotals else state.setsWon
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                stringResource(if (basketball) R.string.result_total else R.string.result_sets_won),
                Modifier.width(56.dp),
                style = MaterialTheme.typography.labelLarge,
            )
            listOf(home, away).forEach { value ->
                Text(
                    value.toString(),
                    Modifier.weight(1f),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                )
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            val minimum = if (basketball) rules.regulationPeriods else 1
            if (rows.size > minimum) {
                TextButton(onClick = onRemove) {
                    Icon(Icons.Outlined.Remove, null)
                    Text(stringResource(if (basketball) R.string.result_remove_overtime else R.string.result_remove_set))
                }
            }
            val canAdd = if (basketball) state.canAddOvertime else state.canAddSet
            if (canAdd) {
                TextButton(onClick = onAdd) {
                    Icon(Icons.Outlined.Add, null)
                    Text(stringResource(if (basketball) R.string.result_add_overtime else R.string.result_add_set))
                }
            }
        }
    }
}

@Composable
private fun rowLabel(sport: Sport, index: Int, regulation: Int, superTiebreak: Boolean): String = when {
    sport == Sport.BASKETBALL && index < regulation ->
        stringResource(if (regulation == 2) R.string.match_half_short else R.string.match_quarter_short, index + 1)
    sport == Sport.BASKETBALL -> stringResource(R.string.match_overtime_short, index - regulation + 1)
    superTiebreak -> stringResource(R.string.match_super_tiebreak_short)
    else -> stringResource(R.string.match_set_short, index + 1)
}

@Composable
fun ScoreField(value: String, onChange: (String) -> Unit, modifier: Modifier = Modifier) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        modifier = modifier,
        singleLine = true,
        textStyle = LocalTextStyle.current.copy(textAlign = TextAlign.Center, fontWeight = FontWeight.SemiBold),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
        shape = MaterialTheme.shapes.medium,
    )
}
