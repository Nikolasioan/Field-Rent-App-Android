package com.sportspot.app.navigation

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.sportspot.app.core.designsystem.components.text.FitText
import com.sportspot.app.core.designsystem.layout.AdaptiveGutter
import com.sportspot.app.core.designsystem.layout.Layout
import com.sportspot.app.core.navigation.ExploreRoute
import com.sportspot.app.core.navigation.OwnerDashboardRoute
import com.sportspot.app.core.notifications.DeepLinkBus
import com.sportspot.app.core.session.SessionManager
import com.sportspot.app.core.session.SessionState
import com.sportspot.app.navigation.graphs.accountGraph
import com.sportspot.app.navigation.graphs.authGraph
import com.sportspot.app.navigation.graphs.leagueGraph
import com.sportspot.app.navigation.graphs.notificationGraph
import com.sportspot.app.navigation.graphs.ownerGraph
import com.sportspot.app.navigation.graphs.playerGraph

private enum class AppMode { PLAYER, OWNER }

/**
 * Root of the UI. Players (and guests, who can browse freely) and venue owners get different tabs.
 * Switching account type rebuilds the navigation so no screen of the previous role stays reachable.
 *
 * Phones get a bottom navigation bar; wider windows (tablets, foldables, landscape) a navigation
 * rail at the side, and every screen keeps its content to a readable, centred width.
 */
@Composable
fun SportSpotApp(session: SessionManager, deepLinks: DeepLinkBus) {
    val state by session.state.collectAsStateWithLifecycle()
    if (state is SessionState.Loading) return // the splash screen is still visible
    val signedIn = state as? SessionState.SignedIn
    val mode = if (signedIn?.user?.isOwner == true) AppMode.OWNER else AppMode.PLAYER

    key(mode) {
        val navController = rememberNavController()
        val tabs = if (mode == AppMode.OWNER) TopLevelDestination.owner else TopLevelDestination.player
        val backStack by navController.currentBackStackEntryAsState()
        val currentTab = tabs.firstOrNull { tab -> backStack?.destination.isOn(tab) }

        // A tapped notification or a shared league link: open its screen once the right navigation exists.
        val pendingLink by deepLinks.pending.collectAsStateWithLifecycle()
        LaunchedEffect(pendingLink) {
            val link = pendingLink ?: return@LaunchedEffect
            if (signedIn != null || link.openForGuests) navController.openDeepLink(link, isOwner = mode == AppMode.OWNER)
            deepLinks.consumed()
        }

        BoxWithConstraints(Modifier.fillMaxSize()) {
            val useRail = maxWidth >= Layout.RailBreakpoint
            val windowWidth = maxWidth
            Row(Modifier.fillMaxSize()) {
                if (useRail && currentTab != null) {
                    NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                        Spacer(Modifier.height(12.dp))
                        tabs.forEach { tab ->
                            val selected = tab == currentTab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navController.navigateToTab(tab) },
                                icon = { Icon(if (selected) tab.selectedIcon else tab.icon, contentDescription = null) },
                                label = { FitText(stringResource(tab.label), style = MaterialTheme.typography.labelMedium) },
                                modifier = Modifier.padding(vertical = 4.dp),
                            )
                        }
                    }
                }
                // The rail already keeps clear of the start-side system bars and display cutout.
                val railInsets = if (useRail && currentTab != null) {
                    WindowInsets.safeDrawing.only(WindowInsetsSides.Start)
                } else {
                    WindowInsets(0)
                }
                Scaffold(
                    modifier = Modifier.weight(1f).consumeWindowInsets(railInsets),
                    bottomBar = {
                        if (!useRail && currentTab != null) {
                            // Narrow windows with large text or long labels (Greek) only label the selected tab,
                            // as Material recommends, instead of cutting every label short.
                            val showAllLabels = windowWidth / tabs.size >= MinLabelledTabWidth * LocalDensity.current.fontScale
                            NavigationBar {
                                tabs.forEach { tab ->
                                    val selected = tab == currentTab
                                    val label = stringResource(tab.label)
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { navController.navigateToTab(tab) },
                                        icon = {
                                            Icon(
                                                if (selected) tab.selectedIcon else tab.icon,
                                                contentDescription = if (showAllLabels || selected) null else label,
                                            )
                                        },
                                        label = { FitText(label, style = MaterialTheme.typography.labelMedium) },
                                        alwaysShowLabel = showAllLabels,
                                    )
                                }
                            }
                        }
                    },
                    contentWindowInsets = WindowInsets(0),
                ) { padding ->
                    AdaptiveGutter {
                        NavHost(
                            navController = navController,
                            startDestination = if (mode == AppMode.OWNER) OwnerDashboardRoute else ExploreRoute,
                            modifier = Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding),
                        ) {
                            val isSignedIn = { session.currentUser != null }
                            authGraph(navController)
                            playerGraph(navController, isSignedIn)
                            accountGraph(navController)
                            leagueGraph(navController, isSignedIn)
                            notificationGraph(navController, isOwner = { mode == AppMode.OWNER })
                            if (mode == AppMode.OWNER) ownerGraph(navController)
                        }
                    }
                }
            }
        }
    }
}

/** Below this width per tab (at 100% font size) only the selected tab shows its label. */
private val MinLabelledTabWidth = 72.dp

private fun NavDestination?.isOn(tab: TopLevelDestination): Boolean =
    this?.hierarchy?.any { it.hasRoute(tab.routeClass) } == true

fun NavHostController.navigateToTab(tab: TopLevelDestination) {
    navigate(tab.route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
