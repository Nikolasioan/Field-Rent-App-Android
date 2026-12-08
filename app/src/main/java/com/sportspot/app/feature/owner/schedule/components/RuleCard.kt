package com.sportspot.app.feature.owner.schedule.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.res.stringResource
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.components.status.StatusPill
import com.sportspot.app.core.designsystem.theme.NumericStyle
import com.sportspot.app.core.designsystem.theme.Spacing
import com.sportspot.app.core.model.AvailabilityRule
import com.sportspot.app.core.util.Formatters
import java.time.LocalDate

@Composable
fun RuleCard(rule: AvailabilityRule, basePriceCents: Int, currency: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().alpha(if (rule.isActive) 1f else 0.55f),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(Modifier.padding(Spacing.lg), verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(weekdaysSummary(rule.weekdays), style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                Text(
                    Formatters.money(rule.priceCents ?: basePriceCents, currency),
                    style = MaterialTheme.typography.titleMedium.merge(NumericStyle),
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Text(
                "${Formatters.apiTime(rule.startTime)} – ${endLabel(rule.endTime)}",
                style = MaterialTheme.typography.bodyLarge.merge(NumericStyle),
            )
            Text(
                if (rule.stepMinutes == rule.slotMinutes) {
                    stringResource(R.string.schedule_slots_back_to_back, Formatters.duration(rule.slotMinutes.toLong()))
                } else {
                    stringResource(
                        R.string.schedule_slots_every,
                        Formatters.duration(rule.slotMinutes.toLong()),
                        Formatters.duration(rule.stepMinutes.toLong()),
                    )
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            val validity = validityText(rule.validFrom, rule.validUntil)
            if (validity != null || rule.label != null || !rule.isActive) {
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm), verticalAlignment = Alignment.CenterVertically) {
                    rule.label?.let { StatusPill(it, MaterialTheme.colorScheme.tertiary) }
                    if (!rule.isActive) StatusPill(stringResource(R.string.schedule_paused), MaterialTheme.colorScheme.outline)
                    validity?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                }
            }
        }
    }
}

@Composable
fun endLabel(apiTime: String): String =
    if (apiTime.startsWith("00:00")) stringResource(R.string.schedule_midnight) else Formatters.apiTime(apiTime)

@Composable
private fun validityText(from: String?, until: String?): String? {
    val f = from?.let { Formatters.day(LocalDate.parse(it)) }
    val u = until?.let { Formatters.day(LocalDate.parse(it)) }
    return when {
        f != null && u != null -> stringResource(R.string.schedule_valid_between, f, u)
        f != null -> stringResource(R.string.schedule_valid_from, f)
        u != null -> stringResource(R.string.schedule_valid_until, u)
        else -> null
    }
}
