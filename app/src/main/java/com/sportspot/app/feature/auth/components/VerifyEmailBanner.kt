package com.sportspot.app.feature.auth.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.MarkEmailUnread
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.components.banner.AlertBanner
import com.sportspot.app.core.designsystem.theme.WarningColor

/** Shown while the signed-in user's address is unconfirmed: bookings, reviews, venues and leagues need it. */
@Composable
fun VerifyEmailBanner(onVerify: () -> Unit, modifier: Modifier = Modifier) {
    AlertBanner(
        icon = Icons.Outlined.MarkEmailUnread,
        title = stringResource(R.string.verify_banner_title),
        message = stringResource(R.string.verify_banner_message),
        color = WarningColor,
        actionLabel = stringResource(R.string.verify_banner_action),
        onAction = onVerify,
        modifier = modifier,
    )
}
