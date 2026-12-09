package com.sportspot.app.screenshots

import android.app.Application
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.sportspot.app.feature.profile.components.ProfileHeader
import com.sportspot.app.feature.profile.overview.components.GuestProfileContent
import com.sportspot.app.navigation.TopLevelDestination
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * The guest Profile tab is rendered inside the real bottom bar, so the screenshots show whether
 * everything fits on one screen (it must not scroll on a normal phone).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], application = Application::class)
class ProfileScreenshotTest {

    @Test
    fun guestProfile() = captureAllVariants("profile_guest") {
        WithBottomBar {
            GuestProfileContent(
                onSignIn = {},
                onCreateAccount = {},
                onRegisterVenue = {},
                onSupport = {},
                version = "1.0.0",
                language = "English",
                onLanguage = {},
            )
        }
    }

    @Test
    fun signedInHeader() = captureAllVariants("profile_header") {
        ProfileHeader(initials = "MP", name = "Maria Papadopoulou", subtitle = "maria@example.com", badge = "Venue owner")
    }
}

@Composable
private fun WithBottomBar(content: @Composable () -> Unit) {
    Scaffold(
        bottomBar = {
            NavigationBar {
                TopLevelDestination.player.forEach { destination ->
                    val selected = destination == TopLevelDestination.PROFILE
                    NavigationBarItem(
                        selected = selected,
                        onClick = {},
                        icon = { Icon(if (selected) destination.selectedIcon else destination.icon, contentDescription = null) },
                        label = { Text(stringResource(destination.label)) },
                    )
                }
            }
        },
    ) { padding -> Box(Modifier.padding(padding)) { content() } }
}
