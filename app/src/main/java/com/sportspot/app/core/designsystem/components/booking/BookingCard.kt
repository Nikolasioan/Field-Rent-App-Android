package com.sportspot.app.core.designsystem.components.booking

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import com.sportspot.app.core.designsystem.components.status.BookingStatusPill
import com.sportspot.app.core.designsystem.components.status.PaymentStatusPill
import com.sportspot.app.core.designsystem.theme.NumericStyle
import com.sportspot.app.core.model.Booking
import com.sportspot.app.core.util.Formatters

/**
 * Booking summary with a "ticket" date block. [showCustomer] switches the subtitle from the venue
 * (player view) to the customer (company view).
 */
@Composable
fun BookingCard(booking: Booking, onClick: () -> Unit, modifier: Modifier = Modifier, showCustomer: Boolean = false) {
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
            Column(
                Modifier
                    .size(width = 64.dp, height = 72.dp)
                    .background(accent.copy(alpha = 0.12f), MaterialTheme.shapes.medium),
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
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    Formatters.timeRange(booking.startAt, booking.endAt, booking.company.timezone),
                    style = MaterialTheme.typography.titleMedium.merge(NumericStyle),
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    if (showCustomer) "${booking.customer.name} · ${booking.field.name}" else booking.company.name,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (!showCustomer) {
                    Text(
                        booking.field.name,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    BookingStatusPill(booking.status)
                    PaymentStatusPill(booking.paymentMethod, booking.paymentStatus)
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                SportBadge(booking.field.sport, size = 28.dp)
                Spacer(Modifier.height(8.dp))
                Text(
                    Formatters.money(booking.priceCents, booking.currency),
                    style = MaterialTheme.typography.titleSmall.merge(NumericStyle),
                )
            }
        }
    }
}
