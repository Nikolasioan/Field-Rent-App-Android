package com.sportspot.app.feature.owner.fieldeditor.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.components.image.RemoteImage
import com.sportspot.app.core.model.FieldPhoto

@Composable
fun PhotoStrip(
    photos: List<FieldPhoto>,
    uploading: Boolean,
    canAdd: Boolean,
    onAdd: () -> Unit,
    onDelete: (FieldPhoto) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyRow(modifier, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        items(photos, key = { it.id }) { photo ->
            Box(Modifier.size(width = 140.dp, height = 100.dp).animateItem()) {
                RemoteImage(photo.url, contentDescription = null, modifier = Modifier.size(width = 140.dp, height = 100.dp).clip(MaterialTheme.shapes.medium))
                FilledTonalIconButton(
                    onClick = { onDelete(photo) },
                    modifier = Modifier.align(Alignment.TopEnd).padding(4.dp).size(28.dp),
                ) {
                    Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.owner_remove_photo), modifier = Modifier.size(16.dp))
                }
            }
        }
        if (canAdd) {
            item {
                Column(
                    Modifier
                        .size(width = 140.dp, height = 100.dp)
                        .clip(MaterialTheme.shapes.medium)
                        .border(BorderStroke(1.dp, MaterialTheme.colorScheme.outline), MaterialTheme.shapes.medium)
                        .clickable(enabled = !uploading, onClick = onAdd),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    if (uploading) {
                        CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Outlined.AddPhotoAlternate, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text(stringResource(R.string.owner_add_photo), style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }
}
