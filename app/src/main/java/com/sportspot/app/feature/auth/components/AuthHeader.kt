package com.sportspot.app.feature.auth.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.sportspot.app.core.designsystem.components.brand.BrandLockup
import com.sportspot.app.core.designsystem.theme.Night
import com.sportspot.app.core.designsystem.theme.Spacing
import com.sportspot.app.core.designsystem.theme.Volt

/**
 * Title block shown on the brand panel of every sign-in page. Without an [icon] it shows the
 * SportSpot logo (sign in, sign up); with one, the icon of the step (reset password, verify email).
 */
@Composable
fun AuthHeader(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
) {
    Column(modifier) {
        if (icon == null) {
            BrandLockup(onDark = true, markSize = 30.dp)
        } else {
            Box(Modifier.size(52.dp).background(Volt, CircleShape), contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = Night, modifier = Modifier.size(28.dp))
            }
        }
        Spacer(Modifier.height(Spacing.xl))
        Text(title, style = MaterialTheme.typography.headlineLarge, color = Color.White, modifier = Modifier.semantics { heading() })
        Spacer(Modifier.height(Spacing.sm))
        Text(subtitle, style = MaterialTheme.typography.bodyLarge, color = Color.White.copy(alpha = 0.78f))
    }
}
