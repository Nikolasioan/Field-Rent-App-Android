package com.sportspot.app.feature.leagues.detail.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.components.button.PrimaryButton
import com.sportspot.app.core.designsystem.components.form.DateField
import com.sportspot.app.core.designsystem.components.form.SwitchRow
import com.sportspot.app.core.designsystem.components.form.TimeField
import com.sportspot.app.core.designsystem.components.sheet.AppBottomSheet
import com.sportspot.app.core.designsystem.layout.Layout
import com.sportspot.app.core.designsystem.theme.Spacing
import com.sportspot.app.core.network.api.ScheduleRequest
import com.sportspot.app.core.designsystem.components.stepper.NumberStepper
import java.time.LocalDate
import java.time.LocalTime

/**
 * Creates the fixtures (or, with [knockout], draws the bracket after the groups): first matchday,
 * days between rounds and kick-off time. Without a date, fixtures are created without times.
 */
@Composable
fun ScheduleSheet(
    knockout: Boolean,
    replacesExisting: Boolean,
    busy: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (ScheduleRequest) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var startDate by rememberSaveable { mutableStateOf<LocalDate?>(null) }
    var days by rememberSaveable { mutableIntStateOf(7) }
    var kickoff by remember { mutableStateOf(LocalTime.of(20, 0)) }
    var shuffle by rememberSaveable { mutableStateOf(false) }

    AppBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = Layout.gutter, vertical = Spacing.sm),
            verticalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            Text(
                stringResource(if (knockout) R.string.league_draw_knockout else R.string.league_generate_schedule),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                stringResource(if (knockout) R.string.schedule_knockout_hint else R.string.schedule_generate_hint),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            DateField(
                label = stringResource(R.string.schedule_first_round),
                value = startDate,
                onChange = { startDate = it },
                placeholder = stringResource(R.string.schedule_no_dates),
                minDate = LocalDate.now(),
                clearable = true,
            )
            if (startDate != null) {
                TimeField(label = stringResource(R.string.schedule_kickoff), value = kickoff, onChange = { kickoff = it })
                NumberStepper(
                    label = stringResource(R.string.schedule_days_between),
                    value = days,
                    onValueChange = { days = it },
                    range = 1..60,
                    valueText = days.toString(),
                    supporting = pluralStringResource(R.plurals.schedule_every_days, days, days),
                )
            }
            if (!knockout) {
                SwitchRow(
                    title = stringResource(R.string.schedule_shuffle),
                    subtitle = stringResource(R.string.schedule_shuffle_hint),
                    checked = shuffle,
                    onCheckedChange = { shuffle = it },
                )
            }
            if (replacesExisting) {
                Text(
                    stringResource(R.string.schedule_replace_warning),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                )
            }
            PrimaryButton(
                text = stringResource(if (knockout) R.string.league_draw_knockout else R.string.league_generate_schedule),
                onClick = {
                    onConfirm(
                        ScheduleRequest(
                            startDate = startDate?.toString(),
                            daysBetweenRounds = days,
                            kickoffTime = startDate?.let { kickoff.toString() },
                            shuffle = shuffle && !knockout,
                        ),
                    )
                },
                loading = busy,
                modifier = Modifier.fillMaxWidth().padding(bottom = Spacing.md),
            )
        }
    }
}
