package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import com.example.ui.theme.ChromeBright
import com.example.ui.theme.ChromeDark
import com.example.ui.theme.ChromeLight
import com.example.ui.theme.ChromeMid
import com.example.ui.theme.PureWhite

/**
 * Octagonal cut-corner shape matching the metallic chrome inputs and buttons.
 */
class ChamferedCornerShape(
    private val cutSize: Dp,
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline {
        val c = with(density) { cutSize.toPx() }
            .coerceAtMost(minOf(size.width, size.height) * 0.45f)
        val path = Path().apply {
            moveTo(c, 0f)
            lineTo(size.width - c, 0f)
            lineTo(size.width, c)
            lineTo(size.width, size.height - c)
            lineTo(size.width - c, size.height)
            lineTo(c, size.height)
            lineTo(0f, size.height - c)
            lineTo(0f, c)
            close()
        }
        return Outline.Generic(path)
    }
}

/**
 * Double-beveled chrome cyber frame with diagonal sheen and top/bottom specular flares.
 */
@Composable
fun CyberChromeFrame(
    modifier: Modifier = Modifier,
    height: Dp = 64.dp,
    cutSize: Dp = 18.dp,
    doubleBevel: Boolean = true,
    isAccent: Boolean = false,
    onClick: (() -> Unit)? = null,
    enabled: Boolean = true,
    contentAlignment: Alignment = Alignment.Center,
    content: @Composable BoxScope.() -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (onClick != null && isPressed) 0.978f else 1f,
        animationSpec = spring(stiffness = 650f, dampingRatio = 0.72f),
        label = "cyber_scale",
    )

    val outerShape = remember(cutSize) { ChamferedCornerShape(cutSize) }
    val innerCut = (cutSize - 4.dp).coerceAtLeast(6.dp)
    val innerShape = remember(innerCut) { ChamferedCornerShape(innerCut) }

    val borderBrush = Brush.verticalGradient(
        colorStops = arrayOf(
            0.0f to PureWhite,
            0.22f to ChromeLight,
            0.50f to if (isAccent) ChromeBright else ChromeMid,
            0.78f to ChromeLight,
            1.0f to PureWhite,
        ),
    )

    val fillBrush = Brush.linearGradient(
        colorStops = arrayOf(
            0.0f to Color(0xFF191919),
            0.28f to Color(0xFF070707),
            0.50f to Color(0xFF1A1A1A),
            0.72f to Color(0xFF050505),
            1.0f to Color(0xFF161616),
        ),
    )

    val clickModifier = if (onClick != null) {
        Modifier.clickable(
            enabled = enabled,
            role = Role.Button,
            interactionSource = interactionSource,
            indication = ripple(bounded = true, color = ChromeBright),
            onClick = onClick,
        )
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .scale(scale)
            .drawBehind {
                // Soft outer top & bottom specular lens flares
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(PureWhite.copy(alpha = if (isAccent) 0.42f else 0.28f), Color.Transparent),
                        center = Offset(size.width * 0.5f, 0f),
                        radius = size.width * 0.22f,
                    ),
                )
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(PureWhite.copy(alpha = if (isAccent) 0.36f else 0.24f), Color.Transparent),
                        center = Offset(size.width * 0.5f, size.height),
                        radius = size.width * 0.20f,
                    ),
                )
            }
            .clip(outerShape)
            .background(Color(0xFF060606))
            .border(width = if (doubleBevel) 1.8.dp else 1.5.dp, brush = borderBrush, shape = outerShape)
            .then(
                if (doubleBevel) {
                    Modifier
                        .padding(4.dp)
                        .clip(innerShape)
                        .background(fillBrush)
                        .border(width = 1.dp, color = ChromeLight.copy(alpha = 0.72f), shape = innerShape)
                } else {
                    Modifier.background(fillBrush)
                },
            )
            .drawWithContent {
                drawContent()
                // Crisp subtle diagonal metallic slash lines inside sides
                val lineColor = PureWhite.copy(alpha = 0.14f)
                drawLine(lineColor, Offset(size.width * 0.04f, size.height * 0.15f), Offset(size.width * 0.16f, size.height * 0.85f), 1.dp.toPx())
                drawLine(lineColor, Offset(size.width * 0.84f, size.height * 0.85f), Offset(size.width * 0.96f, size.height * 0.15f), 1.dp.toPx())

                // Centered bright white top & bottom glow glints
                val flareW = size.width * 0.32f
                val flareStart = (size.width - flareW) / 2f
                drawLine(
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color.Transparent, PureWhite, Color.Transparent),
                        startX = flareStart,
                        endX = flareStart + flareW,
                    ),
                    start = Offset(flareStart, 1f),
                    end = Offset(flareStart + flareW, 1f),
                    strokeWidth = 2.4.dp.toPx(),
                    cap = StrokeCap.Round,
                )
                drawLine(
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color.Transparent, PureWhite.copy(alpha = 0.85f), Color.Transparent),
                        startX = flareStart,
                        endX = flareStart + flareW,
                    ),
                    start = Offset(flareStart, size.height - 1f),
                    end = Offset(flareStart + flareW, size.height - 1f),
                    strokeWidth = 2.dp.toPx(),
                    cap = StrokeCap.Round,
                )
            }
            .then(clickModifier),
        contentAlignment = contentAlignment,
        content = content,
    )
}

