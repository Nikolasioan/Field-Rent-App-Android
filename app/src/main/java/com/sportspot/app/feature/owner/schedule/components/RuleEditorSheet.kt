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
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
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
import com.sportspot.app.feature.owner.schedule.RuleDraft
import java.time.LocalDate

val SLOT_LENGTHS = listOf(30, 45, 60, 90, 120)
private val STEP_OPTIONS = listOf(15, 30, 60)

/** Create / edit one weekly opening window and how it is split into bookable slots. */
@Composable
fun RuleEditorSheet(
    draft: RuleDraft,
    currency: String,
    today: LocalDate,
    saving: Boolean,
    error: UiText?,
    onChange: ((RuleDraft) -> RuleDraft) -> Unit,
    onSave: () -> Unit,
    onDelete: () -> Unit,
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
            Text(
                stringResource(if (draft.id == null) R.string.schedule_add_hours else R.string.schedule_edit_hours),
                style = MaterialTheme.typography.titleLarge,
            )

            SectionLabel(stringResource(R.string.schedule_days))
            WeekdaySelector(selected = draft.weekdays, onChange = { days -> onChange { it.copy(weekdays = days) } })

            SectionLabel(stringResource(R.string.schedule_hours))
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
                (SLOT_LENGTHS + draft.slotMinutes).distinct().sorted().forEach { minutes ->
                    SelectableChip(
                        label = Formatters.duration(minutes.toLong()),
                        selected = draft.slotMinutes == minutes,
                        onClick = { onChange { it.copy(slotMinutes = minutes, stepMinutes = it.stepMinutes?.takeIf { step -> step < minutes }) } },
                    )
                }
            }

            SectionLabel(stringResource(R.string.schedule_start_times))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(Spacing.sm), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                SelectableChip(
                    label = stringResource(R.string.schedule_back_to_back),
                    selected = draft.stepMinutes == null,
                    onClick = { onChange { it.copy(stepMinutes = null) } },
                )
                (STEP_OPTIONS + listOfNotNull(draft.stepMinutes)).distinct().sorted()
                    .filter { it < draft.slotMinutes }
                    .forEach { minutes ->
                        SelectableChip(
                            label = stringResource(R.string.schedule_every_minutes, minutes),
                            selected = draft.stepMinutes == minutes,
                            onClick = { onChange { it.copy(stepMinutes = minutes) } },
                        )
                    }
            }
            if (draft.slotCount > 0) {
                Text(
                    pluralStringResource(R.plurals.schedule_slots_per_day, draft.slotCount, draft.slotCount),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                )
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

            SectionLabel(stringResource(R.string.schedule_validity))
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                DateField(
                    label = stringResource(R.string.schedule_valid_from_label),
                    value = draft.validFrom,
                    onChange = { d -> onChange { it.copy(validFrom = d) } },
                    placeholder = stringResource(R.string.schedule_always),
                    clearable = true,
                    modifier = Modifier.weight(1f),
                )
                DateField(
                    label = stringResource(R.string.schedule_valid_until_label),
                    value = draft.validUntil,
                    onChange = { d -> onChange { it.copy(validUntil = d) } },
                    placeholder = stringResource(R.string.schedule_no_end),
                    minDate = draft.validFrom ?: today,
                    clearable = true,
                    modifier = Modifier.weight(1f),
                )
            }
            AppTextField(
                value = draft.label,
                onValueChange = { v -> onChange { it.copy(label = v) } },
                label = stringResource(R.string.schedule_label),
                supportingText = stringResource(R.string.schedule_label_hint),
                maxLength = 60,
            )
            SwitchRow(
                title = stringResource(R.string.schedule_active),
                subtitle = stringResource(R.string.schedule_active_hint),
                checked = draft.isActive,
                onCheckedChange = { v -> onChange { it.copy(isActive = v) } },
            )

            error?.let { Text(it.asString(), color = MaterialTheme.colorScheme.error) }
            PrimaryButton(text = stringResource(R.string.action_save), onClick = onSave, loading = saving)
            if (draft.id != null) {
                TextButton(onClick = onDelete, enabled = !saving, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.schedule_delete_hours), color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
internal fun SectionLabel(text: String) {
    Text(text, style = MaterialTheme.typography.titleSmall)
}
