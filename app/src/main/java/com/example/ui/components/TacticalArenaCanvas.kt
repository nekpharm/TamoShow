package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.model.SportCategory
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun TacticalArenaCanvas(
    category: SportCategory,
    progress: Float,
    homeAccent: Color,
    awayAccent: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val t = progress * 20f

        when (category) {
            SportCategory.FOOTBALL -> drawFootballPitch(w, h, t, homeAccent, awayAccent)
            SportCategory.MMA -> drawOctagonArena(w, h, t, homeAccent, awayAccent)
            SportCategory.BOXING -> drawBoxingRing(w, h, t, homeAccent, awayAccent)
            SportCategory.ALL -> drawFootballPitch(w, h, t, homeAccent, awayAccent)
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawFootballPitch(
    w: Float,
    h: Float,
    t: Float,
    homeAccent: Color,
    awayAccent: Color
) {
    // Deep broadcast turf
    drawRect(color = Color(0xFF0A2417))
    val stripeCount = 10
    val stripeW = w / stripeCount
    for (i in 0 until stripeCount) {
        if (i % 2 == 0) {
            drawRect(
                color = Color(0xFF0E301F),
                topLeft = Offset(i * stripeW, 0f),
                size = Size(stripeW, h)
            )
        }
    }

    val padX = w * 0.06f
    val padY = h * 0.09f
    val fieldW = w - padX * 2f
    val fieldH = h - padY * 2f
    val lineColor = Color.White.copy(alpha = 0.42f)
    val stroke = Stroke(width = 2.5f)

    // Outer boundary & halfway line
    drawRect(
        color = lineColor,
        topLeft = Offset(padX, padY),
        size = Size(fieldW, fieldH),
        style = stroke
    )
    drawLine(
        color = lineColor,
        start = Offset(w / 2f, padY),
        end = Offset(w / 2f, padY + fieldH),
        strokeWidth = 2.5f
    )
    drawCircle(
        color = lineColor,
        radius = fieldH * 0.19f,
        center = Offset(w / 2f, h / 2f),
        style = stroke
    )

    // Penalty boxes
    val boxW = fieldW * 0.16f
    val boxH = fieldH * 0.56f
    drawRect(
        color = lineColor,
        topLeft = Offset(padX, (h - boxH) / 2f),
        size = Size(boxW, boxH),
        style = stroke
    )
    drawRect(
        color = lineColor,
        topLeft = Offset(padX + fieldW - boxW, (h - boxH) / 2f),
        size = Size(boxW, boxH),
        style = stroke
    )

    // Animated tactical player positions
    val homeBase = listOf(
        0.10f to 0.50f, 0.25f to 0.24f, 0.25f to 0.76f,
        0.44f to 0.34f, 0.44f to 0.66f, 0.62f to 0.50f, 0.72f to 0.28f
    )
    val awayBase = listOf(
        0.90f to 0.50f, 0.75f to 0.26f, 0.75f to 0.74f,
        0.58f to 0.38f, 0.58f to 0.62f, 0.42f to 0.22f, 0.38f to 0.72f
    )

    val shift = sin(t * 0.55f) * 0.06f

    homeBase.forEachIndexed { idx, (fx, fy) ->
        val cx = padX + fieldW * (fx + shift + sin(t + idx) * 0.015f).coerceIn(0.05f, 0.95f)
        val cy = padY + fieldH * (fy + cos(t * 0.8f + idx) * 0.03f).coerceIn(0.08f, 0.92f)
        drawCircle(color = homeAccent.copy(alpha = 0.28f), radius = 14f, center = Offset(cx, cy))
        drawCircle(color = homeAccent, radius = 8f, center = Offset(cx, cy))
    }

    awayBase.forEachIndexed { idx, (fx, fy) ->
        val cx = padX + fieldW * (fx + shift + cos(t * 0.9f + idx) * 0.015f).coerceIn(0.05f, 0.95f)
        val cy = padY + fieldH * (fy + sin(t * 0.7f + idx) * 0.03f).coerceIn(0.08f, 0.92f)
        drawCircle(color = awayAccent.copy(alpha = 0.24f), radius = 14f, center = Offset(cx, cy))
        drawCircle(color = awayAccent, radius = 8f, center = Offset(cx, cy))
    }

    // Animated ball with soft glow
    val ballX = padX + fieldW * (0.5f + sin(t * 0.75f) * 0.28f)
    val ballY = padY + fieldH * (0.5f + cos(t * 1.1f) * 0.22f)
    drawCircle(color = Color.White.copy(alpha = 0.30f), radius = 16f, center = Offset(ballX, ballY))
    drawCircle(color = Color.White, radius = 7f, center = Offset(ballX, ballY))
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawOctagonArena(
    w: Float,
    h: Float,
    t: Float,
    homeAccent: Color,
    awayAccent: Color
) {
    drawRect(color = Color(0xFF0D1117))
    val cx = w / 2f
    val cy = h / 2f
    val radius = minOf(w, h) * 0.42f

    val path = Path()
    for (i in 0 until 8) {
        val angle = (i * 45.0 + 22.5) * PI / 180.0
        val x = cx + (radius * cos(angle)).toFloat()
        val y = cy + (radius * sin(angle)).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()

    drawPath(path = path, color = Color(0xFF1A222D))
    drawPath(path = path, color = Color.White.copy(alpha = 0.32f), style = Stroke(width = 4f))

    // Inner control zone rings
    drawCircle(
        color = Color.White.copy(alpha = 0.14f),
        radius = radius * 0.62f,
        center = Offset(cx, cy),
        style = Stroke(width = 2f)
    )
    drawCircle(
        color = Color.White.copy(alpha = 0.10f),
        radius = radius * 0.28f,
        center = Offset(cx, cy),
        style = Stroke(width = 2f)
    )

    // Animated fighter positions orbiting center
    val orbit = t * 0.6f
    val rFight = radius * (0.20f + 0.16f * sin(t * 0.4f).let { kotlin.math.abs(it) })
    val f1 = Offset(cx + cos(orbit) * rFight, cy + sin(orbit) * rFight)
    val f2 = Offset(cx - cos(orbit) * rFight, cy - sin(orbit) * rFight)

    // Distance line
    drawLine(
        color = Color.White.copy(alpha = 0.2f),
        start = f1,
        end = f2,
        strokeWidth = 2f
    )

    drawCircle(color = homeAccent.copy(alpha = 0.28f), radius = 26f, center = f1)
    drawCircle(color = homeAccent, radius = 12f, center = f1)
    drawCircle(color = awayAccent.copy(alpha = 0.28f), radius = 26f, center = f2)
    drawCircle(color = awayAccent, radius = 12f, center = f2)
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawBoxingRing(
    w: Float,
    h: Float,
    t: Float,
    homeAccent: Color,
    awayAccent: Color
) {
    drawRect(color = Color(0xFF0E1014))
    val side = minOf(w * 0.72f, h * 0.76f)
    val left = (w - side) / 2f
    val top = (h - side) / 2f

    // Canvas floor
    drawRoundRect(
        color = Color(0xFF1B2330),
        topLeft = Offset(left, top),
        size = Size(side, side),
        cornerRadius = CornerRadius(10f, 10f)
    )
    // Ropes
    drawRoundRect(
        color = Color.White.copy(alpha = 0.48f),
        topLeft = Offset(left, top),
        size = Size(side, side),
        cornerRadius = CornerRadius(10f, 10f),
        style = Stroke(width = 4f)
    )
    // Corner pads
    drawCircle(color = homeAccent, radius = 11f, center = Offset(left, top))
    drawCircle(color = awayAccent, radius = 11f, center = Offset(left + side, top + side))

    val cx = w / 2f
    val cy = h / 2f
    val ringOrbit = t * 0.7f
    val dist = side * 0.16f
    val b1 = Offset(cx + cos(ringOrbit) * dist, cy + sin(ringOrbit * 0.8f) * dist)
    val b2 = Offset(cx - cos(ringOrbit) * dist, cy - sin(ringOrbit * 0.8f) * dist)

    drawCircle(color = homeAccent.copy(alpha = 0.26f), radius = 28f, center = b1)
    drawCircle(color = homeAccent, radius = 12f, center = b1)
    drawCircle(color = awayAccent.copy(alpha = 0.26f), radius = 28f, center = b2)
    drawCircle(color = awayAccent, radius = 12f, center = b2)
}
