package com.sportspot.app.navigation.graphs

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.sportspot.app.core.navigation.ForgotPasswordRoute
import com.sportspot.app.core.navigation.LoginRoute
import com.sportspot.app.core.navigation.RegisterRoute
import com.sportspot.app.core.navigation.VerifyEmailRoute
import com.sportspot.app.feature.auth.forgotpassword.ForgotPasswordScreen
import com.sportspot.app.feature.auth.login.LoginScreen
import com.sportspot.app.feature.auth.register.RegisterScreen
import com.sportspot.app.feature.auth.verifyemail.VerifyEmailScreen

/**
 * Sign in / sign up are opened on top of whatever the guest was doing and return to it.
 * (Signing in as a venue owner switches the whole app to owner mode, which starts a fresh back stack.)
 */
fun NavGraphBuilder.authGraph(navController: NavHostController) {
    composable<LoginRoute> {
        LoginScreen(
            onSignedIn = { navController.leaveAuthFlow() },
            onRegister = { navController.navigate(RegisterRoute()) },
            onForgotPassword = { navController.navigate(ForgotPasswordRoute) },
            onBack = { navController.popBackStack() },
        )
    }
    composable<RegisterRoute> {
        RegisterScreen(
            onNeedsVerification = {
                navController.leaveAuthFlow()
                navController.navigate(VerifyEmailRoute)
            },
            onSignedIn = { navController.leaveAuthFlow() },
            onBack = { navController.popBackStack() },
            onSignInInstead = {
                // Back to the sign-in page if sign-up was opened from it, otherwise open it.
                if (!navController.popBackStack(LoginRoute, inclusive = false)) {
                    navController.popBackStack()
                    navController.navigate(LoginRoute)
                }
            },
            onForgotPassword = {
                navController.popBackStack()
                navController.navigate(ForgotPasswordRoute)
            },
        )
    }
    composable<ForgotPasswordRoute> {
        // Resetting the password also signs the user in.
        ForgotPasswordScreen(onDone = { navController.leaveAuthFlow() }, onBack = { navController.popBackStack() })
    }
    composable<VerifyEmailRoute> {
        VerifyEmailScreen(
            onVerified = { navController.popBackStack() },
            onLater = { navController.popBackStack() },
        )
    }
}

/** Pops every auth screen and lands where sign-in was requested. */
private fun NavHostController.leaveAuthFlow() {
    when {
        popBackStack(LoginRoute, inclusive = true) -> Unit
        popBackStack<RegisterRoute>(inclusive = true) -> Unit
        else -> popBackStack()
    }
}
