package com.sportspot.app.core.designsystem.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.sportspot.app.R

/**
 * Brand type (both SIL Open Font License, bundled so they work offline and without Play services):
 * - Commissioner, flared cut: headlines and the wordmark. Sporty, confident, full Greek support.
 * - Inter: everything people read or tap (body, labels, numbers).
 * Fonts are subset to Latin + Greek; see docs/brand/BRAND.md for sources and licences.
 */
val DisplayFontFamily = FontFamily(
    Font(R.font.commissioner_semibold, FontWeight.SemiBold),
    Font(R.font.commissioner_bold, FontWeight.Bold),
    Font(R.font.commissioner_extrabold, FontWeight.ExtraBold),
)

val TextFontFamily = FontFamily(
    Font(R.font.inter_regular, FontWeight.Normal),
    Font(R.font.inter_medium, FontWeight.Medium),
    Font(R.font.inter_semibold, FontWeight.SemiBold),
    Font(R.font.inter_bold, FontWeight.Bold),
)

private val Default = Typography()

private fun TextStyle.display(weight: FontWeight, tracking: Float = 0f) =
    copy(fontFamily = DisplayFontFamily, fontWeight = weight, letterSpacing = tracking.sp)

private fun TextStyle.text(weight: FontWeight = FontWeight.Normal) = copy(fontFamily = TextFontFamily, fontWeight = weight)

val AppTypography = Typography(
    displayLarge = Default.displayLarge.display(FontWeight.ExtraBold, -1f),
    displayMedium = Default.displayMedium.display(FontWeight.ExtraBold, -0.75f),
    displaySmall = Default.displaySmall.display(FontWeight.ExtraBold, -0.5f),
    headlineLarge = Default.headlineLarge.display(FontWeight.ExtraBold, -0.5f),
    headlineMedium = Default.headlineMedium.display(FontWeight.ExtraBold, -0.25f),
    headlineSmall = Default.headlineSmall.display(FontWeight.Bold),
    titleLarge = Default.titleLarge.display(FontWeight.Bold),
    titleMedium = Default.titleMedium.text(FontWeight.SemiBold),
    titleSmall = Default.titleSmall.text(FontWeight.SemiBold),
    bodyLarge = Default.bodyLarge.text(),
    bodyMedium = Default.bodyMedium.text(),
    bodySmall = Default.bodySmall.text(),
    labelLarge = Default.labelLarge.text(FontWeight.SemiBold),
    labelMedium = Default.labelMedium.text(FontWeight.Medium),
    labelSmall = Default.labelSmall.text(FontWeight.Medium),
)

/** Tabular figures keep prices, times and scores aligned (both brand fonts support them). */
val NumericStyle = TextStyle(fontFeatureSettings = "tnum")
