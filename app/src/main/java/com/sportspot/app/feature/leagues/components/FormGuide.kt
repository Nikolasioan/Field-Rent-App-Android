package com.sportspot.app.feature.leagues.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.theme.SuccessColor

/** Recent results, oldest first: green win, grey draw, red loss. */
@Composable
fun FormGuide(form: List<String>, modifier: Modifier = Modifier, size: Dp = 18.dp, showLetters: Boolean = true) {
    val description = stringResource(R.string.cd_form, form.joinToString(" "))
    Row(modifier.semantics { contentDescription = description }, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
        form.forEach { result ->
            val (color, letter) = when (result) {
                "W" -> SuccessColor to stringResource(R.string.form_win)
                "L" -> MaterialTheme.colorScheme.error to stringResource(R.string.form_loss)
                else -> Color(0xFF9E9E9E) to stringResource(R.string.form_draw)
            }
            Box(Modifier.size(size).background(color, CircleShape), contentAlignment = Alignment.Center) {
                if (showLetters) {
                    Text(letter, color = Color.White, fontSize = (size.value * 0.5f).sp, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}
