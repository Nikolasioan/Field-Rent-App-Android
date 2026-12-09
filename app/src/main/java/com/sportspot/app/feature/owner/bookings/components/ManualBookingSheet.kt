package com.sportspot.app.feature.owner.bookings.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Notes
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.components.button.PrimaryButton
import com.sportspot.app.core.designsystem.components.chip.SelectableChip
import com.sportspot.app.core.designsystem.components.datestrip.DateStrip
import com.sportspot.app.core.designsystem.components.sheet.AppBottomSheet
import com.sportspot.app.core.designsystem.components.sport.icon
import com.sportspot.app.core.designsystem.components.state.errorMessage
import com.sportspot.app.core.designsystem.components.textfield.AppTextField
import com.sportspot.app.core.designsystem.layout.Layout
import com.sportspot.app.core.designsystem.theme.Spacing
import com.sportspot.app.core.model.FieldInfo
import com.sportspot.app.core.model.Slot
import com.sportspot.app.core.util.Formatters
import com.sportspot.app.feature.booking.slotpicker.components.DurationSelector
import com.sportspot.app.feature.booking.slotpicker.components.SlotGrid
import com.sportspot.app.feature.owner.bookings.ManualBookingState
import java.time.LocalDate

/** Lets the venue enter a phone or walk-in booking. The server validates the slot again. */
@Composable
fun ManualBookingSheet(
    state: ManualBookingState,
    fields: List<FieldInfo>,
    dates: List<LocalDate>,
    currency: String,
    onDismiss: () -> Unit,
    onField: (String) -> Unit,
    onDate: (LocalDate) -> Unit,
    onSlot: (Slot) -> Unit,
    onCount: (Int) -> Unit,
    onName: (String) -> Unit,
    onPhone: (String) -> Unit,
    onNotes: (String) -> Unit,
    onPaid: (Boolean) -> Unit,
    onSubmit: () -> Unit,
) {
    AppBottomSheet(onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        Column(
            Modifier
                .fillMaxWidth()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(bottom = Spacing.lg),
            verticalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            Text(
                stringResource(R.string.owner_new_booking),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(horizontal = Layout.gutter),
            )
            LazyRow(contentPadding = PaddingValues(horizontal = Layout.gutter), horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                items(fields, key = { it.id }) { field ->
                    SelectableChip(
                        label = field.name,
                        selected = field.id == state.fieldId,
                        onClick = { onField(field.id) },
                        icon = field.sport.icon,
                    )
                }
            }
            DateStrip(dates = dates, selected = state.date, onSelect = onDate)
            Column(Modifier.padding(horizontal = Layout.gutter), verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
                when {
                    state.loadingSlots -> Row(Modifier.fillMaxWidth().heightIn(min = 96.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator()
                    }
                    state.slotsError != null -> Text(errorMessage(state.slotsError), color = MaterialTheme.colorScheme.error)
                    state.day?.closed == true || state.day?.slots.isNullOrEmpty() -> Text(
                        state.day?.note ?: stringResource(R.string.slots_closed),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    else -> SlotGrid(
                        slots = state.day!!.slots,
                        selectedStarts = state.chain.take(state.slotCount).map { it.startAt }.toSet(),
                        currency = currency,
                        onSlotClick = onSlot,
                    )
                }
                if (state.chain.size > 1) {
                    Text(stringResource(R.string.slot_duration), style = MaterialTheme.typography.titleSmall)
                    DurationSelector(chain = state.chain, selectedCount = state.slotCount, onSelect = onCount)
                }
                AppTextField(
                    value = state.customerName,
                    onValueChange = onName,
                    label = stringResource(R.string.owner_customer_name),
                    leadingIcon = Icons.Outlined.Person,
                    error = state.nameError?.let { stringResource(it) },
                    maxLength = 100,
                )
                AppTextField(
                    value = state.customerPhone,
                    onValueChange = onPhone,
                    label = stringResource(R.string.field_phone_optional),
                    leadingIcon = Icons.Outlined.Phone,
                    keyboardType = KeyboardType.Phone,
                    error = state.phoneError?.let { stringResource(it) },
                    maxLength = 32,
                )
                AppTextField(
                    value = state.notes,
                    onValueChange = onNotes,
                    label = stringResource(R.string.owner_booking_notes),
                    leadingIcon = Icons.AutoMirrored.Outlined.Notes,
                    singleLine = false,
                    minLines = 2,
                    maxLength = 500,
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(stringResource(R.string.owner_mark_paid), style = MaterialTheme.typography.bodyLarge)
                        Text(
                            stringResource(R.string.owner_mark_paid_hint),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Switch(checked = state.markPaid, onCheckedChange = onPaid)
                }
                state.error?.let { Text(it.asString(), color = MaterialTheme.colorScheme.error) }
                val total = state.totalCents
                PrimaryButton(
                    text = if (state.chain.isEmpty()) {
                        stringResource(R.string.owner_pick_slot)
                    } else {
                        stringResource(R.string.owner_create_booking, Formatters.money(total, currency))
                    },
                    onClick = onSubmit,
                    enabled = state.chain.isNotEmpty(),
                    loading = state.saving,
                )
                Text(
                    stringResource(R.string.owner_manual_booking_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
