package com.sportspot.app.feature.owner.newbooking

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Notes
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.components.banner.AlertBanner
import com.sportspot.app.core.designsystem.components.button.PrimaryButton
import com.sportspot.app.core.designsystem.components.chip.SelectableChip
import com.sportspot.app.core.designsystem.components.datestrip.DateStrip
import com.sportspot.app.core.designsystem.components.dialog.ConfirmDialog
import com.sportspot.app.core.designsystem.components.form.FormSection
import com.sportspot.app.core.designsystem.components.form.SwitchRow
import com.sportspot.app.core.designsystem.components.scaffold.FormPageScaffold
import com.sportspot.app.core.designsystem.components.sport.icon
import com.sportspot.app.core.designsystem.components.state.errorMessage
import com.sportspot.app.core.designsystem.components.stepper.NumberStepper
import com.sportspot.app.core.designsystem.components.textfield.AppTextField
import com.sportspot.app.core.designsystem.theme.WarningColor
import com.sportspot.app.core.util.Formatters
import com.sportspot.app.feature.booking.slotpicker.components.DurationSelector
import com.sportspot.app.feature.booking.slotpicker.components.SlotGrid
import com.sportspot.app.feature.owner.newbooking.components.CustomerHistory
import com.sportspot.app.feature.owner.newbooking.components.CustomerSuggestions
import com.sportspot.app.feature.owner.newbooking.components.SourceSelector
import com.sportspot.app.feature.owner.newbooking.components.WeeklyPreview

/**
 * A booking the venue enters itself, for a phone call or someone at the desk. Same rules as in the
 * app (only free, offered times; the server checks again), plus an agreed price and "every week".
 */
@Composable
fun NewBookingScreen(
    onBack: () -> Unit,
    onCreated: (bookingId: String) -> Unit,
    viewModel: NewBookingViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is NewBookingEvent.Created -> onCreated(event.bookingId)
            }
        }
    }

    FormPageScaffold(title = stringResource(R.string.owner_new_booking), onBack = onBack) {
        TimeSection(state, viewModel)
        CustomerSection(state, viewModel)
        RepeatSection(state, viewModel)
        PaymentSection(state, viewModel)

        state.error?.let { Text(it.asString(), color = MaterialTheme.colorScheme.error) }
        PrimaryButton(
            text = when {
                state.selected.isEmpty() -> stringResource(R.string.owner_pick_slot)
                state.repeatWeekly -> stringResource(
                    R.string.new_booking_create_weeks,
                    state.freeWeeks,
                    Formatters.money(state.totalCents, state.currency),
                )
                else -> stringResource(R.string.owner_create_booking, Formatters.money(state.totalCents, state.currency))
            },
            onClick = viewModel::submit,
            enabled = state.canSubmit,
            loading = state.saving,
        )
        Text(
            stringResource(R.string.owner_manual_booking_hint),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }

    if (state.confirmSkip) {
        ConfirmDialog(
            title = pluralStringResource(R.plurals.new_booking_skip_title, state.busyWeeks, state.busyWeeks),
            message = pluralStringResource(R.plurals.new_booking_skip_message, state.freeWeeks, state.freeWeeks),
            confirmLabel = stringResource(R.string.new_booking_skip_confirm),
            onConfirm = viewModel::confirmSkip,
            onDismiss = viewModel::dismissSkip,
        )
    }
}

@Composable
private fun TimeSection(state: NewBookingUiState, viewModel: NewBookingViewModel) {
    FormSection(title = stringResource(R.string.new_booking_section_time)) {
        if (state.fields.size > 1) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(state.fields, key = { it.id }) { field ->
                    SelectableChip(
                        label = field.name,
                        selected = field.id == state.fieldId,
                        onClick = { viewModel.selectField(field.id) },
                        icon = field.sport.icon,
                    )
                }
            }
        }
        DateStrip(
            dates = state.dates,
            selected = state.date,
            onSelect = viewModel::selectDate,
            contentPadding = PaddingValues(0.dp),
        )
        when {
            state.loadingSlots -> Row(
                Modifier.fillMaxWidth().heightIn(min = 96.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) { CircularProgressIndicator() }
            state.slotsError != null -> Text(errorMessage(state.slotsError), color = MaterialTheme.colorScheme.error)
            state.day?.closed == true || state.day?.slots.isNullOrEmpty() -> Text(
                state.day?.note ?: stringResource(R.string.slots_closed),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            else -> SlotGrid(
                slots = state.day!!.slots,
                selectedStarts = state.selected.map { it.startAt }.toSet(),
                currency = state.currency,
                onSlotClick = viewModel::selectSlot,
            )
        }
        if (state.chain.size > 1) {
            Text(stringResource(R.string.slot_duration), style = MaterialTheme.typography.titleSmall)
            DurationSelector(chain = state.chain, selectedCount = state.slotCount, onSelect = viewModel::selectCount)
        }
    }
}

