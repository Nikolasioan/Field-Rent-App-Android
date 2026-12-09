package com.sportspot.app.feature.leagues.editor.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountTree
import androidx.compose.material.icons.outlined.EditCalendar
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Loop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.sportspot.app.core.designsystem.theme.Spacing
import com.sportspot.app.core.model.LeagueFormat
import com.sportspot.app.feature.leagues.components.description
import com.sportspot.app.feature.leagues.components.label

val LeagueFormat.icon: ImageVector
    get() = when (this) {
        LeagueFormat.ROUND_ROBIN -> Icons.Outlined.Loop
        LeagueFormat.KNOCKOUT -> Icons.Outlined.AccountTree
        LeagueFormat.GROUPS_KNOCKOUT -> Icons.Outlined.GridView
        LeagueFormat.CUSTOM -> Icons.Outlined.EditCalendar
    }

/** A selectable card that explains one competition format. */
@Composable
fun FormatOption(format: LeagueFormat, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick),
        shape = MaterialTheme.shapes.medium,
        color = if (selected) colors.primaryContainer else colors.surface,
        border = BorderStroke(1.dp, if (selected) colors.primary else colors.outlineVariant),
    ) {
        Row(Modifier.padding(Spacing.lg), verticalAlignment = Alignment.CenterVertically) {
            Icon(format.icon, null, tint = colors.primary)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(format.label(), style = MaterialTheme.typography.titleSmall)
                Text(format.description(), style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
            }
            RadioButton(selected = selected, onClick = null)
        }
    }
}
