package com.sportspot.app.feature.owner.insights.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingFlat
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.Hyphens
import androidx.compose.ui.unit.dp
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.components.text.FitText
import com.sportspot.app.core.designsystem.theme.NumericStyle
import com.sportspot.app.core.designsystem.theme.SuccessColor
import com.sportspot.app.feature.owner.insights.InsightsMath
import java.util.Locale
import kotlin.math.roundToInt

/** A headline number with how it moved against the previous period (green when that's good news). */
@Composable
fun MetricCard(
    label: String,
    value: String,
    change: InsightsMath.Change?,
    modifier: Modifier = Modifier,
    caption: String? = null,
) {
    Card(
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(Modifier.padding(14.dp)) {
            Text(
                label,
                style = MaterialTheme.typography.labelMedium.copy(hyphens = Hyphens.Auto),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(4.dp))
            FitText(value, style = MaterialTheme.typography.headlineSmall.merge(NumericStyle))
            Spacer(Modifier.height(6.dp))
            if (change != null) ChangeChip(change) else if (caption == null) NoComparison()
            if (caption != null) {
                Text(caption, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun NoComparison() {
    Text("—", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.outline)
}

@Composable
fun ChangeChip(change: InsightsMath.Change, modifier: Modifier = Modifier) {
    val color = when (change.good) {
        true -> SuccessColor
        false -> MaterialTheme.colorScheme.error
        null -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val amount = if (change.amount >= 10 || change.points) change.amount.roundToInt().toString()
    else String.format(Locale.getDefault(), "%.1f", change.amount)
    val text = when (change.direction) {
        InsightsMath.Direction.FLAT -> stringResource(R.string.insights_change_flat)
        InsightsMath.Direction.UP -> if (change.points) stringResource(R.string.insights_change_up_points, amount) else "+$amount%"
        InsightsMath.Direction.DOWN -> if (change.points) stringResource(R.string.insights_change_down_points, amount) else "−$amount%"
    }
    val spoken = stringResource(
        when (change.direction) {
            InsightsMath.Direction.UP -> R.string.cd_change_up
            InsightsMath.Direction.DOWN -> R.string.cd_change_down
            InsightsMath.Direction.FLAT -> R.string.cd_change_flat
        },
        text,
    )
    Row(
        modifier
            .background(color.copy(alpha = 0.12f), MaterialTheme.shapes.small)
            .padding(horizontal = 6.dp, vertical = 2.dp)
            .semantics(mergeDescendants = true) { contentDescription = spoken },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Icon(
            when (change.direction) {
                InsightsMath.Direction.UP -> Icons.AutoMirrored.Filled.TrendingUp
                InsightsMath.Direction.DOWN -> Icons.AutoMirrored.Filled.TrendingDown
                InsightsMath.Direction.FLAT -> Icons.AutoMirrored.Filled.TrendingFlat
            },
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(14.dp),
        )
        Text(text, style = MaterialTheme.typography.labelMedium.merge(NumericStyle), color = color)
    }
}
