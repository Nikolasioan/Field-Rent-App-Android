package com.sportspot.app.feature.leagues.match.components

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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.components.button.PrimaryButton
import com.sportspot.app.core.designsystem.components.chip.SelectableChip
import com.sportspot.app.core.designsystem.components.form.DateField
import com.sportspot.app.core.designsystem.components.form.TimeField
import com.sportspot.app.core.designsystem.components.sheet.AppBottomSheet
import com.sportspot.app.core.designsystem.components.textfield.AppTextField
import com.sportspot.app.core.designsystem.layout.Layout
import com.sportspot.app.core.designsystem.theme.Spacing
import com.sportspot.app.core.model.FieldInfo
import com.sportspot.app.core.model.MatchDetail
import com.sportspot.app.core.model.MatchStage
import com.sportspot.app.core.model.MatchStatus
import com.sportspot.app.core.network.api.MatchUpdateRequest
import com.sportspot.app.core.util.Formatters
import java.time.LocalDateTime
import java.time.LocalTime

/** Move a match, place it on a field of the hosting venue, postpone or cancel it. */
@Composable
fun MatchEditSheet(
    match: MatchDetail,
    venueFields: List<FieldInfo>,
    busy: Boolean,
    onDismiss: () -> Unit,
    onSave: (MatchUpdateRequest) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val current = remember(match.scheduledAt) {
        match.scheduledAt?.let { runCatching { Formatters.zoned(it, match.timezone).toLocalDateTime() }.getOrNull() }
    }
    var date by rememberSaveable { mutableStateOf(current?.toLocalDate()) }
    var time by remember { mutableStateOf(current?.toLocalTime() ?: LocalTime.of(20, 0)) }
    var location by rememberSaveable { mutableStateOf(match.location.orEmpty()) }
    var fieldId by rememberSaveable { mutableStateOf(match.fieldId) }
    var status by rememberSaveable { mutableStateOf(match.status) }
    val editableStatus = match.status != MatchStatus.COMPLETED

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
            Text(stringResource(R.string.match_edit), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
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
            if (venueFields.isNotEmpty()) {
                Text(stringResource(R.string.match_field), style = MaterialTheme.typography.titleSmall)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(Spacing.sm), verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                    SelectableChip(label = stringResource(R.string.match_field_none), selected = fieldId == null, onClick = { fieldId = null })
                    venueFields.forEach { field ->
                        SelectableChip(label = field.name, selected = fieldId == field.id, onClick = { fieldId = field.id })
                    }
                }
            }
            AppTextField(
                value = location,
                onValueChange = { location = it },
                label = stringResource(R.string.match_location),
                supportingText = stringResource(R.string.match_location_hint),
                leadingIcon = Icons.Outlined.Place,
                maxLength = 120,
            )
            if (editableStatus) {
                Text(stringResource(R.string.match_status), style = MaterialTheme.typography.titleSmall)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    buildList {
                        add(MatchStatus.SCHEDULED to R.string.match_status_scheduled)
                        add(MatchStatus.POSTPONED to R.string.match_status_postponed)
                        // A knockout match must produce a winner: record a walkover instead of cancelling.
                        if (match.stage != MatchStage.KNOCKOUT) add(MatchStatus.CANCELLED to R.string.match_status_cancelled)
                    }.forEach { (option, label) ->
                        SelectableChip(label = stringResource(label), selected = status == option, onClick = { status = option })
                    }
                }
            }
            PrimaryButton(
                text = stringResource(R.string.action_save),
                onClick = {
                    onSave(
                        MatchUpdateRequest(
                            scheduledAt = date?.let { LocalDateTime.of(it, time).toString() },
                            fieldId = fieldId,
                            location = location.trim().ifBlank { null },
                            status = if (editableStatus) status else null,
                        ),
                    )
                },
                loading = busy,
                modifier = Modifier.fillMaxWidth().padding(bottom = Spacing.md),
            )
        }
    }
}
