package com.sportspot.app.navigation.graphs

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.sportspot.app.core.navigation.AccountSecurityRoute
import com.sportspot.app.core.navigation.ChangeEmailRoute
import com.sportspot.app.core.navigation.ChangePasswordRoute
import com.sportspot.app.core.navigation.EditProfileRoute
import com.sportspot.app.core.navigation.LeagueMembersRoute
import com.sportspot.app.core.navigation.LeagueRoute
import com.sportspot.app.core.navigation.LoginRoute
import com.sportspot.app.core.navigation.NotificationSettingsRoute
import com.sportspot.app.core.navigation.ProfileRoute
import com.sportspot.app.core.navigation.RegisterRoute
import com.sportspot.app.core.navigation.VerifyEmailRoute
import com.sportspot.app.feature.profile.edit.EditProfileScreen
import com.sportspot.app.feature.profile.email.ChangeEmailScreen
import com.sportspot.app.feature.profile.overview.ProfileScreen
import com.sportspot.app.feature.profile.password.ChangePasswordScreen
import com.sportspot.app.feature.profile.security.AccountSecurityScreen

fun NavGraphBuilder.accountGraph(navController: NavHostController) {
    composable<ProfileRoute> {
        ProfileScreen(
            onSignIn = { navController.navigate(LoginRoute) },
            onCreateAccount = { navController.navigate(RegisterRoute()) },
            onRegisterVenue = { navController.navigate(RegisterRoute(asOwner = true)) },
            onEditProfile = { navController.navigate(EditProfileRoute) },
            onAccountSecurity = { navController.navigate(AccountSecurityRoute) },
            onNotifications = { navController.navigate(NotificationSettingsRoute) },
            onVerifyEmail = { navController.navigate(VerifyEmailRoute) },
            onLeagueMembers = { navController.navigate(LeagueMembersRoute(it)) },
            onLeague = { navController.navigate(LeagueRoute(it)) },
        )
    }
    composable<EditProfileRoute> {
        EditProfileScreen(
            onBack = { navController.popBackStack() },
            onChangeEmail = { navController.navigate(ChangeEmailRoute) },
        )
    }
    composable<AccountSecurityRoute> {
        AccountSecurityScreen(
            onBack = { navController.popBackStack() },
            onVerifyEmail = { navController.navigate(VerifyEmailRoute) },
            onChangeEmail = { navController.navigate(ChangeEmailRoute) },
            onChangePassword = { navController.navigate(ChangePasswordRoute) },
        )
    }
    composable<ChangeEmailRoute> {
        ChangeEmailScreen(onBack = { navController.popBackStack() }, onChanged = { navController.popBackStack() })
    }
    // This device stays signed in after a password change; only the other devices are signed out.
    composable<ChangePasswordRoute> {
        ChangePasswordScreen(onBack = { navController.popBackStack() }, onChanged = { navController.popBackStack() })
    }
}
