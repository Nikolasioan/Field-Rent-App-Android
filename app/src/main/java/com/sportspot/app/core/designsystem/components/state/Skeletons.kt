package com.sportspot.app.core.designsystem.components.state

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.layout.Layout
import com.sportspot.app.core.designsystem.theme.Spacing

/**
 * Placeholders in the shape of the content that is loading, gently pulsing. A list that appears where
 * its outline already was feels faster and calmer than a spinner in the middle of an empty page.
 * Screen readers hear a single "Loading".
 */
@Composable
fun SkeletonList(
    modifier: Modifier = Modifier,
    count: Int = 4,
    spacing: Dp = Spacing.md,
    item: @Composable () -> Unit,
) {
    val loading = stringResource(R.string.cd_loading)
    val transition = rememberInfiniteTransition(label = "skeleton")
    val alpha by transition.animateFloat(
        initialValue = 1f,
        targetValue = 0.45f,
        animationSpec = infiniteRepeatable(tween(durationMillis = 800, easing = LinearEasing), RepeatMode.Reverse),
        label = "pulse",
    )
    Column(
        modifier
            .fillMaxWidth()
            .padding(horizontal = Layout.gutter, vertical = Spacing.md)
            .graphicsLayer { this.alpha = alpha }
            .clearAndSetSemantics { contentDescription = loading },
        verticalArrangement = Arrangement.spacedBy(spacing),
    ) {
        repeat(count) { item() }
    }
}

/** One grey block of a skeleton. */
@Composable
fun SkeletonBlock(modifier: Modifier = Modifier, shape: Shape = RoundedCornerShape(6.dp)) {
    Box(modifier.clip(shape).background(MaterialTheme.colorScheme.surfaceContainerHighest))
}

/** A venue card: cover, name, address and sports. */
@Composable
fun VenueCardSkeleton() {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .background(MaterialTheme.colorScheme.surface),
    ) {
        SkeletonBlock(Modifier.fillMaxWidth().height(150.dp), RoundedCornerShape(0.dp))
        Column(Modifier.padding(Spacing.lg), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            SkeletonBlock(Modifier.fillMaxWidth(0.6f).height(18.dp))
            SkeletonBlock(Modifier.fillMaxWidth(0.8f).height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                SkeletonBlock(Modifier.size(28.dp), CircleShape)
                SkeletonBlock(Modifier.size(28.dp), CircleShape)
            }
        }
    }
}

/** A list row with a leading tile: bookings, leagues, notifications. */
@Composable
fun RowSkeleton(leadingShape: Shape = MaterialTheme.shapes.medium, leadingSize: Dp = 64.dp) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .background(MaterialTheme.colorScheme.surface)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SkeletonBlock(Modifier.size(leadingSize), leadingShape)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SkeletonBlock(Modifier.fillMaxWidth(0.55f).height(16.dp))
            SkeletonBlock(Modifier.fillMaxWidth(0.85f).height(13.dp))
            SkeletonBlock(Modifier.fillMaxWidth(0.35f).height(13.dp))
        }
    }
}

/** The owner's dashboard: two rows of figures and a couple of cards. */
@Composable
fun DashboardSkeleton(modifier: Modifier = Modifier) {
    SkeletonList(modifier, count = 1) {
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
            repeat(2) {
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                    repeat(2) {
                        SkeletonBlock(Modifier.weight(1f).height(118.dp), MaterialTheme.shapes.large)
                    }
                }
            }
            SkeletonBlock(Modifier.fillMaxWidth().height(64.dp), MaterialTheme.shapes.large)
            Spacer(Modifier.height(Spacing.sm))
            SkeletonBlock(Modifier.fillMaxWidth(0.3f).height(22.dp))
            repeat(2) { RowSkeleton() }
        }
    }
}
