package com.sportspot.app.feature.leagues.detail.components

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
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.components.button.PrimaryButton
import com.sportspot.app.core.designsystem.components.form.DateField
import com.sportspot.app.core.designsystem.components.form.SwitchRow
import com.sportspot.app.core.designsystem.components.form.TimeField
import com.sportspot.app.core.designsystem.components.sheet.AppBottomSheet
import com.sportspot.app.core.designsystem.components.textfield.AppTextField
import com.sportspot.app.core.designsystem.layout.Layout
import com.sportspot.app.core.designsystem.theme.Spacing
import com.sportspot.app.core.model.LeagueTeam
import com.sportspot.app.core.network.api.MatchCreateRequest
import com.sportspot.app.core.designsystem.components.stepper.NumberStepper
import com.sportspot.app.feature.leagues.components.TeamBadge
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

/** Custom leagues: the organizer adds each match (league or knockout) by hand. */
@Composable
fun AddMatchSheet(
    teams: List<LeagueTeam>,
    suggestedRound: Int,
    busy: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (MatchCreateRequest) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var home by rememberSaveable { mutableStateOf<String?>(null) }
    var away by rememberSaveable { mutableStateOf<String?>(null) }
    var round by rememberSaveable { mutableIntStateOf(suggestedRound.coerceIn(1, 200)) }
    var knockout by rememberSaveable { mutableStateOf(false) }
    var date by rememberSaveable { mutableStateOf<LocalDate?>(null) }
    var time by remember { mutableStateOf(LocalTime.of(20, 0)) }
    var location by rememberSaveable { mutableStateOf("") }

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
            Text(stringResource(R.string.league_add_match), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            TeamChooser(stringResource(R.string.match_home_team), teams, home, disabled = away, onSelect = { home = it })
            TeamChooser(stringResource(R.string.match_away_team), teams, away, disabled = home, onSelect = { away = it })
            NumberStepper(label = stringResource(R.string.match_round), value = round, onValueChange = { round = it }, range = 1..200)
            SwitchRow(
                title = stringResource(R.string.match_knockout),
                subtitle = stringResource(R.string.match_knockout_hint),
                checked = knockout,
                onCheckedChange = { knockout = it },
            )
            DateField(
                label = stringResource(R.string.match_date),
                value = date,
                onChange = { date = it },
                placeholder = stringResource(R.string.match_time_tbd),
                clearable = true,
            )
            if (date != null) {
                TimeField(label = stringResource(R.string.schedule_kickoff), value = time, onChange = { time = it })
            }
            AppTextField(
                value = location,
                onValueChange = { location = it },
                label = stringResource(R.string.match_location),
                leadingIcon = Icons.Outlined.Place,
                maxLength = 120,
            )
            PrimaryButton(
                text = stringResource(R.string.league_add_match),
                enabled = home != null && away != null && home != away,
                onClick = {
                    val h = home ?: return@PrimaryButton
                    val a = away ?: return@PrimaryButton
                    onConfirm(
                        MatchCreateRequest(
                            homeTeamId = h,
                            awayTeamId = a,
                            round = round,
                            knockout = knockout,
                            scheduledAt = date?.let { LocalDateTime.of(it, time).toString() },
                            fieldId = null,
                            location = location.trim().ifBlank { null },
                        ),
                    )
                },
                loading = busy,
                modifier = Modifier.fillMaxWidth().padding(bottom = Spacing.md),
            )
        }
    }
}

@Composable
fun TeamChooser(label: String, teams: List<LeagueTeam>, selected: String?, disabled: String?, onSelect: (String) -> Unit) {
    Text(label, style = MaterialTheme.typography.titleSmall)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(Spacing.sm), verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
        teams.forEach { team ->
            FilterChip(
                selected = selected == team.id,
                onClick = { onSelect(team.id) },
                enabled = disabled != team.id,
                label = { Text(team.name) },
                leadingIcon = { TeamBadge(team.brief, size = 18.dp) },
            )
        }
    }
}
