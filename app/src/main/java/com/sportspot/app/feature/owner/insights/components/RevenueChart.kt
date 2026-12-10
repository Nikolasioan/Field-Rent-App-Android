package com.sportspot.app.feature.owner.insights.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.background
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.theme.NumericStyle
import com.sportspot.app.core.designsystem.theme.chartColors
import com.sportspot.app.core.model.Granularity
import com.sportspot.app.core.model.RevenueBucket
import com.sportspot.app.core.util.Formatters
import com.sportspot.app.feature.owner.insights.InsightsMath
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle as DateTextStyle
import java.util.Locale

/**
 * Revenue per day, week or month as thin bars from a shared baseline. Money earned is solid; money
 * already booked for the rest of a running period sits on top, lighter. Tap a bar for its numbers.
 */
@Composable
fun RevenueChart(
    buckets: List<RevenueBucket>,
    granularity: Granularity,
    currency: String,
    modifier: Modifier = Modifier,
) {
    if (buckets.isEmpty()) return
    var selected by remember(buckets) { mutableStateOf<Int?>(null) }
    val colors = chartColors
    val measurer = rememberTextMeasurer()
    val axisStyle = MaterialTheme.typography.labelSmall.merge(NumericStyle).copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    val hasAhead = buckets.any { it.upcomingRevenueCents > 0 }
    val maxCents = buckets.maxOf { it.revenueCents + it.upcomingRevenueCents }
    val top = InsightsMath.niceCeiling(maxCents.toDouble())
    val locale = Locale.getDefault()

    val total = buckets.sumOf { it.revenueCents }
    val best = buckets.maxBy { it.revenueCents }
    val summary = stringResource(
        R.string.cd_revenue_chart,
        Formatters.money(total, currency),
        bucketLabel(best, granularity, locale),
        Formatters.money(best.revenueCents, currency),
    )

    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // Details of the tapped bar, or a hint.
        Box(Modifier.fillMaxWidth().heightIn(min = 40.dp), contentAlignment = Alignment.CenterStart) {
            val index = selected
            if (index == null) {
                Text(
                    stringResource(R.string.insights_tap_bar),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                val bucket = buckets[index]
                Column {
                    Text(bucketLabel(bucket, granularity, locale), style = MaterialTheme.typography.labelLarge)
                    val parts = buildList {
                        add(stringResource(R.string.insights_bar_earned, Formatters.money(bucket.revenueCents, currency)))
                        if (bucket.upcomingRevenueCents > 0) {
                            add(stringResource(R.string.insights_bar_ahead, Formatters.money(bucket.upcomingRevenueCents, currency)))
                        }
                        add(pluralStringResource(R.plurals.owner_stat_bookings_count, bucket.bookings, bucket.bookings))
                    }
                    Text(parts.joinToString(" · "), style = MaterialTheme.typography.bodySmall.merge(NumericStyle))
                }
            }
        }
        Canvas(
            Modifier
                .fillMaxWidth()
                .height(180.dp)
                .semantics { contentDescription = summary }
                .pointerInput(buckets) {
                    detectTapGestures { offset ->
                        val plotLeft = AXIS_WIDTH.toPx()
                        val slot = (size.width - plotLeft) / buckets.size
                        val i = ((offset.x - plotLeft) / slot).toInt()
                        selected = if (i in buckets.indices && i != selected) i else null
                    }
                },
        ) {
            val plotLeft = AXIS_WIDTH.toPx()
            val labelHeight = 18.dp.toPx()
            val plotBottom = size.height - labelHeight
            val plotHeight = plotBottom - 6.dp.toPx()
            fun y(cents: Double) = plotBottom - (cents / top * plotHeight).toFloat()

            // Recessive grid: baseline, middle and top, labelled on the left.
            listOf(0.0, top / 2, top).forEach { value ->
                val gy = y(value)
                drawLine(gridColor, Offset(plotLeft, gy), Offset(size.width, gy), strokeWidth = 1.dp.toPx())
                drawAxisLabel(measurer, Formatters.money(((value / 100).toInt() * 100), currency), axisStyle, gy)
            }

            val slot = (size.width - plotLeft) / buckets.size
            val barWidth = (slot * 0.62f).coerceIn(3.dp.toPx(), 28.dp.toPx())
            val gap = 2.dp.toPx()
            buckets.forEachIndexed { i, bucket ->
                val dim = selected != null && selected != i
                val x = plotLeft + slot * i + (slot - barWidth) / 2
                val earnedTop = y(bucket.revenueCents.toDouble())
                val aheadTop = y((bucket.revenueCents + bucket.upcomingRevenueCents).toDouble())
                val solid = colors.magnitude.copy(alpha = if (dim) 0.35f else 1f)
                val light = colors.magnitude.copy(alpha = if (dim) 0.15f else 0.38f)
                val hasEarned = bucket.revenueCents > 0
                if (hasEarned) drawBar(x, earnedTop, barWidth, plotBottom, solid, roundTop = bucket.upcomingRevenueCents == 0)
                if (bucket.upcomingRevenueCents > 0) {
                    val bottom = if (hasEarned) earnedTop - gap else plotBottom
                    drawBar(x, aheadTop, barWidth, bottom, light, roundTop = true)
                }
                if (showLabel(i, buckets, granularity)) {
                    val text = axisLabel(bucket, granularity, buckets.size, locale)
                    val layout = measurer.measure(text, axisStyle)
                    val lx = (x + barWidth / 2 - layout.size.width / 2).coerceIn(plotLeft, size.width - layout.size.width)
                    drawText(layout, topLeft = Offset(lx, plotBottom + 4.dp.toPx()))
                }
            }
        }
        if (hasAhead) {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                LegendItem(colors.magnitude, stringResource(R.string.insights_legend_earned))
                LegendItem(colors.magnitude.copy(alpha = 0.38f), stringResource(R.string.insights_legend_ahead))
            }
        }
    }
}

