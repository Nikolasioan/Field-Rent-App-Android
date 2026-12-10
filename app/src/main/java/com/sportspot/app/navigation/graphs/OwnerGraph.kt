package com.sportspot.app.navigation.graphs

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.sportspot.app.core.navigation.CompanyEditorRoute
import com.sportspot.app.core.navigation.FieldEditorRoute
import com.sportspot.app.core.navigation.NotificationsRoute
import com.sportspot.app.core.navigation.OwnerBookingDetailRoute
import com.sportspot.app.core.navigation.OwnerBookingsRoute
import com.sportspot.app.core.navigation.OwnerDashboardRoute
import com.sportspot.app.core.navigation.OwnerInsightsRoute
import com.sportspot.app.core.navigation.OwnerNewBookingRoute
import com.sportspot.app.core.navigation.OwnerVenuesRoute
import com.sportspot.app.core.navigation.ReviewsRoute
import com.sportspot.app.core.navigation.ScheduleRoute
import com.sportspot.app.core.navigation.VerifyEmailRoute
import com.sportspot.app.feature.owner.bookingdetail.OwnerBookingDetailScreen
import com.sportspot.app.feature.owner.bookings.OwnerBookingsScreen
import com.sportspot.app.feature.owner.companyeditor.CompanyEditorScreen
import com.sportspot.app.feature.owner.dashboard.OwnerDashboardScreen
import com.sportspot.app.feature.owner.fieldeditor.FieldEditorScreen
import com.sportspot.app.feature.owner.insights.InsightsScreen
import com.sportspot.app.feature.owner.newbooking.NewBookingScreen
import com.sportspot.app.feature.owner.schedule.ScheduleScreen
import com.sportspot.app.feature.owner.venues.OwnerVenuesScreen
import com.sportspot.app.navigation.TopLevelDestination
import com.sportspot.app.navigation.navigateToTab

/** Venue management. Only registered when the signed-in user is an owner. */
fun NavGraphBuilder.ownerGraph(navController: NavHostController) {
    composable<OwnerDashboardRoute> {
        OwnerDashboardScreen(
            onCreateVenue = { navController.navigate(CompanyEditorRoute()) },
            onEditVenue = { navController.navigate(CompanyEditorRoute(it)) },
            onAddField = { navController.navigate(FieldEditorRoute(it)) },
            onOpenBookings = { navController.navigateToTab(TopLevelDestination.OWNER_BOOKINGS) },
            onBookingClick = { navController.navigate(OwnerBookingDetailRoute(it)) },
            onReviews = { navController.navigate(ReviewsRoute(it, ownerMode = true)) },
            onNotifications = { navController.navigate(NotificationsRoute) },
            onVerifyEmail = { navController.navigate(VerifyEmailRoute) },
            onNewBooking = { companyId -> navController.navigate(OwnerNewBookingRoute(companyId)) },
        )
    }
    composable<OwnerInsightsRoute> {
        InsightsScreen(
            onBack = { navController.popBackStack() },
            onOpenReviews = { navController.navigate(ReviewsRoute(it, ownerMode = true)) },
        )
    }
    composable<OwnerBookingsRoute> {
        OwnerBookingsScreen(
            onBookingClick = { navController.navigate(OwnerBookingDetailRoute(it)) },
            onNewBooking = { companyId, fieldId, date ->
                navController.navigate(OwnerNewBookingRoute(companyId, fieldId, date.toString()))
            },
        )
    }
    composable<OwnerNewBookingRoute> {
        NewBookingScreen(
            onBack = { navController.popBackStack() },
            // Show what was booked, with its actions; back goes to where the owner came from.
            onCreated = { bookingId ->
                navController.navigate(OwnerBookingDetailRoute(bookingId)) {
                    popUpTo<OwnerNewBookingRoute> { inclusive = true }
                }
            },
        )
    }
    composable<OwnerVenuesRoute> {
        OwnerVenuesScreen(
            onCreateVenue = { navController.navigate(CompanyEditorRoute()) },
            onEditVenue = { navController.navigate(CompanyEditorRoute(it)) },
            onReviews = { navController.navigate(ReviewsRoute(it, ownerMode = true)) },
            onAddField = { navController.navigate(FieldEditorRoute(it)) },
            onEditField = { companyId, fieldId -> navController.navigate(FieldEditorRoute(companyId, fieldId)) },
            onSchedule = { companyId, fieldId -> navController.navigate(ScheduleRoute(fieldId, companyId)) },
        )
    }
    composable<OwnerBookingDetailRoute> {
        OwnerBookingDetailScreen(onBack = { navController.popBackStack() })
    }
    composable<CompanyEditorRoute> {
        CompanyEditorScreen(
            onBack = { navController.popBackStack() },
            onSaved = { companyId, created ->
                if (created) {
                    // Next natural step for a new venue: add its first field.
                    navController.navigate(FieldEditorRoute(companyId)) {
                        popUpTo<CompanyEditorRoute> { inclusive = true }
                    }
                } else {
                    navController.popBackStack()
                }
            },
        )
    }
    composable<FieldEditorRoute> { entry ->
        val companyId = entry.toRoute<FieldEditorRoute>().companyId
        FieldEditorScreen(
            onBack = { navController.popBackStack() },
            onSaved = { fieldId, created ->
                if (created) {
                    // A new field has no opening hours yet: go straight to setting them.
                    navController.navigate(ScheduleRoute(fieldId, companyId)) {
                        popUpTo<FieldEditorRoute> { inclusive = true }
                    }
                } else {
                    navController.popBackStack()
                }
            },
            onOpenSchedule = { fieldId -> navController.navigate(ScheduleRoute(fieldId, companyId)) },
        )
    }
    composable<ScheduleRoute> {
        ScheduleScreen(onBack = { navController.popBackStack() })
    }
}
