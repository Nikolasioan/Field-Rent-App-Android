package com.sportspot.app.core.designsystem.components.status

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.theme.SuccessColor
import com.sportspot.app.core.designsystem.theme.WarningColor
import com.sportspot.app.core.model.BookingSource
import com.sportspot.app.core.model.BookingStatus
import com.sportspot.app.core.model.PaymentMethod
import com.sportspot.app.core.model.PaymentStatus

@Composable
fun StatusPill(text: String, color: Color, modifier: Modifier = Modifier) {
    Text(
        text,
        style = MaterialTheme.typography.labelMedium,
        color = color,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier
            .background(color.copy(alpha = 0.14f), MaterialTheme.shapes.small)
            .padding(horizontal = 10.dp, vertical = 4.dp),
    )
}

@Composable
fun BookingStatusPill(status: BookingStatus, modifier: Modifier = Modifier) {
    val (label, color) = when (status) {
        BookingStatus.CONFIRMED -> R.string.status_confirmed to SuccessColor
        BookingStatus.PENDING_PAYMENT -> R.string.status_pending_payment to WarningColor
        BookingStatus.CANCELLED -> R.string.status_cancelled to MaterialTheme.colorScheme.error
        BookingStatus.EXPIRED -> R.string.status_expired to MaterialTheme.colorScheme.outline
    }
    StatusPill(stringResource(label), color, modifier)
}

@Composable
fun PaymentStatusPill(method: PaymentMethod, status: PaymentStatus, modifier: Modifier = Modifier) {
    val (label, color) = when (status) {
        PaymentStatus.PAID -> (if (method == PaymentMethod.ONLINE) R.string.payment_paid_online else R.string.payment_paid) to SuccessColor
        PaymentStatus.REFUNDED -> R.string.payment_refunded to MaterialTheme.colorScheme.tertiary
        PaymentStatus.UNPAID ->
            (if (method == PaymentMethod.ON_SITE) R.string.payment_pay_at_venue else R.string.payment_unpaid) to
                MaterialTheme.colorScheme.onSurfaceVariant
    }
    StatusPill(stringResource(label), color, modifier)
}

/** How a booking reached the venue: only shown for the ones the venue entered (phone, walk-in), and
 *  for weekly series. App bookings are the default and need no label. */
@Composable
fun BookingSourcePill(source: BookingSource, weekly: Boolean, modifier: Modifier = Modifier) {
    val label = when {
        weekly -> R.string.source_weekly
        source == BookingSource.PHONE -> R.string.source_phone
        source == BookingSource.WALK_IN -> R.string.source_walk_in
        else -> return
    }
    StatusPill(stringResource(label), MaterialTheme.colorScheme.primary, modifier)
}

@Composable
fun NoShowPill(modifier: Modifier = Modifier) {
    StatusPill(stringResource(R.string.booking_no_show), MaterialTheme.colorScheme.error, modifier)
}
