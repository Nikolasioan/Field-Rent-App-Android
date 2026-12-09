package com.sportspot.app.core.designsystem.components.sport

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SportsBasketball
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.SportsTennis
import androidx.compose.material.icons.filled.SportsVolleyball
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.theme.BasketballColor
import com.sportspot.app.core.designsystem.theme.FootballColor
import com.sportspot.app.core.designsystem.theme.PadelColor
import com.sportspot.app.core.designsystem.theme.TennisColor
import com.sportspot.app.core.designsystem.theme.VolleyballColor
import com.sportspot.app.core.model.Sport

val Sport.icon: ImageVector
    get() = when (this) {
        Sport.FOOTBALL -> Icons.Filled.SportsSoccer
        Sport.BASKETBALL -> Icons.Filled.SportsBasketball
        Sport.TENNIS -> Icons.Filled.SportsTennis
        Sport.PADEL -> PadelIcon
        Sport.VOLLEYBALL -> Icons.Filled.SportsVolleyball
    }

/** Placeholder art for a venue without a cover photo: its main sport (the API lists it first). */
val List<Sport>.coverIcon: ImageVector
    get() = firstOrNull()?.icon ?: Icons.Filled.SportsSoccer

val Sport.color: Color
    get() = when (this) {
        Sport.FOOTBALL -> FootballColor
        Sport.BASKETBALL -> BasketballColor
        Sport.TENNIS -> TennisColor
        Sport.PADEL -> PadelColor
        Sport.VOLLEYBALL -> VolleyballColor
    }

@Composable
fun Sport.label(): String = stringResource(
    when (this) {
        Sport.FOOTBALL -> R.string.sport_football
        Sport.BASKETBALL -> R.string.sport_basketball
        Sport.TENNIS -> R.string.sport_tennis
        Sport.PADEL -> R.string.sport_padel
        Sport.VOLLEYBALL -> R.string.sport_volleyball
    },
)

/** Coloured circular sport badge. */
@Composable
fun SportBadge(sport: Sport, modifier: Modifier = Modifier, size: Dp = 32.dp) {
    Box(
        modifier.size(size).background(sport.color.copy(alpha = 0.15f), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(sport.icon, contentDescription = sport.label(), tint = sport.color, modifier = Modifier.size(size * 0.6f))
    }
}
