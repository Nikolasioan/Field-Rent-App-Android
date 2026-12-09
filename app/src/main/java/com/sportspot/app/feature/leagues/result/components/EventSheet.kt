package com.sportspot.app.feature.leagues.result.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.components.button.PrimaryButton
import com.sportspot.app.core.designsystem.components.sheet.AppBottomSheet
import com.sportspot.app.core.designsystem.components.textfield.AppTextField
import com.sportspot.app.core.designsystem.layout.Layout
import com.sportspot.app.core.designsystem.theme.Spacing
import com.sportspot.app.core.model.LineupPlayer
import com.sportspot.app.core.model.MatchDetail
import com.sportspot.app.core.model.MatchEventType
import com.sportspot.app.core.model.Side
import com.sportspot.app.feature.leagues.components.EventIcon
import com.sportspot.app.feature.leagues.components.label
import com.sportspot.app.feature.leagues.result.EventDraft

/** Add or edit one football event: what happened, to whom, who assisted and when. */
@Composable
fun EventSheet(match: MatchDetail, initial: EventDraft, onDismiss: () -> Unit, onSave: (EventDraft) -> Unit) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var draft by remember(initial) { mutableStateOf(initial) }
    val roster: List<LineupPlayer> = if (draft.side == Side.HOME) match.homePlayers else match.awayPlayers
    val isCard = draft.type == MatchEventType.YELLOW_CARD || draft.type == MatchEventType.RED_CARD
    val minute = draft.minute.toIntOrNull()
    val minuteError = draft.minute.isNotEmpty() && (minute == null || minute !in 0..150)
    val canSave = !minuteError && (!isCard || draft.playerId != null)

    AppBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .navigationBarsPadding()
                .padding(horizontal = Layout.gutter, vertical = Spacing.sm),
            verticalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            Text(stringResource(R.string.result_event_title), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(Spacing.sm), verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                MatchEventType.entries.forEach { type ->
                    FilterChip(
                        selected = draft.type == type,
                        onClick = { draft = draft.copy(type = type, assistId = draft.assistId.takeIf { type == MatchEventType.GOAL }) },
                        label = { Text(type.label()) },
                        leadingIcon = { EventIcon(type, size = 16.dp) },
                    )
                }
            }
            Text(
                stringResource(if (draft.type == MatchEventType.OWN_GOAL) R.string.result_event_team_own_goal else R.string.result_event_team),
                style = MaterialTheme.typography.titleSmall,
            )
            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                listOf(Side.HOME to match.homeTeam?.name, Side.AWAY to match.awayTeam?.name).forEachIndexed { index, (side, name) ->
                    SegmentedButton(
                        selected = draft.side == side,
                        onClick = { if (draft.side != side) draft = draft.copy(side = side, playerId = null, assistId = null) },
                        shape = SegmentedButtonDefaults.itemShape(index, 2),
                    ) { Text(name.orEmpty(), maxLines = 1, overflow = TextOverflow.Ellipsis) }
                }
            }
            Text(stringResource(R.string.result_event_player), style = MaterialTheme.typography.titleSmall)
            PlayerChips(
                players = roster,
                selected = draft.playerId,
                allowNone = !isCard,
                noneLabel = stringResource(R.string.result_unknown_player),
                onSelect = { id -> draft = draft.copy(playerId = id, assistId = draft.assistId.takeIf { it != id }) },
            )
            if (roster.isEmpty()) {
                Text(stringResource(R.string.result_no_roster), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (draft.type == MatchEventType.GOAL && roster.isNotEmpty()) {
                Text(stringResource(R.string.result_event_assist), style = MaterialTheme.typography.titleSmall)
                PlayerChips(
                    players = roster.filter { it.id != draft.playerId },
                    selected = draft.assistId,
                    allowNone = true,
                    noneLabel = stringResource(R.string.result_no_assist),
                    onSelect = { draft = draft.copy(assistId = it) },
                )
            }
            AppTextField(
                value = draft.minute,
                onValueChange = { draft = draft.copy(minute = it.filter(Char::isDigit).take(3)) },
                label = stringResource(R.string.result_event_minute),
                leadingIcon = Icons.Outlined.Timer,
                keyboardType = KeyboardType.Number,
                error = if (minuteError) stringResource(R.string.result_minute_invalid) else null,
                maxLength = 3,
            )
            PrimaryButton(
                text = stringResource(R.string.action_save),
                onClick = { onSave(draft) },
                enabled = canSave,
                modifier = Modifier.fillMaxWidth().padding(bottom = Spacing.md),
            )
        }
    }
}

@Composable
private fun PlayerChips(
    players: List<LineupPlayer>,
    selected: String?,
    allowNone: Boolean,
    noneLabel: String,
    onSelect: (String?) -> Unit,
) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(Spacing.sm), verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
        if (allowNone) {
            FilterChip(selected = selected == null, onClick = { onSelect(null) }, label = { Text(noneLabel) })
        }
        players.forEach { player ->
            FilterChip(
                selected = selected == player.id,
                onClick = { onSelect(player.id) },
                label = { Text(listOfNotNull(player.number?.toString(), player.name).joinToString(" ")) },
            )
        }
    }
}
