package com.sportspot.app.feature.leagues.result.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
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
import com.sportspot.app.core.model.LineupPlayer
import com.sportspot.app.core.model.TeamBrief
import com.sportspot.app.feature.leagues.components.TeamBadge
import com.sportspot.app.feature.leagues.components.statShort

/** Optional box score for one team: a small number field per statistic for every player. */
@Composable
fun PlayerStatsEditor(
    team: TeamBrief?,
    players: List<LineupPlayer>,
    keys: List<String>,
    values: Map<String, Map<String, String>>,
    onChange: (playerId: String, key: String, value: String) -> Unit,
) {
    var expanded by rememberSaveable(team?.id) { mutableStateOf(values.keys.any { id -> players.any { it.id == id } }) }
    FormCard(stringResource(R.string.result_box_score, team?.name.orEmpty()), subtitle = stringResource(R.string.result_box_score_hint)) {
        Row(
            Modifier.fillMaxWidth().clickable { expanded = !expanded }.padding(vertical = Spacing.xs),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TeamBadge(team, size = 24.dp)
            Spacer(Modifier.width(Spacing.sm))
            Text(
                stringResource(if (expanded) R.string.result_hide_players else R.string.result_show_players, players.size),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f),
            )
            Icon(if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore, null)
        }
        AnimatedVisibility(expanded) {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                if (players.isEmpty()) {
                    Text(stringResource(R.string.result_no_roster), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                players.forEach { player ->
                    Text(
                        listOfNotNull(player.number?.toString(), player.name).joinToString("  "),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                        keys.forEach { key ->
                            OutlinedTextField(
                                value = values[player.id]?.get(key).orEmpty(),
                                onValueChange = { onChange(player.id, key, it) },
                                label = { Text(statShort(key), maxLines = 1) },
                                singleLine = true,
                                textStyle = LocalTextStyle.current.copy(textAlign = TextAlign.Center),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
        }
    }
}
