package com.sportspot.app.core.designsystem.components.company

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.NearMe
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.components.sport.label
import com.sportspot.app.core.model.Recommendation
import com.sportspot.app.core.model.RecommendationReason

/** One line on a recommended venue's card saying why it is suggested ("Because you play padel"). */
@Composable
fun RecommendationLabel(recommendation: Recommendation, modifier: Modifier = Modifier) {
    val reason = recommendation.reason ?: return
    val locale = LocalConfiguration.current.locales[0]
    val sportName = recommendation.sport?.label()?.lowercase(locale)
    val text = when (reason) {
        RecommendationReason.PLAYED_HERE -> stringResource(R.string.rec_played_here)
        RecommendationReason.YOUR_SPORT -> sportName?.let { stringResource(R.string.rec_your_sport, it) } ?: return
        RecommendationReason.YOUR_TIMES -> stringResource(R.string.rec_your_times)
        RecommendationReason.NEARBY -> stringResource(R.string.rec_nearby)
        RecommendationReason.TOP_RATED -> stringResource(R.string.rec_top_rated)
        RecommendationReason.POPULAR -> stringResource(R.string.rec_popular)
    }
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Icon(reason.icon(), contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(6.dp))
        Text(
            text,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

private fun RecommendationReason.icon(): ImageVector = when (this) {
    RecommendationReason.PLAYED_HERE -> Icons.Outlined.History
    RecommendationReason.YOUR_SPORT -> Icons.Outlined.AutoAwesome
    RecommendationReason.YOUR_TIMES -> Icons.Outlined.EventAvailable
    RecommendationReason.NEARBY -> Icons.Outlined.NearMe
    RecommendationReason.TOP_RATED -> Icons.Outlined.StarOutline
    RecommendationReason.POPULAR -> Icons.Outlined.LocalFireDepartment
}
