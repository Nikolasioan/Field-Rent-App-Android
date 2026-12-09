package com.sportspot.app.core.designsystem.components.social

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sportspot.app.R
import com.sportspot.app.core.auth.SocialProvider
import com.sportspot.app.core.designsystem.theme.Spacing

private val FacebookBlue = Color(0xFF1877F2)
private val GoogleBorderLight = Color(0xFF747775) // Google's button outline colour
private val ButtonHeight = 52.dp

enum class SocialButtonIntent { SIGN_IN, SIGN_UP, CONNECT }

/** STACKED: full-width "Continue with …" buttons. ROW: two compact buttons side by side (sign-in pages). */
enum class SocialButtonsLayout { STACKED, ROW }

private val MinRowButtonWidth = 148.dp

/**
 * "Continue with Google / Facebook" buttons, following each provider's branding rules (logo
 * unchanged, white Google button with outline, Facebook blue). Only enabled providers are shown.
 */
@Composable
fun SocialSignInButtons(
    providers: List<SocialProvider>,
    onClick: (SocialProvider) -> Unit,
    modifier: Modifier = Modifier,
    loading: SocialProvider? = null,
    enabled: Boolean = true,
    intent: SocialButtonIntent = SocialButtonIntent.SIGN_IN,
    layout: SocialButtonsLayout = SocialButtonsLayout.STACKED,
) {
    BoxWithConstraints(modifier.fillMaxWidth()) {
        // Side by side only when each button still fits its provider name at the current text size.
        val perButton = (maxWidth - Spacing.md * (providers.size - 1)) / providers.size.coerceAtLeast(1)
        val row = layout == SocialButtonsLayout.ROW && providers.size > 1 &&
            perButton / LocalDensity.current.fontScale >= MinRowButtonWidth
        val button: @Composable (SocialProvider, Modifier) -> Unit = { provider, buttonModifier ->
            val fullLabel = stringResource(label(provider, intent))
            SocialButton(
                provider = provider,
                label = if (row) provider.displayName else fullLabel,
                onClick = { onClick(provider) },
                loading = loading == provider,
                enabled = enabled && loading == null,
                modifier = buttonModifier.semantics { contentDescription = fullLabel },
            )
        }
        if (row) {
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                providers.forEach { button(it, Modifier.weight(1f)) }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
                providers.forEach { button(it, Modifier) }
            }
        }
    }
}

@Composable
fun SocialButton(
    provider: SocialProvider,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    loading: Boolean = false,
    enabled: Boolean = true,
) {
    val google = provider == SocialProvider.GOOGLE
    val container = if (google) Color.White else FacebookBlue
    val content = if (google) Color(0xFF1F1F1F) else Color.White
    OutlinedButton(
        onClick = onClick,
        enabled = enabled && !loading,
        modifier = modifier.fillMaxWidth().heightIn(min = ButtonHeight),
        shape = MaterialTheme.shapes.medium,
        border = if (google) BorderStroke(1.dp, GoogleBorderLight) else null,
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = container,
            contentColor = content,
            disabledContainerColor = container.copy(alpha = 0.6f),
            disabledContentColor = content.copy(alpha = 0.7f),
        ),
        contentPadding = ButtonDefaults.ContentPadding,
    ) {
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            // Logo pinned to the start, label centred: the layout both providers recommend.
            Image(
                painter = painterResource(logo(provider)),
                contentDescription = null,
                modifier = Modifier.align(Alignment.CenterStart).size(20.dp),
            )
            if (loading) {
                CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp, color = content)
            } else {
                Row(Modifier.padding(horizontal = 28.dp)) {
                    // Wraps rather than truncating the provider's name with large text.
                    Text(
                        label,
                        style = MaterialTheme.typography.labelLarge,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@DrawableRes
private fun logo(provider: SocialProvider): Int = when (provider) {
    SocialProvider.GOOGLE -> R.drawable.ic_google_logo
    SocialProvider.FACEBOOK -> R.drawable.ic_facebook_logo
}

private fun label(provider: SocialProvider, intent: SocialButtonIntent): Int = when (provider) {
    SocialProvider.GOOGLE -> when (intent) {
        SocialButtonIntent.SIGN_IN -> R.string.social_continue_google
        SocialButtonIntent.SIGN_UP -> R.string.social_signup_google
        SocialButtonIntent.CONNECT -> R.string.social_connect_google
    }
    SocialProvider.FACEBOOK -> when (intent) {
        SocialButtonIntent.SIGN_IN -> R.string.social_continue_facebook
        SocialButtonIntent.SIGN_UP -> R.string.social_signup_facebook
        SocialButtonIntent.CONNECT -> R.string.social_connect_facebook
    }
}
