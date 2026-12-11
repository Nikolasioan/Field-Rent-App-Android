package com.sportspot.app.core.designsystem.components.booking

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sportspot.app.core.designsystem.components.sport.SportBadge
import com.sportspot.app.core.designsystem.components.sport.color
import com.sportspot.app.core.designsystem.components.status.BookingSourcePill
import com.sportspot.app.core.designsystem.components.status.BookingStatusPill
import com.sportspot.app.core.designsystem.components.status.NoShowPill
import com.sportspot.app.core.designsystem.components.status.PaymentStatusPill
import com.sportspot.app.core.designsystem.components.text.FitText
import com.sportspot.app.core.designsystem.theme.NumericStyle
import com.sportspot.app.core.model.Booking
import com.sportspot.app.core.util.Formatters

/**
 * Booking summary with a "ticket" date block. [showCustomer] switches the subtitle from the venue
 * (player view) to the customer (company view). In lists that already show a single day (the owner's
 * calendar and today's bookings) pass [showDate] = false: the block then shows the start and end
 * time instead of repeating the same date on every card, and the customer's name leads.
 */
@Composable
fun BookingCard(
    booking: Booking,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    showCustomer: Boolean = false,
    showDate: Boolean = true,
) {
    val start = Formatters.zoned(booking.startAt, booking.company.timezone)
    val accent = booking.field.sport.color
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            if (showDate) {
                Column(
                    Modifier
                        .widthIn(min = 64.dp)
                        .heightIn(min = 72.dp)
                        .background(accent.copy(alpha = 0.12f), MaterialTheme.shapes.medium)
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text(
                        Formatters.shortWeekday(start.toLocalDate()),
                        style = MaterialTheme.typography.labelMedium,
                        color = accent,
                    )
                    Text(
                        start.dayOfMonth.toString(),
                        style = MaterialTheme.typography.headlineSmall.merge(NumericStyle),
                    )
                    Text(
                        start.month.getDisplayName(java.time.format.TextStyle.SHORT, java.util.Locale.getDefault()),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                TimeBlock(booking, accent)
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (showDate) {
                        FitText(
                            Formatters.timeRange(booking.startAt, booking.endAt, booking.company.timezone),
                            style = MaterialTheme.typography.titleMedium.merge(NumericStyle),
                            modifier = Modifier.weight(1f),
                        )
                    } else {
                        Text(
                            booking.customer.name,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(
                        Formatters.money(booking.priceCents, booking.currency),
                        style = MaterialTheme.typography.titleSmall.merge(NumericStyle),
                    )
                }
                Spacer(Modifier.height(2.dp))
                if (showDate) {
                    Text(
                        if (showCustomer) "${booking.customer.name} · ${booking.field.name}" else booking.company.name,
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (!showCustomer || !showDate) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        SportBadge(booking.field.sport, size = 18.dp)
                        Spacer(Modifier.width(6.dp))
                        Text(
                            booking.field.name,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                // Pills wrap to a second line on narrow screens and with large text.
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (booking.noShow) NoShowPill() else BookingStatusPill(booking.status)
                    PaymentStatusPill(booking.paymentMethod, booking.paymentStatus)
                    if (showCustomer) BookingSourcePill(booking.source, weekly = booking.seriesId != null)
                }
            }
        }
    }
}

/** Start time large, end time under it: the "ticket" block for single-day lists. */
@Composable
private fun TimeBlock(booking: Booking, accent: androidx.compose.ui.graphics.Color) {
    val zone = booking.company.timezone
    Column(
        Modifier
            .widthIn(min = 64.dp)
            .heightIn(min = 64.dp)
            .background(accent.copy(alpha = 0.12f), MaterialTheme.shapes.medium)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            Formatters.time(Formatters.zoned(booking.startAt, zone)),
            style = MaterialTheme.typography.titleMedium.merge(NumericStyle),
        )
        Text(
            Formatters.time(Formatters.zoned(booking.endAt, zone)),
            style = MaterialTheme.typography.labelMedium.merge(NumericStyle),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
