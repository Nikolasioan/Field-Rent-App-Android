package com.sportspot.app.feature.owner.schedule.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.sportspot.app.core.designsystem.labels.weekdayShort
import com.sportspot.app.core.designsystem.theme.Spacing
import com.sportspot.app.core.model.AvailabilityRule
import java.time.LocalTime

private const val DAY_MINUTES = 24 * 60

/** At-a-glance week: one 24h track per weekday with the opening windows drawn on it. */
@Composable
fun WeekOverview(rules: List<AvailabilityRule>, modifier: Modifier = Modifier) {
    val active = rules.filter { it.isActive }
    val track = MaterialTheme.colorScheme.surfaceVariant
    val fill = MaterialTheme.colorScheme.primary
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(Modifier.padding(Spacing.lg), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            (1..7).forEach { day ->
                val windows = active.filter { day in it.weekdays }.map { minutes(it.startTime) to endMinutes(it.endTime) }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(weekdayShort(day), style = MaterialTheme.typography.labelMedium, modifier = Modifier.width(40.dp))
                    Canvas(Modifier.weight(1f).height(14.dp)) {
                        val radius = CornerRadius(size.height / 2, size.height / 2)
                        drawRoundRect(track, cornerRadius = radius)
                        windows.forEach { (start, end) ->
                            val x = size.width * start / DAY_MINUTES
                            val w = size.width * (end - start) / DAY_MINUTES
                            drawRoundRect(fill, topLeft = Offset(x, 0f), size = Size(w, size.height), cornerRadius = radius)
                        }
                    }
                }
            }
            Row(Modifier.fillMaxWidth().padding(start = 40.dp)) {
                listOf("00", "06", "12", "18", "24").forEachIndexed { index, label ->
                    Text(
                        label,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f),
                        textAlign = if (index == 4) TextAlign.End else TextAlign.Start,
                    )
                }
            }
        }
    }
}

private fun minutes(apiTime: String): Int = LocalTime.parse(apiTime).toSecondOfDay() / 60

private fun endMinutes(apiTime: String): Int = minutes(apiTime).let { if (it == 0) DAY_MINUTES else it }
