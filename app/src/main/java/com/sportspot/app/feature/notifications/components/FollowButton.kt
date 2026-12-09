package com.sportspot.app.feature.notifications.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.outlined.NotificationAdd
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.sportspot.app.R
import com.sportspot.app.core.notifications.rememberNotificationPermission

/**
 * Top bar bell that follows a league or team. Following while notifications are off asks for them once,
 * inline, since following only makes sense if updates can reach the person.
 */
@Composable
fun FollowButton(following: Boolean, onToggle: () -> Unit) {
    val permission = rememberNotificationPermission()
    IconButton(
        onClick = {
            if (!following && !permission.enabled) permission.askInline()
            onToggle()
        },
    ) {
        AnimatedContent(
            targetState = following,
            transitionSpec = { (scaleIn(tween(220), initialScale = 0.6f) + fadeIn()) togetherWith fadeOut(tween(90)) },
            label = "follow",
        ) { on ->
            if (on) {
                Icon(Icons.Filled.NotificationsActive, stringResource(R.string.follow_cd_on), tint = MaterialTheme.colorScheme.primary)
            } else {
                Icon(Icons.Outlined.NotificationAdd, stringResource(R.string.follow_cd_off))
            }
        }
    }
}
