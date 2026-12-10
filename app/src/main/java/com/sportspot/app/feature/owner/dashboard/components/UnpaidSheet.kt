package com.sportspot.app.feature.owner.dashboard.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.components.sheet.AppBottomSheet
import com.sportspot.app.core.designsystem.layout.Layout
import com.sportspot.app.core.designsystem.theme.NumericStyle
import com.sportspot.app.core.designsystem.theme.Spacing
import com.sportspot.app.core.model.Booking
import com.sportspot.app.core.util.Formatters

/** Played, pay-at-the-venue bookings nobody marked as paid: tick them off as the money comes in. */
@Composable
fun UnpaidSheet(
    bookings: List<Booking>?,
    payingId: String?,
    onDismiss: () -> Unit,
    onMarkPaid: (String) -> Unit,
    onOpen: (String) -> Unit,
) {
    AppBottomSheet(onDismissRequest = onDismiss) {
        Column(Modifier.fillMaxWidth().navigationBarsPadding().padding(bottom = Spacing.lg)) {
            Text(
                stringResource(R.string.dashboard_to_collect_title),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(horizontal = Layout.gutter),
            )
            Text(
                stringResource(R.string.dashboard_to_collect_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = Layout.gutter, vertical = 4.dp),
            )
            when {
                bookings == null -> Box(Modifier.fillMaxWidth().heightIn(min = 120.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
                bookings.isEmpty() -> Text(
                    stringResource(R.string.dashboard_to_collect_done),
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(Layout.gutter),
                )
                else -> LazyColumn(Modifier.heightIn(max = 480.dp)) {
                    items(bookings, key = { it.id }) { booking ->
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clickable { onOpen(booking.id) }
                                .padding(horizontal = Layout.gutter, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(booking.customer.name, style = MaterialTheme.typography.bodyLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                val start = Formatters.zoned(booking.startAt, booking.company.timezone)
                                Text(
                                    "${Formatters.day(start)} · ${Formatters.time(start)} · ${booking.field.name}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Spacer(Modifier.width(Spacing.sm))
                            Text(Formatters.money(booking.priceCents, booking.currency), style = MaterialTheme.typography.titleSmall.merge(NumericStyle))
                            Spacer(Modifier.width(Spacing.sm))
                            FilledTonalButton(onClick = { onMarkPaid(booking.id) }, enabled = payingId == null) {
                                if (payingId == booking.id) CircularProgressIndicator(Modifier.width(16.dp), strokeWidth = 2.dp)
                                else Text(stringResource(R.string.dashboard_mark_paid_short))
                            }
                        }
                        HorizontalDivider(Modifier.padding(horizontal = Layout.gutter), color = MaterialTheme.colorScheme.outlineVariant)
                    }
                }
            }
        }
    }
}
