package com.sportspot.app.feature.notifications.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.sportspot.app.core.notifications.NotificationCategory

/** A category's icon on a soft circle of its colour. */
@Composable
fun CategoryIcon(category: NotificationCategory?, modifier: Modifier = Modifier, size: Dp = 40.dp) {
    val tint = category.tint
    Box(
        modifier.size(size).background(tint.copy(alpha = 0.14f), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(category.icon, contentDescription = null, tint = tint, modifier = Modifier.size(size * 0.5f))
    }
}
