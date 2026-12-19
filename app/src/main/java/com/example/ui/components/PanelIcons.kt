package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.ui.PanelOptionId
import com.example.ui.theme.PureWhite

@Composable
fun PanelOptionIcon(
    option: PanelOptionId,
    tint: Color = PureWhite,
    modifier: Modifier = Modifier,
) {
    when (option) {
        PanelOptionId.AIMBOT -> AimBotIcon(tint = tint, modifier = modifier)
        PanelOptionId.ESP -> EspEyeIcon(tint = tint, modifier = modifier)
        PanelOptionId.LINE -> LineNodeIcon(tint = tint, modifier = modifier)
        PanelOptionId.BOX -> BoxBracketIcon(tint = tint, modifier = modifier)
        PanelOptionId.DISTANCE -> DistancePinIcon(tint = tint, modifier = modifier)
    }
}

@Composable
private fun AimBotIcon(
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val s = minOf(w, h)
        val cx = w / 2f
        val cy = h / 2f
        val stroke = s * 0.085f

        drawCircle(
            color = tint,
            radius = s * 0.34f,
            center = Offset(cx, cy),
            style = Stroke(width = stroke),
        )
        drawCircle(
            color = tint,
            radius = s * 0.16f,
            center = Offset(cx, cy),
            style = Stroke(width = stroke * 0.85f),
        )
        drawCircle(
            color = tint,
            radius = s * 0.055f,
            center = Offset(cx, cy),
        )
        val tickInner = s * 0.25f
        val tickOuter = s * 0.45f
        // Top, bottom, left, right ticks
        drawLine(tint, Offset(cx, cy - tickOuter), Offset(cx, cy - tickInner), stroke, StrokeCap.Round)
        drawLine(tint, Offset(cx, cy + tickInner), Offset(cx, cy + tickOuter), stroke, StrokeCap.Round)
        drawLine(tint, Offset(cx - tickOuter, cy), Offset(cx - tickInner, cy), stroke, StrokeCap.Round)
        drawLine(tint, Offset(cx + tickInner, cy), Offset(cx + tickOuter, cy), stroke, StrokeCap.Round)
    }
}

@Composable
private fun EspEyeIcon(
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val s = minOf(w, h)
        val cx = w / 2f
        val cy = h / 2f
        val stroke = s * 0.09f

        val left = cx - s * 0.44f
        val right = cx + s * 0.44f
        val eyeHeight = s * 0.36f

        val path = Path().apply {
            moveTo(left, cy)
            cubicTo(cx - s * 0.2f, cy - eyeHeight, cx + s * 0.2f, cy - eyeHeight, right, cy)
            cubicTo(cx + s * 0.2f, cy + eyeHeight, cx - s * 0.2f, cy + eyeHeight, left, cy)
            close()
        }
        drawPath(
            path = path,
            color = tint,
            style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
        drawCircle(
            color = tint,
            radius = s * 0.165f,
            center = Offset(cx, cy),
            style = Stroke(width = stroke * 0.85f),
        )
        drawCircle(
            color = tint,
            radius = s * 0.075f,
            center = Offset(cx, cy),
        )
    }
}

@Composable
private fun LineNodeIcon(
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val s = minOf(w, h)
        val cx = w / 2f
        val cy = h / 2f
        val stroke = s * 0.095f

        val p1 = Offset(cx - s * 0.36f, cy + s * 0.30f)
        val p2 = Offset(cx, cy)
        val p3 = Offset(cx + s * 0.36f, cy - s * 0.30f)

        drawLine(
            color = tint,
            start = p1,
            end = p3,
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
        drawCircle(color = tint, radius = s * 0.105f, center = p1)
        drawCircle(color = tint, radius = s * 0.088f, center = p2)
        drawCircle(color = tint, radius = s * 0.105f, center = p3)
    }
}

@Composable
private fun BoxBracketIcon(
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val s = minOf(w, h)
        val cx = w / 2f
        val cy = h / 2f
        val half = s * 0.38f
        val leg = s * 0.22f
        val stroke = s * 0.095f

        val corners = Path().apply {
            // Top-left
            moveTo(cx - half, cy - half + leg)
            lineTo(cx - half, cy - half)
            lineTo(cx - half + leg, cy - half)
            // Top-right
            moveTo(cx + half - leg, cy - half)
            lineTo(cx + half, cy - half)
            lineTo(cx + half, cy - half + leg)
            // Bottom-left
            moveTo(cx - half, cy + half - leg)
            lineTo(cx - half, cy + half)
            lineTo(cx - half + leg, cy + half)
            // Bottom-right
            moveTo(cx + half - leg, cy + half)
            lineTo(cx + half, cy + half)
            lineTo(cx + half, cy + half - leg)
        }
        drawPath(
            path = corners,
            color = tint,
            style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
        drawCircle(
            color = tint,
            radius = s * 0.115f,
            center = Offset(cx, cy),
        )
    }
}

@Composable
private fun DistancePinIcon(
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val s = minOf(w, h)
        val cx = w / 2f
        val topY = (h - s) / 2f + s * 0.08f
        val pinCenterY = topY + s * 0.30f
        val pinRadius = s * 0.27f
        val tipY = topY + s * 0.78f

        val pinPath = Path().apply {
            moveTo(cx, tipY)
            cubicTo(
                cx - pinRadius * 0.52f,
                topY + s * 0.62f,
                cx - pinRadius,
                pinCenterY + pinRadius * 0.45f,
                cx - pinRadius,
                pinCenterY,
            )
            arcTo(
                rect = Rect(
                    left = cx - pinRadius,
                    top = pinCenterY - pinRadius,
                    right = cx + pinRadius,
                    bottom = pinCenterY + pinRadius,
                ),
                startAngleDegrees = 180f,
                sweepAngleDegrees = 180f,
                forceMoveTo = false,
            )
            cubicTo(
                cx + pinRadius,
                pinCenterY + pinRadius * 0.45f,
                cx + pinRadius * 0.52f,
                topY + s * 0.62f,
                cx,
                tipY,
            )
            close()
        }
        drawPath(path = pinPath, color = tint)

        // Cutout hole inside pin (matches dark button background)
        drawCircle(
            color = Color(0xFF0A0A0A),
            radius = s * 0.11f,
            center = Offset(cx, pinCenterY),
        )

        // Curved dashed ground ring underneath
        val dashPath = Path().apply {
            addArc(
                oval = Rect(
                    left = cx - s * 0.36f,
                    top = topY + s * 0.61f,
                    right = cx + s * 0.36f,
                    bottom = topY + s * 0.87f,
                ),
                startAngleDegrees = 10f,
                sweepAngleDegrees = 160f,
            )
        }
        drawPath(
            path = dashPath,
            color = tint,
            style = Stroke(
                width = s * 0.068f,
                cap = StrokeCap.Round,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(s * 0.09f, s * 0.08f), 0f),
            ),
        )
    }
}

@Composable
fun SignalBarsIcon(
    tint: Color = PureWhite,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val barCount = 6
        val fractions = floatArrayOf(0.24f, 0.37f, 0.50f, 0.64f, 0.81f, 1.0f)
        val gap = size.width * 0.075f
        val barWidth = (size.width - gap * (barCount - 1)) / barCount
        for (i in 0 until barCount) {
            val barHeight = size.height * fractions[i]
            val left = i * (barWidth + gap)
            val top = size.height - barHeight
            drawRoundRect(
                color = tint,
                topLeft = Offset(left, top),
                size = Size(barWidth, barHeight),
                cornerRadius = CornerRadius(barWidth * 0.35f, barWidth * 0.35f),
            )
        }
    }
}
