package com.sportspot.app.feature.owner.schedule.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.components.button.PrimaryButton
import com.sportspot.app.core.designsystem.components.chip.SelectableChip
import com.sportspot.app.core.designsystem.components.form.DateField
import com.sportspot.app.core.designsystem.components.form.SwitchRow
import com.sportspot.app.core.designsystem.components.form.TimeField
import com.sportspot.app.core.designsystem.components.sheet.AppBottomSheet
import com.sportspot.app.core.designsystem.components.textfield.AppTextField
import com.sportspot.app.core.designsystem.layout.Layout
import com.sportspot.app.core.designsystem.theme.Spacing
import com.sportspot.app.core.ui.UiText
import com.sportspot.app.core.util.Formatters
import com.sportspot.app.feature.owner.schedule.ExceptionDraft
import java.time.LocalDate

/** A holiday closure or one-off custom hours for a single date. */
@Composable
fun ExceptionEditorSheet(
    draft: ExceptionDraft,
    currency: String,
    today: LocalDate,
    saving: Boolean,
    error: UiText?,
    onChange: ((ExceptionDraft) -> ExceptionDraft) -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit,
) {
    AppBottomSheet(onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        Column(
            Modifier
                .fillMaxWidth()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = Layout.gutter)
                .padding(bottom = Spacing.lg),
            verticalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            Text(stringResource(R.string.schedule_add_special_date), style = MaterialTheme.typography.titleLarge)
            Text(
                stringResource(R.string.schedule_special_date_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            DateField(
                label = stringResource(R.string.schedule_date),
                value = draft.date,
                onChange = { d -> if (d != null) onChange { it.copy(date = d) } },
                minDate = today,
            )
            SwitchRow(
                title = stringResource(R.string.schedule_closed_all_day),
                subtitle = stringResource(R.string.schedule_closed_hint),
                checked = draft.isClosed,
                onCheckedChange = { v -> onChange { it.copy(isClosed = v) } },
            )
            if (!draft.isClosed) {
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                    TimeField(
                        label = stringResource(R.string.schedule_opens),
                        value = draft.start,
                        onChange = { t -> onChange { it.copy(start = t) } },
                        modifier = Modifier.weight(1f),
                    )
                    TimeField(
                        label = stringResource(R.string.schedule_closes),
                        value = draft.end,
                        onChange = { t -> onChange { it.copy(end = t) } },
                        modifier = Modifier.weight(1f),
                        supporting = stringResource(R.string.schedule_midnight_hint),
                    )
                }
                SectionLabel(stringResource(R.string.schedule_slot_length))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(Spacing.sm), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    SLOT_LENGTHS.forEach { minutes ->
                        SelectableChip(
                            label = Formatters.duration(minutes.toLong()),
                            selected = draft.slotMinutes == minutes,
                            onClick = { onChange { it.copy(slotMinutes = minutes) } },
                        )
                    }
                }
                AppTextField(
                    value = draft.price,
                    onValueChange = { v -> onChange { it.copy(price = v) } },
                    label = stringResource(R.string.schedule_price_per_slot),
                    supportingText = stringResource(R.string.schedule_price_hint),
                    keyboardType = KeyboardType.Decimal,
                    suffix = Formatters.currencySymbol(currency),
                    maxLength = 10,
                )
            }
            AppTextField(
                value = draft.note,
                onValueChange = { v -> onChange { it.copy(note = v) } },
                label = stringResource(R.string.schedule_note),
                supportingText = stringResource(R.string.schedule_note_hint),
                maxLength = 120,
            )
            error?.let { Text(it.asString(), color = MaterialTheme.colorScheme.error) }
            PrimaryButton(text = stringResource(R.string.action_save), onClick = onSave, loading = saving)
        }
    }
}
