package com.sportspot.app.navigation.graphs

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.sportspot.app.core.navigation.BookingDetailRoute
import com.sportspot.app.core.navigation.CheckoutRoute
import com.sportspot.app.core.navigation.CompanyRoute
import com.sportspot.app.core.navigation.ExploreRoute
import com.sportspot.app.core.navigation.FavoritesRoute
import com.sportspot.app.core.navigation.LoginRoute
import com.sportspot.app.core.navigation.MyBookingsRoute
import com.sportspot.app.core.navigation.NotificationsRoute
import com.sportspot.app.core.navigation.ReviewsRoute
import com.sportspot.app.core.navigation.SlotPickerRoute
import com.sportspot.app.core.navigation.VerifyEmailRoute
import com.sportspot.app.feature.booking.checkout.CheckoutScreen
import com.sportspot.app.feature.booking.slotpicker.SlotPickerScreen
import com.sportspot.app.feature.bookings.detail.BookingDetailScreen
import com.sportspot.app.feature.bookings.list.MyBookingsScreen
import com.sportspot.app.feature.company.CompanyScreen
import com.sportspot.app.feature.explore.ExploreScreen
import com.sportspot.app.feature.favorites.FavoritesScreen
import com.sportspot.app.feature.reviews.ReviewsScreen
import com.sportspot.app.navigation.TopLevelDestination
import com.sportspot.app.navigation.navigateToTab

/** Browsing venues and booking. Also registered for owners (reviews screen, and previewing). */
fun NavGraphBuilder.playerGraph(navController: NavHostController, isSignedIn: () -> Boolean) {
    composable<ExploreRoute> {
        ExploreScreen(
            onCompanyClick = { navController.navigate(CompanyRoute(it)) },
            onSignInRequired = { navController.navigate(LoginRoute) },
            onVerifyEmail = { navController.navigate(VerifyEmailRoute) },
            onNotifications = { navController.navigate(NotificationsRoute) },
        )
    }
    composable<MyBookingsRoute> {
        MyBookingsScreen(
            onBookingClick = { navController.navigate(BookingDetailRoute(it)) },
            onExplore = { navController.navigateToTab(TopLevelDestination.EXPLORE) },
            onSignIn = { navController.navigate(LoginRoute) },
        )
    }
    composable<FavoritesRoute> {
        FavoritesScreen(
            onCompanyClick = { navController.navigate(CompanyRoute(it)) },
            onExplore = { navController.navigateToTab(TopLevelDestination.EXPLORE) },
            onSignIn = { navController.navigate(LoginRoute) },
        )
    }
    composable<CompanyRoute> { entry ->
        val companyId = entry.toRoute<CompanyRoute>().companyId
        CompanyScreen(
            onBack = { navController.popBackStack() },
            onBookField = { field -> navController.navigate(SlotPickerRoute(field.id, companyId)) },
            onAllReviews = { navController.navigate(ReviewsRoute(companyId)) },
            onSignInRequired = { navController.navigate(LoginRoute) },
        )
    }
    composable<SlotPickerRoute> {
        SlotPickerScreen(
            onBack = { navController.popBackStack() },
            // Guests sign in first and come back to their selection.
            onContinue = { checkout -> navController.navigate(if (isSignedIn()) checkout else LoginRoute) },
        )
    }
    composable<CheckoutRoute> {
        CheckoutScreen(
            onBack = { navController.popBackStack() },
            onBooked = { bookingId ->
                navController.navigate(BookingDetailRoute(bookingId, justBooked = true)) {
                    // Back from the confirmation goes to the venue, not to a used checkout.
                    popUpTo<SlotPickerRoute> { inclusive = true }
                }
            },
        )
    }
    composable<BookingDetailRoute> {
        BookingDetailScreen(
            onBack = { navController.popBackStack() },
            onOpenCompany = { navController.navigate(CompanyRoute(it)) },
            onWriteReview = { navController.navigate(ReviewsRoute(it)) },
        )
    }
    composable<ReviewsRoute> {
        ReviewsScreen(onBack = { navController.popBackStack() })
    }
}
