package com.sportspot.app.feature.owner.bookingdetail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.ConfirmationNumber
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.SportsSoccer
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.components.button.PrimaryButton
import com.sportspot.app.core.designsystem.components.button.SecondaryButton
import com.sportspot.app.core.designsystem.components.dialog.ConfirmDialog
import com.sportspot.app.core.designsystem.components.section.SectionHeader
import com.sportspot.app.core.designsystem.components.state.ErrorState
import com.sportspot.app.core.designsystem.components.state.LoadingState
import com.sportspot.app.core.designsystem.components.status.BookingStatusPill
import com.sportspot.app.core.designsystem.components.status.PaymentStatusPill
import com.sportspot.app.core.designsystem.components.textfield.AppTextField
import com.sportspot.app.core.designsystem.layout.Layout
import com.sportspot.app.core.designsystem.theme.NumericStyle
import com.sportspot.app.core.designsystem.theme.Spacing
import com.sportspot.app.core.model.Booking
import com.sportspot.app.core.model.CancelledBy
import com.sportspot.app.core.model.PaymentMethod
import com.sportspot.app.core.model.PaymentStatus
import com.sportspot.app.core.util.ExternalActions
import com.sportspot.app.core.util.Formatters

@Composable
fun OwnerBookingDetailScreen(onBack: () -> Unit, viewModel: OwnerBookingDetailViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    var showCancel by rememberSaveable { mutableStateOf(false) }
    val message = state.message?.asString()

    LaunchedEffect(message) {
        if (message != null) {
            snackbar.showSnackbar(message)
            viewModel.messageShown()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.booking_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.cd_back)) }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        val booking = state.booking
        when {
            booking != null -> Column(
                Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = Layout.gutter, vertical = Spacing.md),
                verticalArrangement = Arrangement.spacedBy(Spacing.md),
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    BookingStatusPill(booking.status)
                    PaymentStatusPill(booking.paymentMethod, booking.paymentStatus)
                }
                SummaryCard(booking)
                CustomerCard(booking)
                booking.notes?.let {
                    SectionHeader(stringResource(R.string.owner_customer_notes))
                    Text(it, style = MaterialTheme.typography.bodyMedium)
                }
                booking.cancellationReason?.let { reason ->
                    Text(
                        stringResource(
                            if (booking.cancelledBy == CancelledBy.PLAYER) R.string.owner_cancelled_by_customer else R.string.booking_cancel_reason,
                            reason,
                        ),
                        color = MaterialTheme.colorScheme.error,
                    )
                }

                SectionHeader(stringResource(R.string.owner_internal_notes))
                AppTextField(
                    value = state.notesDraft,
                    onValueChange = viewModel::onNotesChange,
                    label = stringResource(R.string.owner_internal_notes_hint),
                    singleLine = false,
                    minLines = 2,
                    maxLength = 1000,
                )
                if (state.notesChanged) {
                    SecondaryButton(stringResource(R.string.action_save), onClick = viewModel::saveNotes, loading = state.savingNotes)
                }

                if (state.canTogglePaid) {
                    if (booking.paymentStatus == PaymentStatus.PAID) {
                        SecondaryButton(stringResource(R.string.owner_mark_unpaid), onClick = { viewModel.setPaid(false) }, enabled = !state.busy)
                    } else {
                        PrimaryButton(
                            stringResource(R.string.owner_mark_paid_action, Formatters.money(booking.priceCents, booking.currency)),
                            onClick = { viewModel.setPaid(true) },
                            loading = state.busy,
                            icon = Icons.Outlined.Payments,
                        )
                    }
                }
                if (state.canCancel) {
                    TextButton(onClick = { showCancel = true }, enabled = !state.busy, modifier = Modifier.fillMaxWidth()) {
                        Text(stringResource(R.string.booking_cancel), color = MaterialTheme.colorScheme.error)
                    }
                }
                Spacer(Modifier.height(Spacing.lg))
            }
            state.loading -> LoadingState(Modifier.padding(padding))
            state.error != null -> ErrorState(state.error!!, viewModel::load, Modifier.padding(padding))
        }
    }

    if (showCancel) {
        var reason by rememberSaveable { mutableStateOf("") }
        val booking = state.booking
        ConfirmDialog(
            title = stringResource(R.string.booking_cancel_title),
            message = "",
            confirmLabel = stringResource(R.string.booking_cancel_confirm),
            destructive = true,
            onConfirm = {
                if (reason.isNotBlank()) {
                    showCancel = false
                    viewModel.cancel(reason)
                }
            },
            onDismiss = { showCancel = false },
            content = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(stringResource(R.string.owner_cancel_message))
                    if (booking?.paymentMethod == PaymentMethod.ONLINE && booking.paymentStatus == PaymentStatus.PAID) {
                        Text(stringResource(R.string.owner_cancel_refund_note), style = MaterialTheme.typography.bodySmall)
                    }
                    AppTextField(
                        value = reason,
                        onValueChange = { reason = it },
                        label = stringResource(R.string.owner_cancel_reason_label),
                        supportingText = stringResource(R.string.owner_cancel_reason_hint),
                        maxLength = 300,
                    )
                }
            },
        )
    }
}

@Composable
private fun SummaryCard(booking: Booking) {
    val start = Formatters.zoned(booking.startAt, booking.company.timezone)
    Card(shape = MaterialTheme.shapes.large, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.padding(Spacing.lg), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            InfoRow(Icons.Outlined.SportsSoccer, booking.field.name)
            InfoRow(Icons.Outlined.CalendarMonth, Formatters.longDay(start.toLocalDate()))
            InfoRow(
                Icons.Outlined.Schedule,
                Formatters.timeRange(booking.startAt, booking.endAt, booking.company.timezone) + " · " +
                    Formatters.duration(Formatters.durationMinutes(booking.startAt, booking.endAt)),
            )
            InfoRow(Icons.Outlined.ConfirmationNumber, stringResource(R.string.booking_reference, booking.reference))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.checkout_total), style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                Text(Formatters.money(booking.priceCents, booking.currency), style = MaterialTheme.typography.titleLarge.merge(NumericStyle))
            }
        }
    }
}

@Composable
private fun CustomerCard(booking: Booking) {
    val context = LocalContext.current
    val customer = booking.customer
    Card(shape = MaterialTheme.shapes.large, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.padding(Spacing.lg), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            Text(stringResource(R.string.owner_customer), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(customer.name, style = MaterialTheme.typography.titleMedium)
                if (customer.isRegistered) {
                    Spacer(Modifier.width(6.dp))
                    Icon(
                        Icons.Outlined.Verified,
                        contentDescription = stringResource(R.string.owner_customer_registered),
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
            Text(
                stringResource(if (booking.createdByCompany) R.string.owner_booked_by_venue else R.string.owner_booked_in_app),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (customer.phone != null || customer.email != null) {
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    customer.phone?.let { phone ->
                        FilledTonalButton(onClick = { ExternalActions.dial(context, phone) }) {
                            Icon(Icons.Outlined.Phone, null, Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(phone)
                        }
                    }
                    customer.email?.let { email ->
                        FilledTonalButton(onClick = { ExternalActions.email(context, email, booking.reference) }) {
                            Icon(Icons.Outlined.Email, null, Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(stringResource(R.string.contact_email))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InfoRow(icon: ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, Modifier.size(20.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.width(10.dp))
        Text(text, style = MaterialTheme.typography.bodyLarge)
    }
}
