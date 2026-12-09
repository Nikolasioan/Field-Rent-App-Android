package com.sportspot.app.navigation

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.sportspot.app.core.navigation.ExploreRoute
import com.sportspot.app.core.navigation.OwnerDashboardRoute
import com.sportspot.app.core.session.SessionManager
import com.sportspot.app.core.session.SessionState
import com.sportspot.app.navigation.graphs.accountGraph
import com.sportspot.app.navigation.graphs.authGraph
import com.sportspot.app.navigation.graphs.leagueGraph
import com.sportspot.app.navigation.graphs.ownerGraph
import com.sportspot.app.navigation.graphs.playerGraph

private enum class AppMode { PLAYER, OWNER }

/**
 * Root of the UI. Players (and guests, who can browse freely) and venue owners get different tabs.
 * Switching account type rebuilds the navigation so no screen of the previous role stays reachable.
 */
@Composable
fun SportSpotApp(session: SessionManager) {
    val state by session.state.collectAsStateWithLifecycle()
    if (state is SessionState.Loading) return // the splash screen is still visible
    val signedIn = state as? SessionState.SignedIn
    val mode = if (signedIn?.user?.isOwner == true) AppMode.OWNER else AppMode.PLAYER

    key(mode) {
        val navController = rememberNavController()
        val tabs = if (mode == AppMode.OWNER) TopLevelDestination.owner else TopLevelDestination.player
        val backStack by navController.currentBackStackEntryAsState()
        val destination = backStack?.destination
        val currentTab = tabs.firstOrNull { tab -> destination?.hierarchy?.any { it.hasRoute(tab.routeClass) } == true }

        Scaffold(
            bottomBar = {
                if (currentTab != null) {
                    NavigationBar {
                        tabs.forEach { tab ->
                            val selected = tab == currentTab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navController.navigateToTab(tab) },
                                icon = { Icon(if (selected) tab.selectedIcon else tab.icon, contentDescription = null) },
                                label = { Text(stringResource(tab.label)) },
                            )
                        }
                    }
                }
            },
            contentWindowInsets = WindowInsets(0),
        ) { padding ->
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
                if (mode == AppMode.OWNER) ownerGraph(navController)
            }
        }
    }
}

fun NavHostController.navigateToTab(tab: TopLevelDestination) {
    navigate(tab.route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
