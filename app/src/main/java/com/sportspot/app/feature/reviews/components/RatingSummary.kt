package com.sportspot.app.feature.reviews.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.unit.dp
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.components.rating.RatingStars
import com.sportspot.app.core.designsystem.theme.NumericStyle
import com.sportspot.app.core.designsystem.theme.StarColor
import com.sportspot.app.core.model.ReviewSummary
import com.sportspot.app.core.util.Formatters

/** Google-style rating block: big average on the left, 5→1 star distribution bars on the right. */
@Composable
fun RatingSummary(summary: ReviewSummary, modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                if (summary.ratingCount == 0) "–" else Formatters.rating(summary.ratingAvg),
                style = MaterialTheme.typography.displaySmall.merge(NumericStyle),
            )
            RatingStars(summary.ratingAvg, size = 14.dp)
            Spacer(Modifier.height(4.dp))
            Text(
                pluralStringResource(R.plurals.reviews_count, summary.ratingCount, summary.ratingCount),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.width(20.dp))
        Column(Modifier.weight(1f)) {
            val max = summary.distribution.values.maxOrNull()?.coerceAtLeast(1) ?: 1
            for (stars in 5 downTo 1) {
                val count = summary.distribution[stars] ?: 0
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.heightIn(min = 18.dp)) {
                    Text("$stars", style = MaterialTheme.typography.labelSmall, modifier = Modifier.widthIn(min = 12.dp))
                    LinearProgressIndicator(
                        progress = { count.toFloat() / max },
                        modifier = Modifier.weight(1f).height(8.dp).clip(MaterialTheme.shapes.small),
                        color = StarColor,
                        trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                        drawStopIndicator = {},
                    )
                }
            }
        }
    }
}
