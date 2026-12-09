package com.sportspot.app.core.designsystem.components.brand

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

private val MinSize = 96.dp

/**
 * The brand motif: chalk markings of a pitch seen from above (touchline, halfway line, centre
 * circle, penalty box), drawn faintly behind hero panels and placeholders. Drawn, not an image, so it
 * stays crisp at any size and costs nothing to ship. The halfway line sits off-centre so the circle
 * frames the content's end side rather than the middle of the text.
 */
fun Modifier.courtLines(
    color: Color = Color.White.copy(alpha = 0.08f),
    strokeWidth: Dp = 1.5.dp,
): Modifier = drawBehind {
    if (size.minDimension < MinSize.toPx()) return@drawBehind // too small to read as a pitch
    val stroke = Stroke(width = strokeWidth.toPx())
    if (size.width >= size.height) {
        drawPitch(size, color, stroke)
    } else {
        // Portrait panels: draw the same landscape pitch turned a quarter.
        rotate(90f) {
            val turned = Size(size.height, size.width)
            translate((size.width - turned.width) / 2f, (size.height - turned.height) / 2f) {
                drawPitch(turned, color, stroke)
            }
        }
    }
}

private fun DrawScope.drawPitch(area: Size, color: Color, stroke: Stroke) {
    val inset = 14.dp.toPx()
    val w = area.width
    val h = area.height
    val halfway = w * 0.74f
    val radius = h * 0.30f
    // Touchlines (the right goal line runs off the panel so the pitch reads as "bigger than the screen").
    drawRoundRect(
        color = color,
        topLeft = Offset(inset, inset),
        size = Size(w * 1.4f, h - inset * 2),
        cornerRadius = CornerRadius(6.dp.toPx()),
        style = stroke,
    )
    drawLine(color, Offset(halfway, inset), Offset(halfway, h - inset), stroke.width)
    drawCircle(color, radius, Offset(halfway, h / 2f), style = stroke)
    drawCircle(color, 3.dp.toPx(), Offset(halfway, h / 2f))
    // Penalty box, spot and "D" on the left goal line.
    val boxDepth = w * 0.16f
    val boxHeight = h * 0.56f
    drawRect(color, Offset(inset, (h - boxHeight) / 2f), Size(boxDepth, boxHeight), style = stroke)
    val spot = Offset(inset + boxDepth * 0.68f, h / 2f)
    val arcRadius = boxDepth * 0.55f
    drawCircle(color, 2.dp.toPx(), spot)
    drawArc(
        color = color,
        startAngle = -54f, // only the part outside the box: cos(54°) ≈ 0.32 / 0.55
        sweepAngle = 108f,
        useCenter = false,
        topLeft = Offset(spot.x - arcRadius, spot.y - arcRadius),
        size = Size(arcRadius * 2, arcRadius * 2),
        style = stroke,
    )
}
