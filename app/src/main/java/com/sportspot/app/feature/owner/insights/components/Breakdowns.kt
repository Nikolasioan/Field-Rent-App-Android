package com.sportspot.app.feature.owner.insights.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.DirectionsWalk
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.components.sport.SportBadge
import com.sportspot.app.core.designsystem.theme.NumericStyle
import com.sportspot.app.core.designsystem.theme.chartColors
import com.sportspot.app.core.model.BookingSource
import com.sportspot.app.core.model.ChannelStats
import com.sportspot.app.core.model.FieldStats
import com.sportspot.app.core.model.PaymentsBreakdown
import com.sportspot.app.core.util.Formatters
import com.sportspot.app.feature.owner.insights.InsightsMath
import kotlin.math.roundToInt

/**
 * Where the money is: paid in the app, paid at the venue, still to collect, and lost to no-shows.
 * One bar split into parts (a 2dp gap between them), each part named with its amount below.
 */
@Composable
fun PaymentsBreakdownView(payments: PaymentsBreakdown, currency: String, onCollect: (() -> Unit)?, modifier: Modifier = Modifier) {
    val colors = chartColors
    val parts = listOf(
        Triple(colors.online, R.string.insights_paid_online, payments.onlineCents),
        Triple(colors.atVenue, R.string.insights_paid_at_venue, payments.atVenueCents),
        Triple(colors.toCollect, R.string.insights_to_collect, payments.toCollectCents),
        Triple(colors.lost, R.string.insights_lost_no_shows, payments.lostToNoShowsCents),
    )
    val total = payments.totalCents
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (total > 0) {
            Canvas(Modifier.fillMaxWidth().height(14.dp).clearAndSetSemantics { }) {
                val gap = 2.dp.toPx()
                val shown = parts.filter { it.third > 0 }
                val usable = size.width - gap * (shown.size - 1)
                var x = 0f
                shown.forEach { (color, _, cents) ->
                    val w = usable * cents / total
                    drawRoundRect(color, Offset(x, 0f), Size(w, size.height), CornerRadius(4.dp.toPx()))
                    x += w + gap
                }
            }
        }
        parts.forEach { (color, label, cents) ->
            if (cents == 0 && (label == R.string.insights_lost_no_shows || label == R.string.insights_to_collect)) return@forEach
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(10.dp).background(color, RoundedCornerShape(2.dp)))
                Spacer(Modifier.width(8.dp))
                Text(stringResource(label), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                Text(Formatters.money(cents, currency), style = MaterialTheme.typography.bodyMedium.merge(NumericStyle))
                Text(
                    " · ${InsightsMath.share(cents, total).roundToInt()}%",
                    style = MaterialTheme.typography.bodySmall.merge(NumericStyle),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        if (onCollect != null && payments.toCollectCents > 0) {
            TextButton(onClick = onCollect) { Text(stringResource(R.string.insights_see_unpaid)) }
        }
    }
}

/** How people booked: in the app, by phone or at the desk. Bars share one scale and one colour. */
@Composable
fun ChannelsView(channels: List<ChannelStats>, currency: String, modifier: Modifier = Modifier) {
    val total = channels.sumOf { it.bookings }
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        channels.forEach { channel ->
            val share = InsightsMath.share(channel.bookings, total)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        when (channel.source) {
                            BookingSource.APP -> Icons.Outlined.PhoneAndroid
                            BookingSource.PHONE -> Icons.Outlined.Phone
                            BookingSource.WALK_IN -> Icons.AutoMirrored.Outlined.DirectionsWalk
                        },
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        stringResource(
                            when (channel.source) {
                                BookingSource.APP -> R.string.source_app
                                BookingSource.PHONE -> R.string.source_phone
                                BookingSource.WALK_IN -> R.string.source_walk_in
                            },
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        pluralStringResource(R.plurals.owner_stat_bookings_count, channel.bookings, channel.bookings) +
                            " · ${share.roundToInt()}%",
                        style = MaterialTheme.typography.bodyMedium.merge(NumericStyle),
                    )
                }
                ShareBar(share / 100)
                if (channel.revenueCents > 0) {
                    Text(
                        Formatters.money(channel.revenueCents, currency),
                        style = MaterialTheme.typography.bodySmall.merge(NumericStyle),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

/** A thin horizontal bar on a track: 0..1. */
@Composable
fun ShareBar(fraction: Double, modifier: Modifier = Modifier, color: Color = chartColors.magnitude) {
    val track = chartColors.track
    Canvas(modifier.fillMaxWidth().height(8.dp).clearAndSetSemantics { }) {
        val r = CornerRadius(4.dp.toPx())
        drawRoundRect(track, cornerRadius = r)
        val w = (size.width * fraction.toFloat()).coerceIn(0f, size.width)
        if (w > 0f) drawRoundRect(color, size = Size(w.coerceAtLeast(size.height), size.height), cornerRadius = r)
    }
}

/** Fields from the one that earned most to the one that earned least, with how full each was. */
@Composable
fun FieldRanking(fields: List<FieldStats>, currency: String, modifier: Modifier = Modifier) {
    val top = fields.maxOfOrNull { it.revenueCents }?.takeIf { it > 0 } ?: 1
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        fields.forEachIndexed { index, field ->
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "${index + 1}",
                        style = MaterialTheme.typography.labelLarge.merge(NumericStyle),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.width(20.dp),
                    )
                    SportBadge(field.sport, size = 22.dp)
                    Spacer(Modifier.width(8.dp))
                    Text(field.name, style = MaterialTheme.typography.bodyLarge, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                    Text(Formatters.money(field.revenueCents, currency), style = MaterialTheme.typography.titleSmall.merge(NumericStyle))
                }
                ShareBar(field.revenueCents.toDouble() / top, Modifier.padding(start = 20.dp))
                Text(
                    stringResource(
                        R.string.insights_field_line,
                        pluralStringResource(R.plurals.owner_stat_bookings_count, field.bookings, field.bookings),
                        field.occupancyPercent.roundToInt(),
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 20.dp),
                )
            }
        }
    }
}

