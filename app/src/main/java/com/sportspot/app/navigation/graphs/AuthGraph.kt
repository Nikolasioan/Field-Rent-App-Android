package com.sportspot.app.navigation.graphs

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.sportspot.app.core.navigation.ForgotPasswordRoute
import com.sportspot.app.core.navigation.LoginRoute
import com.sportspot.app.core.navigation.RegisterRoute
import com.sportspot.app.feature.auth.forgotpassword.ForgotPasswordScreen
import com.sportspot.app.feature.auth.login.LoginScreen
import com.sportspot.app.feature.auth.register.RegisterScreen

/** Sign in / sign up are opened on top of whatever the guest was doing and return to it. */
fun NavGraphBuilder.authGraph(navController: NavHostController) {
    composable<LoginRoute> {
        LoginScreen(
            onSignedIn = { navController.popBackStack() },
            onRegister = { navController.navigate(RegisterRoute()) },
            onForgotPassword = { navController.navigate(ForgotPasswordRoute) },
            onBack = { navController.popBackStack() },
        )
    }
    composable<RegisterRoute> {
        RegisterScreen(
            onRegistered = {
                // Leave both auth screens and land where sign-in was requested.
                if (!navController.popBackStack(LoginRoute, inclusive = true)) navController.popBackStack()
            },
            onBack = { navController.popBackStack() },
        )
    }
    composable<ForgotPasswordRoute> {
        ForgotPasswordScreen(onDone = { navController.popBackStack() }, onBack = { navController.popBackStack() })
    }
}
