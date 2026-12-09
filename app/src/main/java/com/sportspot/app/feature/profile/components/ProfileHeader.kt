package com.sportspot.app.feature.profile.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sportspot.app.core.designsystem.components.brand.BrandSurface
import com.sportspot.app.core.designsystem.components.status.StatusPill
import com.sportspot.app.core.designsystem.layout.Layout
import com.sportspot.app.core.designsystem.theme.Night
import com.sportspot.app.core.designsystem.theme.Spacing
import com.sportspot.app.core.designsystem.theme.Volt

/** Signed-in profile card on the brand panel: initials avatar, name, email and role badge. */
@Composable
fun ProfileHeader(
    initials: String,
    name: String,
    subtitle: String,
    badge: String?,
    modifier: Modifier = Modifier,
) {
    BrandSurface(
        modifier.padding(horizontal = Layout.gutter).fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
    ) {
        Row(
            Modifier.fillMaxWidth().padding(Spacing.xl),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.lg),
        ) {
            Box(Modifier.size(68.dp).background(Volt, CircleShape), contentAlignment = Alignment.Center) {
                Text(initials, style = MaterialTheme.typography.headlineSmall, color = Night)
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(name, style = MaterialTheme.typography.titleLarge, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.75f),
                    maxLines = 1,
                    overflow = TextOverflow.MiddleEllipsis, // keeps the domain of a long email visible
                )
                if (badge != null) StatusPill(text = badge, color = Volt, modifier = Modifier.padding(top = Spacing.xs))
            }
        }
    }
}
