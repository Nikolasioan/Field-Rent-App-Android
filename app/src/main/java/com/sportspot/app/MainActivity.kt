package com.sportspot.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.lifecycleScope
import com.sportspot.app.core.data.AuthRepository
import com.sportspot.app.core.data.NotificationRepository
import com.sportspot.app.core.designsystem.theme.SportSpotTheme
import com.sportspot.app.core.notifications.DeepLink
import com.sportspot.app.core.notifications.DeepLinkBus
import com.sportspot.app.core.session.SessionManager
import com.sportspot.app.core.session.SessionState
import com.sportspot.app.navigation.SportSpotApp
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject lateinit var session: SessionManager
    @Inject lateinit var auth: AuthRepository
    @Inject lateinit var deepLinks: DeepLinkBus
    @Inject lateinit var notifications: NotificationRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        // Keep the splash until the stored session has been read, so the right home screen shows first.
        installSplashScreen().setKeepOnScreenCondition { session.state.value is SessionState.Loading }
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            SportSpotTheme {
                SportSpotApp(session, deepLinks)
            }
        }
        if (savedInstanceState == null) openExternalLink(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        openExternalLink(intent)
    }

    /** A shared league link opened from a chat, browser or another app. */
    private fun openExternalLink(intent: Intent?) {
        if (intent?.action != Intent.ACTION_VIEW) return
        DeepLink.fromExternal(intent.dataString)?.let(deepLinks::open)
    }

    override fun onStart() {
        super.onStart()
        // The account may have changed elsewhere (email confirmed, provider linked on another device):
        // refresh the cached profile whenever the app comes to the foreground. Failures are harmless.
        lifecycleScope.launch {
            if (session.state.first { it !is SessionState.Loading } is SessionState.SignedIn) {
                auth.refreshProfile()
                notifications.refreshUnread()
            }
        }
    }
}
