package com.sportspot.app.feature.leagues.team.components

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
import androidx.compose.material.icons.outlined.Numbers
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.SportsHandball
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.components.button.PrimaryButton
import com.sportspot.app.core.designsystem.components.chip.SelectableChip
import com.sportspot.app.core.designsystem.components.sheet.AppBottomSheet
import com.sportspot.app.core.designsystem.components.textfield.AppTextField
import com.sportspot.app.core.designsystem.layout.Layout
import com.sportspot.app.core.designsystem.theme.Spacing
import com.sportspot.app.core.model.LeaguePlayer
import com.sportspot.app.core.model.Sport
import com.sportspot.app.core.network.api.PlayerRequest

/** Usual positions per sport, offered as one-tap suggestions (any text is accepted). */
private fun positionsFor(sport: Sport): List<Int> = when (sport) {
    Sport.FOOTBALL -> listOf(R.string.position_goalkeeper, R.string.position_defender, R.string.position_midfielder, R.string.position_forward)
    Sport.BASKETBALL -> listOf(
        R.string.position_point_guard, R.string.position_shooting_guard, R.string.position_small_forward,
        R.string.position_power_forward, R.string.position_center,
    )
    Sport.VOLLEYBALL -> listOf(
        R.string.position_setter, R.string.position_outside_hitter, R.string.position_middle_blocker,
        R.string.position_opposite, R.string.position_libero,
    )
    Sport.TENNIS, Sport.PADEL -> emptyList()
}

@Composable
fun PlayerSheet(
    sport: Sport,
    initial: LeaguePlayer?,
    busy: Boolean,
    onDismiss: () -> Unit,
    onSave: (PlayerRequest) -> Unit,
    onDelete: (() -> Unit)? = null,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var name by rememberSaveable { mutableStateOf(initial?.name.orEmpty()) }
    var number by rememberSaveable { mutableStateOf(initial?.number?.toString().orEmpty()) }
    var position by rememberSaveable { mutableStateOf(initial?.position.orEmpty()) }
    var showErrors by rememberSaveable { mutableStateOf(false) }
    val parsedNumber = number.toIntOrNull()
    val numberError = number.isNotEmpty() && (parsedNumber == null || parsedNumber !in 0..99)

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
            Text(
                stringResource(if (initial == null) R.string.player_add else R.string.player_edit),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
            )
            AppTextField(
                value = name,
                onValueChange = { name = it },
                label = stringResource(R.string.player_name),
                leadingIcon = Icons.Outlined.Person,
                error = if (showErrors && name.isBlank()) stringResource(R.string.validation_required) else null,
                maxLength = 100,
            )
            AppTextField(
                value = number,
                onValueChange = { number = it.filter(Char::isDigit).take(2) },
                label = stringResource(R.string.player_number),
                leadingIcon = Icons.Outlined.Numbers,
                keyboardType = KeyboardType.Number,
                error = if (showErrors && numberError) stringResource(R.string.player_number_invalid) else null,
                maxLength = 2,
            )
            AppTextField(
                value = position,
                onValueChange = { position = it },
                label = stringResource(R.string.player_position),
                leadingIcon = Icons.Outlined.SportsHandball,
                maxLength = 30,
            )
            val suggestions = positionsFor(sport)
            if (suggestions.isNotEmpty()) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(Spacing.sm), verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                    suggestions.forEach { res ->
                        val label = stringResource(res)
                        SelectableChip(label = label, selected = position == label, onClick = { position = label })
                    }
                }
            }
            PrimaryButton(
                text = stringResource(if (initial == null) R.string.player_add else R.string.action_save),
                onClick = {
                    showErrors = true
                    if (name.isNotBlank() && !numberError) {
                        onSave(PlayerRequest(name.trim(), parsedNumber, position.trim().ifBlank { null }))
                    }
                },
                loading = busy,
                modifier = Modifier.fillMaxWidth().padding(bottom = if (onDelete == null) Spacing.md else 0.dp),
            )
            if (onDelete != null) {
                TextButton(
                    onClick = onDelete,
                    enabled = !busy,
                    modifier = Modifier.fillMaxWidth().padding(bottom = Spacing.sm),
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                ) { Text(stringResource(R.string.player_remove)) }
            }
        }
    }
}
