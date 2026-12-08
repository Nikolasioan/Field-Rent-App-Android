package com.sportspot.app.feature.owner.companyeditor.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.components.image.RemoteImage

/** Cover photo with the logo overlapping its bottom edge; each has its own "change" button. */
@Composable
fun ImageHeader(
    coverUrl: String?,
    logoUrl: String?,
    uploading: String?,
    onPickCover: () -> Unit,
    onPickLogo: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier.fillMaxWidth().height(200.dp)) {
        Box(Modifier.fillMaxWidth().height(160.dp).clip(MaterialTheme.shapes.large)) {
            RemoteImage(coverUrl, contentDescription = null, modifier = Modifier.fillMaxWidth().height(160.dp))
            UploadButton(uploading == "cover", stringResource(R.string.owner_change_cover), onPickCover, Modifier.align(Alignment.TopEnd).padding(8.dp))
        }
        Box(Modifier.align(Alignment.BottomStart).offset(x = 16.dp)) {
            RemoteImage(
                logoUrl,
                contentDescription = null,
                placeholderIcon = Icons.Outlined.Storefront,
                modifier = Modifier
                    .size(84.dp)
                    .clip(CircleShape)
                    .border(BorderStroke(3.dp, MaterialTheme.colorScheme.background), CircleShape),
            )
            UploadButton(
                uploading == "logo",
                stringResource(R.string.owner_change_logo),
                onPickLogo,
                Modifier.align(Alignment.BottomEnd).offset(x = 8.dp, y = 4.dp).size(36.dp),
            )
        }
    }
}

@Composable
private fun UploadButton(loading: Boolean, label: String, onClick: () -> Unit, modifier: Modifier) {
    FilledTonalIconButton(onClick = onClick, enabled = !loading, modifier = modifier) {
        if (loading) {
            CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
        } else {
            Icon(Icons.Outlined.PhotoCamera, contentDescription = label, modifier = Modifier.size(20.dp))
        }
    }
}
