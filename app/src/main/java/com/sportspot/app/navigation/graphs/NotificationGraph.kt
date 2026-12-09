package com.sportspot.app.navigation.graphs

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.sportspot.app.core.navigation.NotificationSettingsRoute
import com.sportspot.app.core.navigation.NotificationsRoute
import com.sportspot.app.feature.notifications.inbox.NotificationsScreen
import com.sportspot.app.feature.notifications.settings.NotificationSettingsScreen
import com.sportspot.app.navigation.openDeepLink

/** The notification inbox and its settings; both roles, signed in only (the entry points are hidden for guests). */
fun NavGraphBuilder.notificationGraph(navController: NavHostController, isOwner: () -> Boolean) {
    composable<NotificationsRoute> {
        NotificationsScreen(
            onBack = { navController.popBackStack() },
            onOpen = { navController.openDeepLink(it, isOwner()) },
            onSettings = { navController.navigate(NotificationSettingsRoute) },
        )
    }
    composable<NotificationSettingsRoute> {
        NotificationSettingsScreen(onBack = { navController.popBackStack() })
    }
}
