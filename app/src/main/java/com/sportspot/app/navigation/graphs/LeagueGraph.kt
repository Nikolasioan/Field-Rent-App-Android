package com.sportspot.app.navigation.graphs

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.sportspot.app.core.navigation.CompanyRoute
import com.sportspot.app.core.navigation.LeagueEditorRoute
import com.sportspot.app.core.navigation.LeagueMatchRoute
import com.sportspot.app.core.navigation.LeagueRoute
import com.sportspot.app.core.navigation.LeagueTeamRoute
import com.sportspot.app.core.navigation.LeaguesRoute
import com.sportspot.app.core.navigation.LoginRoute
import com.sportspot.app.core.navigation.ResultEntryRoute
import com.sportspot.app.feature.leagues.detail.LeagueScreen
import com.sportspot.app.feature.leagues.editor.LeagueEditorScreen
import com.sportspot.app.feature.leagues.list.LeaguesScreen
import com.sportspot.app.feature.leagues.match.MatchScreen
import com.sportspot.app.feature.leagues.result.ResultEntryScreen
import com.sportspot.app.feature.leagues.team.TeamScreen

/** Leagues: browsing is open to everyone; organizing needs an account (either role). */
fun NavGraphBuilder.leagueGraph(navController: NavHostController, isSignedIn: () -> Boolean) {
    composable<LeaguesRoute> {
        LeaguesScreen(
            onLeagueClick = { navController.navigate(LeagueRoute(it)) },
            onCreateLeague = { navController.navigate(if (isSignedIn()) LeagueEditorRoute() else LoginRoute) },
            onSignIn = { navController.navigate(LoginRoute) },
        )
    }
    composable<LeagueRoute> {
        LeagueScreen(
            onBack = { navController.popBackStack() },
            onEdit = { navController.navigate(LeagueEditorRoute(it)) },
            onTeamClick = { navController.navigate(LeagueTeamRoute(it)) },
            onMatchClick = { navController.navigate(LeagueMatchRoute(it)) },
            onVenueClick = { navController.navigate(CompanyRoute(it)) },
        )
    }
    composable<LeagueEditorRoute> {
        LeagueEditorScreen(
            onBack = { navController.popBackStack() },
            onSaved = { leagueId, created ->
                if (created) {
                    // Land on the new league; back returns to the list rather than to the used form.
                    navController.navigate(LeagueRoute(leagueId)) {
                        popUpTo<LeagueEditorRoute> { inclusive = true }
                    }
                } else {
                    navController.popBackStack()
                }
            },
        )
    }
    composable<LeagueTeamRoute> {
        TeamScreen(
            onBack = { navController.popBackStack() },
            onLeagueClick = { navController.navigate(LeagueRoute(it)) },
            onMatchClick = { navController.navigate(LeagueMatchRoute(it)) },
        )
    }
    composable<LeagueMatchRoute> {
        MatchScreen(
            onBack = { navController.popBackStack() },
            onLeagueClick = { navController.navigate(LeagueRoute(it)) },
            onTeamClick = { navController.navigate(LeagueTeamRoute(it)) },
            onEnterResult = { navController.navigate(ResultEntryRoute(it)) },
        )
    }
    composable<ResultEntryRoute> {
        ResultEntryScreen(onBack = { navController.popBackStack() })
    }
}
