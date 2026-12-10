package com.sportspot.app.feature.owner.newbooking.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DoNotDisturbOn
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.theme.NumericStyle
import com.sportspot.app.core.designsystem.theme.SuccessColor
import com.sportspot.app.core.model.OccurrenceProblem
import com.sportspot.app.core.model.SeriesPreview
import com.sportspot.app.core.util.Formatters

/** Each week of a weekly booking: free, or why not (someone booked it, the field is closed). */
@Composable
fun WeeklyPreview(preview: SeriesPreview?, loading: Boolean, timezone: String, currency: String, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        if (loading) LinearProgressIndicator(Modifier.fillMaxWidth())
        if (preview == null) return@Column
        val busy = preview.occurrences.size - preview.available
        Text(
            if (busy == 0) {
                pluralStringResource(R.plurals.new_booking_weeks_all_free, preview.available, preview.available)
            } else {
                stringResource(R.string.new_booking_weeks_some_busy, preview.available, preview.occurrences.size)
            },
            style = MaterialTheme.typography.titleSmall,
            color = if (busy == 0) SuccessColor else MaterialTheme.colorScheme.onSurface,
        )
        preview.occurrences.forEach { occurrence ->
            val start = Formatters.zoned(occurrence.startAt, timezone)
            val free = occurrence.problem == null
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    if (free) Icons.Outlined.CheckCircle else Icons.Outlined.DoNotDisturbOn,
                    contentDescription = null,
                    tint = if (free) SuccessColor else MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    Formatters.day(start) + " · " + Formatters.time(start),
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (free) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    when (occurrence.problem) {
                        null -> Formatters.money(occurrence.priceCents, currency)
                        OccurrenceProblem.TAKEN -> stringResource(R.string.new_booking_week_taken)
                        OccurrenceProblem.NOT_OFFERED -> stringResource(R.string.new_booking_week_closed)
                        OccurrenceProblem.PAST -> stringResource(R.string.new_booking_week_past)
                    },
                    style = MaterialTheme.typography.bodyMedium.merge(NumericStyle),
                    color = if (free) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.error,
                )
            }
        }
    }
}