/**
 * Tilted solid white key icon matching the Login Key... input field.
 */
@Composable
fun KeyIcon(
    tint: Color = PureWhite,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val s = minOf(size.width, size.height)
        val cx = size.width / 2f
        val cy = size.height / 2f
        rotate(degrees = -42f, pivot = Offset(cx, cy)) {
            val headCenter = Offset(cx + s * 0.18f, cy)
            val headR = s * 0.24f
            // Shaft
            val shaftStart = cx - s * 0.42f
            val shaftEnd = cx + s * 0.02f
            val shaftH = s * 0.13f
            drawRoundRect(
                color = tint,
                topLeft = Offset(shaftStart, cy - shaftH / 2f),
                size = Size(shaftEnd - shaftStart, shaftH),
                cornerRadius = CornerRadius(shaftH * 0.35f, shaftH * 0.35f),
            )
            // Teeth
            drawRect(
                color = tint,
                topLeft = Offset(shaftStart + s * 0.04f, cy + shaftH / 2f - 1f),
                size = Size(s * 0.09f, s * 0.14f),
            )
            drawRect(
                color = tint,
                topLeft = Offset(shaftStart + s * 0.17f, cy + shaftH / 2f - 1f),
                size = Size(s * 0.08f, s * 0.11f),
            )
            // Ring head
            drawCircle(
                color = tint,
                radius = headR,
                center = headCenter,
            )
            drawCircle(
                color = Color(0xFF060606),
                radius = headR * 0.36f,
                center = Offset(headCenter.x + headR * 0.18f, headCenter.y),
            )
        }
    }
}

/**
 * Circular outlined checkmark matching the Login CONFIRMAR button.
 */
@Composable
fun CheckCircleIcon(
    tint: Color = PureWhite,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val s = minOf(size.width, size.height)
        val cx = size.width / 2f
        val cy = size.height / 2f
        val stroke = s * 0.08f
        drawCircle(
            color = tint,
            radius = s * 0.44f,
            center = Offset(cx, cy),
            style = Stroke(width = stroke),
        )
        val check = Path().apply {
            moveTo(cx - s * 0.21f, cy + s * 0.02f)
            lineTo(cx - s * 0.04f, cy + s * 0.18f)
            lineTo(cx + s * 0.22f, cy - s * 0.16f)
        }
        drawPath(
            path = check,
            color = tint,
            style = Stroke(width = s * 0.10f, cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
    }
}

/**
 * Crisp Power symbol (open at the TOP, vertical stem centered in the gap).
 */
@Composable
fun PowerSymbolIcon(
    tint: Color = PureWhite,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val s = minOf(size.width, size.height)
        val strokeW = s * 0.14f
        val inset = s * 0.10f
        val arcSize = s - inset * 2f
        val topLeft = Offset((size.width - arcSize) / 2f, (size.height - arcSize) / 2f + s * 0.03f)

        // Arc open at top (-90°): start at -52°, sweep 284° clockwise
        drawArc(
            color = tint,
            startAngle = -52f,
            sweepAngle = 284f,
            useCenter = false,
            topLeft = topLeft,
            size = Size(arcSize, arcSize),
            style = Stroke(width = strokeW, cap = StrokeCap.Round),
        )
        // Centered vertical power stem through the top opening
        drawLine(
            color = tint,
            start = Offset(size.width / 2f, topLeft.y - s * 0.08f),
            end = Offset(size.width / 2f, size.height / 2f),
            strokeWidth = strokeW,
            cap = StrokeCap.Round,
        )
    }
}

/**
 * Solid white notification bell matching the Home screen button.
 */