private val AXIS_WIDTH = 44.dp

private fun DrawScope.drawAxisLabel(measurer: TextMeasurer, text: String, style: TextStyle, y: Float) {
    val layout = measurer.measure(text, style)
    drawText(layout, topLeft = Offset(0f, (y - layout.size.height / 2f).coerceAtLeast(0f)))
}

/** A bar with its data end (the top) rounded 4dp and a square foot on the baseline. */
private fun DrawScope.drawBar(x: Float, top: Float, width: Float, bottom: Float, color: Color, roundTop: Boolean) {
    if (bottom - top < 0.5f) return
    val r = if (roundTop) minOf(4.dp.toPx(), width / 2, bottom - top) else 0f
    val path = Path().apply {
        addRoundRect(
            RoundRect(
                left = x, top = top, right = x + width, bottom = bottom,
                topLeftCornerRadius = CornerRadius(r), topRightCornerRadius = CornerRadius(r),
                bottomLeftCornerRadius = CornerRadius.Zero, bottomRightCornerRadius = CornerRadius.Zero,
            ),
        )
    }
    drawPath(path, color)
}

@Composable
fun LegendItem(color: Color, label: String, modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(10.dp).background(color, RoundedCornerShape(2.dp)))
        Spacer(Modifier.width(6.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

private fun showLabel(index: Int, buckets: List<RevenueBucket>, granularity: Granularity): Boolean = when {
    buckets.size <= 8 -> true
    granularity == Granularity.DAY -> {
        val day = LocalDate.parse(buckets[index].start).dayOfMonth
        day == 1 || (day % 5 == 0 && day <= 25)
    }
    granularity == Granularity.WEEK -> index % 4 == 0
    else -> true
}

private fun axisLabel(bucket: RevenueBucket, granularity: Granularity, count: Int, locale: Locale): String {
    val start = LocalDate.parse(bucket.start)
    return when (granularity) {
        Granularity.DAY -> if (count <= 8) start.dayOfWeek.getDisplayName(DateTextStyle.SHORT, locale) else start.dayOfMonth.toString()
        Granularity.WEEK -> start.format(DateTimeFormatter.ofPattern("d MMM", locale))
        Granularity.MONTH -> start.month.getDisplayName(DateTextStyle.NARROW_STANDALONE, locale)
    }
}

private fun bucketLabel(bucket: RevenueBucket, granularity: Granularity, locale: Locale): String {
    val start = LocalDate.parse(bucket.start)
    return when (granularity) {
        Granularity.DAY -> Formatters.longDay(start)
        Granularity.WEEK -> {
            val end = LocalDate.parse(bucket.end).minusDays(1)
            val f = DateTimeFormatter.ofPattern("d MMM", locale)
            "${start.format(f)} – ${end.format(f)}"
        }
        Granularity.MONTH -> start.month.getDisplayName(DateTextStyle.FULL_STANDALONE, locale).replaceFirstChar { it.uppercase(locale) }
    }
}
