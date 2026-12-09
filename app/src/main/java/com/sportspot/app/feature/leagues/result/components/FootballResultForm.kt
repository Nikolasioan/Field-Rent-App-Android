package com.sportspot.app.feature.leagues.result.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import com.sportspot.app.core.model.MatchEventType
import com.sportspot.app.core.model.Side
import com.sportspot.app.core.model.TeamBrief
import com.sportspot.app.feature.leagues.components.EventIcon
import com.sportspot.app.feature.leagues.components.TeamBadge
import com.sportspot.app.feature.leagues.components.label
import com.sportspot.app.feature.leagues.result.EventDraft
import com.sportspot.app.feature.leagues.result.ResultForm

/** Final score, the shoot-out when a knockout match is level, and goals, assists and cards. */
@Composable
fun FootballResultForm(
    match: MatchDetail,
    form: ResultForm,
    needsPenalties: Boolean,
    onScore: (Side, Int) -> Unit,
    onPenalties: (Side, Int) -> Unit,
    onAddEvent: (MatchEventType, Side) -> Unit,
    onEditEvent: (EventDraft) -> Unit,
    onDeleteEvent: (EventDraft) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
        FormCard(stringResource(R.string.result_final_score)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ScorePicker(match.homeTeam, form.homeScore, { onScore(Side.HOME, it) }, Modifier.weight(1f))
                Text("–", style = MaterialTheme.typography.headlineMedium, modifier = Modifier.padding(horizontal = Spacing.sm))
                ScorePicker(match.awayTeam, form.awayScore, { onScore(Side.AWAY, it) }, Modifier.weight(1f))
            }
        }
        if (needsPenalties) {
            FormCard(stringResource(R.string.result_penalties), subtitle = stringResource(R.string.result_penalties_hint)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ScorePicker(match.homeTeam, form.penaltiesHome, { onPenalties(Side.HOME, it) }, Modifier.weight(1f), compact = true)
                    Text("–", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(horizontal = Spacing.sm))
                    ScorePicker(match.awayTeam, form.penaltiesAway, { onPenalties(Side.AWAY, it) }, Modifier.weight(1f), compact = true)
                }
            }
        }
        FormCard(stringResource(R.string.match_events), subtitle = stringResource(R.string.result_events_hint)) {
            listOf(Side.HOME to match.homeTeam, Side.AWAY to match.awayTeam).forEach { (side, team) ->
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = Spacing.xs)) {
                    TeamBadge(team, size = 20.dp)
                    Spacer(Modifier.width(Spacing.xs))
                    Text(team?.name.orEmpty(), style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    listOf(MatchEventType.GOAL, MatchEventType.YELLOW_CARD, MatchEventType.RED_CARD).forEach { type ->
                        AssistChip(
                            onClick = { onAddEvent(type, side) },
                            label = { Text(type.label()) },
                            leadingIcon = { EventIcon(type, size = 16.dp) },
                        )
                    }
                }
            }
            if (form.events.isNotEmpty()) {
                Spacer(Modifier.padding(top = Spacing.xs))
                form.events.forEach { event ->
                    EventLine(event, match, onClick = { onEditEvent(event) }, onDelete = { onDeleteEvent(event) })
                }
            }
        }
    }
}

@Composable
fun FormCard(title: String, subtitle: String? = null, content: @Composable () -> Unit) {
    Card(
        Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Column(Modifier.padding(Spacing.lg), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            subtitle?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
            content()
        }
    }
}

@Composable
private fun ScorePicker(team: TeamBrief?, value: Int, onChange: (Int) -> Unit, modifier: Modifier, compact: Boolean = false) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
        if (!compact) {
            TeamBadge(team, size = 40.dp)
            Text(team?.name.orEmpty(), style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            FilledTonalIconButton(onClick = { onChange(value - 1) }, enabled = value > 0) {
                Icon(Icons.Filled.Remove, stringResource(R.string.cd_decrease))
            }
            Text(
                value.toString(),
                style = if (compact) MaterialTheme.typography.headlineSmall else MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.width(if (compact) 40.dp else 56.dp),
            )
            FilledTonalIconButton(onClick = { onChange(value + 1) }) {
                Icon(Icons.Filled.Add, stringResource(R.string.cd_increase))
            }
        }
    }
}

@Composable
private fun EventLine(event: EventDraft, match: MatchDetail, onClick: () -> Unit, onDelete: () -> Unit) {
    val roster = if (event.side == Side.HOME) match.homePlayers else match.awayPlayers
    val team = if (event.side == Side.HOME) match.homeTeam else match.awayTeam
    val player = roster.firstOrNull { it.id == event.playerId }?.name ?: stringResource(R.string.result_unknown_player)
    val assist = roster.firstOrNull { it.id == event.assistId }?.name
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = Spacing.xs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            event.minute.takeIf { it.isNotBlank() }?.let { "$it'" } ?: "–",
            Modifier.width(36.dp),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        EventIcon(event.type)
        Spacer(Modifier.width(Spacing.sm))
        Column(Modifier.weight(1f)) {
            Text(player, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(
                listOfNotNull(event.type.label(), team?.name, assist?.let { stringResource(R.string.event_assist_by, it) }).joinToString(" · "),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        IconButton(onClick = onDelete) { Icon(Icons.Outlined.Close, stringResource(R.string.action_delete)) }
    }
}
