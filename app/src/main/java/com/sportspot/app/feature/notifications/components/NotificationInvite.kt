package com.sportspot.app.feature.notifications.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.theme.Spacing
import com.sportspot.app.core.notifications.PromptStore
import com.sportspot.app.core.notifications.rememberNotificationPermission

/**
 * Invites the person to turn on notifications at a moment where they clearly help (right after a
 * booking, when following a league), instead of the system dialog on first launch. Shows nothing
 * when notifications are already on, or for 30 days after "Not now".
 */
@Composable
fun NotificationInvite(message: String, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val permission = rememberNotificationPermission()
    var dismissed by remember { mutableStateOf(!PromptStore.shouldInvite(context)) }
    if (permission.enabled || dismissed) return
    NotificationInviteCard(
        message = message,
        onEnable = permission::request,
        onDismiss = {
            PromptStore.dismiss(context)
            dismissed = true
        },
        modifier = modifier,
    )
}

@Composable
fun NotificationInviteCard(message: String, onEnable: () -> Unit, onDismiss: (() -> Unit)?, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
    ) {
        Column(Modifier.padding(Spacing.lg), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md), verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Outlined.NotificationsActive,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(24.dp),
                )
                Text(
                    stringResource(R.string.notif_invite_title),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
            Text(message, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Spacing.sm, Alignment.End)) {
                if (onDismiss != null) TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_not_now)) }
                Button(onClick = onEnable) { Text(stringResource(R.string.notif_invite_enable)) }
            }
        }
    }
}
