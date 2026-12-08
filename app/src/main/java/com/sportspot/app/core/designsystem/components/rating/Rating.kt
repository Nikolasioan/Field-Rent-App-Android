package com.sportspot.app.core.designsystem.components.rating

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.StarHalf
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.theme.StarColor
import com.sportspot.app.core.util.Formatters

/** Read-only stars, supporting halves (e.g. 4.5). */
@Composable
fun RatingStars(rating: Double, modifier: Modifier = Modifier, size: Dp = 16.dp) {
    val description = stringResource(R.string.cd_rating, Formatters.rating(rating))
    Row(modifier.semantics { contentDescription = description }) {
        for (i in 1..5) {
            val icon = when {
                rating >= i - 0.25 -> Icons.Filled.Star
                rating >= i - 0.75 -> Icons.AutoMirrored.Filled.StarHalf
                else -> Icons.Outlined.StarOutline
            }
            Icon(icon, contentDescription = null, tint = StarColor, modifier = Modifier.size(size))
        }
    }
}

/** "★ 4.6 (38)" compact badge used on cards. Shows "New" when there are no reviews yet. */
@Composable
fun RatingBadge(rating: Double, count: Int, modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Filled.Star, contentDescription = null, tint = StarColor, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(4.dp))
        if (count == 0) {
            Text(stringResource(R.string.rating_new), style = MaterialTheme.typography.labelLarge)
        } else {
            Text(Formatters.rating(rating), style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.width(4.dp))
            Text(
                pluralStringResource(R.plurals.reviews_count_short, count, count),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** Interactive 1–5 star picker. */
@Composable
fun RatingInput(value: Int, onValueChange: (Int) -> Unit, modifier: Modifier = Modifier) {
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        for (i in 1..5) {
            val description = stringResource(R.string.cd_rate_stars, i)
            Icon(
                if (i <= value) Icons.Filled.Star else Icons.Outlined.StarOutline,
                contentDescription = null,
                tint = if (i <= value) StarColor else MaterialTheme.colorScheme.outline,
                modifier = Modifier
                    .size(44.dp)
                    .selectable(selected = i == value, role = Role.RadioButton, onClick = { onValueChange(i) })
                    .semantics { contentDescription = description },
            )
        }
    }
}
