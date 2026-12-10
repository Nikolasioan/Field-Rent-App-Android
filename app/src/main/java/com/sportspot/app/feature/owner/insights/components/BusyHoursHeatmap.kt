package com.sportspot.app.feature.owner.insights.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.NightsStay
import androidx.compose.material3.Icon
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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.theme.NumericStyle
import com.sportspot.app.core.designsystem.theme.chartColors
import com.sportspot.app.core.model.HeatCell
import com.sportspot.app.feature.owner.insights.InsightsMath
import java.time.DayOfWeek
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.roundToInt

/**
 * How full each hour of the week was: one row per day, one column per open hour, darker = fuller.
 * Closed hours stay empty. Tap a cell for its number; the busiest and quietest hours are spelled out.
 */
@Composable
fun BusyHoursHeatmap(cells: List<HeatCell>, modifier: Modifier = Modifier) {
    val hours = InsightsMath.hourRange(cells) ?: return
    val byKey = remember(cells) { cells.associateBy { it.weekday to it.hour } }
    var selected by remember(cells) { mutableStateOf<HeatCell?>(null) }
    val colors = chartColors
    val measurer = rememberTextMeasurer()
    val labelStyle = MaterialTheme.typography.labelSmall.merge(NumericStyle).copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
    val selectedRing = MaterialTheme.colorScheme.onSurface
    val locale = Locale.getDefault()
    val days = (1..7).map { DayOfWeek.of(it).getDisplayName(TextStyle.SHORT, locale) }
    val extremes = InsightsMath.busiestAndQuietest(cells)
    val description = extremes?.let { (busy, quiet) ->
        stringResource(
            R.string.cd_heatmap,
            spotLabel(busy, locale),
            busy.percent.roundToInt(),
            spotLabel(quiet, locale),
            quiet.percent.roundToInt(),
        )
    } ?: stringResource(R.string.insights_heatmap_empty)

    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Box(Modifier.fillMaxWidth().heightIn(min = 20.dp)) {
            val cell = selected
            Text(
                if (cell == null) stringResource(R.string.insights_tap_cell)
                else stringResource(
                    R.string.insights_cell_detail,
                    spotLabel(InsightsMath.Spot(cell.weekday, cell.hour, cell.percent), locale),
                    cell.percent.roundToInt(),
                ),
                style = if (cell == null) MaterialTheme.typography.bodySmall else MaterialTheme.typography.labelLarge,
                color = if (cell == null) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
            )
        }
        val rowHeight = 24.dp
        Canvas(
            Modifier
                .fillMaxWidth()
                .height(rowHeight * 7 + 20.dp)
                .semantics { contentDescription = description }
                .pointerInput(cells) {
                    detectTapGestures { offset ->
                        val left = DAY_LABEL_WIDTH.toPx()
                        val cellWidth = (size.width - left) / hours.count()
                        val hour = hours.first + ((offset.x - left) / cellWidth).toInt()
                        val weekday = (offset.y / rowHeight.toPx()).toInt() + 1
                        val hit = byKey[weekday to hour]?.takeIf { offset.x >= left && it.offeredMinutes > 0 }
                        selected = if (hit == selected) null else hit
                    }
                },
        ) {
            val left = DAY_LABEL_WIDTH.toPx()
            val cellWidth = (size.width - left) / hours.count()
            val h = rowHeight.toPx()
            val gap = 2.dp.toPx()
            val radius = CornerRadius(3.dp.toPx())
            days.forEachIndexed { row, name ->
                val layout = measurer.measure(name, labelStyle)
                drawText(layout, topLeft = Offset(0f, row * h + (h - layout.size.height) / 2))
                for (hour in hours) {
                    val cell = byKey[(row + 1) to hour] ?: continue
                    if (cell.offeredMinutes <= 0) continue
                    val topLeft = Offset(left + (hour - hours.first) * cellWidth + gap / 2, row * h + gap / 2)
                    val cellSize = Size(cellWidth - gap, h - gap)
                    drawRoundRect(heat(colors.track, colors.magnitude, cell.percent), topLeft, cellSize, radius)
                    if (cell == selected) drawRoundRect(selectedRing, topLeft, cellSize, radius, style = Stroke(2.dp.toPx()))
                }
            }
            // Hour labels under the grid, every few hours so they never collide.
            val every = if (hours.count() > 12) 3 else 2
            for (hour in hours) {
                if ((hour - hours.first) % every != 0) continue
                val layout = measurer.measure("%02d".format(hour), labelStyle)
                val x = left + (hour - hours.first) * cellWidth
                drawText(layout, topLeft = Offset(x.coerceAtMost(size.width - layout.size.width), 7 * h + 4.dp.toPx()))
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("0%", style = labelStyle)
            Spacer(Modifier.width(6.dp))
            Box(
                Modifier
                    .width(96.dp)
                    .height(8.dp)
                    .background(Brush.horizontalGradient(listOf(colors.track, colors.magnitude)), RoundedCornerShape(4.dp)),
            )
            Spacer(Modifier.width(6.dp))
            Text(stringResource(R.string.insights_heatmap_full), style = labelStyle)
        }
        extremes?.let { (busy, quiet) ->
            ExtremeRow(Icons.Outlined.LocalFireDepartment, stringResource(R.string.insights_busiest, spotLabel(busy, locale), busy.percent.roundToInt()))
            ExtremeRow(Icons.Outlined.NightsStay, stringResource(R.string.insights_quietest, spotLabel(quiet, locale), quiet.percent.roundToInt()))
        }
    }
}

private val DAY_LABEL_WIDTH = 40.dp

/** Sequential, one hue: an empty hour is the track colour, a full one the strong colour. */
private fun heat(track: Color, strong: Color, percent: Double): Color =
    if (percent <= 0.0) track else lerp(track, strong, (0.18f + 0.82f * (percent / 100).toFloat()).coerceIn(0f, 1f))

private fun spotLabel(spot: InsightsMath.Spot, locale: Locale): String =
    DayOfWeek.of(spot.weekday).getDisplayName(TextStyle.FULL, locale).replaceFirstChar { it.uppercase(locale) } +
        " %02d:00–%02d:00".format(spot.hour, (spot.hour + 1) % 24)

@Composable
private fun ExtremeRow(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, Modifier.size(18.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.width(8.dp))
        Text(text, style = MaterialTheme.typography.bodyMedium)
    }
}
