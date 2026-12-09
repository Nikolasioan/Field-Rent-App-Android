package com.sportspot.app.feature.profile.overview.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.components.brand.BrandSurface
import com.sportspot.app.core.designsystem.layout.Layout
import com.sportspot.app.core.designsystem.layout.readableWidth
import com.sportspot.app.core.designsystem.theme.Night
import com.sportspot.app.core.designsystem.theme.Spacing
import com.sportspot.app.core.designsystem.theme.Volt

/** Below this height the perks list is left out, so the page still fits without scrolling. */
private val RoomForPerks = 600.dp

/**
 * The Profile tab for someone who isn't signed in: one brand panel with what an account gives you
 * and the two ways in, the venue-owner entry point, and a compact footer (language, help, version).
 * Designed to fit one phone screen without scrolling; it still scrolls on very small screens or
 * with very large text.
 */
@Composable
fun GuestProfileContent(
    onSignIn: () -> Unit,
    onCreateAccount: () -> Unit,
    onRegisterVenue: () -> Unit,
    onSupport: () -> Unit,
    version: String,
    modifier: Modifier = Modifier,
    language: String? = null,
    onLanguage: (() -> Unit)? = null,
) {
    BoxWithConstraints(modifier.fillMaxSize()) {
        val showPerks = maxHeight >= RoomForPerks
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            TopAppBar(title = { Text(stringResource(R.string.profile_title), style = MaterialTheme.typography.headlineSmall) })
            Column(
                Modifier.padding(horizontal = Layout.gutter).padding(bottom = Spacing.lg).readableWidth(),
                verticalArrangement = Arrangement.spacedBy(Spacing.md),
            ) {
                GuestHero(showPerks = showPerks, onSignIn = onSignIn, onCreateAccount = onCreateAccount)
                ListVenueCard(onClick = onRegisterVenue)
                Footer(language = language, onLanguage = onLanguage, onSupport = onSupport, version = version)
            }
        }
    }
}

@Composable
private fun GuestHero(showPerks: Boolean, onSignIn: () -> Unit, onCreateAccount: () -> Unit) {
    BrandSurface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(28.dp)) {
        Column(Modifier.padding(Spacing.xl)) {
            Text(
                stringResource(R.string.profile_guest_title),
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.semantics { heading() },
            )
            Spacer(Modifier.size(Spacing.xs))
            Text(
                stringResource(R.string.profile_guest_message),
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.78f),
            )
            if (showPerks) {
                Spacer(Modifier.size(Spacing.lg))
                Column(verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
                    Perk(Icons.Outlined.Bolt, stringResource(R.string.profile_perk_book))
                    Perk(Icons.Outlined.FavoriteBorder, stringResource(R.string.profile_perk_favorites))
                    Perk(Icons.Outlined.EmojiEvents, stringResource(R.string.profile_perk_leagues))
                }
            }
            Spacer(Modifier.size(Spacing.xl))
            Button(
                onClick = onSignIn,
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                shape = MaterialTheme.shapes.medium,
                colors = ButtonDefaults.buttonColors(containerColor = Volt, contentColor = Night),
            ) {
                Text(stringResource(R.string.action_sign_in), style = MaterialTheme.typography.labelLarge)
            }
            Spacer(Modifier.size(Spacing.sm))
            OutlinedButton(
                onClick = onCreateAccount,
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                shape = MaterialTheme.shapes.medium,
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
            ) {
                Text(stringResource(R.string.action_create_account), style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun Perk(icon: ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(28.dp).background(Volt.copy(alpha = 0.16f), CircleShape), contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, tint = Volt, modifier = Modifier.size(16.dp))
        }
        Spacer(Modifier.width(Spacing.md))
        Text(text, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun ListVenueCard(onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(Modifier.padding(Spacing.lg), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(44.dp).background(MaterialTheme.colorScheme.primaryContainer, MaterialTheme.shapes.medium),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Outlined.Storefront, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            }
            Spacer(Modifier.width(Spacing.md))
            Column(Modifier.weight(1f)) {
                Text(
                    stringResource(R.string.profile_section_business),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(stringResource(R.string.profile_register_venue), style = MaterialTheme.typography.titleSmall)
                Text(
                    stringResource(R.string.profile_register_venue_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Icon(
                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun Footer(language: String?, onLanguage: (() -> Unit)?, onSupport: () -> Unit, version: String) {
    FlowRow(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        if (onLanguage != null && language != null) {
            FooterAction(Icons.Outlined.Language, language, onLanguage)
        }
        FooterAction(Icons.AutoMirrored.Outlined.HelpOutline, stringResource(R.string.profile_help), onSupport)
        Text(
            stringResource(R.string.profile_version, version),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = Spacing.md, vertical = Spacing.sm),
        )
    }
}

@Composable
private fun FooterAction(icon: ImageVector, label: String, onClick: () -> Unit) {
    TextButton(onClick = onClick) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(Spacing.sm))
        Text(label)
    }
}
