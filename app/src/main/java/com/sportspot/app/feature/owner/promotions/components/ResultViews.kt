package com.sportspot.app.feature.owner.promotions.components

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.components.text.FitText
import com.sportspot.app.core.designsystem.theme.DealText
import com.sportspot.app.core.designsystem.theme.NumericStyle
import com.sportspot.app.core.designsystem.theme.Spacing
import com.sportspot.app.core.designsystem.theme.chartColors
import com.sportspot.app.core.model.CustomersEffect
import com.sportspot.app.core.model.HoursComparison
import com.sportspot.app.core.model.PromotionResult
import com.sportspot.app.core.util.Formatters
import kotlin.math.abs
import kotlin.math.roundToInt

/** The verdict in one coloured line and one plain sentence: the first thing an owner reads. */
@Composable
fun VerdictBanner(result: PromotionResult, currency: String, modifier: Modifier = Modifier) {
    val color = result.verdict.color
    Row(
        modifier
            .fillMaxWidth()
            .background(color.copy(alpha = 0.10f), MaterialTheme.shapes.medium)
            .padding(Spacing.md)
            .semantics(mergeDescendants = true) {},
        verticalAlignment = Alignment.Top,
    ) {
        Icon(result.verdict.icon, null, tint = color, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(10.dp))
        Column {
            Text(verdictTitle(result.verdict), style = MaterialTheme.typography.titleSmall, color = color)
            Text(verdictMessage(result, currency), style = MaterialTheme.typography.bodyMedium)
        }
    }
}

/** "12 bookings · €384 earned · €96 discount": what it did, in money. */
@Composable
fun KeyNumbers(result: PromotionResult, currency: String, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        Number(stringResource(R.string.promo_result_bookings), result.bookings.toString(), Modifier.weight(1f))
        Number(stringResource(R.string.promo_result_earned), Formatters.money(result.revenueCents, currency), Modifier.weight(1f))
        Number(
            stringResource(R.string.promo_result_discount),
            Formatters.money(result.discountCents, currency),
            Modifier.weight(1f),
        )
    }
}

@Composable
private fun Number(label: String, value: String, modifier: Modifier = Modifier, valueColor: Color = Color.Unspecified) {
    Column(
        modifier
            .background(MaterialTheme.colorScheme.surfaceContainerLow, MaterialTheme.shapes.medium)
            .padding(horizontal = 10.dp, vertical = 8.dp),
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
        FitText(value, style = MaterialTheme.typography.titleMedium.merge(NumericStyle), color = valueColor)
    }
}

/**
 * The deal's hours: how full they were before and while it ran (two bars), the bookings and money
 * on both sides, the extra after the discount, and the other hours as a check on the season.
 */
