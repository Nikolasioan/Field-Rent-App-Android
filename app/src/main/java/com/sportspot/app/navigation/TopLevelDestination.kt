package com.sportspot.app.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.ui.graphics.vector.ImageVector
import com.sportspot.app.R
import com.sportspot.app.core.navigation.ExploreRoute
import com.sportspot.app.core.navigation.FavoritesRoute
import com.sportspot.app.core.navigation.LeaguesRoute
import com.sportspot.app.core.navigation.MyBookingsRoute
import com.sportspot.app.core.navigation.OwnerBookingsRoute
import com.sportspot.app.core.navigation.OwnerDashboardRoute
import com.sportspot.app.core.navigation.OwnerVenuesRoute
import com.sportspot.app.core.navigation.ProfileRoute
import kotlin.reflect.KClass

/** A bottom-bar tab. */
enum class TopLevelDestination(
    val route: Any,
    val routeClass: KClass<*>,
    @StringRes val label: Int,
    val selectedIcon: ImageVector,
    val icon: ImageVector,
) {
    EXPLORE(ExploreRoute, ExploreRoute::class, R.string.tab_explore, Icons.Filled.Explore, Icons.Outlined.Explore),
    BOOKINGS(MyBookingsRoute, MyBookingsRoute::class, R.string.tab_bookings, Icons.Filled.CalendarMonth, Icons.Outlined.CalendarMonth),
    LEAGUES(LeaguesRoute, LeaguesRoute::class, R.string.tab_leagues, Icons.Filled.EmojiEvents, Icons.Outlined.EmojiEvents),
    FAVORITES(FavoritesRoute, FavoritesRoute::class, R.string.tab_favorites, Icons.Filled.Favorite, Icons.Outlined.FavoriteBorder),
    PROFILE(ProfileRoute, ProfileRoute::class, R.string.tab_profile, Icons.Filled.Person, Icons.Outlined.Person),
    OWNER_DASHBOARD(OwnerDashboardRoute, OwnerDashboardRoute::class, R.string.tab_dashboard, Icons.Filled.Dashboard, Icons.Outlined.Dashboard),
    OWNER_BOOKINGS(OwnerBookingsRoute, OwnerBookingsRoute::class, R.string.tab_bookings, Icons.Filled.CalendarMonth, Icons.Outlined.CalendarMonth),
    OWNER_VENUES(OwnerVenuesRoute, OwnerVenuesRoute::class, R.string.tab_venues, Icons.Filled.Storefront, Icons.Outlined.Storefront),
    ;

    companion object {
        val player = listOf(EXPLORE, BOOKINGS, LEAGUES, FAVORITES, PROFILE)
        val owner = listOf(OWNER_DASHBOARD, OWNER_BOOKINGS, OWNER_VENUES, LEAGUES, PROFILE)
    }
}
