package com.sportspot.app.feature.profile.security.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sportspot.app.R
import com.sportspot.app.core.auth.SocialProvider
import com.sportspot.app.core.designsystem.components.status.StatusPill
import com.sportspot.app.core.model.DeviceSession
import com.sportspot.app.core.util.Formatters
import com.sportspot.app.feature.auth.components.displayName

private val FacebookBlue = Color(0xFF1877F2)

@Composable
private fun RowDivider() = HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

@Composable
private fun BusyIndicator() = CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)

/** A Google or Facebook account: connected or not, with the matching action. */
@Composable
fun ProviderRow(
    provider: SocialProvider,
    connected: Boolean,
    busy: Boolean,
    enabled: Boolean,
    onConnect: () -> Unit,
    onDisconnect: () -> Unit,
    showDivider: Boolean,
) {
    ListItem(
        headlineContent = { Text(provider.displayName()) },
        supportingContent = {
            Text(stringResource(if (connected) R.string.security_provider_connected else R.string.security_provider_not_connected))
        },
        leadingContent = {
            when (provider) {
                SocialProvider.GOOGLE -> Image(painterResource(logo(provider)), null, Modifier.size(24.dp))
                // The white "f" logo drawn in Facebook blue on a light surface.
                SocialProvider.FACEBOOK -> Image(
                    painterResource(logo(provider)),
                    null,
                    Modifier.size(24.dp),
                    colorFilter = ColorFilter.tint(FacebookBlue),
                )
            }
        },
        trailingContent = {
            when {
                busy -> BusyIndicator()
                connected -> TextButton(onClick = onDisconnect, enabled = enabled) {
                    Text(stringResource(R.string.security_disconnect), color = MaterialTheme.colorScheme.error)
                }
                else -> TextButton(onClick = onConnect, enabled = enabled) { Text(stringResource(R.string.security_connect)) }
            }
        },
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
    )
    if (showDivider) RowDivider()
}

@DrawableRes
private fun logo(provider: SocialProvider): Int = when (provider) {
    SocialProvider.GOOGLE -> R.drawable.ic_google_logo
    SocialProvider.FACEBOOK -> R.drawable.ic_facebook_logo
}

/** A signed-in device, with "This device" or a sign-out action. */
@Composable
fun DeviceRow(session: DeviceSession, busy: Boolean, enabled: Boolean, onSignOut: () -> Unit, showDivider: Boolean) {
    val method = when (session.authMethod) {
        "google" -> "Google"
        "facebook" -> "Facebook"
        "email_code" -> stringResource(R.string.security_method_code)
        else -> stringResource(R.string.security_method_password)
    }
    ListItem(
        headlineContent = {
            Text(
                session.deviceName?.takeIf { it.isNotBlank() } ?: stringResource(R.string.security_unknown_device),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        supportingContent = {
            Text(stringResource(R.string.security_device_detail, method, Formatters.dateTime(session.lastActiveAt)))
        },
        leadingContent = { Icon(Icons.Outlined.PhoneAndroid, null, tint = MaterialTheme.colorScheme.primary) },
        trailingContent = {
            when {
                session.current -> StatusPill(stringResource(R.string.security_this_device), MaterialTheme.colorScheme.primary)
                busy -> BusyIndicator()
                else -> TextButton(onClick = onSignOut, enabled = enabled) { Text(stringResource(R.string.action_sign_out)) }
            }
        },
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
    )
    if (showDivider) RowDivider()
}
