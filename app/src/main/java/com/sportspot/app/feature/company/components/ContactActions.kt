package com.sportspot.app.feature.company.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Directions
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.sportspot.app.R
import com.sportspot.app.core.util.ExternalActions

/** Call / email / directions / website shortcuts, used on the venue page and on bookings. */
@Composable
fun ContactActions(
    phone: String?,
    email: String?,
    website: String?,
    latitude: Double?,
    longitude: Double?,
    name: String,
    address: String,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    Row(modifier, horizontalArrangement = Arrangement.SpaceEvenly) {
        if (phone != null) {
            ContactAction(Icons.Outlined.Phone, stringResource(R.string.contact_call)) { ExternalActions.dial(context, phone) }
        }
        ContactAction(Icons.Outlined.Directions, stringResource(R.string.contact_directions)) {
            ExternalActions.directions(context, latitude, longitude, name, address)
        }
        if (email != null) {
            ContactAction(Icons.Outlined.Email, stringResource(R.string.contact_email)) { ExternalActions.email(context, email, name) }
        }
        if (website != null) {
            ContactAction(Icons.Outlined.Language, stringResource(R.string.contact_website)) { ExternalActions.openUrl(context, website) }
        }
    }
}

@Composable
private fun ContactAction(icon: ImageVector, label: String, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(4.dp)) {
        FilledTonalIconButton(onClick = onClick) { Icon(icon, contentDescription = label) }
        Spacer(Modifier.height(2.dp))
        Text(label, style = MaterialTheme.typography.labelMedium)
    }
}