@Composable
private fun CustomerSection(state: NewBookingUiState, viewModel: NewBookingViewModel) {
    FormSection(title = stringResource(R.string.owner_customer)) {
        SourceSelector(selected = state.source, onSelect = viewModel::selectSource)
        AppTextField(
            value = state.customerName,
            onValueChange = viewModel::onName,
            label = stringResource(R.string.owner_customer_name),
            leadingIcon = Icons.Outlined.Person,
            error = state.nameError?.let { stringResource(it) },
            maxLength = 100,
        )
        if (state.suggestions.isNotEmpty()) {
            CustomerSuggestions(customers = state.suggestions, onPick = viewModel::pickCustomer)
        }
        state.knownCustomer?.let { known ->
            if (known.noShows > 0) {
                AlertBanner(
                    icon = Icons.Outlined.WarningAmber,
                    title = pluralStringResource(R.plurals.new_booking_no_show_warning, known.noShows, known.noShows),
                    message = stringResource(R.string.new_booking_no_show_hint),
                    color = WarningColor,
                )
            } else {
                CustomerHistory(known)
            }
        }
        AppTextField(
            value = state.customerPhone,
            onValueChange = viewModel::onPhone,
            label = stringResource(R.string.field_phone_optional),
            leadingIcon = Icons.Outlined.Phone,
            keyboardType = KeyboardType.Phone,
            error = state.phoneError?.let { stringResource(it) },
            maxLength = 32,
        )
        AppTextField(
            value = state.customerEmail,
            onValueChange = viewModel::onEmail,
            label = stringResource(R.string.new_booking_email_optional),
            leadingIcon = Icons.Outlined.Email,
            keyboardType = KeyboardType.Email,
            error = state.emailError?.let { stringResource(it) },
            maxLength = 254,
        )
        if (state.customerEmail.isNotBlank()) {
            SwitchRow(
                title = stringResource(R.string.new_booking_send_confirmation),
                subtitle = stringResource(R.string.new_booking_send_confirmation_hint),
                checked = state.sendConfirmation,
                onCheckedChange = viewModel::setSendConfirmation,
            )
        }
    }
}

@Composable
private fun RepeatSection(state: NewBookingUiState, viewModel: NewBookingViewModel) {
    FormSection(title = stringResource(R.string.new_booking_section_repeat)) {
        SwitchRow(
            title = stringResource(R.string.new_booking_repeat_weekly),
            subtitle = stringResource(R.string.new_booking_repeat_weekly_hint),
            checked = state.repeatWeekly,
            onCheckedChange = viewModel::setRepeat,
        )
        if (state.repeatWeekly) {
            NumberStepper(
                label = stringResource(R.string.new_booking_weeks),
                value = state.weeks,
                onValueChange = viewModel::setWeeks,
                range = 2..NewBookingUiState.MAX_WEEKS,
            )
            if (state.selected.isEmpty()) {
                Text(
                    stringResource(R.string.new_booking_pick_time_first),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                WeeklyPreview(
                    preview = state.preview,
                    loading = state.previewLoading,
                    timezone = state.company?.timezone ?: "UTC",
                    currency = state.currency,
                )
            }
        }
    }
}

@Composable
private fun PaymentSection(state: NewBookingUiState, viewModel: NewBookingViewModel) {
    FormSection(title = stringResource(R.string.owner_section_price)) {
        SwitchRow(
            title = stringResource(R.string.new_booking_agreed_price),
            subtitle = if (state.selected.isEmpty()) {
                stringResource(R.string.new_booking_agreed_price_hint)
            } else {
                stringResource(R.string.new_booking_list_price, Formatters.money(state.listPriceCents, state.currency))
            },
            checked = state.customPrice,
            onCheckedChange = viewModel::setCustomPrice,
        )
        if (state.customPrice) {
            AppTextField(
                value = state.priceInput,
                onValueChange = viewModel::onPrice,
                label = stringResource(
                    if (state.repeatWeekly) R.string.new_booking_price_per_week else R.string.new_booking_price,
                ),
                keyboardType = KeyboardType.Decimal,
                suffix = Formatters.currencySymbol(state.currency),
                error = state.priceError?.let { stringResource(it) },
                maxLength = 10,
            )
        }
        SwitchRow(
            title = stringResource(R.string.owner_mark_paid),
            subtitle = stringResource(
                if (state.repeatWeekly) R.string.new_booking_paid_hint_weekly else R.string.owner_mark_paid_hint,
            ),
            checked = state.markPaid,
            onCheckedChange = viewModel::setMarkPaid,
        )
        AppTextField(
            value = state.notes,
            onValueChange = viewModel::onNotes,
            label = stringResource(R.string.owner_booking_notes),
            leadingIcon = Icons.AutoMirrored.Outlined.Notes,
            singleLine = false,
            minLines = 2,
            maxLength = 500,
        )
    }
}
