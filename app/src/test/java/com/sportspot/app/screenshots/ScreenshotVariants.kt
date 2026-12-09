package com.sportspot.app.screenshots

import androidx.compose.runtime.Composable
import com.github.takahirom.roborazzi.captureRoboImage
import com.sportspot.app.core.designsystem.layout.AdaptiveGutter
import com.sportspot.app.core.designsystem.theme.SportSpotTheme
import org.robolectric.RuntimeEnvironment

/**
 * The window sizes and settings every screen is checked against. Screenshots are only written when
 * the tests run with `-Proborazzi.test.record=true` (CI uploads them as an artifact for review).
 */
enum class ScreenshotVariant(val qualifiers: String, val fontScale: Float = 1f, val dark: Boolean = false) {
    PHONE("en-w411dp-h891dp-xxhdpi"),
    PHONE_DARK("en-w411dp-h891dp-night-xxhdpi", dark = true),
    SMALL_PHONE_GREEK_LARGE_FONT("el-w360dp-h640dp-xhdpi", fontScale = 1.5f),
    TABLET("en-w1280dp-h800dp-land-mdpi"),
}

/** Renders [content] in every [ScreenshotVariant] and saves `build/outputs/roborazzi/<name>_<variant>.png`. */
fun captureAllVariants(name: String, content: @Composable () -> Unit) {
    ScreenshotVariant.entries.forEach { variant ->
        RuntimeEnvironment.setQualifiers(variant.qualifiers)
        RuntimeEnvironment.setFontScale(variant.fontScale)
        captureRoboImage("build/outputs/roborazzi/${name}_${variant.name.lowercase()}.png") {
            SportSpotTheme(darkTheme = variant.dark) {
                AdaptiveGutter { content() }
            }
        }
    }
}
