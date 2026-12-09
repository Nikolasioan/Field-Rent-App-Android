package com.sportspot.app.core.designsystem.labels

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Accessible
import androidx.compose.material.icons.outlined.Checkroom
import androidx.compose.material.icons.outlined.LocalCafe
import androidx.compose.material.icons.outlined.LocalParking
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.MedicalServices
import androidx.compose.material.icons.outlined.Shower
import androidx.compose.material.icons.outlined.SportsTennis
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import com.sportspot.app.R
import com.sportspot.app.core.model.Amenity
import com.sportspot.app.core.model.Surface

@Composable
fun Surface.label(): String = stringResource(
    when (this) {
        Surface.NATURAL_GRASS -> R.string.surface_natural_grass
        Surface.ARTIFICIAL_TURF -> R.string.surface_artificial_turf
        Surface.CLAY -> R.string.surface_clay
        Surface.HARD -> R.string.surface_hard
        Surface.PARQUET -> R.string.surface_parquet
        Surface.SAND -> R.string.surface_sand
        Surface.SYNTHETIC -> R.string.surface_synthetic
        Surface.OTHER -> R.string.surface_other
    },
)

@Composable
fun Amenity.label(): String = stringResource(
    when (this) {
        Amenity.PARKING -> R.string.amenity_parking
        Amenity.SHOWERS -> R.string.amenity_showers
        Amenity.CHANGING_ROOMS -> R.string.amenity_changing_rooms
        Amenity.LOCKERS -> R.string.amenity_lockers
        Amenity.CAFE -> R.string.amenity_cafe
        Amenity.EQUIPMENT_RENTAL -> R.string.amenity_equipment_rental
        Amenity.WIFI -> R.string.amenity_wifi
        Amenity.ACCESSIBLE -> R.string.amenity_accessible
        Amenity.FIRST_AID -> R.string.amenity_first_aid
    },
)

val Amenity.icon: ImageVector
    get() = when (this) {
        Amenity.PARKING -> Icons.Outlined.LocalParking
        Amenity.SHOWERS -> Icons.Outlined.Shower
        Amenity.CHANGING_ROOMS -> Icons.Outlined.Checkroom
        Amenity.LOCKERS -> Icons.Outlined.Lock
        Amenity.CAFE -> Icons.Outlined.LocalCafe
        Amenity.EQUIPMENT_RENTAL -> Icons.Outlined.SportsTennis
        Amenity.WIFI -> Icons.Outlined.Wifi
        Amenity.ACCESSIBLE -> Icons.AutoMirrored.Outlined.Accessible
        Amenity.FIRST_AID -> Icons.Outlined.MedicalServices
    }

/** ISO weekday (1 = Monday) to a short localized name. */
fun weekdayShort(isoDay: Int): String =
    java.time.DayOfWeek.of(isoDay).getDisplayName(java.time.format.TextStyle.SHORT, java.util.Locale.getDefault())
        .replaceFirstChar { it.uppercase() }
