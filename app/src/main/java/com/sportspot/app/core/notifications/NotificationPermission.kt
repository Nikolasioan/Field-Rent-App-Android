package com.sportspot.app.core.notifications

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect

/** Whether the app may show notifications, and a way to ask (or to open the system settings). */
@Stable
class NotificationPermissionState internal constructor(
    private val context: Context,
    private val launch: () -> Unit,
) {
    var enabled by mutableStateOf(isEnabled(context))
        internal set

    /** Ask with the system dialog where Android still allows it, otherwise open the app's settings. */
    fun request() {
        if (!askInline()) openSettings(context)
    }

    /**
     * Shows the system dialog if Android still allows it, and never leaves the screen otherwise.
     * For moments where the person did not explicitly ask about notifications, such as following a team.
     */
    fun askInline(): Boolean {
        val activity = context.findActivity()
        val canAsk = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED &&
            (activity == null || !PromptStore.askedBefore(context) ||
                ActivityCompat.shouldShowRequestPermissionRationale(activity, Manifest.permission.POST_NOTIFICATIONS))
        if (canAsk) {
            PromptStore.markAsked(context)
            launch()
        }
        return canAsk
    }

    internal fun refresh() {
        enabled = isEnabled(context)
    }

    companion object {
        fun isEnabled(context: Context): Boolean {
            val granted = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
            return granted && NotificationManagerCompat.from(context).areNotificationsEnabled()
        }

        fun openSettings(context: Context) {
            val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            runCatching { context.startActivity(intent) }
        }
    }
}

@Composable
fun rememberNotificationPermission(): NotificationPermissionState {
    val context = LocalContext.current
    var state: NotificationPermissionState? = null
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { state?.refresh() }
    state = remember(context) {
        NotificationPermissionState(context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
    // Coming back from the system settings: pick up the change.
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { state.refresh() }
    return state
}

/**
 * Remembers when we asked, so the in-app invitation isn't shown again and again: after "Not now"
 * it rests for 30 days.
 */
object PromptStore {
    private const val PREFS = "notification_prompt"
    private const val KEY_ASKED = "asked"
    private const val KEY_DISMISSED_AT = "dismissed_at"
    private const val REST_MILLIS = 30L * 24 * 60 * 60 * 1000

    private fun prefs(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun askedBefore(context: Context): Boolean = prefs(context).getBoolean(KEY_ASKED, false)

    fun markAsked(context: Context) = prefs(context).edit().putBoolean(KEY_ASKED, true).apply()

    fun shouldInvite(context: Context): Boolean =
        System.currentTimeMillis() - prefs(context).getLong(KEY_DISMISSED_AT, 0) > REST_MILLIS

    fun dismiss(context: Context) = prefs(context).edit().putLong(KEY_DISMISSED_AT, System.currentTimeMillis()).apply()
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