@Composable
fun BellIcon(
    tint: Color = PureWhite,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val s = minOf(w, h)
        val cx = w / 2f
        val topY = (h - s) / 2f

        // Top loop knob
        drawCircle(
            color = tint,
            radius = s * 0.08f,
            center = Offset(cx, topY + s * 0.13f),
        )
        // Bell dome
        val dome = Path().apply {
            moveTo(cx, topY + s * 0.14f)
            cubicTo(cx + s * 0.28f, topY + s * 0.14f, cx + s * 0.30f, topY + s * 0.44f, cx + s * 0.33f, topY + s * 0.62f)
            lineTo(cx + s * 0.42f, topY + s * 0.74f)
            lineTo(cx - s * 0.42f, topY + s * 0.74f)
            lineTo(cx - s * 0.33f, topY + s * 0.62f)
            cubicTo(cx - s * 0.30f, topY + s * 0.44f, cx - s * 0.28f, topY + s * 0.14f, cx, topY + s * 0.14f)
            close()
        }
        drawPath(path = dome, color = tint)

        // Bottom clapper
        drawArc(
            color = tint,
            startAngle = 0f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = Offset(cx - s * 0.12f, topY + s * 0.69f),
            size = Size(s * 0.24f, s * 0.21f),
        )
    }
}

/**
 * Classic solid white Android robot mascot with head, antennae, eyes, torso, arms, and legs.
 */
@Composable
fun AndroidRobotIcon(
    tint: Color = PureWhite,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val s = minOf(w, h)
        val cx = w / 2f
        val topY = (h - s) / 2f

        val headW = s * 0.48f
        val headH = s * 0.36f
        val headLeft = cx - headW / 2f
        val headTop = topY + s * 0.16f

        // Antennae
        drawLine(
            color = tint,
            start = Offset(cx - s * 0.14f, headTop + s * 0.06f),
            end = Offset(cx - s * 0.24f, topY + s * 0.06f),
            strokeWidth = s * 0.045f,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = tint,
            start = Offset(cx + s * 0.14f, headTop + s * 0.06f),
            end = Offset(cx + s * 0.24f, topY + s * 0.06f),
            strokeWidth = s * 0.045f,
            cap = StrokeCap.Round,
        )

        // Filled dome head
        drawArc(
            color = tint,
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = Offset(headLeft, headTop),
            size = Size(headW, headH),
        )

        // Eyes cutout
        val eyeColor = Color(0xFF0A0A0A)
        drawCircle(eyeColor, radius = s * 0.032f, center = Offset(cx - s * 0.11f, headTop + s * 0.105f))
        drawCircle(eyeColor, radius = s * 0.032f, center = Offset(cx + s * 0.11f, headTop + s * 0.105f))

        // Torso
        val bodyTop = headTop + headH / 2f + s * 0.04f
        val bodyH = s * 0.36f
        val bodyBottomRadius = s * 0.06f
        val torso = Path().apply {
            moveTo(headLeft, bodyTop)
            lineTo(headLeft + headW, bodyTop)
            lineTo(headLeft + headW, bodyTop + bodyH - bodyBottomRadius)
            quadraticBezierTo(headLeft + headW, bodyTop + bodyH, headLeft + headW - bodyBottomRadius, bodyTop + bodyH)
            lineTo(headLeft + bodyBottomRadius, bodyTop + bodyH)
            quadraticBezierTo(headLeft, bodyTop + bodyH, headLeft, bodyTop + bodyH - bodyBottomRadius)
            close()
        }
        drawPath(path = torso, color = tint)

        // Side arms
        val armW = s * 0.095f
        val armH = s * 0.28f
        drawRoundRect(
            color = tint,
            topLeft = Offset(headLeft - armW - s * 0.035f, bodyTop + s * 0.01f),
            size = Size(armW, armH),
            cornerRadius = CornerRadius(armW / 2f, armW / 2f),
        )
        drawRoundRect(
            color = tint,
            topLeft = Offset(headLeft + headW + s * 0.035f, bodyTop + s * 0.01f),
            size = Size(armW, armH),
            cornerRadius = CornerRadius(armW / 2f, armW / 2f),
        )

        // Legs
        val legW = s * 0.095f
        val legH = s * 0.18f
        drawRoundRect(
            color = tint,
            topLeft = Offset(cx - s * 0.15f, bodyTop + bodyH - s * 0.02f),
            size = Size(legW, legH),
            cornerRadius = CornerRadius(legW / 2f, legW / 2f),
        )
        drawRoundRect(
            color = tint,
            topLeft = Offset(cx + s * 0.055f, bodyTop + bodyH - s * 0.02f),
            size = Size(legW, legH),
            cornerRadius = CornerRadius(legW / 2f, legW / 2f),
        )
    }
}
