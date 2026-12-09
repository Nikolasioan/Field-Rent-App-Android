package com.sportspot.app.feature.notifications.bell

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sportspot.app.R

/** Bell with the unread count; opens the notification inbox. Hidden for guests. */
@Composable
fun NotificationBell(onClick: () -> Unit, modifier: Modifier = Modifier, viewModel: NotificationBellViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.refresh() }
    if (!state.visible) return
    NotificationBellButton(unread = state.unread, onClick = onClick, modifier = modifier)
}

@Composable
fun NotificationBellButton(unread: Int, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val description = if (unread > 0) {
        pluralStringResource(R.plurals.cd_notifications_unread, unread, unread)
    } else {
        stringResource(R.string.notifications_title)
    }
    IconButton(onClick = onClick, modifier = modifier.semantics { contentDescription = description }) {
        BadgedBox(badge = { if (unread > 0) Badge { Text(if (unread > 99) "99+" else unread.toString()) } }) {
            Icon(Icons.Outlined.Notifications, contentDescription = null)
        }
    }
}
