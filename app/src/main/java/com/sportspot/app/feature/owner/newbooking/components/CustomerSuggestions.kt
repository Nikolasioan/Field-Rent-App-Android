package com.sportspot.app.feature.owner.newbooking.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.theme.Spacing
import com.sportspot.app.core.model.Customer

/** Past customers matching what's typed: one tap fills name, phone and email. */
@Composable
fun CustomerSuggestions(customers: List<Customer>, onPick: (Customer) -> Unit, modifier: Modifier = Modifier) {
    OutlinedCard(modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium) {
        Text(
            stringResource(R.string.new_booking_past_customers),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = Spacing.md, top = Spacing.sm, end = Spacing.md),
        )
        customers.forEachIndexed { index, customer ->
            if (index > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Row(
                Modifier
                    .fillMaxWidth()
                    .clickable { onPick(customer) }
                    .padding(horizontal = Spacing.md, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Outlined.History, null, Modifier.size(20.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.width(Spacing.md))
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(customer.name, style = MaterialTheme.typography.bodyLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        if (customer.isRegistered) {
                            Spacer(Modifier.width(4.dp))
                            Icon(Icons.Outlined.Verified, stringResource(R.string.owner_customer_registered), Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                    CustomerHistory(customer)
                }
            }
        }
    }
}

/** "4 bookings · 01234" and, in amber, "2 no-shows" when they didn't always come. */
@Composable
fun CustomerHistory(customer: Customer, modifier: Modifier = Modifier) {
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
        val parts = listOfNotNull(
            pluralStringResource(R.plurals.customer_bookings, customer.bookings, customer.bookings),
            customer.phone,
        )
        Text(
            parts.joinToString(" · "),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false),
        )
        if (customer.noShows > 0) {
            Icon(Icons.Outlined.WarningAmber, null, Modifier.size(14.dp), tint = MaterialTheme.colorScheme.error)
            Text(
                pluralStringResource(R.plurals.customer_no_shows, customer.noShows, customer.noShows),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
                maxLines = 1,
            )
        }
    }
}