@Composable
fun HoursComparisonView(hours: HoursComparison, currency: String, modifier: Modifier = Modifier, compact: Boolean = false) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (!hours.hasBefore) {
            Text(
                stringResource(R.string.promo_hours_no_before),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            FullBar(stringResource(R.string.promo_hours_during), hours.occupancyDuringPercent, chartColors.magnitude)
            return@Column
        }
        FullBar(stringResource(R.string.promo_hours_before), hours.occupancyBeforePercent, MaterialTheme.colorScheme.outline)
        FullBar(stringResource(R.string.promo_hours_during), hours.occupancyDuringPercent, chartColors.magnitude)
        if (!compact) {
            Spacer(Modifier.height(4.dp))
            CompareRow(
                stringResource(R.string.promo_hours_bookings),
                hours.bookingsBefore.toString(),
                hours.bookingsDuring.toString(),
            )
            CompareRow(
                stringResource(R.string.promo_hours_revenue),
                Formatters.money(hours.revenueBeforeCents, currency),
                Formatters.money(hours.revenueDuringCents, currency),
            )
        }
        val extra = hours.extraRevenueCents
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                stringResource(R.string.promo_hours_extra),
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f),
            )
            Text(
                (if (extra >= 0) "+" else "−") + Formatters.money(abs(extra), currency),
                style = MaterialTheme.typography.titleMedium.merge(NumericStyle),
                color = if (extra > 0) DealText else if (extra < 0) MaterialTheme.colorScheme.error else Color.Unspecified,
            )
        }
        if (!compact) {
            Text(
                seasonCheck(hours),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** "Other hours went from 30% to 32%: the change comes from the deal, not the season." */
@Composable
private fun seasonCheck(hours: HoursComparison): String {
    val before = hours.otherOccupancyBeforePercent.roundToInt()
    val after = hours.otherOccupancyDuringPercent.roundToInt()
    val dealGain = hours.occupancyDuringPercent - hours.occupancyBeforePercent
    val otherGain = hours.otherOccupancyDuringPercent - hours.otherOccupancyBeforePercent
    val message = when {
        dealGain <= 0 -> R.string.promo_season_no_gain
        otherGain >= dealGain * 0.7 -> R.string.promo_season_everywhere
        else -> R.string.promo_season_deal
    }
    return stringResource(message, before, after)
}

@Composable
private fun FullBar(label: String, percent: Double, color: Color) {
    val value = percent.roundToInt()
    val track = chartColors.track
    val spoken = "$label: $value%"
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.semantics { contentDescription = spoken }) {
        Text(
            label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.widthIn(min = 72.dp, max = 110.dp).clearAndSetSemantics { },
        )
        Spacer(Modifier.width(8.dp))
        Canvas(Modifier.weight(1f).height(14.dp).clearAndSetSemantics { }) {
            val radius = CornerRadius(4.dp.toPx())
            drawRoundRect(track, cornerRadius = radius)
            val w = size.width * (percent.coerceIn(0.0, 100.0) / 100).toFloat()
            if (w > 0f) drawRoundRect(color, Offset.Zero, Size(w.coerceAtLeast(4.dp.toPx()), size.height), radius)
        }
        Spacer(Modifier.width(8.dp))
        Text(
            stringResource(R.string.promo_full_percent, value),
            style = MaterialTheme.typography.labelLarge.merge(NumericStyle),
            modifier = Modifier.widthIn(min = 48.dp).clearAndSetSemantics { },
        )
    }
}

@Composable
private fun CompareRow(label: String, before: String, during: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Text(before, style = MaterialTheme.typography.bodyMedium.merge(NumericStyle), color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text("  →  ", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(during, style = MaterialTheme.typography.titleSmall.merge(NumericStyle))
    }
}

/**
 * Who used it: one bar split into new and returning people, then the lasting effect: how many of
 * the new ones came back later and paid full price.
 */
@Composable
fun PeopleView(people: CustomersEffect, currency: String, modifier: Modifier = Modifier) {
    val colors = chartColors
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (people.customers == 0) {
            Text(
                stringResource(R.string.promo_people_none),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            return@Column
        }
        Canvas(Modifier.fillMaxWidth().height(14.dp).clearAndSetSemantics { }) {
            val gap = if (people.new > 0 && people.returning > 0) 2.dp.toPx() else 0f
            val usable = size.width - gap
            val newW = usable * people.new / people.customers
            val radius = CornerRadius(4.dp.toPx())
            if (people.new > 0) drawRoundRect(colors.atVenue, Offset.Zero, Size(newW, size.height), radius)
            if (people.returning > 0) {
                drawRoundRect(colors.online, Offset(newW + gap, 0f), Size(usable - newW, size.height), radius)
            }
        }
        Legend(colors.atVenue, pluralStringResource(R.plurals.promo_people_new, people.new, people.new))
        Legend(colors.online, pluralStringResource(R.plurals.promo_people_returning, people.returning, people.returning))
        if (people.new > 0) {
            Spacer(Modifier.height(2.dp))
            Text(
                if (people.cameBack == 0) {
                    stringResource(R.string.promo_people_came_back_none)
                } else {
                    pluralStringResource(
                        R.plurals.promo_people_came_back,
                        people.new,
                        people.cameBack,
                        people.new,
                        Formatters.money(people.cameBackRevenueCents, currency),
                    )
                },
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

@Composable
private fun Legend(color: Color, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(10.dp).background(color, RoundedCornerShape(2.dp)))
        Spacer(Modifier.width(8.dp))
        Text(text, style = MaterialTheme.typography.bodyMedium)
    }
}
