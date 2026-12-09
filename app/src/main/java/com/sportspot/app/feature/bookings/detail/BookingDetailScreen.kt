package com.sportspot.app.feature.bookings.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.ConfirmationNumber
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.RateReview
import androidx.compose.material.icons.outlined.Replay
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.SportsSoccer
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sportspot.app.R
import com.sportspot.app.feature.notifications.components.NotificationInvite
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
import com.sportspot.app.core.designsystem.theme.SuccessColor
import com.sportspot.app.core.model.Booking
import com.sportspot.app.core.model.BookingStatus
import com.sportspot.app.core.model.CancelledBy
import com.sportspot.app.core.util.Formatters
import com.sportspot.app.feature.company.components.ContactActions
import com.sportspot.app.feature.payment.rememberStripePayment

@Composable
fun BookingDetailScreen(
    onBack: () -> Unit,
    onOpenCompany: (String) -> Unit,
    onWriteReview: (String) -> Unit,
    viewModel: BookingDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val payment = rememberStripePayment(stringResource(R.string.app_name), viewModel::onPaymentOutcome)
    var showCancel by rememberSaveable { mutableStateOf(false) }
    val message = state.message?.asString()

    LaunchedEffect(Unit) { viewModel.presentPayment.collect { payment.present(it) } }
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
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = Layout.gutter, vertical = Spacing.md),
                verticalArrangement = Arrangement.spacedBy(Spacing.md),
            ) {
                if (state.justBooked && booking.status == BookingStatus.CONFIRMED) {
                    SuccessHero()
                    // The moment reminders clearly help: ask for notifications here, not on first launch.
                    NotificationInvite(stringResource(R.string.notif_invite_booking))
                }
                if (state.waitingForPayment) WaitingForPayment()

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    BookingStatusPill(booking.status)
                    PaymentStatusPill(booking.paymentMethod, booking.paymentStatus)
                }
                WhenCard(booking)
                VenueCard(booking, onOpenCompany)
                booking.notes?.let {
                    SectionHeader(stringResource(R.string.booking_your_notes))
                    Text(it, style = MaterialTheme.typography.bodyMedium)
                }
                booking.cancellationReason?.let { reason ->
                    Text(
                        stringResource(
                            if (booking.cancelledBy == CancelledBy.COMPANY) R.string.booking_cancelled_by_venue else R.string.booking_cancel_reason,
                            reason,
                        ),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }

                // Actions
                if (booking.status == BookingStatus.PENDING_PAYMENT && !state.waitingForPayment) {
                    booking.holdExpiresAt?.let {
                        Text(
                            stringResource(R.string.booking_hold_until, Formatters.time(Formatters.zoned(it, booking.company.timezone))),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    PrimaryButton(stringResource(R.string.checkout_complete_payment), viewModel::pay, loading = state.isPaying, icon = Icons.Outlined.Payments)
                }
                if (booking.canReview) {
                    PrimaryButton(
                        stringResource(R.string.booking_write_review),
                        onClick = { onWriteReview(booking.company.id) },
                        icon = Icons.Outlined.RateReview,
                    )
                }
                if (booking.status == BookingStatus.CANCELLED || booking.status == BookingStatus.EXPIRED || booking.canReview) {
                    SecondaryButton(stringResource(R.string.booking_book_again), onClick = { onOpenCompany(booking.company.id) }, icon = Icons.Outlined.Replay)
                }
                if (booking.canCancel) {
                    booking.cancellationDeadline?.let {
                        Text(
                            stringResource(
                                R.string.booking_cancel_until,
                                Formatters.day(Formatters.zoned(it, booking.company.timezone)) + " " +
                                    Formatters.time(Formatters.zoned(it, booking.company.timezone)),
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    TextButton(onClick = { showCancel = true }, modifier = Modifier.fillMaxWidth(), enabled = !state.isCancelling) {
                        Text(stringResource(R.string.booking_cancel), color = MaterialTheme.colorScheme.error)
                    }
                } else if (booking.status == BookingStatus.CONFIRMED && booking.cancellationDeadline != null && !booking.canReview) {
                    Text(
                        stringResource(R.string.booking_cancel_closed),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(Modifier.height(Spacing.lg))
            }
            state.isLoading -> LoadingState(Modifier.padding(padding))
            state.error != null -> ErrorState(state.error!!, viewModel::load, Modifier.padding(padding))
        }
    }

    if (showCancel) {
        var reason by rememberSaveable { mutableStateOf("") }
        val refundNote = if (state.booking?.paymentStatus == com.sportspot.app.core.model.PaymentStatus.PAID) {
            stringResource(R.string.booking_cancel_refund_note)
        } else {
            null
        }
        ConfirmDialog(
            title = stringResource(R.string.booking_cancel_title),
            message = "",
            confirmLabel = stringResource(R.string.booking_cancel_confirm),
            destructive = true,
            onConfirm = {
                showCancel = false
                viewModel.cancel(reason)
            },
            onDismiss = { showCancel = false },
            content = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(stringResource(R.string.booking_cancel_message))
                    refundNote?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
                    AppTextField(reason, { reason = it }, stringResource(R.string.booking_cancel_reason_label), maxLength = 300)
                }
            },
        )
    }
}

@Composable
private fun SuccessHero() {
    Column(
        Modifier
            .fillMaxWidth()
            .background(SuccessColor.copy(alpha = 0.1f), MaterialTheme.shapes.large)
            .padding(Spacing.xl),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(Modifier.size(64.dp).background(SuccessColor, CircleShape), contentAlignment = Alignment.Center) {
            Icon(Icons.Filled.Check, null, tint = androidx.compose.ui.graphics.Color.White, modifier = Modifier.size(36.dp))
        }
        Spacer(Modifier.height(12.dp))
        Text(stringResource(R.string.booking_success_title), style = MaterialTheme.typography.titleLarge)
        Text(
            stringResource(R.string.booking_success_message),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun WaitingForPayment() {
    Row(
        Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.shapes.medium).padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
        Spacer(Modifier.width(12.dp))
        Text(stringResource(R.string.booking_confirming_payment), color = MaterialTheme.colorScheme.onSecondaryContainer)
    }
}

@Composable
private fun WhenCard(booking: Booking) {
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
                Text(
                    Formatters.money(booking.priceCents, booking.currency),
                    style = MaterialTheme.typography.titleLarge.merge(NumericStyle),
                )
            }
        }
    }
}

@Composable
private fun VenueCard(booking: Booking, onOpenCompany: (String) -> Unit) {
    val company = booking.company
    Card(
        onClick = { onOpenCompany(company.id) },
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(Modifier.padding(Spacing.lg)) {
            Text(company.name, style = MaterialTheme.typography.titleMedium)
            Text(
                "${company.address}, ${company.city}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(12.dp))
            ContactActions(
                phone = company.phone,
                email = company.email,
                website = null,
                latitude = company.latitude,
                longitude = company.longitude,
                name = company.name,
                address = "${company.address}, ${company.city}",
                modifier = Modifier.fillMaxWidth(),
            )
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
