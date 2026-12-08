package com.sportspot.app.navigation.graphs

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.sportspot.app.core.navigation.ChangePasswordRoute
import com.sportspot.app.core.navigation.EditProfileRoute
import com.sportspot.app.core.navigation.LoginRoute
import com.sportspot.app.core.navigation.ProfileRoute
import com.sportspot.app.core.navigation.RegisterRoute
import com.sportspot.app.feature.profile.edit.EditProfileScreen
import com.sportspot.app.feature.profile.overview.ProfileScreen
import com.sportspot.app.feature.profile.password.ChangePasswordScreen

fun NavGraphBuilder.accountGraph(navController: NavHostController) {
    composable<ProfileRoute> {
        ProfileScreen(
            onSignIn = { navController.navigate(LoginRoute) },
            onCreateAccount = { navController.navigate(RegisterRoute()) },
            onRegisterVenue = { navController.navigate(RegisterRoute(asOwner = true)) },
            onEditProfile = { navController.navigate(EditProfileRoute) },
            onChangePassword = { navController.navigate(ChangePasswordRoute) },
        )
    }
    composable<EditProfileRoute> { EditProfileScreen(onBack = { navController.popBackStack() }) }
    composable<ChangePasswordRoute> {
        // Changing the password signs out every device; offer to sign in again right away.
        ChangePasswordScreen(
            onBack = { navController.popBackStack() },
            onChanged = {
                navController.popBackStack()
                navController.navigate(LoginRoute)
            },
        )
    }
}
